package dominio.modelos;

import com.google.gson.annotations.SerializedName;

// Modelo de dominio que representa una reseña y calificación de un producto textil.
public class Resena {

    // Atributos
    @SerializedName(value = "id", alternate = {"idResena"})
    private int id;

    @SerializedName(value = "productId", alternate = {"idProducto"})
    private int idProducto;

    @SerializedName(value = "userId", alternate = {"idUsuario"})
    private int idUsuario;

    @SerializedName(value = "userName", alternate = {"nombreUsuario", "author"})
    private String nombreUsuario;

    @SerializedName(value = "rating", alternate = {"calificacion"})
    private int calificacion;

    @SerializedName(value = "comment", alternate = {"comentario"})
    private String comentario;

    @SerializedName(value = "createdAt", alternate = {"fechaCreacion", "date"})
    private String fechaCreacion;

    // Constructor por defecto.
    public Resena() {}

    // Accesores
    public int getId() { return id; }

    public void setId(int id) { this.id = id; }

    public int getIdProducto() { return idProducto; }

    public void setIdProducto(int idProducto) { this.idProducto = idProducto; }

    public int getIdUsuario() { return idUsuario; }

    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }

    public String getNombreUsuario() { return nombreUsuario; }

    public void setNombreUsuario(String nombreUsuario) { this.nombreUsuario = nombreUsuario; }

    public int getCalificacion() { return calificacion; }

    public void setCalificacion(int calificacion) { this.calificacion = calificacion; }

    public String getComentario() { return comentario; }

    public void setComentario(String comentario) { this.comentario = comentario; }

    public String getFechaCreacion() { return fechaCreacion; }

    public void setFechaCreacion(String fechaCreacion) { this.fechaCreacion = fechaCreacion; }
}

