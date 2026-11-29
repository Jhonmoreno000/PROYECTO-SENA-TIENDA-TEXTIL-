package aplicacion.servicios;

// Puerto OAuth2 para validar tokens SSO (Google y Microsoft).
public interface VerificadorIdentidadSSO {

    // Valida token SSO externo y retorna identidad verificada.
    IdentidadSSO verificar(String proveedor, String tokenAcceso);

    // Record inmutable con identidad certificada por SSO.
    record IdentidadSSO(String correo, String nombre) {}
}
