package dominio.modelos;

import com.google.gson.annotations.SerializedName;

// Modelo de dominio que representa el banner global informativo o promocional de la tienda.
public class BannerGlobal {

    // Atributos
    @SerializedName(value = "id", alternate = {"idBanner"})
    private int id;

    @SerializedName(value = "enabled", alternate = {"habilitado", "activo", "active"})
    private boolean habilitado;

    @SerializedName(value = "message", alternate = {"mensaje"})
    private String mensaje;

    @SerializedName(value = "bannerType", alternate = {"tipoBanner"})
    private String tipoBanner;

    @SerializedName(value = "updatedAt", alternate = {"fechaActualizacion"})
    private String fechaActualizacion;

    // Constructor por defecto.
    public BannerGlobal() {}

    // Accesores
    public int getId() { return id; }

    public void setId(int id) { this.id = id; }

    public boolean isHabilitado() { return habilitado; }

    public void setHabilitado(boolean habilitado) { this.habilitado = habilitado; }

    public String getMensaje() { return mensaje; }

    public void setMensaje(String mensaje) { this.mensaje = mensaje; }

    public String getTipoBanner() { return tipoBanner; }

    public void setTipoBanner(String tipoBanner) { this.tipoBanner = tipoBanner; }

    public String getFechaActualizacion() { return fechaActualizacion; }

    public void setFechaActualizacion(String fechaActualizacion) { this.fechaActualizacion = fechaActualizacion; }
}
