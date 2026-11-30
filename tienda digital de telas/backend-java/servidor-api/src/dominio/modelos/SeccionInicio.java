package dominio.modelos;

import com.google.gson.annotations.SerializedName;

// Modelo de dominio que representa una sección configurable de la página de inicio.
public class SeccionInicio {

    // Atributos
    @SerializedName(value = "key", alternate = {"clave"})
    private String clave;

    @SerializedName(value = "title", alternate = {"titulo"})
    private String titulo;

    @SerializedName(value = "subtitle", alternate = {"subtitulo"})
    private String subtitulo;

    @SerializedName(value = "active", alternate = {"activo", "activa"})
    private boolean activa;

    @SerializedName(value = "sortOrder", alternate = {"orden"})
    private int orden;

    // Constructor por defecto.
    public SeccionInicio() {}

    // Construye una sección de inicio con todos sus atributos.
    public SeccionInicio(String clave, String titulo, String subtitulo, boolean activa, int orden) {
        this.clave = clave;
        this.titulo = titulo;
        this.subtitulo = subtitulo;
        this.activa = activa;
        this.orden = orden;
    }

    // Accesores
    public String getClave() { return clave; }

    public void setClave(String clave) { this.clave = clave; }

    public String getTitulo() { return titulo; }

    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getSubtitulo() { return subtitulo; }

    public void setSubtitulo(String subtitulo) { this.subtitulo = subtitulo; }

    public boolean isActiva() { return activa; }

    public void setActiva(boolean activa) { this.activa = activa; }

    public int getOrden() { return orden; }

    public void setOrden(int orden) { this.orden = orden; }
}

