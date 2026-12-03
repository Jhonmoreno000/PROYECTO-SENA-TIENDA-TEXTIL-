package infraestructura.configuracion;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.SQLTimeoutException;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

// Pool de conexiones JDBC concurrente para PostgreSQL con proxy de retorno.
public final class Conexion {

    private static final Conexion INSTANCIA = new Conexion();

    private static final String URL_BD = resolverUrlBd();

    private static final String USUARIO_BD = resolverUsuarioBd();

    private static final String CONTRASENA_BD = resolverContrasenaBd();

    private static final int TAMANO_MAXIMO_POOL = Math.max(
        8,
        ConfiguracionEntorno.obtenerEntero("DB_POOL_SIZE", 24)
    );

    private static final int MINIMO_INACTIVAS = Math.min(
        2,
        TAMANO_MAXIMO_POOL
    );

    private static final long TIMEOUT_CONEXION_MS = Math.max(
        1000L,
        (long) ConfiguracionEntorno.obtenerEntero("DB_CONNECTION_TIMEOUT_MS", 30000)
    );

    private static final long VENTANA_VALIDACION_MS = 1000L;

    private static final BlockingQueue<EntradaConexion> POOL_CONEXIONES = new ArrayBlockingQueue<>(TAMANO_MAXIMO_POOL);

    private static final AtomicInteger CONEXIONES_TOTALES = new AtomicInteger(0);

    private static final AtomicBoolean EN_APAGADO = new AtomicBoolean(false);

    // Marca temporal del ultimo intento fallido (Circuit Breaker).
    private static volatile long ultimoFalloConexionMs = 0;

    // Enfriamiento en ms para evitar bloqueos TCP si la BD esta offline.
    private static final long COOLDOWN_FALLO_MS = 15000L;

    // Wrapper interno para rastrear ultimo uso de cada conexion fisica.
    private static final class EntradaConexion {
        final Connection conexionFisica;
        volatile long ultimoUsoTimestamp;

        EntradaConexion(Connection conexionFisica) {
            this.conexionFisica = conexionFisica;
            this.ultimoUsoTimestamp = System.currentTimeMillis();
        }
    }

    static {
        try {
            Class.forName("org.postgresql.Driver");
            DriverManager.setLoginTimeout(15);
        } catch (ClassNotFoundException e) {
            System.err.println("[ERROR CRÍTICO] No se encontró el driver JDBC de PostgreSQL.");
            e.printStackTrace();
        }

        // Registra shutdown hook y pre-warming minimo.
        Runtime.getRuntime().addShutdownHook(new Thread(Conexion::cerrarPool, "DDTextil-PoolShutdownHook"));

        precalentarPool();
    }

    // Constructor privado del gestor de pool JDBC.
    private Conexion() {}

    public static Conexion getInstancia() {
        return INSTANCIA;
    }

    // Toma conexion del pool (o crea hasta MAX_CONEXIONES) con timeout.
    public static Connection obtenerConexion() throws SQLException {
        if (EN_APAGADO.get()) {
            throw new SQLException("El pool de conexiones de base de datos ha sido cerrado.");
        }

        // Fast-fail si la BD acaba de fallar y no hay conexiones calientes
        long ahora = System.currentTimeMillis();
        if (ahora - ultimoFalloConexionMs < COOLDOWN_FALLO_MS && POOL_CONEXIONES.isEmpty() && CONEXIONES_TOTALES.get() == 0) {
            throw new SQLException("Base de datos no disponible temporalmente.");
        }

        long tiempoLimite = System.currentTimeMillis() + TIMEOUT_CONEXION_MS;

        while (System.currentTimeMillis() < tiempoLimite) {
            EntradaConexion entrada = POOL_CONEXIONES.poll();
            if (entrada != null) {
                if (validarYRestablecerConexion(entrada)) {
                    return envolverConexionEnProxy(entrada);
                } else {
                    descartarConexionFisica(entrada.conexionFisica);
                    continue; // Buscar o crear otra
                }
            }

            int actuales = CONEXIONES_TOTALES.get();
            if (actuales < TAMANO_MAXIMO_POOL) {
                if (CONEXIONES_TOTALES.compareAndSet(actuales, actuales + 1)) {
                    try {
                        Connection nuevaFisica = DriverManager.getConnection(URL_BD, USUARIO_BD, CONTRASENA_BD);
                        EntradaConexion nuevaEntrada = new EntradaConexion(nuevaFisica);
                        restablecerEstadoConexion(nuevaFisica);
                        ultimoFalloConexionMs = 0;
                        return envolverConexionEnProxy(nuevaEntrada);
                    } catch (SQLException e) {
                        ultimoFalloConexionMs = System.currentTimeMillis();
                        CONEXIONES_TOTALES.decrementAndGet();
                        throw e;
                    }
                }
                continue;
            }

            long tiempoRestante = tiempoLimite - System.currentTimeMillis();
            if (tiempoRestante <= 0) {
                break;
            }

            try {
                EntradaConexion entradaEsperada = POOL_CONEXIONES.poll(tiempoRestante, TimeUnit.MILLISECONDS);
                if (entradaEsperada != null) {
                    if (validarYRestablecerConexion(entradaEsperada)) {
                        return envolverConexionEnProxy(entradaEsperada);
                    } else {
                        descartarConexionFisica(entradaEsperada.conexionFisica);
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new SQLException("Hilo interrumpido mientras esperaba una conexión disponible en el pool.", e);
            }
        }

        throw new SQLTimeoutException("Tiempo de espera agotado (" + TIMEOUT_CONEXION_MS
                + " ms) esperando una conexión disponible en el pool. (Capacidad máxima: "
                + TAMANO_MAXIMO_POOL + ", Conexiones totales activas: " + CONEXIONES_TOTALES.get() + ")");
    }

    // Valida salud fisica usando bypass de 30s antes de ejecutar isValid(2).
    private static boolean validarYRestablecerConexion(EntradaConexion entrada) {
        try {
            Connection con = entrada.conexionFisica;
            if (con == null || con.isClosed()) {
                return false;
            }
            long ahora = System.currentTimeMillis();
            if (ahora - entrada.ultimoUsoTimestamp > VENTANA_VALIDACION_MS) {
                if (!con.isValid(2)) {
                    return false;
                }
            }
            restablecerEstadoConexion(con);
            return true;
        } catch (SQLException e) {
            return false;
        }
    }

    // Limpia estado JDBC antes de entregar conexion.
    private static void restablecerEstadoConexion(Connection con) throws SQLException {
        if (!con.getAutoCommit()) {
            con.setAutoCommit(true);
        }
        con.clearWarnings();
    }

    // Envuelve Connection en Proxy para devolverla al pool al llamar close().
    private static Connection envolverConexionEnProxy(EntradaConexion entrada) {
        AtomicBoolean cerradaLogicamente = new AtomicBoolean(false);
        Connection fisica = entrada.conexionFisica;

        InvocationHandler manejador = (Object proxy, Method metodo, Object[] args) -> {
            String nombreMetodo = metodo.getName();

            if ("close".equals(nombreMetodo)) {
                if (cerradaLogicamente.compareAndSet(false, true)) {
                    entrada.ultimoUsoTimestamp = System.currentTimeMillis();
                    devolverConexionAlPool(entrada);
                }
                return null;
            }

            if ("isClosed".equals(nombreMetodo)) {
                return cerradaLogicamente.get() || fisica.isClosed();
            }

            if ("equals".equals(nombreMetodo)) {
                return proxy == (args != null && args.length > 0 ? args[0] : null);
            }

            if ("hashCode".equals(nombreMetodo)) {
                return System.identityHashCode(proxy);
            }

            if ("toString".equals(nombreMetodo)) {
                return "PooledConnectionProxy[activa=" + !cerradaLogicamente.get()
                        + ", fisica=" + fisica.toString() + "]";
            }

            if ("unwrap".equals(nombreMetodo) && args != null && args.length == 1) {
                Class<?> iface = (Class<?>) args[0];
                if (iface.isInstance(proxy)) {
                    return proxy;
                }
                return fisica.unwrap(iface);
            }

            if ("isWrapperFor".equals(nombreMetodo) && args != null && args.length == 1) {
                Class<?> iface = (Class<?>) args[0];
                return iface.isInstance(proxy) || fisica.isWrapperFor(iface);
            }

            if (cerradaLogicamente.get()) {
                throw new SQLException("Operación no permitida: La conexión ya fue cerrada y devuelta al pool.");
            }

            try {
                return metodo.invoke(fisica, args);
            } catch (InvocationTargetException e) {
                throw e.getTargetException();
            }
        };

        ClassLoader cl = Connection.class.getClassLoader() != null
                ? Connection.class.getClassLoader()
                : Conexion.class.getClassLoader();

        return (Connection) Proxy.newProxyInstance(
            cl,
            new Class<?>[]{Connection.class},
            manejador
        );
    }

    // Ejecuta rollback preventivo y retorna conexion al pool (o cierra).
    private static void devolverConexionAlPool(EntradaConexion entrada) {
        if (EN_APAGADO.get()) {
            descartarConexionFisica(entrada.conexionFisica);
            return;
        }

        Connection fisica = entrada.conexionFisica;
        try {
            if (fisica == null || fisica.isClosed()) {
                CONEXIONES_TOTALES.decrementAndGet();
                return;
            }

            if (!fisica.getAutoCommit()) {
                try {
                    fisica.rollback();
                } catch (SQLException rollbackEx) {
                    descartarConexionFisica(fisica);
                    return;
                }
                fisica.setAutoCommit(true);
            }

            fisica.clearWarnings();

            if (!POOL_CONEXIONES.offer(entrada)) {
                descartarConexionFisica(fisica);
            }
        } catch (SQLException e) {
            descartarConexionFisica(fisica);
        }
    }

    // Descarta conexion danada y decrementa contador total.
    private static void descartarConexionFisica(Connection conexion) {
        CONEXIONES_TOTALES.decrementAndGet();
        cerrarSilenciosamente(conexion);
    }

    // Cierra socket JDBC silenciosamente.
    private static void cerrarSilenciosamente(Connection conexion) {
        if (conexion != null) {
            try {
                conexion.close();
            } catch (SQLException ignored) {}
        }
    }

    // Pre-calienta conexiones minimas iniciales.
    private static void precalentarPool() {
        try {
            for (int i = 0; i < MINIMO_INACTIVAS; i++) {
                if (CONEXIONES_TOTALES.get() < TAMANO_MAXIMO_POOL) {
                    CONEXIONES_TOTALES.incrementAndGet();
                    Connection fisica = DriverManager.getConnection(URL_BD, USUARIO_BD, CONTRASENA_BD);
                    restablecerEstadoConexion(fisica);
                    POOL_CONEXIONES.offer(new EntradaConexion(fisica));
                }
            }
        } catch (SQLException e) {
            ultimoFalloConexionMs = System.currentTimeMillis();
            System.err.println("[POOL] Advertencia: No se pudieron precalentar conexiones iniciales: " + e.getMessage());
        }
    }

    // Apaga pool y drena conexiones fisicas.
    public static void cerrarPool() {
        if (EN_APAGADO.compareAndSet(false, true)) {
            System.out.println("[POOL] Cerrando conexiones activas del pool...");
            EntradaConexion entrada;
            while ((entrada = POOL_CONEXIONES.poll()) != null) {
                cerrarSilenciosamente(entrada.conexionFisica);
                CONEXIONES_TOTALES.decrementAndGet();
            }
        }
    }

    // Metricas del pool para /health

    public static int getConexionesActivas() {
        return Math.max(0, CONEXIONES_TOTALES.get() - POOL_CONEXIONES.size());
    }

    public static int getConexionesInactivas() {
        return POOL_CONEXIONES.size();
    }

    public static int getConexionesTotales() {
        return CONEXIONES_TOTALES.get();
    }

    public static int getCapacidadMaxima() {
        return TAMANO_MAXIMO_POOL;
    }

    // Resolucion de credenciales JDBC desde entorno (soporta DATABASE_URL de Neon y variables DB_*)

    // Convierte DATABASE_URL (postgresql://user:pass@host:port/db?params) a formato JDBC.
    private static URI parsearDatabaseUrl() {
        String databaseUrl = ConfiguracionEntorno.obtener("DATABASE_URL");
        if (databaseUrl == null || databaseUrl.isBlank()) {
            return null;
        }
        String trimmed = databaseUrl.trim();
        if (!trimmed.startsWith("postgres://") && !trimmed.startsWith("postgresql://")) {
            return null;
        }
        try {
            return URI.create(trimmed);
        } catch (IllegalArgumentException e) {
            System.err.println("[CONFIG] DATABASE_URL invalida, usando configuracion DB_* de respaldo: " + e.getMessage());
            return null;
        }
    }

    // Resuelve URL JDBC desde DATABASE_URL (Neon), DB_URL o variables DB_HOST/DB_NAME.
    private static String resolverUrlBd() {
        URI neonUri = parsearDatabaseUrl();
        if (neonUri != null && neonUri.getHost() != null) {
            int port = neonUri.getPort() > 0 ? neonUri.getPort() : 5432;
            String path = neonUri.getPath() != null ? neonUri.getPath() : "/neondb";
            String query = neonUri.getRawQuery();
            StringBuilder jdbc = new StringBuilder("jdbc:postgresql://")
                    .append(neonUri.getHost())
                    .append(":")
                    .append(port)
                    .append(path);
            if (query != null && !query.isBlank()) {
                // pgjdbc usa channelBinding en camelCase en lugar de channel_binding de libpq
                String normalizedQuery = query.replace("channel_binding=", "channelBinding=");
                jdbc.append("?").append(normalizedQuery);
            }
            String u = jdbc.toString();
            if (!u.contains("connectTimeout")) {
                u += (u.contains("?") ? "&" : "?") + "connectTimeout=15&socketTimeout=30&loginTimeout=15";
            }
            return u;
        }

        String urlDirecta = ConfiguracionEntorno.obtener("DB_URL");
        if (urlDirecta != null && !urlDirecta.isBlank()) {
            String u = urlDirecta.trim();
            if (!u.contains("connectTimeout")) {
                u += (u.contains("?") ? "&" : "?") + "connectTimeout=15&socketTimeout=30&loginTimeout=15";
            }
            return u;
        }

        String host = ConfiguracionEntorno.obtenerPrimera("DB_HOST", "POSTGRES_HOST");
        if (host == null || host.isBlank()) {
            host = "localhost";
        }

        String puerto = ConfiguracionEntorno.obtenerPrimera("DB_PORT", "POSTGRES_PORT");
        if (puerto == null || puerto.isBlank()) {
            puerto = "5432";
        }

        String baseDatos = ConfiguracionEntorno.obtenerPrimera("DB_NAME", "POSTGRES_DB");
        if (baseDatos == null || baseDatos.isBlank()) {
            baseDatos = "tienda_digital_textiles_db";
        }

        return "jdbc:postgresql://" + host.trim() + ":" + puerto.trim() + "/" + baseDatos.trim() + "?connectTimeout=15&socketTimeout=30&loginTimeout=15";
    }

    // Resuelve usuario PostgreSQL desde DATABASE_URL o variables de entorno.
    private static String resolverUsuarioBd() {
        URI neonUri = parsearDatabaseUrl();
        if (neonUri != null && neonUri.getRawUserInfo() != null) {
            String userInfo = neonUri.getRawUserInfo();
            int colonIdx = userInfo.indexOf(':');
            String rawUser = colonIdx >= 0 ? userInfo.substring(0, colonIdx) : userInfo;
            if (!rawUser.isBlank()) {
                return URLDecoder.decode(rawUser, StandardCharsets.UTF_8);
            }
        }
        String usuario = ConfiguracionEntorno.obtenerPrimera("DB_USER", "POSTGRES_USER");
        return (usuario != null && !usuario.isBlank()) ? usuario.trim() : "postgres";
    }

    // Resuelve contrasena PostgreSQL desde DATABASE_URL o variables de entorno.
    private static String resolverContrasenaBd() {
        URI neonUri = parsearDatabaseUrl();
        if (neonUri != null && neonUri.getRawUserInfo() != null) {
            String userInfo = neonUri.getRawUserInfo();
            int colonIdx = userInfo.indexOf(':');
            if (colonIdx >= 0) {
                return URLDecoder.decode(userInfo.substring(colonIdx + 1), StandardCharsets.UTF_8);
            }
        }
        String contrasena = ConfiguracionEntorno.obtenerPrimera("DB_PASSWORD", "POSTGRES_PASSWORD");
        return (contrasena != null) ? contrasena : "mysecretpassword";
    }
}
