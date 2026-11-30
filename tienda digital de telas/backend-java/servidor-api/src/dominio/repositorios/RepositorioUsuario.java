package dominio.repositorios;

import dominio.modelos.Usuario;
import java.util.List;
import java.util.Optional;

// Puerto de repositorio de dominio para usuarios y direcciones.
public interface RepositorioUsuario {

    // Busca usuario por ID.
    Optional<Usuario> buscarPorId(int idUsuario);

    // Busca usuario activo por correo electronico.
    Optional<Usuario> buscarPorCorreoYActivo(String correo);

    // Autentica usuario activo por correo y hash de contrasena.
    Optional<Usuario> buscarPorCorreoYValidarContrasena(String correo, String hashPlano);

    // Crea nuevo usuario en persistencia.
    boolean guardar(Usuario usuario, String contrasenaHasheada);

    // Actualiza timestamp de ultimo acceso.
    void actualizarUltimoAcceso(int idUsuario);

    // Lista todos los usuarios ordenados por ID.
    List<Usuario> obtenerTodosLosUsuarios();

    // Actualiza flag activo del usuario.
    boolean actualizarEstadoUsuario(int idUsuario, boolean activo);

    // Actualiza rol del usuario.
    boolean actualizarRolUsuario(int idUsuario, String nuevoRol);
}
