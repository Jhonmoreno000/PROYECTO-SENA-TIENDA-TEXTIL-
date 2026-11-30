package dominio.modelos;

import com.google.gson.annotations.SerializedName;

// Modelo de dominio que representa un artículo dentro del carrito de compras de un usuario.
public class ItemCarrito {

    // Atributos
    @SerializedName(value = "id", alternate = {"idItem"})
    private int id;

    @SerializedName(value = "userId", alternate = {"idUsuario"})
    private int idUsuario;

    @SerializedName(value = "productId", alternate = {"idProducto"})
    private int idProducto;

    @SerializedName(value = "quantity", alternate = {"cantidad", "meters"})
    private double cantidad;

    @SerializedName(value = "addedAt", alternate = {"fechaAgregado"})
    private String fechaAgregado;

    @SerializedName(value = "updatedAt", alternate = {"fechaModificacion"})
    private String fechaModificacion;

    @SerializedName(value = "productName", alternate = {"nombreProducto", "name"})
    private String nombreProducto;

    @SerializedName(value = "productPrice", alternate = {"precioProducto", "price"})
    private double precioProducto;

    @SerializedName(value = "productImage", alternate = {"imagenProducto", "image"})
    private String imagenProducto;

    // Constructor por defecto.
    public ItemCarrito() {}

    // Accesores
    public int getId() { return id; }

    public void setId(int id) { this.id = id; }

    public int getIdUsuario() { return idUsuario; }

    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }

    public int getIdProducto() { return idProducto; }

    public void setIdProducto(int idProducto) { this.idProducto = idProducto; }

    public double getCantidad() { return cantidad; }

    public void setCantidad(double cantidad) { this.cantidad = cantidad; }

    public String getFechaAgregado() { return fechaAgregado; }

    public void setFechaAgregado(String fechaAgregado) { this.fechaAgregado = fechaAgregado; }

    public String getFechaModificacion() { return fechaModificacion; }

    public void setFechaModificacion(String fechaModificacion) { this.fechaModificacion = fechaModificacion; }

    public String getNombreProducto() { return nombreProducto; }

    public void setNombreProducto(String nombreProducto) { this.nombreProducto = nombreProducto; }

    public double getPrecioProducto() { return precioProducto; }

    public void setPrecioProducto(double precioProducto) { this.precioProducto = precioProducto; }

    public String getImagenProducto() { return imagenProducto; }

    public void setImagenProducto(String imagenProducto) { this.imagenProducto = imagenProducto; }
}
