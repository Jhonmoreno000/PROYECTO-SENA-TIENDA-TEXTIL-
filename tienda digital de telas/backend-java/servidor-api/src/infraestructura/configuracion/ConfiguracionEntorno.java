package infraestructura.configuracion;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Lector de variables de entorno con respaldo en archivo .env.
public final class ConfiguracionEntorno {

    private static final Map<String, String> VALORES_ARCHIVO = cargarArchivoEnv();

    // Constructor privado (utilidad de entorno).
    private ConfiguracionEntorno() {}

    // Busca primer valor no vacio en env de sistema o .env.
    public static String obtener(String... claves) {
        if (claves == null) {
            return null;
        }
        for (String clave : claves) {
            if (clave == null || clave.isBlank()) {
                continue;
            }
            String valor = System.getenv(clave);
            if (valor == null || valor.isBlank()) {
                valor = VALORES_ARCHIVO.get(clave);
            }
            if (valor != null && !valor.isBlank()) {
                return valor.trim();
            }
        }
        return null;
    }

    // Busca secuencialmente lista de claves de entorno con fallback.
    public static String obtenerPrimera(String... claves) {
        return obtener(claves);
    }

    // Retorna variable de entorno como String con default.
    public static String obtener(String clave, String valorPorDefecto) {
        String val = obtener(new String[]{clave});
        return (val != null && !val.isBlank()) ? val : valorPorDefecto;
    }

    // Retorna variable de entorno parseada como int.
    public static int obtenerEntero(String clave, int valorPorDefecto) {
        String val = obtener(new String[]{clave});
        if (val == null || val.isBlank()) {
            return valorPorDefecto;
        }
        try {
            return Integer.parseInt(val.trim());
        } catch (NumberFormatException e) {
            return valorPorDefecto;
        }
    }

    // Retorna variable de entorno parseada como boolean.
    public static boolean obtenerBooleano(String clave, boolean valorPorDefecto) {
        String val = obtener(new String[]{clave});
        if (val == null || val.isBlank()) {
            return valorPorDefecto;
        }
        return Boolean.parseBoolean(val.trim());
    }

    // Parsea archivo .env local en orden de precedencia.
    private static Map<String, String> cargarArchivoEnv() {
        Map<String, String> valores = new HashMap<>();
        Path[] posiblesRutas = {
            Paths.get(".env"),
            Paths.get("../.env"),
            Paths.get("../../.env"),
            Paths.get("../../../.env")
        };

        for (Path ruta : posiblesRutas) {
            if (!Files.exists(ruta)) {
                continue;
            }
            try {
                List<String> lineas = Files.readAllLines(ruta, StandardCharsets.UTF_8);
                for (String linea : lineas) {
                    String l = linea.trim();
                    if (l.isEmpty() || l.startsWith("#") || !l.contains("=")) {
                        continue;
                    }
                    int idx = l.indexOf('=');
                    String clave = l.substring(0, idx).trim();
                    String valor = l.substring(idx + 1).trim();
                    if (valor.length() >= 2 && ((valor.startsWith("\"") && valor.endsWith("\""))
                            || (valor.startsWith("'") && valor.endsWith("'")))) {
                        valor = valor.substring(1, valor.length() - 1);
                    }
                    valores.put(clave, valor);
                }
                break;
            } catch (IOException e) {
                System.err.println("[CONFIG] Advertencia: No se pudo leer el archivo .env en " + ruta + ": " + e.getMessage());
            }
        }
        return valores;
    }
}
