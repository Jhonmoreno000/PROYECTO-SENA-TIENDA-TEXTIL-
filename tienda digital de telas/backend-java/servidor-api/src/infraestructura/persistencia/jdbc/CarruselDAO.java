package infraestructura.persistencia.jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import infraestructura.configuracion.Conexion;
import dominio.modelos.DiapositivaCarrusel;

// DAO para las diapositivas del carrusel de inicio.
public class CarruselDAO {

    // Constructor por defecto del DAO de carrusel.
    public CarruselDAO() {}

    // Devuelve diapositivas por defecto si la BD no responde.
    private static List<DiapositivaCarrusel> obtenerDiapositivasPorDefecto() {
        List<DiapositivaCarrusel> lista = new ArrayList<>();
        lista.add(new DiapositivaCarrusel("Nueva Colección 2026", "Tendencias exclusivas en telas premium", "/images/carousel-nueva-coleccion.webp", "Ver Más", "nuevas", true, 1));
        lista.add(new DiapositivaCarrusel("Telas Exclusivas", "Diseños únicos para proyectos especiales", "/images/carousel-telas-exclusivas.webp", "Explorar", "exclusivas", true, 2));
        lista.add(new DiapositivaCarrusel("Ofertas Especiales", "Descuentos increíbles en telas seleccionadas", "/images/carousel-ofertas-especiales.webp", "Ver Ofertas", "ofertas", true, 3));
        return lista;
    }

    // Lista diapositivas activas por orden.
    public List<DiapositivaCarrusel> obtenerDiapositivasActivas() {
        List<DiapositivaCarrusel> diapositivas = new ArrayList<>();
        String consulta = "SELECT * FROM diapositivas_carrusel WHERE activo = true ORDER BY orden ASC, id ASC";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement pst = con.prepareStatement(consulta);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                diapositivas.add(mapearFila(rs));
            }
        } catch (SQLException e) {
            System.err.println("[CARRUSEL] Error cargando diapositivas desde BD: " + e.getMessage());
        }
        if (diapositivas.isEmpty()) {
            return obtenerDiapositivasPorDefecto();
        }
        return diapositivas;
    }

    // Lista todas las diapositivas del carrusel.
    public List<DiapositivaCarrusel> obtenerTodasLasDiapositivas() {
        List<DiapositivaCarrusel> diapositivas = new ArrayList<>();
        String consulta = "SELECT * FROM diapositivas_carrusel ORDER BY orden ASC, id ASC";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement pst = con.prepareStatement(consulta);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                diapositivas.add(mapearFila(rs));
            }
        } catch (SQLException e) {
            System.err.println("[CARRUSEL] Error cargando todas las diapositivas desde BD: " + e.getMessage());
        }
        if (diapositivas.isEmpty()) {
            return obtenerDiapositivasPorDefecto();
        }
        return diapositivas;
    }

    // Inserta diapositiva y asigna ID generado.
    public boolean agregarDiapositiva(DiapositivaCarrusel diapositiva) {
        String consulta = "INSERT INTO diapositivas_carrusel (titulo, subtitulo, imagen, cta, clave_seccion, activo, orden) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement pst = con.prepareStatement(consulta, Statement.RETURN_GENERATED_KEYS)) {
            pst.setString(1, diapositiva.getTitulo());
            pst.setString(2, diapositiva.getSubtitulo());
            pst.setString(3, diapositiva.getImagen() != null ? diapositiva.getImagen() : "");
            pst.setString(4, diapositiva.getTextoBoton());
            pst.setString(5, diapositiva.getClaveSeccion());
            pst.setBoolean(6, diapositiva.isActivo());
            pst.setInt(7, diapositiva.getOrden() > 0 ? diapositiva.getOrden() : 1);
            int filas = pst.executeUpdate();
            if (filas > 0) {
                try (ResultSet rs = pst.getGeneratedKeys()) {
                    if (rs.next()) {
                        diapositiva.setId(rs.getInt(1));
                    }
                }
                return true;
            }
            return false;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Actualiza selectivamente campos de diapositiva.
    public boolean actualizarDiapositiva(int id, DiapositivaCarrusel diapositiva, Boolean activo) {
        String consulta = "UPDATE diapositivas_carrusel SET " +
                "titulo = COALESCE(?, titulo), " +
                "subtitulo = COALESCE(?, subtitulo), " +
                "imagen = COALESCE(?, imagen), " +
                "cta = COALESCE(?, cta), " +
                "clave_seccion = COALESCE(?, clave_seccion), " +
                "activo = COALESCE(?, activo), " +
                "orden = COALESCE(?, orden) " +
                "WHERE id = ?";
        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement pst = con.prepareStatement(consulta)) {
            pst.setString(1, diapositiva.getTitulo());
            pst.setString(2, diapositiva.getSubtitulo());
            pst.setString(3, diapositiva.getImagen());
            pst.setString(4, diapositiva.getTextoBoton());
            pst.setString(5, diapositiva.getClaveSeccion());
            pst.setObject(6, activo);
            pst.setObject(7, diapositiva.getOrden() > 0 ? diapositiva.getOrden() : null);
            pst.setInt(8, id);
            return pst.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Elimina diapositiva por ID.
    public boolean eliminarDiapositiva(int id) {
        String consulta = "DELETE FROM diapositivas_carrusel WHERE id = ?";
        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement pst = con.prepareStatement(consulta)) {
            pst.setInt(1, id);
            return pst.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Mapea ResultSet a DiapositivaCarrusel.
    private DiapositivaCarrusel mapearFila(ResultSet rs) throws SQLException {
        DiapositivaCarrusel slide = new DiapositivaCarrusel();
        slide.setId(rs.getInt("id"));
        slide.setTitulo(rs.getString("titulo"));
        slide.setSubtitulo(rs.getString("subtitulo"));
        slide.setImagen(rs.getString("imagen"));
        slide.setTextoBoton(rs.getString("cta"));
        slide.setClaveSeccion(rs.getString("clave_seccion"));
        slide.setActivo(rs.getBoolean("activo"));
        slide.setOrden(rs.getInt("orden"));
        return slide;
    }
}
