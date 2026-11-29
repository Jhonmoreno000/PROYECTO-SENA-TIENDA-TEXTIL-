package aplicacion.servicios;

import dominio.modelos.Usuario;
import dominio.repositorios.RepositorioUsuario;
import dominio.excepciones.ExcepcionDominio;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.spec.InvalidKeySpecException;
import java.util.Optional;
import java.util.UUID;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

// Servicio de autenticación y seguridad de cuentas de la capa de aplicación.
public class ServicioAutenticacion {

    private final RepositorioUsuario repositorioUsuario;

    private final VerificadorIdentidadSSO verificadorSSO;

    // Constructor por defecto sin verificador SSO externo.
    public ServicioAutenticacion(RepositorioUsuario repositorioUsuario) {
        this(repositorioUsuario, null);
    }

    // Constructor con inyeccion de repositorio y verificador SSO.
    public ServicioAutenticacion(RepositorioUsuario repositorioUsuario, VerificadorIdentidadSSO verificadorSSO) {
        this.repositorioUsuario = repositorioUsuario;
        this.verificadorSSO = verificadorSSO;
    }

    // Autentica usuario por correo y contrasena plana.
    public Usuario iniciarSesion(String correo, String contrasena) {
        if (correo == null || correo.isBlank() || contrasena == null || contrasena.isBlank()) {
            throw new ExcepcionDominio("El correo y la contraseña son obligatorios.");
        }

        correo = correo.trim().toLowerCase();
        Optional<Usuario> usuarioOpt = repositorioUsuario.buscarPorCorreoYValidarContrasena(correo, contrasena);

        if (usuarioOpt.isEmpty()) {
            throw new ExcepcionDominio("Credenciales incorrectas.");
        }

        Usuario usuario = usuarioOpt.get();
        if (usuario.isSuspendido()) {
            throw new ExcepcionDominio("Cuenta suspendida: " + usuario.getMotivoSuspension());
        }

        repositorioUsuario.actualizarUltimoAcceso(usuario.getId());
        return usuario;
    }

    // Registra cliente verificando consentimiento Habeas Data (Ley 1581).
    public void registrarCliente(String nombre, String correo, String contrasena, boolean aceptaHabeasData) {
        if (!aceptaHabeasData) {
            throw new ExcepcionDominio("Es obligatorio aceptar expresamente la Política de Tratamiento de Datos Personales (Ley 1581 de 2012 - Habeas Data).");
        }

        if (nombre == null || nombre.isBlank() || correo == null || correo.isBlank() || contrasena == null || contrasena.isBlank()) {
            throw new ExcepcionDominio("Todos los campos obligatorios deben ser completados.");
        }

        correo = correo.trim().toLowerCase();
        if (!correo.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new ExcepcionDominio("El formato del correo electrónico no es válido.");
        }
        if (contrasena.length() < 8) {
            throw new ExcepcionDominio("La contraseña debe tener al menos 8 caracteres.");
        }

        Usuario nuevoUsuario = new Usuario(0, nombre.trim(), correo, "cliente", true, false, null, null, null, null, null);
        String contrasenaCifrada = generarHashPBKDF2(contrasena);

        boolean guardadoExitoso = repositorioUsuario.guardar(nuevoUsuario, contrasenaCifrada);
        if (!guardadoExitoso) {
            throw new ExcepcionDominio("Error al registrar usuario. Es posible que el correo ya exista.");
        }
    }

    // Inicia sesion SSO validando token OAuth2 ante Google o Microsoft.
    public Usuario autenticarConSSO(String proveedor, String tokenAcceso) {
        if (verificadorSSO == null) {
            throw new ExcepcionDominio("El inicio de sesión con Google o Microsoft no está disponible en este servidor.");
        }
        VerificadorIdentidadSSO.IdentidadSSO identidad = verificadorSSO.verificar(proveedor, tokenAcceso);
        return autenticarOAutoRegistrarSSO(identidad.correo(), identidad.nombre());
    }

    // Autentica o auto-registra usuario con correo verificado por SSO.
    public Usuario autenticarOAutoRegistrarSSO(String correo, String nombre) {
        if (correo == null || correo.isBlank()) {
            throw new ExcepcionDominio("El correo electrónico del proveedor SSO es obligatorio.");
        }

        correo = correo.trim().toLowerCase();
        Optional<Usuario> usuarioOpt = repositorioUsuario.buscarPorCorreoYActivo(correo);
        if (usuarioOpt.isPresent()) {
            Usuario usuario = usuarioOpt.get();
            if (usuario.isSuspendido()) {
                throw new ExcepcionDominio("Cuenta suspendida: " + usuario.getMotivoSuspension());
            }
            repositorioUsuario.actualizarUltimoAcceso(usuario.getId());
            return usuario;
        }

        String nombreFinal = (nombre != null && !nombre.isBlank()) ? nombre : correo.split("@")[0];
        Usuario nuevoUsuario = new Usuario(0, nombreFinal, correo, "cliente", true, false, null, null, null, null, null);
        String contrasenaSeguraSSO = generarHashPBKDF2("oauth-sso-" + UUID.randomUUID());

        boolean creado = repositorioUsuario.guardar(nuevoUsuario, contrasenaSeguraSSO);
        if (!creado) {
            throw new ExcepcionDominio("No fue posible crear la cuenta para el usuario de SSO.");
        }

        return repositorioUsuario.buscarPorCorreoYActivo(correo)
            .orElseThrow(() -> new ExcepcionDominio("Error al recuperar el usuario de SSO recién registrado."));
    }

    // Detecta posibles numeros de tarjeta (PAN) o CVV (PCI-DSS).
    public static boolean contieneDatosTarjetaSensibles(String texto) {
        if (texto == null || texto.isBlank()) return false;
        boolean contienePAN = texto.matches(".*\\b(?:\\d[ -]*?){13,19}\\b.*");
        boolean contieneCVV = texto.toLowerCase().matches(".*(?:cvv|cvc|codigo_seguridad)[\\s:=]+[0-9]{3,4}.*");
        return contienePAN || contieneCVV;
    }

    // Genera hash SHA-256 hexadecimal (legado).
    public static String generarHashContrasena(String contrasena) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            digest.update(contrasena.getBytes(StandardCharsets.UTF_8));
            byte[] bytes = digest.digest();
            StringBuilder constructorCadena = new StringBuilder();
            for (byte b : bytes) {
                constructorCadena.append(String.format("%02x", b));
            }
            return constructorCadena.toString();
        } catch (NoSuchAlgorithmException excepcion) {
            throw new RuntimeException("SHA-256 no disponible en la plataforma JVM", excepcion);
        }
    }

    private static final int PBKDF2_ITERACIONES = 10000;
    private static final int PBKDF2_LONGITUD_LLAVE = 256;

    // Genera hash PBKDF2-HMAC-SHA256 con sal aleatoria de 16 bytes.
    public static String generarHashPBKDF2(String contrasena) {
        byte[] salt = new byte[16];
        new java.security.SecureRandom().nextBytes(salt);
        return generarHashPBKDF2(contrasena, salt, PBKDF2_ITERACIONES);
    }

    // Genera hash PBKDF2 con sal e iteraciones especificas.
    public static String generarHashPBKDF2(String contrasena, byte[] salt, int iteraciones) {
        try {
            PBEKeySpec spec = new PBEKeySpec(
                    contrasena.toCharArray(), salt, iteraciones, PBKDF2_LONGITUD_LLAVE
            );
            SecretKeyFactory skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            byte[] hash = skf.generateSecret(spec).getEncoded();
            return "pbkdf2$" + iteraciones + "$" + bytesAHex(salt) + "$" + bytesAHex(hash);
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new RuntimeException("Error derivando clave PBKDF2", e);
        }
    }

    // Evalúa si un hash almacenado utiliza el esquema moderno PBKDF2.
    public static boolean esHashPBKDF2(String hash) {
        return hash != null && hash.startsWith("pbkdf2$");
    }

    // Verifica contrasena en tiempo constante (PBKDF2 o fallback SHA-256).
    public static boolean verificarContrasena(String contrasenaPlana, String hashAlmacenado) {
        if (contrasenaPlana == null || hashAlmacenado == null) return false;
        if (hashAlmacenado.startsWith("pbkdf2$")) {
            String[] partes = hashAlmacenado.split("\\$");
            if (partes.length != 4) return false;
            try {
                int iteraciones = Integer.parseInt(partes[1]);
                byte[] salt = hexABytes(partes[2]);
                byte[] hashEsperado = hexABytes(partes[3]);

                PBEKeySpec spec = new PBEKeySpec(
                        contrasenaPlana.toCharArray(), salt, iteraciones, hashEsperado.length * 8
                );
                SecretKeyFactory skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
                byte[] hashCalculado = skf.generateSecret(spec).getEncoded();
                return MessageDigest.isEqual(hashEsperado, hashCalculado);
            } catch (NoSuchAlgorithmException | InvalidKeySpecException | IllegalArgumentException e) {
                return false;
            }
        }

        // Fallback para hashes SHA-256 existentes
        String hashSha256 = generarHashContrasena(contrasenaPlana);
        return MessageDigest.isEqual(
                hashSha256.getBytes(StandardCharsets.UTF_8),
                hashAlmacenado.toLowerCase().getBytes(StandardCharsets.UTF_8)
        );
    }

    // Convierte arreglo de bytes a hexadecimal en minusculas.
    private static String bytesAHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    // Convierte cadena hexadecimal a arreglo de bytes.
    private static byte[] hexABytes(String s) {
        int len = s.length();
        byte[] data = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            data[i / 2] = (byte) ((Character.digit(s.charAt(i), 16) << 4)
                    + Character.digit(s.charAt(i + 1), 16));
        }
        return data;
    }
}
