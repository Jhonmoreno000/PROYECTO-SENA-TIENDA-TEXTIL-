package dominio.modelos;

import com.google.gson.annotations.SerializedName;

// Modelo de dominio que representa una diapositiva del carrusel principal de inicio.
public class DiapositivaCarrusel {

    // Atributos
    @SerializedName(value = "id", alternate = {"idDiapositiva"})
    private int id;

    @SerializedName(value = "title", alternate = {"titulo"})
    private String titulo;

    @SerializedName(value = "subtitle", alternate = {"subtitulo"})
    private String subtitulo;

    @SerializedName(value = "image", alternate = {"imagen", "urlImagen"})
    private String imagen;

    @SerializedName(value = "cta", alternate = {"textoBoton"})
    private String textoBoton;

    @SerializedName(value = "sectionKey", alternate = {"claveSeccion"})
    private String claveSeccion;

    @SerializedName(value = "active", alternate = {"activo"})
    private boolean activo;

    @SerializedName(value = "sortOrder", alternate = {"orden"})
    private int orden;

    // Constructor por defecto.
    public DiapositivaCarrusel() {}

    // Construye una diapositiva con sus atributos principales.
    public DiapositivaCarrusel(String titulo, String subtitulo, String imagen, String textoBoton, String claveSeccion, boolean activo, int orden) {
        this.titulo = titulo;
        this.subtitulo = subtitulo;
        this.imagen = imagen;
        this.textoBoton = textoBoton;
        this.claveSeccion = claveSeccion;
        this.activo = activo;
        this.orden = orden;
    }

    // Accesores
    public int getId() { return id; }

    public void setId(int id) { this.id = id; }

    public String getTitulo() { return titulo; }

    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getSubtitulo() { return subtitulo; }

    public void setSubtitulo(String subtitulo) { this.subtitulo = subtitulo; }

    public String getImagen() { return imagen; }

    public void setImagen(String imagen) { this.imagen = imagen; }

    public String getTextoBoton() { return textoBoton; }

    public void setTextoBoton(String textoBoton) { this.textoBoton = textoBoton; }

    public String getClaveSeccion() { return claveSeccion; }

    public void setClaveSeccion(String claveSeccion) { this.claveSeccion = claveSeccion; }

    public boolean isActivo() { return activo; }

    public void setActivo(boolean activo) { this.activo = activo; }

    public int getOrden() { return orden; }

    public void setOrden(int orden) { this.orden = orden; }
}

