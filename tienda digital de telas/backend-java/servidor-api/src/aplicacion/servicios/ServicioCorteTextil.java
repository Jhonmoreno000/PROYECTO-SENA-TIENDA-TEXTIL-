package aplicacion.servicios;

import dominio.modelos.RolloTextil;
import dominio.modelos.EventoMerma;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// Motor de dominio textil: continuidad de corte, Best-Fit, retazos y tarifas.
public class ServicioCorteTextil {

    // Umbrales y porcentajes de descuento textil (retazos, mayorista y rollo cerrado).
    public static final double UMBRAL_RETAZO_METROS = 1.0;

    // Fracción de descuento automático aplicado al retazo sub-metro liquidado (0.40 = 40%).
    public static final double DESCUENTO_RETAZO_LIQUIDADO = 0.40;

    // Metraje mínimo para aplicar tarifa mayorista (15.0 metros).
    public static final double UMBRAL_MAYORISTA_METROS = 15.0;

    // Metraje mínimo para aplicar tarifa de rollo cerrado (50.0 metros).
    public static final double UMBRAL_ROLLO_CERRADO_METROS = 50.0;

    // Fracción de descuento mayorista (0.15 = 15%).
    public static final double DESCUENTO_MAYORISTA = 0.15;

    // Fracción de descuento por rollo cerrado (0.25 = 25%).
    public static final double DESCUENTO_ROLLO_CERRADO = 0.25;

    // Constructor por defecto del motor de corte textil.
    public ServicioCorteTextil() {}

    // DTO de resultado de validacion de corte continuo.
    public static class ResultadoValidacionCorte {

        private final boolean esValido;

        private final String codigo;

        private final String mensaje;

        private final RolloTextil rolloAsignado;

        private final double metrajeTotalLote;

        public ResultadoValidacionCorte(boolean esValido, String codigo, String mensaje, RolloTextil rolloAsignado, double metrajeTotalLote) {
            this.esValido = esValido;
            this.codigo = codigo;
            this.mensaje = mensaje;
            this.rolloAsignado = rolloAsignado;
            this.metrajeTotalLote = metrajeTotalLote;
        }

        // Retorna true si el metraje continuo es valido.
        public boolean esValido() { return esValido; }

        public String getCodigo() { return codigo; }

        public String getMensaje() { return mensaje; }

        public RolloTextil getRolloAsignado() { return rolloAsignado; }

        public double getMetrajeTotalLote() { return metrajeTotalLote; }
    }

    // Valida existencia de rollo continuo suficiente usando estrategia Best-Fit.
    public ResultadoValidacionCorte validarMetrajeContinuo(List<RolloTextil> rollos, double metrajeSolicitado, String loteTintoreria) {
        if (metrajeSolicitado <= 0) {
            throw new IllegalArgumentException("El metraje solicitado debe ser mayor a cero.");
        }

        if (rollos == null || rollos.isEmpty()) {
            return new ResultadoValidacionCorte(false, "SIN_STOCK", "No existen rollos registrados para la tela solicitada.", null, 0.0);
        }

        double metrajeTotalLote = 0.0;
        RolloTextil rolloCandidatoContinuo = null;

        for (RolloTextil rollo : rollos) {
            if (!"disponible".equalsIgnoreCase(rollo.getEstado())) {
                continue;
            }
            if (loteTintoreria != null && !loteTintoreria.isBlank() && !Objects.equals(rollo.getLoteTintoreria(), loteTintoreria)) {
                continue;
            }

            metrajeTotalLote += rollo.getMetrajeRemanente();

            if (rolloCandidatoContinuo == null && rollo.getMetrajeRemanente() >= metrajeSolicitado) {
                rolloCandidatoContinuo = rollo;
            }
        }

        if (rolloCandidatoContinuo != null) {
            return new ResultadoValidacionCorte(
                true,
                "CORTE_CONTINUO_OK",
                "Metraje continuo disponible en rollo " + rolloCandidatoContinuo.getCodigoRollo(),
                rolloCandidatoContinuo,
                metrajeTotalLote
            );
        }

        if (metrajeTotalLote >= metrajeSolicitado) {
            return new ResultadoValidacionCorte(
                false,
                "FRAGMENTED_STOCK",
                "El stock total del lote (" + metrajeTotalLote + " m) es suficiente pero está fragmentado en rollos menores. Requiere división o autorización de empates.",
                null,
                metrajeTotalLote
            );
        }

        return new ResultadoValidacionCorte(
            false,
            "INSUFFICIENT_STOCK",
            "Stock insuficiente en el lote. Solicitados: " + metrajeSolicitado + " m, disponibles: " + metrajeTotalLote + " m.",
            null,
            metrajeTotalLote
        );
    }

    // Selecciona rollo optimo Best-Fit minimizando merma (< 1.0 m).
    public ResultadoValidacionCorte validarMetrajeContinuoBestFit(List<RolloTextil> rollos, double metrajeSolicitado, String loteTintoreria) {
        if (metrajeSolicitado <= 0) {
            throw new IllegalArgumentException("El metraje solicitado debe ser mayor a cero.");
        }

        if (rollos == null || rollos.isEmpty()) {
            return new ResultadoValidacionCorte(false, "SIN_STOCK", "No existen rollos registrados para la tela solicitada.", null, 0.0);
        }

        double metrajeTotalLote = 0.0;
        List<RolloTextil> candidatos = new java.util.ArrayList<>();

        for (RolloTextil rollo : rollos) {
            if (!"disponible".equalsIgnoreCase(rollo.getEstado())) {
                continue;
            }
            if (loteTintoreria != null && !loteTintoreria.isBlank() && !Objects.equals(rollo.getLoteTintoreria(), loteTintoreria)) {
                continue;
            }

            metrajeTotalLote += rollo.getMetrajeRemanente();
            if (rollo.getMetrajeRemanente() >= metrajeSolicitado) {
                candidatos.add(rollo);
            }
        }

        if (!candidatos.isEmpty()) {
            // Orden Best-Fit: 0 exacto, 1 sobrante >= 1.0m (menor primero), 2 menor merma.
            candidatos.sort((r1, r2) -> {
                double s1 = r1.getMetrajeRemanente() - metrajeSolicitado;
                double s2 = r2.getMetrajeRemanente() - metrajeSolicitado;

                int cat1 = (Math.abs(s1) < 0.001) ? 0 : (s1 >= UMBRAL_RETAZO_METROS ? 1 : 2);
                int cat2 = (Math.abs(s2) < 0.001) ? 0 : (s2 >= UMBRAL_RETAZO_METROS ? 1 : 2);

                if (cat1 != cat2) {
                    return Integer.compare(cat1, cat2);
                }
                return Double.compare(s1, s2);
            });

            RolloTextil mejorRollo = candidatos.get(0);
            return new ResultadoValidacionCorte(
                true,
                "CORTE_CONTINUO_OK",
                "Metraje continuo disponible en rollo " + mejorRollo.getCodigoRollo(),
                mejorRollo,
                metrajeTotalLote
            );
        }

        if (metrajeTotalLote >= metrajeSolicitado) {
            return new ResultadoValidacionCorte(
                false,
                "FRAGMENTED_STOCK",
                "El stock total del lote (" + metrajeTotalLote + " m) es suficiente pero está fragmentado en rollos menores. Requiere división o autorización de empates.",
                null,
                metrajeTotalLote
            );
        }

        return new ResultadoValidacionCorte(
            false,
            "INSUFFICIENT_STOCK",
            "Stock insuficiente en el lote. Solicitados: " + metrajeSolicitado + " m, disponibles: " + metrajeTotalLote + " m.",
            null,
            metrajeTotalLote
        );
    }

    // DTO de resultado tras ejecutar corte fisico sobre un rollo.
    public static class ResultadoProcesamientoCorte {

        private final double metrajeCortado;

        private final double metrajeRemanente;

        private final String estadoFinalRollo;

        private final boolean esRetazoLiquidado;

        private final EventoMerma eventoMerma;

        private final double precioPorMetroRetazo;

        public ResultadoProcesamientoCorte(double metrajeCortado, double metrajeRemanente, String estadoFinalRollo, boolean esRetazoLiquidado, EventoMerma eventoMerma, double precioPorMetroRetazo) {
            this.metrajeCortado = metrajeCortado;
            this.metrajeRemanente = metrajeRemanente;
            this.estadoFinalRollo = estadoFinalRollo;
            this.esRetazoLiquidado = esRetazoLiquidado;
            this.eventoMerma = eventoMerma;
            this.precioPorMetroRetazo = precioPorMetroRetazo;
        }

        public double getMetrajeCortado() { return metrajeCortado; }

        public double getMetrajeRemanente() { return metrajeRemanente; }

        public String getEstadoFinalRollo() { return estadoFinalRollo; }

        // Retorna true si el remanente se reclasifico a retazo.
        public boolean esRetazoLiquidado() { return esRetazoLiquidado; }

        public EventoMerma getEventoMerma() { return eventoMerma; }

        public double getPrecioPorMetroRetazo() { return precioPorMetroRetazo; }
    }

    // Ejecuta corte en rollo y reclasifica sobrante < 1.0m a retazo (-40%).
    public ResultadoProcesamientoCorte procesarCorteYRemanente(RolloTextil rollo, double metrajeACortar, double precioBasePorMetro) {
        if (rollo == null) {
            throw new IllegalArgumentException("El rollo no puede ser nulo.");
        }
        if (metrajeACortar <= 0) {
            throw new IllegalArgumentException("El metraje a cortar debe ser mayor a cero.");
        }
        if (metrajeACortar > rollo.getMetrajeRemanente()) {
            throw new IllegalStateException("Sobrecorte no permitido: solicitado " + metrajeACortar + " m, disponible " + rollo.getMetrajeRemanente() + " m.");
        }

        BigDecimal remInicial = BigDecimal.valueOf(rollo.getMetrajeRemanente()).setScale(2, RoundingMode.HALF_UP);
        BigDecimal corteDec = BigDecimal.valueOf(metrajeACortar).setScale(2, RoundingMode.HALF_UP);
        BigDecimal remFinal = remInicial.subtract(corteDec).setScale(2, RoundingMode.HALF_UP);
        double remanente = remFinal.doubleValue();
        rollo.setMetrajeRemanente(remanente);

        boolean esRetazo = false;
        EventoMerma eventoMerma = null;
        double precioRetazo = 0.0;
        String nuevoEstado;

        if (remFinal.compareTo(BigDecimal.ZERO) == 0) {
            nuevoEstado = "agotado";
        } else if (remFinal.compareTo(BigDecimal.valueOf(UMBRAL_RETAZO_METROS)) < 0) {
            nuevoEstado = "retazo_liquidado";
            esRetazo = true;
            BigDecimal precioBaseDec = BigDecimal.valueOf(precioBasePorMetro);
            BigDecimal factorDesc = BigDecimal.ONE.subtract(BigDecimal.valueOf(DESCUENTO_RETAZO_LIQUIDADO));
            precioRetazo = precioBaseDec.multiply(factorDesc).setScale(2, RoundingMode.HALF_UP).doubleValue();

            eventoMerma = new EventoMerma();
            eventoMerma.setIdProducto(rollo.getProductoId());
            eventoMerma.setIdLote(rollo.getCodigoRollo());
            eventoMerma.setMetros(remanente);
            eventoMerma.setMotivo("remanente_sub_metro");
            eventoMerma.setDescripcion("Remanente de " + remFinal.toPlainString() + " m reclasificado automáticamente a retazo con 40% de descuento");
        } else {
            nuevoEstado = "disponible";
        }

        rollo.setEstado(nuevoEstado);

        return new ResultadoProcesamientoCorte(metrajeACortar, remanente, nuevoEstado, esRetazo, eventoMerma, precioRetazo);
    }

    // DTO de desglose financiero de tarifa escalonada por volumen.
    public static class TarifaCalculada {

        private final String tipoTarifa;

        private final double metrajeTotal;

        private final double precioBasePorMetro;

        private final double porcentajeDescuento;

        private final double precioUnitarioFinal;

        private final double subtotalBruto;

        private final double montoDescuento;

        private final double totalNeto;

        public TarifaCalculada(String tipoTarifa, double metrajeTotal, double precioBasePorMetro, double porcentajeDescuento, double precioUnitarioFinal, double subtotalBruto, double montoDescuento, double totalNeto) {
            this.tipoTarifa = tipoTarifa;
            this.metrajeTotal = metrajeTotal;
            this.precioBasePorMetro = precioBasePorMetro;
            this.porcentajeDescuento = porcentajeDescuento;
            this.precioUnitarioFinal = precioUnitarioFinal;
            this.subtotalBruto = subtotalBruto;
            this.montoDescuento = montoDescuento;
            this.totalNeto = totalNeto;
        }

        public String getTipoTarifa() { return tipoTarifa; }

        public double getMetrajeTotal() { return metrajeTotal; }

        public double getPrecioBasePorMetro() { return precioBasePorMetro; }

        public double getPorcentajeDescuento() { return porcentajeDescuento; }

        public double getPrecioUnitarioFinal() { return precioUnitarioFinal; }

        public double getSubtotalBruto() { return subtotalBruto; }

        public double getMontoDescuento() { return montoDescuento; }

        public double getTotalNeto() { return totalNeto; }
    }

    // Calcula tarifa por volumen: >=50m -25%, >=15m -15%, <15m base.
    public TarifaCalculada calcularPrecioEscalonado(double precioBasePorMetro, double metrajeTotal) {
        if (precioBasePorMetro <= 0) {
            throw new IllegalArgumentException("El precio base por metro debe ser mayor a cero.");
        }
        if (metrajeTotal <= 0) {
            throw new IllegalArgumentException("El metraje total debe ser mayor a cero.");
        }

        String tipoTarifa;
        double porcentajeDescuento;

        if (metrajeTotal >= UMBRAL_ROLLO_CERRADO_METROS) {
            tipoTarifa = "ROLLO_CERRADO";
            porcentajeDescuento = DESCUENTO_ROLLO_CERRADO;
        } else if (metrajeTotal >= UMBRAL_MAYORISTA_METROS) {
            tipoTarifa = "MAYORISTA";
            porcentajeDescuento = DESCUENTO_MAYORISTA;
        } else {
            tipoTarifa = "DETAL";
            porcentajeDescuento = 0.0;
        }

        BigDecimal baseDec = BigDecimal.valueOf(precioBasePorMetro);
        BigDecimal metrajeDec = BigDecimal.valueOf(metrajeTotal).setScale(2, RoundingMode.HALF_UP);
        BigDecimal factor = BigDecimal.ONE.subtract(BigDecimal.valueOf(porcentajeDescuento));

        BigDecimal precioUnitarioDec = baseDec.multiply(factor).setScale(2, RoundingMode.HALF_UP);
        BigDecimal subtotalBrutoDec = baseDec.multiply(metrajeDec).setScale(2, RoundingMode.HALF_UP);
        BigDecimal totalNetoDec = precioUnitarioDec.multiply(metrajeDec).setScale(2, RoundingMode.HALF_UP);
        BigDecimal montoDescuentoDec = subtotalBrutoDec.subtract(totalNetoDec).setScale(2, RoundingMode.HALF_UP);

        return new TarifaCalculada(
            tipoTarifa,
            metrajeDec.doubleValue(),
            precioBasePorMetro,
            porcentajeDescuento,
            precioUnitarioDec.doubleValue(),
            subtotalBrutoDec.doubleValue(),
            montoDescuentoDec.doubleValue(),
            totalNetoDec.doubleValue()
        );
    }

    /**
     * Redondea un valor decimal a exactamente 2 decimales usando RoundingMode.HALF_UP.
     */
    public static BigDecimal redondear2(double valor) {
        return BigDecimal.valueOf(valor).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Parsea textos de ancho de tela (ej. "1.50 m", "150 cm", "1,45m") a metros decimales.
     */
    public static double parsearAnchoMetros(String anchoTexto) {
        if (anchoTexto == null || anchoTexto.isBlank()) return 1.50;
        Matcher m = Pattern.compile("(\\d+(?:[.,]\\d+)?)").matcher(anchoTexto);
        if (m.find()) {
            try {
                double val = Double.parseDouble(m.group(1).replace(',', '.'));
                if (anchoTexto.toLowerCase().contains("cm") || val > 5.0) {
                    val = val / 100.0;
                }
                if (val > 0.1 && val <= 5.0) {
                    return BigDecimal.valueOf(val).setScale(2, RoundingMode.HALF_UP).doubleValue();
                }
            } catch (NumberFormatException ignored) {}
        }
        return 1.50;
    }
}
