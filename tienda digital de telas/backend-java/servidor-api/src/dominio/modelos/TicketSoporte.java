package dominio.modelos;

import com.google.gson.annotations.SerializedName;

// Modelo de dominio que representa un ticket de soporte técnico o atención al cliente.
public class TicketSoporte {

    // Identificacion, cliente y asunto del ticket
    @SerializedName(value = "id", alternate = {"idTicket"})
    private int id;

    @SerializedName(value = "clientId", alternate = {"idCliente", "userId", "idUsuario"})
    private Integer idCliente;

    @SerializedName(value = "clientName", alternate = {"nombreCliente", "customerName", "userName"})
    private String nombreCliente;

    @SerializedName(value = "clientEmail", alternate = {"correoCliente", "customerEmail", "email"})
    private String correoCliente;

    @SerializedName(value = "orderId", alternate = {"idPedido", "pedidoId"})
    private Integer idPedido;

    @SerializedName(value = "subject", alternate = {"asunto"})
    private String asunto;

    @SerializedName(value = "description", alternate = {"descripcion"})
    private String descripcion;

    @SerializedName(value = "message", alternate = {"mensaje"})
    private String mensaje;

    @SerializedName(value = "priority", alternate = {"prioridad"})
    private String prioridad;

    // Prioridad, estado y agente asignado
    @SerializedName(value = "status", alternate = {"estado"})
    private String estado;

    @SerializedName(value = "category", alternate = {"categoria"})
    private String categoria;

    @SerializedName(value = "assignedTo", alternate = {"asignadoA"})
    private Integer asignadoA;

    @SerializedName(value = "createdAt", alternate = {"fechaCreacion"})
    private String fechaCreacion;

    @SerializedName(value = "updatedAt", alternate = {"fechaModificacion"})
    private String fechaModificacion;

    @SerializedName(value = "resolvedAt", alternate = {"fechaResolucion"})
    private String fechaResolucion;

    // Constructor por defecto.
    public TicketSoporte() {}

    // Accesores
    public int getId() { return id; }

    public void setId(int id) { this.id = id; }

    public Integer getIdCliente() { return idCliente; }

    public void setIdCliente(Integer idCliente) { this.idCliente = idCliente; }

    public String getNombreCliente() { return nombreCliente; }

    public void setNombreCliente(String nombreCliente) { this.nombreCliente = nombreCliente; }

    public String getCorreoCliente() { return correoCliente; }

    public void setCorreoCliente(String correoCliente) { this.correoCliente = correoCliente; }

    public Integer getIdPedido() { return idPedido; }

    public void setIdPedido(Integer idPedido) { this.idPedido = idPedido; }

    public String getAsunto() { return asunto; }

    public void setAsunto(String asunto) { this.asunto = asunto; }

    // Retorna descripcion con fallback al alias mensaje.
    public String getDescripcion() {
        return (descripcion != null && !descripcion.isBlank()) ? descripcion : mensaje;
    }

    // Asigna descripcion sincronizando alias mensaje.
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
        this.mensaje = descripcion;
    }

    // Retorna mensaje sincronizado con descripcion.
    public String getMensaje() {
        return (mensaje != null && !mensaje.isBlank()) ? mensaje : descripcion;
    }

    // Asigna mensaje sincronizando alias descripcion.
    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
        if (this.descripcion == null || this.descripcion.isBlank()) {
            this.descripcion = mensaje;
        }
    }

    public String getPrioridad() { return prioridad; }

    public void setPrioridad(String prioridad) { this.prioridad = prioridad; }

    public String getEstado() { return estado; }

    public void setEstado(String estado) { this.estado = estado; }

    public String getCategoria() { return categoria; }

    public void setCategoria(String categoria) { this.categoria = categoria; }

    public Integer getAsignadoA() { return asignadoA; }

    public void setAsignadoA(Integer asignadoA) { this.asignadoA = asignadoA; }

    public String getFechaCreacion() { return fechaCreacion; }

    public void setFechaCreacion(String fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    public String getFechaModificacion() { return fechaModificacion; }

    public void setFechaModificacion(String fechaModificacion) { this.fechaModificacion = fechaModificacion; }

    public String getFechaResolucion() { return fechaResolucion; }

    public void setFechaResolucion(String fechaResolucion) { this.fechaResolucion = fechaResolucion; }
}
