package dominio.modelos;

import com.google.gson.annotations.SerializedName;

// Modelo de dominio de ventas por region (tabla ventas_region).
public class VentaRegion {

    // Atributos
    @SerializedName(value = "id", alternate = {"idVentaRegion"})
    private int id;

    @SerializedName(value = "department", alternate = {"departamento", "region"})
    private String departamento;

    @SerializedName(value = "sales", alternate = {"ventas", "totalVentas", "ventasTotales"})
    private double ventas;

    @SerializedName(value = "orders", alternate = {"pedidos", "cantidadPedidos", "pedidosTotales"})
    private int pedidos;

    @SerializedName(value = "percentage", alternate = {"porcentaje"})
    private double porcentaje;

    @SerializedName(value = "capital", alternate = {"ciudadPrincipal"})
    private String capital;

    // Constructor por defecto.
    public VentaRegion() {}

    // Accesores
    public int getId() { return id; }

    public void setId(int id) { this.id = id; }

    public String getDepartamento() { return departamento; }

    public void setDepartamento(String departamento) { this.departamento = departamento; }

    public double getVentas() { return ventas; }

    public void setVentas(double ventas) { this.ventas = ventas; }

    public int getPedidos() { return pedidos; }

    public void setPedidos(int pedidos) { this.pedidos = pedidos; }

    public double getPorcentaje() { return porcentaje; }

    public void setPorcentaje(double porcentaje) { this.porcentaje = porcentaje; }

    public String getCapital() { return capital; }

    public void setCapital(String capital) { this.capital = capital; }
}
