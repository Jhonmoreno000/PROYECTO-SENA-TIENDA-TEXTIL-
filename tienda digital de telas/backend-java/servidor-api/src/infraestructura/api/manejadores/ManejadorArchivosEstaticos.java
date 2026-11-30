package infraestructura.api.manejadores;

import com.sun.net.httpserver.HttpExchange;
import java.io.File;
import java.io.FileInputStream;
import java.io.OutputStream;
import java.nio.file.Files;

// Controlador HTTP para servir estaticos de /uploads con proteccion Path Traversal.
public class ManejadorArchivosEstaticos extends ManejadorBase {

    // GET /uploads/*: valida ruta canonica segura y envia bytes con MIME.
    @Override
    protected void procesarPeticion(HttpExchange intercambio) throws Exception {
        String rutaUri = intercambio.getRequestURI().getPath();
        String rutaArchivo = rutaUri.startsWith("/") ? rutaUri.substring(1) : rutaUri;
        File archivo = new File(rutaArchivo);

        // Valida ruta canonica contra Path Traversal.
        File directorioSubidas = new File("uploads").getCanonicalFile();
        File archivoCanonico = archivo.getCanonicalFile();
        java.nio.file.Path rutaDirectorioSubidas = directorioSubidas.toPath().normalize();
        java.nio.file.Path rutaArchivoCanonico = archivoCanonico.toPath().normalize();
        if (!rutaArchivoCanonico.startsWith(rutaDirectorioSubidas)) {
            enviarRespuestaJson(intercambio, 403, "{\"error\":\"Acceso denegado: ruta no permitida\"}");
            return;
        }

        if (!archivoCanonico.exists() || archivoCanonico.isDirectory()) {
            enviarRespuestaJson(intercambio, 404, "{\"error\":\"Archivo no encontrado\"}");
            return;
        }

        // Resuelve tipo MIME y responde HEAD si aplica.
        String tipoMime = Files.probeContentType(archivoCanonico.toPath());
        if (tipoMime == null) {
            tipoMime = "application/octet-stream";
        }

        intercambio.getResponseHeaders().set("Content-Type", tipoMime);

        if ("HEAD".equalsIgnoreCase(intercambio.getRequestMethod())) {
            intercambio.sendResponseHeaders(200, -1);
            intercambio.getResponseBody().close();
            return;
        }

        intercambio.sendResponseHeaders(200, archivoCanonico.length());

        // Transmite archivo binario en bloques de 8 KB.
        try (OutputStream flujoSalida = intercambio.getResponseBody();
             FileInputStream flujoArchivo = new FileInputStream(archivoCanonico)) {
            byte[] bufer = new byte[8192];
            int bytesLeidos;
            while ((bytesLeidos = flujoArchivo.read(bufer)) >= 0) {
                flujoSalida.write(bufer, 0, bytesLeidos);
            }
        }
    }
}
