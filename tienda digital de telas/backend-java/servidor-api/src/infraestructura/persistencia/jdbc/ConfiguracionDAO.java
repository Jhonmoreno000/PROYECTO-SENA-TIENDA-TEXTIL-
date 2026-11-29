package infraestructura.persistencia.jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

import infraestructura.configuracion.Conexion;

// DAO para la configuración global del sistema.
public class ConfiguracionDAO {

    // Constructor por defecto del DAO de configuracion.
    public ConfiguracionDAO() {}

    // Lista pares clave-valor de configuracion_sistema.
    public Map<String, String> obtenerTodaLaConfiguracion() {
        Map<String, String> mapaConfiguracion = new HashMap<>();
        String consulta = "SELECT clave, valor FROM configuracion_sistema";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement pst = con.prepareStatement(consulta);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                mapaConfiguracion.put(rs.getString("clave"), rs.getString("valor"));
            }
        } catch (SQLException e) {
            System.err.println("[ERROR] Error obteniendo configuracion: " + e.getMessage());
        }
        return mapaConfiguracion;
    }

    // Consulta parametro por clave en configuracion_sistema.
    public String obtenerConfiguracion(String clave) {
        String consulta = "SELECT valor FROM configuracion_sistema WHERE clave = ?";
        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement pst = con.prepareStatement(consulta)) {
            pst.setString(1, clave);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("valor");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // Hace UPSERT de parametro en configuracion_sistema.
    public boolean guardarConfiguracion(String clave, String valor) {
        String consulta = "INSERT INTO configuracion_sistema (clave, valor, actualizado_en) VALUES (?, ?, NOW()) " +
                       "ON CONFLICT (clave) DO UPDATE SET valor = EXCLUDED.valor, actualizado_en = NOW()";
        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement pst = con.prepareStatement(consulta)) {
            pst.setString(1, clave);
            pst.setString(2, valor);
            return pst.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[ERROR] Error guardando config: " + e.getMessage());
            return false;
        }
    }
}
