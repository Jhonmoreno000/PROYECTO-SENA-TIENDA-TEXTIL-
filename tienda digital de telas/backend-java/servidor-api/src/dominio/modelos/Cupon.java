package dominio.modelos;

import com.google.gson.annotations.SerializedName;

// Modelo de dominio que representa un cupón de descuento aplicable a pedidos.
public class Cupon {

    // Atributos
    @SerializedName(value = "id", alternate = {"idCupon"})
    private int id;

    @SerializedName(value = "code", alternate = {"codigo"})
    private String codigo;

    @SerializedName(value = "discountType", alternate = {"tipoDescuento"})
    private String tipoDescuento;

    @SerializedName(value = "discountValue", alternate = {"valorDescuento"})
    private double valorDescuento;

    @SerializedName(value = "expiresAt", alternate = {"fechaExpiracion", "expiraEn"})
    private String fechaExpiracion;

    @SerializedName(value = "active", alternate = {"activo"})
    private boolean activo;

    @SerializedName(value = "usageCount", alternate = {"conteoUso", "vecesUsado", "conteoUsos"})
    private int conteoUso;

    @SerializedName(value = "rules", alternate = {"reglas"})
    private Reglas reglas;

    // Inicializa reglas comerciales por defecto.
    public Cupon() {
        this.reglas = new Reglas();
    }

    // Submodelo con reglas de redencion del cupon.
    public static class Reglas {

        @SerializedName(value = "minPurchase", alternate = {"compraMinima"})
        private Double compraMinima;

        @SerializedName(value = "maxUses", alternate = {"usosMaximos"})
        private Integer usosMaximos;

        @SerializedName(value = "firstTimeOnly", alternate = {"soloPrimeraCompra", "soloPrimeraVez"})
        private boolean soloPrimeraCompra;

        // Constructor por defecto.
        public Reglas() {}

        // Accesores
        public Double getCompraMinima() { return compraMinima; }

        public void setCompraMinima(Double compraMinima) { this.compraMinima = compraMinima; }

        public Integer getUsosMaximos() { return usosMaximos; }

        public void setUsosMaximos(Integer usosMaximos) { this.usosMaximos = usosMaximos; }

        public boolean isSoloPrimeraCompra() { return soloPrimeraCompra; }

        public void setSoloPrimeraCompra(boolean soloPrimeraCompra) { this.soloPrimeraCompra = soloPrimeraCompra; }
    }

    public int getId() { return id; }

    public void setId(int id) { this.id = id; }

    public String getCodigo() { return codigo; }

    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getTipoDescuento() { return tipoDescuento; }

    public void setTipoDescuento(String tipoDescuento) { this.tipoDescuento = tipoDescuento; }

    public double getValorDescuento() { return valorDescuento; }

    public void setValorDescuento(double valorDescuento) { this.valorDescuento = valorDescuento; }

    public String getFechaExpiracion() { return fechaExpiracion; }

    public void setFechaExpiracion(String fechaExpiracion) { this.fechaExpiracion = fechaExpiracion; }

    public boolean isActivo() { return activo; }

    public void setActivo(boolean activo) { this.activo = activo; }

    public int getConteoUso() { return conteoUso; }

    public void setConteoUso(int conteoUso) { this.conteoUso = conteoUso; }

    // Retorna reglas del cupon inicializandolas si son nulas.
    public Reglas getReglas() {
        if (this.reglas == null) {
            this.reglas = new Reglas();
        }
        return reglas;
    }

    public void setReglas(Reglas reglas) { this.reglas = reglas; }
}
