package aplicacion.servicios;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import infraestructura.configuracion.ConfiguracionWompi;

// Servicio criptográfico para la pasarela de pagos Wompi (Bancolombia).
public class ServicioCriptoWompi {

    // Constructor privado (clase utilitaria estatica).
    private ServicioCriptoWompi() {}

    // Genera firma de integridad SHA-256 para widget Wompi.
    public static String generarFirmaIntegridad(String referencia, long montoCentavos, String moneda) {
        String secreto = ConfiguracionWompi.secretoIntegridad();
        if (secreto == null || secreto.isBlank()) {
            if (ConfiguracionWompi.esProduccion()) {
                throw new IllegalStateException("WOMPI_INTEGRITY_SECRET es obligatorio en producción.");
            }
            System.err.println("[WOMPI ALERTA] WOMPI_INTEGRITY_SECRET no está configurado. Usando modo de desarrollo.");
            secreto = "test_integrity_dummy";
        }
        String cadena = referencia + montoCentavos + moneda + secreto;
        return sha256(cadena);
    }

    // Valida checksum SHA-256 de eventos webhook Wompi.
    public static boolean validarFirmaWebhook(JsonObject jsonWebhook) {
        if (jsonWebhook == null || !jsonWebhook.has("signature") || !jsonWebhook.has("timestamp")) {
            return false;
        }

        JsonObject signatureObj = jsonWebhook.getAsJsonObject("signature");
        if (!signatureObj.has("properties") || !signatureObj.has("checksum")) {
            return false;
        }

        String checksumRecibido = signatureObj.get("checksum").getAsString();
        long timestamp = jsonWebhook.get("timestamp").getAsLong();
        JsonArray properties = signatureObj.getAsJsonArray("properties");

        JsonObject dataObj = jsonWebhook.has("data") && jsonWebhook.get("data").isJsonObject()
                ? jsonWebhook.getAsJsonObject("data")
                : new JsonObject();

        StringBuilder cadenaParaHash = new StringBuilder();
        for (JsonElement propElem : properties) {
            String rutaPropiedad = propElem.getAsString();
            String valor = extraerValorPorRuta(dataObj, rutaPropiedad);
            if (valor != null) {
                cadenaParaHash.append(valor);
            }
        }

        cadenaParaHash.append(timestamp);

        String secretoEventos = ConfiguracionWompi.secretoEventos();
        if (secretoEventos == null || secretoEventos.isBlank()) {
            if (ConfiguracionWompi.esProduccion()) {
                System.err.println("[WOMPI ALERTA] WOMPI_EVENTS_SECRET no está configurado. Webhook rechazado.");
                return false;
            }
            System.err.println("[WOMPI ALERTA] WOMPI_EVENTS_SECRET no está configurado. Usando modo de desarrollo.");
            secretoEventos = "test_events_dummy";
        }
        cadenaParaHash.append(secretoEventos);

        String checksumCalculado = sha256(cadenaParaHash.toString());
        return MessageDigest.isEqual(
                checksumCalculado.toLowerCase().getBytes(StandardCharsets.UTF_8),
                checksumRecibido.toLowerCase().getBytes(StandardCharsets.UTF_8)
        );
    }

    // Extrae propiedad JSON anidada usando notacion de punto.
    private static String extraerValorPorRuta(JsonObject raiz, String ruta) {
        if (raiz == null || ruta == null || ruta.isBlank()) return "";
        String[] partes = ruta.split("\\.");
        JsonObject actual = raiz;
        for (int i = 0; i < partes.length - 1; i++) {
            if (actual != null && actual.has(partes[i]) && actual.get(partes[i]).isJsonObject()) {
                actual = actual.getAsJsonObject(partes[i]);
            } else {
                return "";
            }
        }
        String claveFinal = partes[partes.length - 1];
        if (actual != null && actual.has(claveFinal) && !actual.get(claveFinal).isJsonNull()) {
            JsonElement el = actual.get(claveFinal);
            return el.isJsonPrimitive() ? el.getAsString() : el.toString();
        }
        return "";
    }

    // Calcula digest SHA-256 hexadecimal en minusculas.
    public static String sha256(String entrada) {
        if (entrada == null) return "";
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(entrada.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder(64);
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Algoritmo SHA-256 no disponible en la JVM", e);
        }
    }
}
