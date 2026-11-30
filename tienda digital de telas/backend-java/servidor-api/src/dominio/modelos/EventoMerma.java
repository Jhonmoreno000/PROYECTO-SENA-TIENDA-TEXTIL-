package dominio.modelos;

import com.google.gson.annotations.SerializedName;

// Modelo de dominio que representa un evento de merma o desperdicio textil en bodega.
public class EventoMerma {

    // Referencias de merma, lote y responsable
    @SerializedName(value = "id", alternate = {"idMerma"})
    private int id;

    @SerializedName(value = "productId", alternate = {"idProducto", "productoId"})
    private Integer idProducto;

    @SerializedName(value = "batchId", alternate = {"idLote"})
    private String idLote;

    @SerializedName(value = "meters", alternate = {"metros", "metersLost", "metrosPerdidos"})
    private double metros;

    @SerializedName(value = "reason", alternate = {"motivo"})
    private String motivo;

    @SerializedName(value = "description", alternate = {"descripcion"})
    private String descripcion;

    @SerializedName(value = "costImpact", alternate = {"impactoCosto"})
    private Double impactoCosto;

    @SerializedName(value = "responsible", alternate = {"responsable"})
    private String responsable;

    @SerializedName(value = "eventDate", alternate = {"fechaEvento"})
    private String fechaEvento;

    @SerializedName(value = "createdAt", alternate = {"fechaCreacion"})
    private String fechaCreacion;

    @SerializedName(value = "userId", alternate = {"idUsuario"})
    private int idUsuario;

    @SerializedName(value = "sellerId", alternate = {"idVendedor", "vendedorId"})
    private Integer idVendedor;

    @SerializedName(value = "sellerName", alternate = {"nombreVendedor"})
    private String nombreVendedor;

    @SerializedName(value = "storeName", alternate = {"nombreTienda"})
    private String nombreTienda;

    @SerializedName(value = "sellerEmail", alternate = {"correoVendedor"})
    private String correoVendedor;

    @SerializedName(value = "productName", alternate = {"nombreProducto"})
    private String nombreProducto;

    // Constructor por defecto.
    public EventoMerma() {}

    // Accesores
    public int getId() { return id; }

    public void setId(int id) { this.id = id; }

    public Integer getIdProducto() { return idProducto; }

    public void setIdProducto(Integer idProducto) { this.idProducto = idProducto; }

    public Integer getProductoId() { return idProducto; }

    public void setProductoId(Integer productoId) { this.idProducto = productoId; }

    public String getIdLote() { return idLote; }

    public void setIdLote(String idLote) { this.idLote = idLote; }

    public double getMetros() { return metros; }

    public void setMetros(double metros) { this.metros = metros; }

    public String getMotivo() { return motivo; }

    public void setMotivo(String motivo) { this.motivo = motivo; }

    public String getDescripcion() { return descripcion; }

    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public Double getImpactoCosto() { return impactoCosto; }

    public void setImpactoCosto(Double impactoCosto) { this.impactoCosto = impactoCosto; }

    public String getResponsable() { return responsable; }

    public void setResponsable(String responsable) { this.responsable = responsable; }

    public String getFechaEvento() { return fechaEvento; }

    public void setFechaEvento(String fechaEvento) { this.fechaEvento = fechaEvento; }

    public String getFechaCreacion() { return fechaCreacion; }

    public void setFechaCreacion(String fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    public int getIdUsuario() { return idUsuario; }

    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }

    public Integer getIdVendedor() { return idVendedor; }
    public void setIdVendedor(Integer idVendedor) { this.idVendedor = idVendedor; }

    public String getNombreVendedor() { return nombreVendedor; }
    public void setNombreVendedor(String nombreVendedor) { this.nombreVendedor = nombreVendedor; }

    public String getNombreTienda() { return nombreTienda; }
    public void setNombreTienda(String nombreTienda) { this.nombreTienda = nombreTienda; }

    public String getCorreoVendedor() { return correoVendedor; }
    public void setCorreoVendedor(String correoVendedor) { this.correoVendedor = correoVendedor; }

    public String getNombreProducto() { return nombreProducto; }
    public void setNombreProducto(String nombreProducto) { this.nombreProducto = nombreProducto; }
}
