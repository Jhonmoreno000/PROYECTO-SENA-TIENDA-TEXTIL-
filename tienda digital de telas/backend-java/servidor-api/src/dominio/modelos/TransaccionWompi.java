package dominio.modelos;

// Record inmutable con datos verificados de transaccion Wompi.
public record TransaccionWompi(
        String id,
        String referencia,
        String estado,
        long montoCentavos,
        String moneda,
        String metodoPago) {
}
