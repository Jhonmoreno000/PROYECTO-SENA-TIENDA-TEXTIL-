package dominio.modelos;

import com.google.gson.annotations.SerializedName;

// Modelo de dominio que representa un lote de inventario de tela recibido en almacén.
public class LoteInventario {

    // Atributos
    @SerializedName(value = "id", alternate = {"idLote"})
    private String id;

    @SerializedName(value = "productId", alternate = {"idProducto", "productoId"})
    private Integer idProducto;

    @SerializedName(value = "batchNumber", alternate = {"numeroLote", "dyeLot", "batchCode"})
    private String numeroLote;

    @SerializedName(value = "fabricType", alternate = {"tipoTela"})
    private String tipoTela;

    @SerializedName(value = "supplier", alternate = {"proveedor"})
    private String proveedor;

    @SerializedName(value = "initialMeters", alternate = {"metrosIniciales", "metrosRecibidos"})
    private double metrosIniciales;

    @SerializedName(value = "currentMeters", alternate = {"metrosActuales"})
    private double metrosActuales;

    @SerializedName(value = "costPerMeter", alternate = {"costoPorMetro", "unitCost"})
    private Double costoPorMetro;

    @SerializedName(value = "status", alternate = {"estado"})
    private String estado;

    @SerializedName(value = "notes", alternate = {"notas"})
    private String notas;

    @SerializedName(value = "createdAt", alternate = {"fechaCreacion", "fechaRecepcion"})
    private String fechaCreacion;

    @SerializedName(value = "lastUpdate", alternate = {"ultimaActualizacion"})
    private String ultimaActualizacion;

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
    public LoteInventario() {}

    // Accesores
    public String getId() { return id; }

    public void setId(String id) { this.id = id; }

    public Integer getIdProducto() { return idProducto; }

    public void setIdProducto(Integer idProducto) { this.idProducto = idProducto; }

    public String getNumeroLote() { return numeroLote; }

    public void setNumeroLote(String numeroLote) { this.numeroLote = numeroLote; }

    public String getTipoTela() { return tipoTela; }

    public void setTipoTela(String tipoTela) { this.tipoTela = tipoTela; }

    public String getProveedor() { return proveedor; }

    public void setProveedor(String proveedor) { this.proveedor = proveedor; }

    public double getMetrosIniciales() { return metrosIniciales; }

    public void setMetrosIniciales(double metrosIniciales) { this.metrosIniciales = metrosIniciales; }

    public double getMetrosActuales() { return metrosActuales; }

    public void setMetrosActuales(double metrosActuales) { this.metrosActuales = metrosActuales; }

    public Double getCostoPorMetro() { return costoPorMetro; }

    public void setCostoPorMetro(Double costoPorMetro) { this.costoPorMetro = costoPorMetro; }

    public String getEstado() { return estado; }

    public void setEstado(String estado) { this.estado = estado; }

    public String getNotas() { return notas; }

    public void setNotas(String notas) { this.notas = notas; }

    public String getFechaCreacion() { return fechaCreacion; }

    public void setFechaCreacion(String fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    public String getUltimaActualizacion() { return ultimaActualizacion; }

    public void setUltimaActualizacion(String ultimaActualizacion) { this.ultimaActualizacion = ultimaActualizacion; }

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
