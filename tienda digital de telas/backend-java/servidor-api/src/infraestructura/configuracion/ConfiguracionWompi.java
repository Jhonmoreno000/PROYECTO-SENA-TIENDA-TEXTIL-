package infraestructura.configuracion;

// Configuracion de credenciales y URLs de Wompi (sandbox/produccion).
public final class ConfiguracionWompi {

    public static final String MONEDA = "COP";

    // Constructor privado (configuracion Wompi).
    private ConfiguracionWompi() {}

    // Llave publica Wompi.
    public static String llavePublica() {
        return ConfiguracionEntorno.obtener(new String[]{"WOMPI_PUBLIC_KEY"});
    }

    // Llave privada Wompi.
    public static String llavePrivada() {
        return ConfiguracionEntorno.obtener(new String[]{"WOMPI_PRIVATE_KEY"});
    }

    // Secreto de integridad Wompi.
    public static String secretoIntegridad() {
        return ConfiguracionEntorno.obtener(new String[]{"WOMPI_INTEGRITY_SECRET"});
    }

    // Secreto de webhooks Wompi.
    public static String secretoEventos() {
        return ConfiguracionEntorno.obtener(new String[]{"WOMPI_EVENTS_SECRET"});
    }

    // True si WOMPI_ENV=production.
    public static boolean esProduccion() {
        String entorno = ConfiguracionEntorno.obtener("WOMPI_ENV", "sandbox");
        return "production".equalsIgnoreCase(entorno);
    }

    // URL base REST Wompi segun entorno.
    public static String urlApi() {
        return esProduccion() ? "https://production.wompi.co/v1" : "https://sandbox.wompi.co/v1";
    }

    // Verifica llaves minimas configuradas.
    public static boolean estaConfigurada() {
        return noVacio(llavePublica()) && noVacio(secretoIntegridad()) && noVacio(secretoEventos());
    }

    // Retorna true si la cadena contiene texto no vacio.
    private static boolean noVacio(String s) {
        return s != null && !s.isBlank();
    }
}
