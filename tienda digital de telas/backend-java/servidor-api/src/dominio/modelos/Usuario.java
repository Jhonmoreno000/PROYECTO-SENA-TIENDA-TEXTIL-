package dominio.modelos;

import com.google.gson.annotations.SerializedName;

// Modelo de dominio de usuario (tabla usuarios).
public class Usuario {

    // Identidad, credenciales y rol
    @SerializedName(value = "id", alternate = {"idUsuario"})
    private int id;

    @SerializedName(value = "name", alternate = {"nombre"})
    private String nombre;

    @SerializedName(value = "email", alternate = {"correo"})
    private String correo;

    @SerializedName(value = "phone", alternate = {"telefono"})
    private String telefono;

    @SerializedName(value = "role", alternate = {"rol"})
    private String rol;

    @SerializedName(value = "active", alternate = {"activo"})
    private boolean activo;

    @SerializedName(value = "suspended", alternate = {"suspendido"})
    private boolean suspendido;

    @SerializedName(value = "suspensionReason", alternate = {"motivoSuspension"})
    private String motivoSuspension;

    @SerializedName(value = "commissionRate", alternate = {"porcentajeComision", "tasaComision"})
    private Double porcentajeComision;

    // Auditoria, estado de cuenta y comision marketplace
    @SerializedName(value = "registeredAt", alternate = {"fechaRegistro", "registradoEn"})
    private String fechaRegistro;

    @SerializedName(value = "lastLogin", alternate = {"ultimoAcceso"})
    private String ultimoAcceso;

    @SerializedName(value = "status", alternate = {"estado"})
    private String estado;

    // Constructor por defecto.
    public Usuario() {}

    // Construye un usuario inicializando sus propiedades principales.
    public Usuario(int id, String nombre, String correo, String rol, boolean activo, boolean suspendido,
                   String motivoSuspension, Double porcentajeComision, String fechaRegistro, String ultimoAcceso, String estado) {
        this.id = id;
        this.nombre = nombre;
        this.correo = correo;
        this.rol = rol;
        this.activo = activo;
        this.suspendido = suspendido;
        this.motivoSuspension = motivoSuspension;
        this.porcentajeComision = porcentajeComision;
        this.fechaRegistro = fechaRegistro;
        this.ultimoAcceso = ultimoAcceso;
        this.estado = estado;
    }

    // Accesores
    public int getId() { return id; }

    public void setId(int id) { this.id = id; }

    public String getNombre() { return nombre; }

    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getCorreo() { return correo; }

    public void setCorreo(String correo) { this.correo = correo; }

    public String getTelefono() { return telefono; }

    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getRol() { return rol; }

    public void setRol(String rol) { this.rol = rol; }

    public boolean isActivo() { return activo; }

    public void setActivo(boolean activo) { this.activo = activo; }

    public boolean isSuspendido() { return suspendido; }

    public void setSuspendido(boolean suspendido) { this.suspendido = suspendido; }

    public String getMotivoSuspension() { return motivoSuspension; }

    public void setMotivoSuspension(String motivoSuspension) { this.motivoSuspension = motivoSuspension; }

    public Double getPorcentajeComision() { return porcentajeComision; }

    public void setPorcentajeComision(Double porcentajeComision) { this.porcentajeComision = porcentajeComision; }

    public String getFechaRegistro() { return fechaRegistro; }

    public void setFechaRegistro(String fechaRegistro) { this.fechaRegistro = fechaRegistro; }

    public String getUltimoAcceso() { return ultimoAcceso; }

    public void setUltimoAcceso(String ultimoAcceso) { this.ultimoAcceso = ultimoAcceso; }

    public String getEstado() { return estado; }

    public void setEstado(String estado) { this.estado = estado; }
}
