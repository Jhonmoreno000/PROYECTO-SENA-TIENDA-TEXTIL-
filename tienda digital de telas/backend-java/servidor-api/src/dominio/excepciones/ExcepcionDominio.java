package dominio.excepciones;

// Excepcion base para reglas de negocio del dominio.
public class ExcepcionDominio extends RuntimeException {

    // Version de serializacion JVM.
    private static final long serialVersionUID = 1L;

    // Construye excepcion con mensaje descriptivo de regla de negocio.
    public ExcepcionDominio(String mensaje) {
        super(mensaje);
    }
}
