package infraestructura.configuracion;

// Proveedor de Client IDs OAuth 2.0 (Google y Microsoft Entra ID).
public final class ConfiguracionSSO {

    // Constructor privado (configuracion SSO).
    private ConfiguracionSSO() {}

    // Retorna Client ID de Google OAuth 2.0.
    public static String clienteGoogle() {
        return ConfiguracionEntorno.obtenerPrimera("GOOGLE_CLIENT_ID", "VITE_GOOGLE_CLIENT_ID");
    }

    // Retorna Client ID de Microsoft Entra ID.
    public static String clienteMicrosoft() {
        return ConfiguracionEntorno.obtenerPrimera("AZURE_CLIENT_ID", "VITE_AZURE_CLIENT_ID");
    }
}
