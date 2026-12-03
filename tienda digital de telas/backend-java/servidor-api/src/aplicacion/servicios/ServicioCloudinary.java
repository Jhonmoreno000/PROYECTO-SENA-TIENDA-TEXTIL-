package aplicacion.servicios;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import infraestructura.configuracion.ConfiguracionEntorno;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.time.Instant;
import java.util.logging.Level;
import java.util.logging.Logger;

// Servicio ligero para carga firmada de imagenes textiles en Cloudinary (Free Tier).
public final class ServicioCloudinary {

    private static final Logger LOGGER = Logger.getLogger(ServicioCloudinary.class.getName());

    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15))
            .build();

    private ServicioCloudinary() {}

    public static boolean estaConfigurado() {
        String cloudName = ConfiguracionEntorno.obtenerPrimera("CLOUDINARY_CLOUD_NAME", "NEXT_PUBLIC_CLOUDINARY_CLOUD_NAME");
        String apiKey = ConfiguracionEntorno.obtener("CLOUDINARY_API_KEY");
        String apiSecret = ConfiguracionEntorno.obtener("CLOUDINARY_API_SECRET");
        return cloudName != null && !cloudName.isBlank()
                && apiKey != null && !apiKey.isBlank()
                && apiSecret != null && !apiSecret.isBlank();
    }

    // Sube una imagen en formato data URI (data:image/...;base64,...) y retorna secure_url.
    public static String subirImagenBase64(String dataUri, String carpeta, String publicId) {
        if (!estaConfigurado()) {
            return null;
        }
        String cloudName = ConfiguracionEntorno.obtenerPrimera("CLOUDINARY_CLOUD_NAME", "NEXT_PUBLIC_CLOUDINARY_CLOUD_NAME");
        String apiKey = ConfiguracionEntorno.obtener("CLOUDINARY_API_KEY");
        String apiSecret = ConfiguracionEntorno.obtener("CLOUDINARY_API_SECRET");

        try {
            long timestamp = Instant.now().getEpochSecond();
            String folderLimpia = (carpeta != null && !carpeta.isBlank()) ? carpeta.trim() : "ddtextil/productos";
            String toSign = "folder=" + folderLimpia + "&public_id=" + publicId + "&timestamp=" + timestamp + apiSecret;
            String signature = sha1Hex(toSign);

            String formBody = "file=" + enc(dataUri)
                    + "&folder=" + enc(folderLimpia)
                    + "&public_id=" + enc(publicId)
                    + "&timestamp=" + timestamp
                    + "&api_key=" + enc(apiKey)
                    + "&signature=" + enc(signature);

            URI endpoint = URI.create("https://api.cloudinary.com/v1_1/" + cloudName.trim() + "/image/upload");
            HttpRequest request = HttpRequest.newBuilder(endpoint)
                    .timeout(Duration.ofSeconds(30))
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .POST(HttpRequest.BodyPublishers.ofString(formBody))
                    .build();

            HttpResponse<String> response = HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                JsonObject json = JsonParser.parseString(response.body()).getAsJsonObject();
                if (json.has("secure_url") && !json.get("secure_url").isJsonNull()) {
                    String secureUrl = json.get("secure_url").getAsString();
                    LOGGER.info("[CLOUDINARY] Imagen subida correctamente: " + secureUrl);
                    return secureUrl;
                }
            }
            LOGGER.warning("[CLOUDINARY ERROR] HTTP " + response.statusCode() + ": " + response.body());
            return null;
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "[CLOUDINARY EXCEPCION] Error subiendo imagen; se usara almacenamiento local.", e);
            return null;
        }
    }

    private static String enc(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private static String sha1Hex(String input) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-1");
        byte[] digest = md.digest(input.getBytes(StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder(digest.length * 2);
        for (byte b : digest) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}
