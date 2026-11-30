package dominio.modelos;

import com.google.gson.annotations.SerializedName;

// Modelo de dominio que representa un reporte de error o novedad operativa del sistema.
public class ReporteError {

    // Identificacion, modulo y severidad del reporte
    @SerializedName(value = "id", alternate = {"idReporte"})
    private int id;

    @SerializedName(value = "sellerId", alternate = {"idVendedor", "userId", "idUsuario"})
    private Integer idVendedor;

    @SerializedName(value = "sellerName", alternate = {"nombreVendedor"})
    private String nombreVendedor;

    @SerializedName(value = "user", alternate = {"usuario"})
    private String usuario;

    @SerializedName(value = "email", alternate = {"correo", "correoReportante"})
    private String correo;

    @SerializedName(value = "productId", alternate = {"idProducto", "productoId"})
    private Integer idProducto;

    @SerializedName(value = "productName", alternate = {"nombreProducto"})
    private String nombreProducto;

    @SerializedName(value = "area", alternate = {"modulo"})
    private String area;

    @SerializedName(value = "title", alternate = {"titulo"})
    private String titulo;

    @SerializedName(value = "description", alternate = {"descripcion"})
    private String descripcion;

    @SerializedName(value = "steps", alternate = {"pasos"})
    private String pasos;

    // Flujo de asignacion y timestamps
    @SerializedName(value = "status", alternate = {"estado"})
    private String estado;

    @SerializedName(value = "priority", alternate = {"prioridad"})
    private String prioridad;

    @SerializedName(value = "severity", alternate = {"severidad"})
    private String severidad;

    @SerializedName(value = "assignedTo", alternate = {"asignadoA"})
    private Integer asignadoA;

    @SerializedName(value = "reportedAt", alternate = {"fechaReporte"})
    private String fechaReporte;

    @SerializedName(value = "date", alternate = {"fecha"})
    private String fecha;

    @SerializedName(value = "createdAt")
    private String createdAt;

    @SerializedName(value = "resolvedAt", alternate = {"fechaResolucion"})
    private String fechaResolucion;

    // Constructor por defecto.
    public ReporteError() {}

    // Accesores
    public int getId() { return id; }

    public void setId(int id) { this.id = id; }

    public Integer getIdVendedor() { return idVendedor; }

    public void setIdVendedor(Integer idVendedor) { this.idVendedor = idVendedor; }

    // Obtiene el nombre del vendedor o usuario reportante.
    public String getNombreVendedor() {
        return (nombreVendedor != null && !nombreVendedor.isBlank()) ? nombreVendedor : usuario;
    }

    // Establece el nombre del vendedor y sincroniza el alias user.
    public void setNombreVendedor(String nombreVendedor) {
        this.nombreVendedor = nombreVendedor;
        this.usuario = nombreVendedor;
    }

    // Obtiene el alias de usuario reportante.
    public String getUsuario() {
        return (usuario != null && !usuario.isBlank()) ? usuario : nombreVendedor;
    }

    // Establece el alias de usuario reportante y sincroniza nombreVendedor.
    public void setUsuario(String usuario) {
        this.usuario = usuario;
        if (this.nombreVendedor == null || this.nombreVendedor.isBlank()) {
            this.nombreVendedor = usuario;
        }
    }

    public String getCorreo() { return correo; }

    public void setCorreo(String correo) { this.correo = correo; }

    public Integer getIdProducto() { return idProducto; }

    public void setIdProducto(Integer idProducto) { this.idProducto = idProducto; }

    public String getNombreProducto() { return nombreProducto; }

    public void setNombreProducto(String nombreProducto) { this.nombreProducto = nombreProducto; }

    public String getArea() { return (area != null && !area.isBlank()) ? area : titulo; }

    // Establece el área o módulo del reporte.
    public void setArea(String area) {
        this.area = area;
        if (this.titulo == null) this.titulo = area;
    }

    public String getTitulo() { return (titulo != null && !titulo.isBlank()) ? titulo : area; }

    // Establece el título del reporte.
    public void setTitulo(String titulo) {
        this.titulo = titulo;
        if (this.area == null) this.area = titulo;
    }

    public String getDescripcion() { return descripcion; }

    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public String getPasos() { return pasos; }

    public void setPasos(String pasos) { this.pasos = pasos; }

    public String getEstado() { return estado; }

    public void setEstado(String estado) { this.estado = estado; }

    // Obtiene la prioridad del reporte.
    public String getPrioridad() { return prioridad != null ? prioridad : (severidad != null ? severidad : "low"); }

    // Establece la prioridad del reporte.
    public void setPrioridad(String prioridad) {
        this.prioridad = prioridad;
        if (this.severidad == null) this.severidad = prioridad;
    }

    // Obtiene la severidad del reporte.
    public String getSeveridad() { return severidad != null ? severidad : (prioridad != null ? prioridad : "low"); }

    // Establece la severidad del reporte.
    public void setSeveridad(String severidad) {
        this.severidad = severidad;
        if (this.prioridad == null) this.prioridad = severidad;
    }

    public Integer getAsignadoA() { return asignadoA; }

    public void setAsignadoA(Integer asignadoA) { this.asignadoA = asignadoA; }

    // Obtiene la fecha de creación del reporte.
    public String getFechaReporte() {
        if (fechaReporte != null) return fechaReporte;
        return fecha != null ? fecha : createdAt;
    }

    // Establece la fecha del reporte y sincroniza los alias date y createdAt.
    public void setFechaReporte(String fechaReporte) {
        this.fechaReporte = fechaReporte;
        this.fecha = fechaReporte;
        this.createdAt = fechaReporte;
    }

    public String getFechaResolucion() { return fechaResolucion; }

    public void setFechaResolucion(String fechaResolucion) { this.fechaResolucion = fechaResolucion; }
}
