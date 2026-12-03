package infraestructura.persistencia.jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import infraestructura.configuracion.Conexion;
import dominio.modelos.ItemCarrito;

// DAO para el carrito de compras.
public class CarritoDAO {

    // Constructor por defecto del DAO de carrito.
    public CarritoDAO() {}

    // Obtiene el usuario propietario de un ítem del carrito para prevenir ataques IDOR.
    public int obtenerPropietarioItem(int idItem) {
        String consulta = "SELECT usuario_id FROM items_carrito WHERE id = ?";
        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement pst = con.prepareStatement(consulta)) {
            pst.setInt(1, idItem);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("usuario_id");
                }
            }
        } catch (SQLException e) {
            System.err.println("[CARRITO] Error verificando propietario de ítem: " + e.getMessage());
        }
        return -1;
    }

    // Lista items del carrito de un usuario con datos del producto.
    public List<ItemCarrito> obtenerCarritoPorUsuario(int idUsuario) {
        List<ItemCarrito> items = new ArrayList<>();
        String consulta = "SELECT ci.*, p.nombre as product_name, p.precio as product_price, " +
                "(SELECT pi.url_imagen FROM imagenes_producto pi WHERE pi.producto_id = ci.producto_id ORDER BY pi.orden_visualizacion ASC LIMIT 1) as product_image " +
                "FROM items_carrito ci JOIN productos p ON ci.producto_id = p.id " +
                "WHERE ci.usuario_id = ? ORDER BY ci.agregado_en DESC";
        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement pst = con.prepareStatement(consulta)) {
            pst.setInt(1, idUsuario);
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    ItemCarrito item = new ItemCarrito();
                    item.setId(rs.getInt("id"));
                    item.setIdUsuario(rs.getInt("usuario_id"));
                    item.setIdProducto(rs.getInt("producto_id"));
                    item.setCantidad(rs.getDouble("cantidad"));
                    item.setNombreProducto(rs.getString("product_name"));
                    item.setPrecioProducto(rs.getDouble("product_price"));
                    item.setImagenProducto(rs.getString("product_image"));
                    if (rs.getTimestamp("agregado_en") != null) {
                        item.setFechaAgregado(rs.getTimestamp("agregado_en").toString());
                    }
                    if (rs.getTimestamp("actualizado_en") != null) {
                        item.setFechaModificacion(rs.getTimestamp("actualizado_en").toString());
                    }
                    items.add(item);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return items;
    }

    // Inserta o suma metraje de un item en items_carrito.
    public boolean agregarAlCarrito(int idUsuario, int idProducto, double cantidad) {
        if (cantidad <= 0) {
            return false;
        }
        String consulta = "INSERT INTO items_carrito (usuario_id, producto_id, cantidad) VALUES (?, ?, ?) " +
                "ON CONFLICT (usuario_id, producto_id) DO UPDATE SET cantidad = items_carrito.cantidad + EXCLUDED.cantidad, actualizado_en = NOW()";
        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement pst = con.prepareStatement(consulta)) {
            pst.setInt(1, idUsuario);
            pst.setInt(2, idProducto);
            pst.setDouble(3, cantidad);
            return pst.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Sobrecarga entera: agrega producto al carrito.
    public boolean agregarAlCarrito(int idUsuario, int idProducto, int cantidad) {
        return agregarAlCarrito(idUsuario, idProducto, (double) cantidad);
    }

    // Actualiza metraje (decimal) de un item del carrito.
    public boolean actualizarCantidad(int idItem, double cantidad) {
        if (cantidad <= 0) {
            return eliminarDelCarrito(idItem);
        }
        String consulta = "UPDATE items_carrito SET cantidad = ?, actualizado_en = NOW() WHERE id = ?";
        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement pst = con.prepareStatement(consulta)) {
            pst.setDouble(1, cantidad);
            pst.setInt(2, idItem);
            return pst.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Sobrecarga entera: actualiza cantidad del item.
    public boolean actualizarCantidad(int idItem, int cantidad) {
        return actualizarCantidad(idItem, (double) cantidad);
    }

    // Elimina item individual de items_carrito.
    public boolean eliminarDelCarrito(int idItem) {
        String consulta = "DELETE FROM items_carrito WHERE id = ?";
        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement pst = con.prepareStatement(consulta)) {
            pst.setInt(1, idItem);
            return pst.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Vacia todo el carrito de un usuario.
    public boolean vaciarCarrito(int idUsuario) {
        String consulta = "DELETE FROM items_carrito WHERE usuario_id = ?";
        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement pst = con.prepareStatement(consulta)) {
            pst.setInt(1, idUsuario);
            return pst.executeUpdate() >= 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
