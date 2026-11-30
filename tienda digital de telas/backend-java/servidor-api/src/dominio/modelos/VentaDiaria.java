package dominio.modelos;

import com.google.gson.annotations.SerializedName;

// Modelo de dominio que representa el consolidado de ventas acumuladas por día.
public class VentaDiaria {

    // Atributos
    @SerializedName(value = "id", alternate = {"idVentaDiaria"})
    private int id;

    @SerializedName(value = "saleDate", alternate = {"fechaVenta", "fecha", "date"})
    private String fechaVenta;

    @SerializedName(value = "totalSales", alternate = {"totalVentas", "ventasTotales"})
    private double totalVentas;

    @SerializedName(value = "totalOrders", alternate = {"totalPedidos", "pedidosTotales"})
    private int totalPedidos;

    @SerializedName(value = "createdAt", alternate = {"fechaCreacion"})
    private String fechaCreacion;

    // Constructor por defecto.
    public VentaDiaria() {}

    // Accesores
    public int getId() { return id; }

    public void setId(int id) { this.id = id; }

    public String getFechaVenta() { return fechaVenta; }

    public void setFechaVenta(String fechaVenta) { this.fechaVenta = fechaVenta; }

    public double getTotalVentas() { return totalVentas; }

    public void setTotalVentas(double totalVentas) { this.totalVentas = totalVentas; }

    public int getTotalPedidos() { return totalPedidos; }

    public void setTotalPedidos(int totalPedidos) { this.totalPedidos = totalPedidos; }

    public String getFechaCreacion() { return fechaCreacion; }

    public void setFechaCreacion(String fechaCreacion) { this.fechaCreacion = fechaCreacion; }
}
