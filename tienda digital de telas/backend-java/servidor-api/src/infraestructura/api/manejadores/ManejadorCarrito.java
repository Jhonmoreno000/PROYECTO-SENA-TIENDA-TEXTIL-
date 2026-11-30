package infraestructura.api.manejadores;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.sun.net.httpserver.HttpExchange;
import dominio.modelos.ItemCarrito;
import infraestructura.persistencia.jdbc.CarritoDAO;
import java.nio.charset.StandardCharsets;
import java.util.List;

// Controlador HTTP para carrito persistente (/api/carrito).
public class ManejadorCarrito extends ManejadorBase {
    private final CarritoDAO carritoDAO = new CarritoDAO();
    private final Gson gson = new Gson();

    // GET/POST/PUT/DELETE /api/carrito: gestiona items y vaciado por usuario.
    @Override
    protected void procesarPeticion(HttpExchange intercambio) throws Exception {
        String ruta = intercambio.getRequestURI().getPath();
        String metodo = intercambio.getRequestMethod();

        // GET /api/carrito: lista items del carrito por usuario
        if ("GET".equals(metodo)) {
            int idUsuario = obtenerParametroConsultaEntero(intercambio, "userId", -1);
            if (idUsuario <= 0) {
                idUsuario = obtenerParametroConsultaEntero(intercambio, "idUsuario", -1);
            }

            if (idUsuario > 0) {
                List<ItemCarrito> items = carritoDAO.obtenerCarritoPorUsuario(idUsuario);
                enviarRespuestaJson(intercambio, 200, gson.toJson(items));
            } else {
                enviarRespuestaJson(intercambio, 400, "{\"error\":\"Falta el parámetro userId / idUsuario válido\"}");
            }

        // POST /api/carrito: agrega producto o suma metraje
        } else if ("POST".equals(metodo)) {
            String cuerpo = new String(leerCuerpoSeguro(intercambio), StandardCharsets.UTF_8);
            JsonObject objetoJson;
            try {
                objetoJson = JsonParser.parseString(cuerpo).getAsJsonObject();
            } catch (Exception e) {
                enviarRespuestaJson(intercambio, 400, "{\"error\":\"Cuerpo JSON inválido\"}");
                return;
            }

            int idUsuario = objetoJson.has("userId") ? objetoJson.get("userId").getAsInt()
                          : (objetoJson.has("idUsuario") ? objetoJson.get("idUsuario").getAsInt() : 0);
            int idProducto = objetoJson.has("productId") ? objetoJson.get("productId").getAsInt()
                           : (objetoJson.has("idProducto") ? objetoJson.get("idProducto").getAsInt() : 0);
            double cantidad = objetoJson.has("quantity") ? objetoJson.get("quantity").getAsDouble()
                            : (objetoJson.has("cantidad") ? objetoJson.get("cantidad").getAsDouble() : 1.0);

            if (idUsuario <= 0 || idProducto <= 0) {
                enviarRespuestaJson(intercambio, 400, "{\"error\":\"Usuario y producto son obligatorios\"}");
                return;
            }

            if (cantidad <= 0) {
                enviarRespuestaJson(intercambio, 400, "{\"error\":\"La cantidad debe ser mayor a 0\"}");
                return;
            }

            java.util.Map<String, Object> validacion = new infraestructura.persistencia.jdbc.InventarioDAO()
                    .validarDisponibilidadArticulos(java.util.List.of(java.util.Map.of(
                            "type", "TELA",
                            "productId", idProducto,
                            "quantity", aplicacion.servicios.ServicioCorteTextil.redondear2(cantidad).doubleValue()
                    )));
            if (!Boolean.TRUE.equals(validacion.get("available"))) {
                enviarRespuestaJson(intercambio, 409, gson.toJson(java.util.Map.of(
                        "success", false,
                        "error", "Stock insuficiente para el metraje solicitado",
                        "details", validacion.get("errors")
                )));
                return;
            }

            boolean exito = carritoDAO.agregarAlCarrito(idUsuario, idProducto, aplicacion.servicios.ServicioCorteTextil.redondear2(cantidad).doubleValue());
            enviarRespuestaJson(intercambio, exito ? 200 : 500, "{\"success\":" + exito + "}");

        // PUT /api/carrito/{id}: actualiza cantidad del item
        } else if ("PUT".equals(metodo)) {
            int idItem = extraerIdRuta(ruta);

            if (idItem <= 0) {
                enviarRespuestaJson(intercambio, 400, "{\"error\":\"Identificador de ítem inválido\"}");
                return;
            }

            String cuerpo = new String(leerCuerpoSeguro(intercambio), StandardCharsets.UTF_8);
            JsonObject objetoJson;
            try {
                objetoJson = JsonParser.parseString(cuerpo).getAsJsonObject();
            } catch (Exception e) {
                enviarRespuestaJson(intercambio, 400, "{\"error\":\"Cuerpo JSON inválido\"}");
                return;
            }

            double cantidad = objetoJson.has("quantity") ? objetoJson.get("quantity").getAsDouble()
                            : (objetoJson.has("cantidad") ? objetoJson.get("cantidad").getAsDouble() : 1.0);

            if (cantidad <= 0) {
                boolean exitoEliminar = carritoDAO.eliminarDelCarrito(idItem);
                enviarRespuestaJson(intercambio, exitoEliminar ? 200 : 500, "{\"success\":" + exitoEliminar + "}");
                return;
            }

            boolean exito = carritoDAO.actualizarCantidad(idItem, cantidad);
            enviarRespuestaJson(intercambio, exito ? 200 : 500, "{\"success\":" + exito + "}");

        // DELETE /api/carrito/{id} | /vaciar/{id}: elimina item o vacia
        } else if ("DELETE".equals(metodo)) {
            int identificador = extraerIdRuta(ruta);

            if (identificador <= 0) {
                enviarRespuestaJson(intercambio, 400, "{\"error\":\"Identificador inválido en la ruta\"}");
                return;
            }

            if (ruta.contains("/clear/") || ruta.contains("/vaciar/")) {
                boolean exito = carritoDAO.vaciarCarrito(identificador);
                enviarRespuestaJson(intercambio, exito ? 200 : 500, "{\"success\":" + exito + "}");
            } else {
                boolean exito = carritoDAO.eliminarDelCarrito(identificador);
                enviarRespuestaJson(intercambio, exito ? 200 : 500, "{\"success\":" + exito + "}");
            }
        } else {
            enviarRespuestaJson(intercambio, 405, "{\"error\":\"Método no permitido\"}");
        }
    }
}
