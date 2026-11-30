package infraestructura.api.websocket;

// DTO serializable para eventos WebSocket (tipo + timestamp + datos).
public class MensajeWebSocket {
    private final String tipo;
    private final long marcaTiempo;
    private final Object datos;

    // Construye evento JSON con marca temporal UTC.
    public MensajeWebSocket(String tipo, Object datos) {
        this.tipo = tipo;
        this.marcaTiempo = System.currentTimeMillis();
        this.datos = datos;
    }

    public String getTipo() {
        return tipo;
    }

    public long getMarcaTiempo() {
        return marcaTiempo;
    }

    public Object getDatos() {
        return datos;
    }
}
