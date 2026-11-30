package dominio.modelos;

import com.google.gson.annotations.SerializedName;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

// Modelo de dominio de pedido y sub-pedidos multi-vendedor (tabla pedidos).
public class Pedido {

    // Identificacion y datos del cliente
    @SerializedName(value = "id", alternate = {"idPedido"})
    private int id;

    @SerializedName(value = "clientId", alternate = {"idCliente", "idUsuario"})
    private int idCliente;

    @SerializedName(value = "sellerId", alternate = {"idVendedor"})
    private int idVendedor;

    @SerializedName(value = "client", alternate = {"nombreCliente", "clientName"})
    private String nombreCliente;

    @SerializedName(value = "clientEmail", alternate = {"correoCliente"})
    private String correoCliente;

    @SerializedName(value = "clientPhone", alternate = {"telefonoCliente"})
    private String telefonoCliente;

    // Montos, envio, impuestos y comisiones
    @SerializedName(value = "total", alternate = {"montoTotal"})
    private double total;

    @SerializedName(value = "subtotal")
    private double subtotal;

    @SerializedName(value = "shippingCost", alternate = {"costoEnvio"})
    private double costoEnvio;

    @SerializedName(value = "tax", alternate = {"impuestos", "montoImpuesto"})
    private double impuestos;

    @SerializedName(value = "discountAmount", alternate = {"descuento", "montoDescuento"})
    private double descuento;

    @SerializedName(value = "couponCode", alternate = {"codigoCupon"})
    private String codigoCupon;

    // Estado logistico, pago y envio
    @SerializedName(value = "status", alternate = {"estado"})
    private String estado;

    @SerializedName(value = "paymentMethod", alternate = {"metodoPago"})
    private String metodoPago;

    @SerializedName(value = "paymentStatus", alternate = {"estadoPago"})
    private String estadoPago;

    @SerializedName(value = "shippingAddress", alternate = {"direccionEnvio"})
    private String direccionEnvio;

    @SerializedName(value = "shippingCity", alternate = {"ciudadEnvio"})
    private String ciudadEnvio;

    @SerializedName(value = "shippingDepartment", alternate = {"departamentoEnvio"})
    private String departamentoEnvio;

    @SerializedName(value = "trackingNumber", alternate = {"numeroGuia"})
    private String numeroGuia;

    @SerializedName(value = "carrier", alternate = {"transportadora", "courier"})
    private String transportadora;

    @SerializedName(value = "checkoutGroup", alternate = {"grupoCheckout"})
    private String grupoCheckout;

    @SerializedName(value = "commissionRate", alternate = {"porcentajeComision", "tasaComision"})
    private double porcentajeComision = 10.0;

    @SerializedName(value = "adminCommission", alternate = {"montoComisionAdmin"})
    private double montoComisionAdmin;

    @SerializedName(value = "sellerNetEarnings", alternate = {"gananciaNetaVendedor"})
    private double gananciaNetaVendedor;

    @SerializedName(value = "storeName", alternate = {"nombreTienda"})
    private String nombreTienda;

    // Notas, fecha y resumen de articulos
    @SerializedName(value = "notes", alternate = {"notas"})
    private String notas;

    @SerializedName(value = "date", alternate = {"fecha", "orderDate", "createdAt"})
    private String fecha;

    @SerializedName(value = "items", alternate = {"cantidadArticulos"})
    private int cantidadArticulos;

    @SerializedName(value = "totalMeters", alternate = {"metrosTotales"})
    private double totalMeters;

    // Colecciones de productos y lineas de detalle
    @SerializedName(value = "productIds", alternate = {"idsProductos"})
    private List<Integer> idsProductos;

    @SerializedName(value = "productNames", alternate = {"nombresProductos"})
    private List<String> productNames;

    @SerializedName(value = "lineItems", alternate = {"itemsDetalle"})
    private List<Map<String, Object>> lineItems;

    @SerializedName(value = "trackingEvents", alternate = {"eventosSeguimiento"})
    private List<Map<String, Object>> eventosSeguimiento;

    // Constructor por defecto.
    public Pedido() {
        this.idsProductos = new ArrayList<>();
        this.productNames = new ArrayList<>();
        this.lineItems = new ArrayList<>();
        this.eventosSeguimiento = new ArrayList<>();
    }

    // Accesores
    public int getId() { return id; }

    public void setId(int id) { this.id = id; }

    public int getIdCliente() { return idCliente; }

    public void setIdCliente(int idCliente) { this.idCliente = idCliente; }

    public int getIdVendedor() { return idVendedor; }

    public void setIdVendedor(int idVendedor) { this.idVendedor = idVendedor; }

    public String getNombreCliente() { return nombreCliente; }

    public void setNombreCliente(String nombreCliente) { this.nombreCliente = nombreCliente; }

    public String getCorreoCliente() { return correoCliente; }

    public void setCorreoCliente(String correoCliente) { this.correoCliente = correoCliente; }

    public String getTelefonoCliente() { return telefonoCliente; }

    public void setTelefonoCliente(String telefonoCliente) { this.telefonoCliente = telefonoCliente; }

    public double getTotal() { return total; }

    public void setTotal(double total) { this.total = total; }

    public double getSubtotal() { return subtotal; }

    public void setSubtotal(double subtotal) { this.subtotal = subtotal; }

    public double getCostoEnvio() { return costoEnvio; }

    public void setCostoEnvio(double costoEnvio) { this.costoEnvio = costoEnvio; }

    public double getImpuestos() { return impuestos; }

    public void setImpuestos(double impuestos) { this.impuestos = impuestos; }

    public double getDescuento() { return descuento; }

    public void setDescuento(double descuento) { this.descuento = descuento; }

    public String getCodigoCupon() { return codigoCupon; }

    public void setCodigoCupon(String codigoCupon) { this.codigoCupon = codigoCupon; }

    public String getEstado() { return estado; }

    public void setEstado(String estado) { this.estado = estado; }

    public String getMetodoPago() { return metodoPago; }

    public void setMetodoPago(String metodoPago) { this.metodoPago = metodoPago; }

    public String getEstadoPago() { return estadoPago; }

    public void setEstadoPago(String estadoPago) { this.estadoPago = estadoPago; }

    public String getDireccionEnvio() { return direccionEnvio; }

    public void setDireccionEnvio(String direccionEnvio) { this.direccionEnvio = direccionEnvio; }

    public String getCiudadEnvio() { return ciudadEnvio; }

    public void setCiudadEnvio(String ciudadEnvio) { this.ciudadEnvio = ciudadEnvio; }

    public String getDepartamentoEnvio() { return departamentoEnvio; }

    public void setDepartamentoEnvio(String departamentoEnvio) { this.departamentoEnvio = departamentoEnvio; }

    public String getNumeroGuia() { return numeroGuia; }

    public void setNumeroGuia(String numeroGuia) { this.numeroGuia = numeroGuia; }

    public String getNotas() { return notas; }

    public void setNotas(String notas) { this.notas = notas; }

    public String getFecha() { return fecha; }

    public void setFecha(String fecha) { this.fecha = fecha; }

    public int getCantidadArticulos() { return cantidadArticulos; }

    public void setCantidadArticulos(int cantidadArticulos) { this.cantidadArticulos = cantidadArticulos; }

    public double getTotalMeters() { return totalMeters; }

    public void setTotalMeters(double totalMeters) { this.totalMeters = totalMeters; }

    public List<Integer> getIdsProductos() { return idsProductos; }

    public void setIdsProductos(List<Integer> idsProductos) { this.idsProductos = idsProductos; }

    // Agrega ID de producto al pedido.
    public void agregarIdProducto(int idProducto) {
        if (!this.idsProductos.contains(idProducto)) {
            this.idsProductos.add(idProducto);
        }
    }

    public List<String> getProductNames() { return productNames; }

    public void setProductNames(List<String> productNames) { this.productNames = productNames; }

    // Agrega nombre de producto sin duplicados.
    public void agregarNombreProducto(String nombre) {
        if (nombre != null && !nombre.isBlank() && !this.productNames.contains(nombre)) {
            this.productNames.add(nombre);
        }
    }

    public List<Map<String, Object>> getLineItems() { return lineItems; }

    public void setLineItems(List<Map<String, Object>> lineItems) { this.lineItems = lineItems; }

    // Agrega una linea de detalle al pedido.
    public void agregarLineaDetalle(Map<String, Object> linea) {
        if (linea != null) {
            this.lineItems.add(linea);
        }
    }

    public String getGrupoCheckout() { return grupoCheckout; }
    public void setGrupoCheckout(String grupoCheckout) { this.grupoCheckout = grupoCheckout; }

    public double getPorcentajeComision() { return porcentajeComision; }
    public void setPorcentajeComision(double porcentajeComision) { this.porcentajeComision = porcentajeComision; }

    public double getMontoComisionAdmin() { return montoComisionAdmin; }
    public void setMontoComisionAdmin(double montoComisionAdmin) { this.montoComisionAdmin = montoComisionAdmin; }

    public double getGananciaNetaVendedor() { return gananciaNetaVendedor; }
    public void setGananciaNetaVendedor(double gananciaNetaVendedor) { this.gananciaNetaVendedor = gananciaNetaVendedor; }

    public String getNombreTienda() { return nombreTienda; }
    public void setNombreTienda(String nombreTienda) { this.nombreTienda = nombreTienda; }

    public String getTransportadora() { return transportadora; }
    public void setTransportadora(String transportadora) { this.transportadora = transportadora; }

    public List<Map<String, Object>> getEventosSeguimiento() { return eventosSeguimiento; }
    public void setEventosSeguimiento(List<Map<String, Object>> eventosSeguimiento) { this.eventosSeguimiento = eventosSeguimiento; }
}
