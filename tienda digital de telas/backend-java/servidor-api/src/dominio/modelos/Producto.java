package dominio.modelos;

import com.google.gson.annotations.SerializedName;
import java.util.ArrayList;
import java.util.List;

// Modelo de dominio de producto textil (tabla productos).
public class Producto {

    @SerializedName(value = "id", alternate = {"idProducto"})
    private String id;

    @SerializedName(value = "name", alternate = {"nombre"})
    private String nombre;

    @SerializedName(value = "category", alternate = {"categoria"})
    private String categoria;

    @SerializedName(value = "price", alternate = {"precio"})
    private double precio;

    // Atributos de vendedor, oferta y competitividad
    @SerializedName(value = "sellerId", alternate = {"idVendedor"})
    private int idVendedor;

    @SerializedName(value = "sellerName", alternate = {"nombreVendedor"})
    private String nombreVendedor;

    @SerializedName(value = "description", alternate = {"descripcion"})
    private String descripcion;

    @SerializedName(value = "material", alternate = {"composicion"})
    private String material;

    @SerializedName(value = "width", alternate = {"ancho"})
    private String ancho;

    @SerializedName(value = "weight", alternate = {"peso"})
    private String peso;

    @SerializedName(value = "care", alternate = {"cuidado", "cuidados", "instruccionesCuidado"})
    private String cuidado;

    @SerializedName(value = "stock", alternate = {"existencias"})
    private double existencias;

    // Banderas de visibilidad, moderacion y exclusividad
    @SerializedName(value = "featured", alternate = {"destacado"})
    private boolean destacado;

    @SerializedName(value = "active", alternate = {"activo"})
    private boolean activo = true;

    @SerializedName(value = "status", alternate = {"estadoModeracion", "moderationStatus"})
    private String estadoModeracion = "approved";

    @SerializedName(value = "rejectionReason", alternate = {"motivoRechazo"})
    private String motivoRechazo;

    @SerializedName(value = "isNewCollection", alternate = {"esNuevaColeccion"})
    private boolean esNuevaColeccion;

    @SerializedName(value = "isExclusive", alternate = {"esExclusivo"})
    private boolean esExclusivo;

    @SerializedName(value = "isOffer", alternate = {"esOferta", "isSale"})
    private boolean esOferta;

    /** Fecha de creación del producto en el catálogo (`String`). */
    @SerializedName(value = "createdAt", alternate = {"fechaCreacion"})
    private String fechaCreacion;

    @SerializedName(value = "images", alternate = {"imagenes"})
    private List<String> imagenes;

    // Constructor por defecto.
    public Producto() {
        this.imagenes = new ArrayList<>();
    }

    // Accesores
    public String getId() { return id; }

    public void setId(String id) { this.id = id; }

    public String getNombre() { return nombre; }

    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getCategoria() { return categoria; }

    public void setCategoria(String categoria) { this.categoria = categoria; }

    public double getPrecio() { return precio; }

    public void setPrecio(double precio) { this.precio = precio; }

    public int getIdVendedor() { return idVendedor; }

    public void setIdVendedor(int idVendedor) { this.idVendedor = idVendedor; }

    public String getNombreVendedor() { return nombreVendedor; }

    public void setNombreVendedor(String nombreVendedor) { this.nombreVendedor = nombreVendedor; }

    public String getDescripcion() { return descripcion; }

    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public String getMaterial() { return material; }

    public void setMaterial(String material) { this.material = material; }

    public String getAncho() { return ancho; }

    public void setAncho(String ancho) { this.ancho = ancho; }

    public String getPeso() { return peso; }

    public void setPeso(String peso) { this.peso = peso; }

    public String getCuidado() { return cuidado; }

    public void setCuidado(String cuidado) { this.cuidado = cuidado; }

    public double getExistencias() { return existencias; }

    public void setExistencias(double existencias) { this.existencias = existencias; }

    public void setExistencias(int existencias) { this.existencias = (double) existencias; }

    public double getStock() { return existencias; }

    public void setStock(double stock) { this.existencias = stock; }

    public boolean isDestacado() { return destacado; }

    public void setDestacado(boolean destacado) { this.destacado = destacado; }

    public boolean isActivo() { return activo; }

    public void setActivo(boolean activo) { this.activo = activo; }

    public String getEstadoModeracion() { return estadoModeracion; }

    public void setEstadoModeracion(String estadoModeracion) { this.estadoModeracion = estadoModeracion; }

    public String getMotivoRechazo() { return motivoRechazo; }

    public void setMotivoRechazo(String motivoRechazo) { this.motivoRechazo = motivoRechazo; }

    public boolean isEsNuevaColeccion() { return esNuevaColeccion; }

    public void setEsNuevaColeccion(boolean esNuevaColeccion) { this.esNuevaColeccion = esNuevaColeccion; }

    public boolean isEsExclusivo() { return esExclusivo; }

    public void setEsExclusivo(boolean esExclusivo) { this.esExclusivo = esExclusivo; }

    public boolean isEsOferta() { return esOferta; }

    public void setEsOferta(boolean esOferta) { this.esOferta = esOferta; }

    public String getFechaCreacion() { return fechaCreacion; }

    public void setFechaCreacion(String fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    public List<String> getImagenes() { return imagenes; }

    public void setImagenes(List<String> imagenes) { this.imagenes = imagenes; }
}
