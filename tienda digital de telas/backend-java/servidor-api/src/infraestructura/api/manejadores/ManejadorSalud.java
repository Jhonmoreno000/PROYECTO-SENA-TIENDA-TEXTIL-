package infraestructura.api.manejadores;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.sun.net.httpserver.HttpExchange;
import infraestructura.configuracion.Conexion;
import java.lang.management.ManagementFactory;
import java.sql.Connection;
import java.time.Instant;

// Controlador de health checks (/health y /health/live).
public class ManejadorSalud extends ManejadorBase {

    // GET /health[/live]: reporta liveness JVM, conectividad PostgreSQL y pool.
    @Override
    protected void procesarPeticion(HttpExchange intercambio) throws Exception {
        if (!"GET".equalsIgnoreCase(intercambio.getRequestMethod())) {
            enviarRespuestaJson(intercambio, 405, "{\"error\":\"Método no permitido. Use GET.\"}");
            return;
        }

        String ruta = intercambio.getRequestURI().getPath();
        long tiempoUptimeMs = ManagementFactory.getRuntimeMXBean().getUptime();
        long memoriaTotalMb = Runtime.getRuntime().totalMemory() / (1024 * 1024);
        long memoriaLibreMb = Runtime.getRuntime().freeMemory() / (1024 * 1024);
        long memoriaUsadaMb = memoriaTotalMb - memoriaLibreMb;

        // GET /health/live: probe ligero de liveness JVM
        if (ruta.endsWith("/live")) {
            JsonObject memObj = new JsonObject();
            memObj.addProperty("used_mb", memoriaUsadaMb);
            memObj.addProperty("free_mb", memoriaLibreMb);
            memObj.addProperty("total_mb", memoriaTotalMb);

            JsonObject liveObj = new JsonObject();
            liveObj.addProperty("status", "UP");
            liveObj.addProperty("timestamp", Instant.now().toString());
            liveObj.addProperty("service", "ddtextil-backend");
            liveObj.addProperty("uptime_ms", tiempoUptimeMs);
            liveObj.add("jvm_memory", memObj);
            enviarRespuestaJson(intercambio, 200, liveObj.toString());
            return;
        }

        boolean baseDatosOperativa = false;
        String detalleErrorBd = null;
        try (Connection conexion = Conexion.obtenerConexion()) {
            // GET /health[/ready]: verifica PostgreSQL y metricas del pool
            if (conexion != null && conexion.isValid(2)) {
                baseDatosOperativa = true;
            } else {
                detalleErrorBd = "Base de datos no disponible";
            }
        } catch (Exception ex) {
            System.err.println("[SALUD] Error de conexión a PostgreSQL: " + ex.getMessage());
            detalleErrorBd = "Base de datos no disponible";
        }

        int codigoHttp = baseDatosOperativa ? 200 : 503;
        String estadoGlobal = baseDatosOperativa ? "UP" : "DOWN";

        JsonObject checkJvm = new JsonObject();
        checkJvm.addProperty("name", "jvm_process");
        checkJvm.addProperty("status", "UP");
        checkJvm.addProperty("uptime_ms", tiempoUptimeMs);

        JsonObject checkDb = new JsonObject();
        checkDb.addProperty("name", "postgresql_database");
        checkDb.addProperty("status", baseDatosOperativa ? "UP" : "DOWN");
        if (detalleErrorBd != null) {
            checkDb.addProperty("error", detalleErrorBd);
        }

        JsonArray checks = new JsonArray();
        checks.add(checkJvm);
        checks.add(checkDb);

        JsonObject respObj = new JsonObject();
        respObj.addProperty("status", estadoGlobal);
        respObj.addProperty("timestamp", Instant.now().toString());
        respObj.addProperty("service", "ddtextil-backend");
        respObj.add("checks", checks);

        enviarRespuestaJson(intercambio, codigoHttp, respObj.toString());
    }
}
