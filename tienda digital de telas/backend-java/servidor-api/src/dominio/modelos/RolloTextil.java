package dominio.modelos;

import com.google.gson.annotations.SerializedName;

// Modelo de dominio que representa una unidad física de rollo de tela en bodega.
public class RolloTextil {

    // Atributos
    @SerializedName(value = "id", alternate = {"idRollo"})
    private int id;

    @SerializedName(value = "productId", alternate = {"productoId", "idProducto"})
    private int productoId;

    @SerializedName(value = "productName", alternate = {"nombreProducto", "fabricType"})
    private String nombreProducto;

    @SerializedName(value = "rollCode", alternate = {"codigoRollo"})
    private String codigoRollo;

    @SerializedName(value = "initialMeters", alternate = {"metrajeInicial"})
    private double metrajeInicial;

    @SerializedName(value = "remainingMeters", alternate = {"metrajeRemanente"})
    private double metrajeRemanente;

    @SerializedName(value = "dyeLot", alternate = {"loteTintoreria"})
    private String loteTintoreria;

    @SerializedName(value = "status", alternate = {"estado"})
    private String estado;

    @SerializedName(value = "warehouseLocation", alternate = {"ubicacionBodega"})
    private String ubicacionBodega;

    // Constructor por defecto.
    public RolloTextil() {}

    // Construye una instancia de rollo textil con sus datos operativos principales.
    public RolloTextil(int id, int productoId, String codigoRollo, double metrajeInicial, double metrajeRemanente, String loteTintoreria, String estado) {
        this.id = id;
        this.productoId = productoId;
        this.codigoRollo = codigoRollo;
        this.metrajeInicial = metrajeInicial;
        this.metrajeRemanente = metrajeRemanente;
        this.loteTintoreria = loteTintoreria;
        this.estado = estado;
    }

    // Accesores
    public int getId() { return id; }

    public void setId(int id) { this.id = id; }

    public int getProductoId() { return productoId; }

    public void setProductoId(int productoId) { this.productoId = productoId; }

    public int getIdProducto() { return productoId; }

    public void setIdProducto(int idProducto) { this.productoId = idProducto; }

    public String getNombreProducto() { return nombreProducto; }

    public void setNombreProducto(String nombreProducto) { this.nombreProducto = nombreProducto; }

    public String getCodigoRollo() { return codigoRollo; }

    public void setCodigoRollo(String codigoRollo) { this.codigoRollo = codigoRollo; }

    public double getMetrajeInicial() { return metrajeInicial; }

    public void setMetrajeInicial(double metrajeInicial) { this.metrajeInicial = metrajeInicial; }

    public double getMetrajeRemanente() { return metrajeRemanente; }

    public void setMetrajeRemanente(double metrajeRemanente) { this.metrajeRemanente = metrajeRemanente; }

    public String getLoteTintoreria() { return loteTintoreria; }

    public void setLoteTintoreria(String loteTintoreria) { this.loteTintoreria = loteTintoreria; }

    public String getEstado() { return estado; }

    public void setEstado(String estado) { this.estado = estado; }

    public String getUbicacionBodega() { return ubicacionBodega; }

    public void setUbicacionBodega(String ubicacionBodega) { this.ubicacionBodega = ubicacionBodega; }
}
