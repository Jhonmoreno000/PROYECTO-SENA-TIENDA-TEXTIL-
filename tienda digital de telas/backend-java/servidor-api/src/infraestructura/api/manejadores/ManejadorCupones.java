package infraestructura.api.manejadores;

import com.google.gson.Gson;
import com.sun.net.httpserver.HttpExchange;
import dominio.modelos.Cupon;
import infraestructura.persistencia.jdbc.CuponDAO;
import java.nio.charset.StandardCharsets;
import java.util.List;

// Controlador HTTP para cupones promocionales (/api/cupones).
public class ManejadorCupones extends ManejadorBase {
    private final CuponDAO cuponDAO = new CuponDAO();
    private final Gson gson = new Gson();

    // Enruta GET, POST, PUT y DELETE de cupones.
    @Override
    protected void procesarPeticion(HttpExchange intercambio) throws Exception {
        String metodo = intercambio.getRequestMethod();

        // GET /api/cupones: lista cupones registrados
        if ("GET".equalsIgnoreCase(metodo)) {
            List<Cupon> cupones = cuponDAO.obtenerTodosLosCupones();
            enviarRespuestaJson(intercambio, 200, gson.toJson(cupones));

        // POST /api/cupones: crea cupon de descuento (admin)
        } else if ("POST".equalsIgnoreCase(metodo)) {
            // Requiere rol administrador para crear cupones.
            java.util.Optional<infraestructura.seguridad.TokenSesion.Identidad> identidad = obtenerIdentidad(intercambio);
            if (identidad.isEmpty() || !identidad.get().esAdministrador()) {
                enviarRespuestaJson(intercambio, 403, "{\"error\":\"Acceso restringido: Solo el administrador puede crear cupones de descuento\"}");
                return;
            }

            String cuerpo = new String(leerCuerpoSeguro(intercambio), StandardCharsets.UTF_8);
            Cupon nuevoCupon = gson.fromJson(cuerpo, Cupon.class);
            if (nuevoCupon == null || nuevoCupon.getCodigo() == null || nuevoCupon.getCodigo().isBlank()) {
                enviarRespuestaJson(intercambio, 400, "{\"error\":\"El código del cupón es obligatorio\"}");
                return;
            }
            String tipoDesc = nuevoCupon.getTipoDescuento() != null ? nuevoCupon.getTipoDescuento().trim().toLowerCase() : "percentage";
            boolean esPorcentaje = "percentage".equals(tipoDesc) || "porcentaje".equals(tipoDesc);
            boolean esFijo = "fixed".equals(tipoDesc) || "fijo".equals(tipoDesc);
            if (!esPorcentaje && !esFijo) {
                enviarRespuestaJson(intercambio, 400, "{\"error\":\"Tipo de descuento inválido\"}");
                return;
            }
            if (nuevoCupon.getValorDescuento() <= 0 || (esPorcentaje && nuevoCupon.getValorDescuento() > 100)) {
                enviarRespuestaJson(intercambio, 400, "{\"error\":\"Valor de descuento fuera de rango permitido\"}");
                return;
            }

            if (cuponDAO.agregarCupon(nuevoCupon)) {
                enviarRespuestaJson(intercambio, 201, "{\"success\":true,\"id\":" + nuevoCupon.getId() + "}");
            } else {
                enviarRespuestaJson(intercambio, 500, "{\"error\":\"Error insertando cupón en base de datos\"}");
            }

        // PUT|DELETE /api/cupones/{id}: activa o desactiva cupon (admin)
        } else if ("PUT".equalsIgnoreCase(metodo) || "DELETE".equalsIgnoreCase(metodo)) {
            // Requiere rol administrador para activar o desactivar cupones.
            java.util.Optional<infraestructura.seguridad.TokenSesion.Identidad> identidad = obtenerIdentidad(intercambio);
            if (identidad.isEmpty() || !identidad.get().esAdministrador()) {
                enviarRespuestaJson(intercambio, 403, "{\"error\":\"Acceso restringido: Solo el administrador puede modificar el estado de cupones de descuento\"}");
                return;
            }

            String ruta = intercambio.getRequestURI().getPath();
            int idCupon = extraerIdRuta(ruta);
            if (idCupon <= 0) {
                enviarRespuestaJson(intercambio, 400, "{\"error\":\"Identificador de cupón inválido\"}");
                return;
            }

            if ("DELETE".equalsIgnoreCase(metodo)
                    || (ruta.startsWith("/api/coupons/") && ruta.endsWith("/deactivate"))
                    || (ruta.startsWith("/api/cupones/") && ruta.endsWith("/desactivar"))) {
                if (cuponDAO.desactivarCupon(idCupon)) {
                    enviarRespuestaJson(intercambio, 200, "{\"success\":true,\"activo\":false}");
                } else {
                    enviarRespuestaJson(intercambio, 500, "{\"error\":\"Error actualizando estado del cupón\"}");
                }
            } else if ((ruta.startsWith("/api/coupons/") && ruta.endsWith("/activate"))
                    || (ruta.startsWith("/api/cupones/") && ruta.endsWith("/activar"))) {
                if (cuponDAO.activarCupon(idCupon)) {
                    enviarRespuestaJson(intercambio, 200, "{\"success\":true,\"activo\":true}");
                } else {
                    enviarRespuestaJson(intercambio, 500, "{\"error\":\"Error activando cupón\"}");
                }
            } else {
                enviarRespuestaJson(intercambio, 400, "{\"error\":\"Petición inválida\"}");
            }
        } else {
            enviarRespuestaJson(intercambio, 405, "{\"error\":\"Método no permitido\"}");
        }
    }
}
