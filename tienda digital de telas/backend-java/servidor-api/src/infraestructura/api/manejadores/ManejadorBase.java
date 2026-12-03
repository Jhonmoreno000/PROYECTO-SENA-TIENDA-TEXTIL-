package infraestructura.api.manejadores;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import dominio.modelos.Usuario;
import dominio.repositorios.RepositorioUsuario;
import infraestructura.persistencia.jdbc.JdbcRepositorioUsuarioImpl;
import infraestructura.seguridad.TokenSesion;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import dominio.excepciones.ExcepcionDominio;
import infraestructura.configuracion.ConfiguracionEntorno;

// Base abstracta para handlers HTTP: CORS, rate limit IP, JWT y logging JSON.
public abstract class ManejadorBase implements HttpHandler {

    private static final String NOMBRE_SERVICIO = "ddtextil-backend";
    private static final RepositorioUsuario USUARIOS = new JdbcRepositorioUsuarioImpl();
    // Ventana de rate limit (200 req/min/IP) y limite de payload (5 MB).
    private static final int MAX_PETICIONES_POR_VENTANA = 1200;
    private static final long VENTANA_TIEMPO_MS = 60_000L;
    public static final int TAMANO_MAXIMO_CUERPO_BYTES = 5 * 1024 * 1024;

    private static final ConcurrentHashMap<String, ContadorPeticiones> registroRateLimit = new ConcurrentHashMap<>();

    // Contador por IP en ventana de tiempo activa.
    private static class ContadorPeticiones {
        long inicioVentana;
        AtomicInteger conteo;

        ContadorPeticiones(long inicio) {
            this.inicioVentana = inicio;
            this.conteo = new AtomicInteger(1);
        }
    }

    // Intercepta peticion HTTP: CORS, rate limit (200 req/min) y manejo de errores.
    @Override
    public final void handle(HttpExchange intercambio) throws IOException {
        long tiempoInicio = System.currentTimeMillis();

        String correlationId = intercambio.getRequestHeaders().getFirst("X-Correlation-ID");
        if (correlationId == null || correlationId.trim().isEmpty()) {
            correlationId = UUID.randomUUID().toString();
        }
        intercambio.getResponseHeaders().set("X-Correlation-ID", correlationId);

        String origenConfigurado = ConfiguracionEntorno.obtener("CORS_ALLOWED_ORIGIN", "*");
        String origenPeticion = intercambio.getRequestHeaders().getFirst("Origin");
        String origenRespuesta = "*";
        if (origenConfigurado != null && !origenConfigurado.isBlank() && !"*".equals(origenConfigurado.trim())) {
            String[] permitidos = origenConfigurado.split(",");
            origenRespuesta = permitidos[0].trim();
            if (origenPeticion != null) {
                for (String p : permitidos) {
                    if (p.trim().equalsIgnoreCase(origenPeticion.trim())) {
                        origenRespuesta = p.trim();
                        break;
                    }
                }
            }
            intercambio.getResponseHeaders().set("Vary", "Origin");
        }
        intercambio.getResponseHeaders().set("Access-Control-Allow-Origin", origenRespuesta);
        intercambio.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, PUT, POST, DELETE, OPTIONS");
        intercambio.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type,Authorization,X-Correlation-ID,X-User-Id,X-User-Roles");
        intercambio.getResponseHeaders().set("Access-Control-Expose-Headers", "X-Correlation-ID");

        if ("OPTIONS".equalsIgnoreCase(intercambio.getRequestMethod())) {
            intercambio.sendResponseHeaders(204, -1);
            intercambio.getResponseBody().close();
            return;
        }

        String contentLengthHeader = intercambio.getRequestHeaders().getFirst("Content-Length");
        if (contentLengthHeader != null && !contentLengthHeader.isBlank()) {
            try {
                long longitudCuerpo = Long.parseLong(contentLengthHeader.trim());
                if (longitudCuerpo > TAMANO_MAXIMO_CUERPO_BYTES) {
                    registrarLogJson("WARN", "Carga útil rechazada por exceder límite de 5 MB: " + longitudCuerpo + " bytes", correlationId, intercambio, 413);
                    enviarRespuestaError(intercambio, 413, "Carga útil demasiado grande. El límite máximo admitido es de 5 MB.");
                    return;
                }
            } catch (NumberFormatException ignored) {}
        }

        String ipCliente = obtenerIpCliente(intercambio);
        if (haSuperadoLimitePeticiones(ipCliente)) {
            registrarLogJson("WARN", "Rate limit superado para IP: " + ipCliente, correlationId, intercambio, 429);
            enviarRespuestaError(intercambio, 429, "Demasiadas peticiones. Límite de tasa excedido. Intente más tarde.");
            return;
        }

        try {
            procesarPeticion(intercambio);
            long duracionMs = System.currentTimeMillis() - tiempoInicio;
            int codigoReal = intercambio.getResponseCode() > 0 ? intercambio.getResponseCode() : 200;
            registrarLogJson("INFO", "Petición procesada en " + duracionMs + " ms", correlationId, intercambio, codigoReal);
        } catch (ExcepcionDominio e) {
            registrarLogJson("WARN", "Error de Regla de Negocio: " + e.getMessage(), correlationId, intercambio, 400);
            enviarRespuestaError(intercambio, 400, e.getMessage());
        } catch (com.google.gson.JsonParseException e) {
            registrarLogJson("WARN", "JSON inválido en la petición: " + e.getMessage(), correlationId, intercambio, 400);
            enviarRespuestaError(intercambio, 400, "El cuerpo de la petición no contiene un JSON válido.");
        } catch (IllegalArgumentException e) {
            registrarLogJson("WARN", "Parámetros inválidos: " + e.getMessage(), correlationId, intercambio, 400);
            enviarRespuestaError(intercambio, 400, "Parámetros inválidos o formato incorrecto: " + e.getMessage());
        } catch (Exception e) {
            registrarLogJson("ERROR", "Error no controlado: " + e.getMessage(), correlationId, intercambio, 500);
            e.printStackTrace();
            enviarRespuestaError(intercambio, 500, "Error interno del servidor. Por favor contacta soporte.");
        }
    }

    // Evalua limite de peticiones por IP en ventana movil de 1 min.
    private boolean haSuperadoLimitePeticiones(String ip) {
        long ahora = System.currentTimeMillis();
        ContadorPeticiones contador = registroRateLimit.compute(ip, (k, v) -> {
            if (v == null || (ahora - v.inicioVentana) > VENTANA_TIEMPO_MS) {
                return new ContadorPeticiones(ahora);
            }
            v.conteo.incrementAndGet();
            return v;
        });

        if (registroRateLimit.size() > 5000) {
            registroRateLimit.entrySet().removeIf(entry -> (ahora - entry.getValue().inicioVentana) > VENTANA_TIEMPO_MS);
        }

        return contador.conteo.get() > MAX_PETICIONES_POR_VENTANA;
    }

    // Obtiene IP real del cliente respetando proxy local confiable.
    protected String obtenerIpCliente(HttpExchange intercambio) {
        String ipRemota = "127.0.0.1";
        boolean esProxyConfiable = false;
        if (intercambio.getRemoteAddress() != null && intercambio.getRemoteAddress().getAddress() != null) {
            java.net.InetAddress addr = intercambio.getRemoteAddress().getAddress();
            ipRemota = addr.getHostAddress();
            esProxyConfiable = addr.isLoopbackAddress() || addr.isSiteLocalAddress();
        }
        if (esProxyConfiable) {
            String xRealIp = intercambio.getRequestHeaders().getFirst("X-Real-IP");
            if (xRealIp != null && !xRealIp.isBlank()) {
                return xRealIp.trim();
            }
        }
        return ipRemota;
    }

    // Emite log estructurado en JSON con correlationId y latencia.
    protected void registrarLogJson(String nivel, String mensaje, String correlationId, HttpExchange intercambio, int codigoEstado) {
        com.google.gson.JsonObject logObj = new com.google.gson.JsonObject();
        logObj.addProperty("timestamp", Instant.now().toString());
        logObj.addProperty("level", nivel);
        logObj.addProperty("service_name", NOMBRE_SERVICIO);
        logObj.addProperty("trace_id", correlationId != null ? correlationId : "N/A");
        logObj.addProperty("method", intercambio != null ? intercambio.getRequestMethod() : "N/A");
        logObj.addProperty("path", intercambio != null ? intercambio.getRequestURI().getPath() : "N/A");
        logObj.addProperty("status", codigoEstado);
        logObj.addProperty("message", mensaje != null ? mensaje : "");

        String jsonLog = logObj.toString();
        if ("ERROR".equalsIgnoreCase(nivel)) {
            System.err.println(jsonLog);
        } else {
            System.out.println(jsonLog);
        }
    }

    // Hook abstracto para despachar peticion en cada handler concreto.
    protected abstract void procesarPeticion(HttpExchange intercambio) throws Exception;

    // Valida token Bearer y verifica vigencia/rol actual del usuario en BD.
    protected Optional<TokenSesion.Identidad> obtenerIdentidad(HttpExchange intercambio) {
        String autorizacion = intercambio.getRequestHeaders().getFirst("Authorization");
        if (autorizacion == null) return Optional.empty();
        String[] partes = autorizacion.trim().split("\\s+", 2);
        if (partes.length != 2 || !"Bearer".equalsIgnoreCase(partes[0])) return Optional.empty();
        return TokenSesion.verificar(partes[1]).flatMap(reclamada ->
                identidadVigente(reclamada, USUARIOS.buscarPorId(reclamada.idUsuario()).orElse(null)));
    }

    // Comprueba que la identidad JWT siga activa y no suspendida en BD.
    public static Optional<TokenSesion.Identidad> identidadVigente(TokenSesion.Identidad reclamada, Usuario actual) {
        if (actual == null || !actual.isActivo() || actual.isSuspendido()
                || actual.getId() != reclamada.idUsuario()) {
            return Optional.empty();
        }
        return Optional.of(new TokenSesion.Identidad(actual.getId(), actual.getRol()));
    }

    /** Consulta el nombre del usuario por ID para trazabilidad de pedidos. */
    protected String obtenerNombreUsuario(int idUsuario) {
        if (idUsuario <= 0) return "Sistema";
        return USUARIOS.buscarPorId(idUsuario)
                .map(Usuario::getNombre)
                .filter(n -> n != null && !n.isBlank())
                .orElse("Usuario #" + idUsuario);
    }

    /**
     * Envía una respuesta HTTP con cuerpo en formato JSON codificado en UTF-8.
     *
     * @param intercambio   Contexto de la petición HTTP (`HttpExchange`).
     * @param codigoEstado  Código de estado HTTP (`int`).
     * @param respuestaJson Cadena JSON a escribir en el cuerpo de respuesta (`String`).
     * @throws IOException Si falla la escritura en el flujo de salida.
     */
    protected void enviarRespuestaJson(HttpExchange intercambio, int codigoEstado, String respuestaJson) throws IOException {
        byte[] bytes = respuestaJson != null ? respuestaJson.getBytes(StandardCharsets.UTF_8) : new byte[0];
        intercambio.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        intercambio.sendResponseHeaders(codigoEstado, bytes.length);

        try (OutputStream os = intercambio.getResponseBody()) {
            if (bytes.length > 0) {
                os.write(bytes);
            }
        }
    }

    // Envia respuesta JSON de error estandarizada.
    protected void enviarRespuestaError(HttpExchange intercambio, int codigoEstado, String mensaje) throws IOException {
        com.google.gson.JsonObject errorObj = new com.google.gson.JsonObject();
        errorObj.addProperty("error", mensaje != null ? mensaje : "Error");
        enviarRespuestaJson(intercambio, codigoEstado, errorObj.toString());
    }

    // Lee query param decodificado de la URI.
    protected String obtenerParametroConsulta(HttpExchange intercambio, String nombreParametro) {
        String consulta = intercambio.getRequestURI().getQuery();
        if (consulta == null || consulta.isBlank()) return null;
        for (String par : consulta.split("&")) {
            String[] claveValor = par.split("=");
            if (claveValor.length >= 1 && claveValor[0].equalsIgnoreCase(nombreParametro)) {
                return claveValor.length > 1 ? java.net.URLDecoder.decode(claveValor[1], StandardCharsets.UTF_8) : "";
            }
        }
        return null;
    }

    // Lee query param entero con valor por defecto.
    protected int obtenerParametroConsultaEntero(HttpExchange intercambio, String nombreParametro, int valorPorDefecto) {
        String valor = obtenerParametroConsulta(intercambio, nombreParametro);
        if (valor == null) return valorPorDefecto;
        try {
            return Integer.parseInt(valor);
        } catch (NumberFormatException e) {
            return valorPorDefecto;
        }
    }

    // Extrae primer ID numerico positivo desde la ruta URI.
    protected int extraerIdRuta(String ruta) {
        if (ruta == null) return -1;
        for (String segmento : ruta.split("/")) {
            if (segmento.matches("\\d+")) {
                try {
                    return Integer.parseInt(segmento);
                } catch (NumberFormatException e) {
                    return -1;
                }
            }
        }
        return -1;
    }

    // Lee body HTTP validando tope maximo de 5 MB.
    protected byte[] leerCuerpoSeguro(HttpExchange intercambio) throws IOException {
        java.io.InputStream in = intercambio.getRequestBody();
        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int totalLeido = 0;
        int leido;
        while ((leido = in.read(buffer)) != -1) {
            totalLeido += leido;
            if (totalLeido > TAMANO_MAXIMO_CUERPO_BYTES) {
                throw new ExcepcionDominio("El cuerpo de la petición excede el tamaño máximo permitido de 5 MB.");
            }
            out.write(buffer, 0, leido);
        }
        return out.toByteArray();
    }

    // Sanitiza caracteres especiales HTML contra XSS.
    public static String sanitizarHtml(String entrada) {
        if (entrada == null) return null;
        return entrada
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#x27;")
                .replace("/", "&#x2F;");
    }
}
