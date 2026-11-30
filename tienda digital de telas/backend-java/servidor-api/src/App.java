import infraestructura.api.ServidorApi;
import infraestructura.configuracion.ConfiguracionEntorno;

// Clase principal de la aplicación - Punto de entrada del backend Java para D&D Textil.
public class App {

    // Constructor privado de clase de arranque.
    private App() {}

    // Punto de entrada principal de la JVM.
    public static void main(String[] argumentos) {
        try {
            int puerto = ConfiguracionEntorno.obtenerEntero("PORT", ConfiguracionEntorno.obtenerEntero("BACKEND_PORT", 8081));
            ServidorApi.iniciarServidor(puerto);
        } catch (Exception e) {
            System.err.println("Error al iniciar el servidor de backend: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}
