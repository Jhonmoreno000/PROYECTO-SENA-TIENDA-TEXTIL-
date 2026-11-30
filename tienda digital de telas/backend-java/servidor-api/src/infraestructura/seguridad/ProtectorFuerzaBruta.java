package infraestructura.seguridad;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

// Control de fuerza bruta en memoria (bloqueo tras 5 fallos por 15 min).
public final class ProtectorFuerzaBruta {

    public static final int MAX_INTENTOS_FALLIDOS = 5;
    public static final long VENTANA_BLOQUEO_MS = 15 * 60 * 1000L; // 15 minutos

    private static final ConcurrentHashMap<String, RegistroFuerzaBruta> registros = new ConcurrentHashMap<>();

    // Constructor privado (gestor estatico en memoria).
    private ProtectorFuerzaBruta() {}

    private static class RegistroFuerzaBruta {
        final AtomicInteger intentos = new AtomicInteger(0);
        volatile long bloqueadoHasta = 0L;
        volatile long ultimoIntento = System.currentTimeMillis();

        RegistroFuerzaBruta() {}
    }

    // Verifica si correo o IP tiene bloqueo vigente.
    public static boolean estaBloqueado(String identificador) {
        if (identificador == null || identificador.isBlank()) {
            return false;
        }
        String clave = normalizarClave(identificador);
        RegistroFuerzaBruta registro = registros.get(clave);
        if (registro == null) {
            return false;
        }

        long ahora = System.currentTimeMillis();
        if (registro.bloqueadoHasta > ahora) {
            return true;
        }

        if (registro.bloqueadoHasta > 0 && ahora >= registro.bloqueadoHasta) {
            registros.remove(clave);
            return false;
        }

        return false;
    }

    // Retorna segundos restantes de bloqueo.
    public static long obtenerSegundosRestantesBloqueo(String identificador) {
        if (identificador == null || identificador.isBlank()) {
            return 0L;
        }
        RegistroFuerzaBruta registro = registros.get(normalizarClave(identificador));
        if (registro == null) {
            return 0L;
        }
        long ahora = System.currentTimeMillis();
        if (registro.bloqueadoHasta > ahora) {
            return (registro.bloqueadoHasta - ahora) / 1000L;
        }
        return 0L;
    }

    // Registra intento fallido y bloquea al alcanzar umbral.
    public static void registrarFallo(String identificador) {
        if (identificador == null || identificador.isBlank()) {
            return;
        }
        String clave = normalizarClave(identificador);
        long ahora = System.currentTimeMillis();

        RegistroFuerzaBruta registro = registros.computeIfAbsent(clave, k -> new RegistroFuerzaBruta());
        registro.ultimoIntento = ahora;
        int fallosActuales = registro.intentos.incrementAndGet();

        if (fallosActuales >= MAX_INTENTOS_FALLIDOS) {
            registro.bloqueadoHasta = ahora + VENTANA_BLOQUEO_MS;
        }

        // Poda defensiva si excede 10k claves
        if (registros.size() > 5000) {
            registros.entrySet().removeIf(e -> ahora - e.getValue().ultimoIntento > VENTANA_BLOQUEO_MS && e.getValue().bloqueadoHasta <= ahora);
        }
    }

    // Limpia historial tras autenticacion exitosa.
    public static void registrarExito(String identificador) {
        if (identificador == null || identificador.isBlank()) {
            return;
        }
        registros.remove(normalizarClave(identificador));
    }

    // Reinicia mapa de intentos (pruebas unitarias).
    public static void reiniciar() {
        registros.clear();
    }

    // Normaliza correo o IP a clave minuscula recortada.
    private static String normalizarClave(String identificador) {
        return identificador.trim().toLowerCase();
    }
}
