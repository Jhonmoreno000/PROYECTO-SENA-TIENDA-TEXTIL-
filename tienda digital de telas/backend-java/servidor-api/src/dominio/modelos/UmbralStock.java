package dominio.modelos;

import com.google.gson.annotations.SerializedName;

// Modelo de dominio de umbral minimo de stock (tabla umbrales_stock).
public class UmbralStock {

    // Atributos
    @SerializedName(value = "id", alternate = {"idUmbral"})
    private int id;

    @SerializedName(value = "fabricType", alternate = {"tipoTela"})
    private String tipoTela;

    @SerializedName(value = "minMeters", alternate = {"metrosMinimos"})
    private double metrosMinimos;

    @SerializedName(value = "alertEnabled", alternate = {"alertaHabilitada", "alertaActiva"})
    private boolean alertaHabilitada;

    // Constructor por defecto.
    public UmbralStock() {}

    // Accesores
    public int getId() { return id; }

    public void setId(int id) { this.id = id; }

    public String getTipoTela() { return tipoTela; }

    public void setTipoTela(String tipoTela) { this.tipoTela = tipoTela; }

    public double getMetrosMinimos() { return metrosMinimos; }

    public void setMetrosMinimos(double metrosMinimos) { this.metrosMinimos = metrosMinimos; }

    public boolean isAlertaHabilitada() { return alertaHabilitada; }

    public void setAlertaHabilitada(boolean alertaHabilitada) { this.alertaHabilitada = alertaHabilitada; }
}
