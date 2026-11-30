package infraestructura.persistencia.jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import aplicacion.servicios.ServicioCriptoWompi;
import dominio.excepciones.ExcepcionDominio;
import dominio.modelos.TransaccionWompi;
import infraestructura.configuracion.Conexion;
import infraestructura.configuracion.ConfiguracionWompi;

/**
 * Objeto de acceso a datos (DAO) especializado en el ciclo de vida de pagos seguros con Wompi.
 * Garantiza cálculo estricto en el servidor desde PostgreSQL, firmas SHA-256 de integridad,
 * procesamiento idempotente de Webhooks con transacciones ACID y descuento atómico de stock.
 */
public class PagoWompiDAO {

    /**
     * Objeto de transferencia de datos que encapsula el resultado de una intención de pago creada.
     */
    public static class ResultadoIntencionPago {
        /** Identificador numérico del pedido generado en PostgreSQL (`int`). */
        public int idPedido;
        /** Referencia alfanumérica única de pago (`String`). */
        public String referencia;
        /** Monto total a cobrar expresado en centavos (`long`). */
        public long montoEnCentavos;
        /** Subtotal bruto de los artículos antes de descuentos e impuestos (`double`). */
        public double subtotal;
        /** Valor del descuento aplicado por cupón (`double`). */
        public double descuento;
        /** Costo de envío calculado (`double`). */
        public double envio;
        /** Monto de impuesto IVA calculado (`double`). */
        public double iva;
        /** Monto total final del pedido en pesos (`double`). */
        public double total;
        /** Código ISO de la moneda de cobro (`String`). */
        public String moneda;
        /** Firma criptográfica SHA-256 de integridad para Wompi Widget (`String`). */
        public String firmaIntegridad;
        /** Llave pública del comercio en Wompi (`String`). */
        public String llavePublica;
        /** Correo electrónico del comprador (`String`). */
        public String correoCliente;
        /** Nombre completo del comprador (`String`). */
        public String nombreCliente;
        /** Teléfono de contacto del comprador (`String`). */
        public String telefonoCliente;
    }

    /**
     * Crea un pedido en estado pendiente y genera la intención de pago con su firma de integridad.
     * Consulta precios, cupones, configuración tributaria y datos del comprador directamente en PostgreSQL.
     *
     * @param idUsuario            Identificador del usuario comprador (`int`).
     * @param nombreCliente        Nombre completo del cliente (`String`).
     * @param correoCliente        Correo electrónico del cliente (`String`).
     * @param telefonoCliente      Teléfono de contacto del cliente (`String`).
     * @param direccionEnvio       Dirección física de entrega (`String`).
     * @param ciudadEnvio          Ciudad o municipio de entrega (`String`).
     * @param departamentoEnvio    Departamento o región de entrega (`String`).
     * @param notas                Observaciones de entrega o corte (`String`).
     * @param codigoCupon          Código promocional opcional (`String`).
     * @param articulosSolicitados Lista de mapas con los productos y metrajes solicitados (`List<Map<String, Object>>`).
     * @return Estructura `ResultadoIntencionPago` con la firma y desglose financiero.
     */
    public ResultadoIntencionPago crearIntencionPago(
            int idUsuario,
            String nombreCliente,
            String correoCliente,
            String telefonoCliente,
            String direccionEnvio,
            String ciudadEnvio,
            String departamentoEnvio,
            String notas,
            String codigoCupon,
            List<Map<String, Object>> articulosSolicitados) {

        if (articulosSolicitados == null || articulosSolicitados.isEmpty()) {
            throw new ExcepcionDominio("El carrito no contiene productos.");
        }

        try (Connection con = Conexion.obtenerConexion()) {
            con.setAutoCommit(false);
            try {
                if (idUsuario > 0 && (nombreCliente == null || nombreCliente.isBlank()
                        || correoCliente == null || correoCliente.isBlank()
                        || telefonoCliente == null || telefonoCliente.isBlank())) {
                    String sqlUsuario = "SELECT nombre, correo, telefono FROM usuarios WHERE id = ?";
                    try (PreparedStatement pstU = con.prepareStatement(sqlUsuario)) {
                        pstU.setInt(1, idUsuario);
                        try (ResultSet rsU = pstU.executeQuery()) {
                            if (rsU.next()) {
                                if (nombreCliente == null || nombreCliente.isBlank()) {
                                    nombreCliente = rsU.getString("nombre");
                                }
                                if (correoCliente == null || correoCliente.isBlank()) {
                                    correoCliente = rsU.getString("correo");
                                }
                                if (telefonoCliente == null || telefonoCliente.isBlank()) {
                                    telefonoCliente = rsU.getString("telefono");
                                }
                            }
                        }
                    }
                }

                List<Map<String, Object>> articulosOrdenados = new ArrayList<>(articulosSolicitados);
                articulosOrdenados.sort(Comparator.comparingInt(art -> {
                    Object pIdObj = art.getOrDefault("productId", art.get("id"));
                    if (pIdObj instanceof Number) return ((Number) pIdObj).intValue();
                    try {
                        return Integer.parseInt(String.valueOf(pIdObj));
                    } catch (Exception e) {
                        return 0;
                    }
                }));

                java.math.BigDecimal subtotalBd = java.math.BigDecimal.ZERO;
                int idVendedorPrincipal = 1;
                List<ItemCalculado> itemsCalculados = new ArrayList<>();
                InventarioDAO inventarioDAO = new InventarioDAO();
                aplicacion.servicios.ServicioCorteTextil servicioCorte = new aplicacion.servicios.ServicioCorteTextil();

                String sqlProducto = "SELECT id, nombre, precio, stock, vendedor_id, activo FROM productos WHERE id = ? FOR SHARE";
                String sqlRetazo = "SELECT r.id, r.codigo_retazo, r.producto_id, r.largo_metros, r.ancho_metros, r.precio_liquidacion, r.estado, " +
                        "p.nombre, p.vendedor_id FROM retazos r JOIN productos p ON r.producto_id = p.id WHERE r.id = ? FOR UPDATE";

                for (Map<String, Object> art : articulosOrdenados) {
                    String tipoItem = art.get("type") != null ? String.valueOf(art.get("type"))
                            : (art.get("itemType") != null ? String.valueOf(art.get("itemType")) : "TELA");
                    boolean esRetazo = "RETAZO".equalsIgnoreCase(tipoItem);

                    if (esRetazo) {
                        Object retazoIdObj = art.getOrDefault("retazoId", art.get("id"));
                        if (retazoIdObj == null) {
                            throw new ExcepcionDominio("Identificador de retazo no especificado.");
                        }
                        int retazoId = (retazoIdObj instanceof Number) ? ((Number) retazoIdObj).intValue() : Integer.parseInt(retazoIdObj.toString());
                        try (PreparedStatement pst = con.prepareStatement(sqlRetazo)) {
                            pst.setInt(1, retazoId);
                            try (ResultSet rs = pst.executeQuery()) {
                                if (!rs.next()) {
                                    throw new ExcepcionDominio("El retazo con ID " + retazoId + " no existe.");
                                }
                                if (!"DISPONIBLE".equalsIgnoreCase(rs.getString("estado"))) {
                                    throw new ExcepcionDominio("El retazo '" + rs.getString("codigo_retazo") + "' ya no está disponible.");
                                }
                                int idProd = rs.getInt("producto_id");
                                int vendedorId = rs.getInt("vendedor_id");
                                if (vendedorId > 0) idVendedorPrincipal = vendedorId;
                                java.math.BigDecimal precioLiquidacion = rs.getBigDecimal("precio_liquidacion").setScale(2, java.math.RoundingMode.HALF_UP);
                                subtotalBd = subtotalBd.add(precioLiquidacion);
                                String nombreRetazo = "Retazo " + rs.getString("nombre") + " (" + rs.getBigDecimal("largo_metros") + "m x " + rs.getBigDecimal("ancho_metros") + "m)";
                                itemsCalculados.add(new ItemCalculado(idProd, nombreRetazo, 1.0, precioLiquidacion.doubleValue(), precioLiquidacion.doubleValue(), "RETAZO", retazoId));
                            }
                        }
                    } else {
                        Object pIdObj = art.getOrDefault("productId", art.get("id"));
                        Object cantObj = art.getOrDefault("quantity", art.get("cantidad"));

                        if (pIdObj == null || cantObj == null) {
                            throw new ExcepcionDominio("Producto o cantidad no especificada.");
                        }

                        int idProd = (pIdObj instanceof Number) ? ((Number) pIdObj).intValue() : Integer.parseInt(pIdObj.toString());
                        double metrosRaw = (cantObj instanceof Number) ? ((Number) cantObj).doubleValue() : Double.parseDouble(cantObj.toString());
                        java.math.BigDecimal metrosBd = java.math.BigDecimal.valueOf(metrosRaw).setScale(2, java.math.RoundingMode.HALF_UP);

                        if (metrosBd.compareTo(java.math.BigDecimal.ZERO) <= 0) {
                            throw new ExcepcionDominio("La cantidad de metros debe ser mayor a 0.");
                        }

                        try (PreparedStatement pst = con.prepareStatement(sqlProducto)) {
                            pst.setInt(1, idProd);
                            try (ResultSet rs = pst.executeQuery()) {
                                if (!rs.next()) {
                                    throw new ExcepcionDominio("El producto con ID " + idProd + " no existe.");
                                }
                                if (!rs.getBoolean("activo")) {
                                    throw new ExcepcionDominio("El producto '" + rs.getString("nombre") + "' no está disponible.");
                                }

                                java.math.BigDecimal stockDisponible = rs.getBigDecimal("stock") != null ? rs.getBigDecimal("stock") : java.math.BigDecimal.ZERO;
                                List<dominio.modelos.RolloTextil> rollosProd = inventarioDAO.obtenerRollosPorProducto(idProd);
                                List<dominio.modelos.RolloTextil> rollosDisp = new ArrayList<>();
                                for (dominio.modelos.RolloTextil r : rollosProd) {
                                    if ("disponible".equalsIgnoreCase(r.getEstado())) rollosDisp.add(r);
                                }
                                if (!rollosDisp.isEmpty()) {
                                    var val = servicioCorte.validarMetrajeContinuoBestFit(rollosDisp, metrosBd.doubleValue(), null);
                                    if (!val.esValido()) {
                                        throw new ExcepcionDominio(rs.getString("nombre") + ": " + val.getMensaje());
                                    }
                                } else if (stockDisponible.compareTo(metrosBd) < 0) {
                                    throw new ExcepcionDominio("Stock insuficiente para '" + rs.getString("nombre") + "'. Disponibles: " + stockDisponible.toPlainString() + " metros.");
                                }

                                java.math.BigDecimal precioUnitario = rs.getBigDecimal("precio").setScale(2, java.math.RoundingMode.HALF_UP);
                                int vendedorId = rs.getInt("vendedor_id");
                                if (vendedorId > 0) idVendedorPrincipal = vendedorId;

                                java.math.BigDecimal subtotalLinea = precioUnitario.multiply(metrosBd).setScale(2, java.math.RoundingMode.HALF_UP);
                                subtotalBd = subtotalBd.add(subtotalLinea);

                                itemsCalculados.add(new ItemCalculado(idProd, rs.getString("nombre"), metrosBd.doubleValue(), precioUnitario.doubleValue(), subtotalLinea.doubleValue(), "TELA", null));
                            }
                        }
                    }
                }
                double subtotal = subtotalBd.setScale(2, java.math.RoundingMode.HALF_UP).doubleValue();

                double descuento = 0.0;
                if (codigoCupon != null && !codigoCupon.trim().isEmpty()) {
                    String sqlCupon = "SELECT tipo_descuento, valor_descuento, compra_minima, activo, expira_en, usos_maximos, conteo_usos FROM cupones WHERE UPPER(codigo) = UPPER(?)";
                    try (PreparedStatement pst = con.prepareStatement(sqlCupon)) {
                        pst.setString(1, codigoCupon.trim());
                        try (ResultSet rs = pst.executeQuery()) {
                            if (rs.next() && rs.getBoolean("activo")) {
                                java.sql.Timestamp expira = rs.getTimestamp("expira_en");
                                boolean expirado = (expira != null && expira.before(new java.util.Date()));
                                int usosMax = rs.getInt("usos_maximos");
                                int conteoUsos = rs.getInt("conteo_usos");
                                boolean limiteAlcanzado = (usosMax > 0 && conteoUsos >= usosMax);

                                if (!expirado && !limiteAlcanzado) {
                                    double compraMinima = rs.getDouble("compra_minima");
                                    if (compraMinima <= 0 || subtotal >= compraMinima) {
                                        String tipo = rs.getString("tipo_descuento");
                                        double valor = rs.getDouble("valor_descuento");
                                        if ("percentage".equalsIgnoreCase(tipo) || "porcentaje".equalsIgnoreCase(tipo)) {
                                            descuento = subtotal * (valor / 100.0);
                                        } else {
                                            descuento = valor;
                                        }
                                        descuento = Math.min(descuento, subtotal);
                                    }
                                }
                            }
                        }
                    }
                }

                double subtotalConDescuento = Math.max(0.0, subtotal - descuento);

                double umbralEnvioGratis = 200000.0;
                double costoEnvioBase = 15000.0;
                double tasaImpuesto = 0.19;
                try (PreparedStatement pstCfg = con.prepareStatement("SELECT valor FROM configuracion_sistema WHERE clave = 'system_config'");
                     ResultSet rsCfg = pstCfg.executeQuery()) {
                    if (rsCfg.next() && rsCfg.getString("valor") != null) {
                        com.google.gson.JsonObject cfg = com.google.gson.JsonParser.parseString(rsCfg.getString("valor")).getAsJsonObject();
                        if (cfg.has("freeShippingThreshold") && !cfg.get("freeShippingThreshold").isJsonNull()) {
                            umbralEnvioGratis = cfg.get("freeShippingThreshold").getAsDouble();
                        }
                        if (cfg.has("shippingCost") && !cfg.get("shippingCost").isJsonNull()) {
                            costoEnvioBase = cfg.get("shippingCost").getAsDouble();
                        }
                        if (cfg.has("taxRate") && !cfg.get("taxRate").isJsonNull()) {
                            tasaImpuesto = cfg.get("taxRate").getAsDouble();
                        }
                    }
                } catch (Exception ignored) {}

                double costoEnvio = subtotalConDescuento >= umbralEnvioGratis ? 0.0 : costoEnvioBase;
                double iva = Math.round((subtotalConDescuento * tasaImpuesto) * 100.0) / 100.0;
                double total = Math.round((subtotalConDescuento + costoEnvio + iva) * 100.0) / 100.0;

                long montoCentavos = Math.round(total * 100.0);

                String sufijoUuid = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
                String referencia = "DD-" + System.currentTimeMillis() + "-" + sufijoUuid;

                String sqlInsertPedido = "INSERT INTO pedidos (" +
                        "  usuario_id, vendedor_id, nombre_cliente, correo_cliente, telefono_cliente, " +
                        "  direccion_envio, ciudad_envio, departamento_envio, monto_total, subtotal, " +
                        "  monto_impuesto, costo_envio, monto_descuento, codigo_cupon, estado, " +
                        "  metodo_pago, estado_pago, referencia_pago, monto_centavos, moneda, notas, creado_en, actualizado_en" +
                        ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'pending', 'wompi', 'pending', ?, ?, 'COP', ?, NOW(), NOW())";

                int idPedido = -1;
                try (PreparedStatement pst = con.prepareStatement(sqlInsertPedido, Statement.RETURN_GENERATED_KEYS)) {
                    if (idUsuario > 0) {
                        pst.setInt(1, idUsuario);
                    } else {
                        pst.setNull(1, java.sql.Types.INTEGER);
                    }
                    pst.setInt(2, idVendedorPrincipal);
                    pst.setString(3, nombreCliente != null && !nombreCliente.isBlank() ? nombreCliente : "Usuario Registrado");
                    pst.setString(4, correoCliente != null && !correoCliente.isBlank() ? correoCliente : "sin-correo@registrado.local");
                    pst.setString(5, telefonoCliente != null ? telefonoCliente : "");
                    pst.setString(6, direccionEnvio != null && !direccionEnvio.isBlank() ? direccionEnvio : "No especificada");
                    pst.setString(7, ciudadEnvio != null && !ciudadEnvio.isBlank() ? ciudadEnvio : "No especificada");
                    pst.setString(8, departamentoEnvio != null && !departamentoEnvio.isBlank() ? departamentoEnvio : "No especificado");
                    pst.setDouble(9, total);
                    pst.setDouble(10, subtotal);
                    pst.setDouble(11, iva);
                    pst.setDouble(12, costoEnvio);
                    pst.setDouble(13, descuento);
                    pst.setString(14, codigoCupon);
                    pst.setString(15, referencia);
                    pst.setLong(16, montoCentavos);
                    pst.setString(17, notas != null ? notas : "");

                    pst.executeUpdate();
                    try (ResultSet rs = pst.getGeneratedKeys()) {
                        if (rs.next()) idPedido = rs.getInt(1);
                    }
                }

                if (idPedido <= 0) {
                    throw new SQLException("No se pudo obtener el ID del pedido generado.");
                }

                String sqlInsertItem = "INSERT INTO items_pedido (pedido_id, producto_id, cantidad, precio_por_metro, subtotal, tipo_item, retazo_id) VALUES (?, ?, ?, ?, ?, ?, ?)";
                RetazoDAO retazoDAO = new RetazoDAO();
                try (PreparedStatement pst = con.prepareStatement(sqlInsertItem)) {
                    for (ItemCalculado item : itemsCalculados) {
                        pst.setInt(1, idPedido);
                        pst.setInt(2, item.idProducto);
                        pst.setBigDecimal(3, java.math.BigDecimal.valueOf(item.metros).setScale(2, java.math.RoundingMode.HALF_UP));
                        pst.setBigDecimal(4, java.math.BigDecimal.valueOf(item.precioUnitario).setScale(2, java.math.RoundingMode.HALF_UP));
                        pst.setBigDecimal(5, java.math.BigDecimal.valueOf(item.subtotal).setScale(2, java.math.RoundingMode.HALF_UP));
                        pst.setString(6, item.tipoItem);
                        if (item.retazoId != null && item.retazoId > 0) {
                            pst.setInt(7, item.retazoId);
                            retazoDAO.reservarRetazo(con, item.retazoId, idPedido);
                        } else {
                            pst.setNull(7, java.sql.Types.INTEGER);
                        }
                        pst.addBatch();
                    }
                    pst.executeBatch();
                }

                con.commit();

                String firmaIntegridad = ServicioCriptoWompi.generarFirmaIntegridad(referencia, montoCentavos, ConfiguracionWompi.MONEDA);

                ResultadoIntencionPago res = new ResultadoIntencionPago();
                res.idPedido = idPedido;
                res.referencia = referencia;
                res.montoEnCentavos = montoCentavos;
                res.subtotal = subtotal;
                res.descuento = descuento;
                res.envio = costoEnvio;
                res.iva = iva;
                res.total = total;
                res.moneda = ConfiguracionWompi.MONEDA;
                res.firmaIntegridad = firmaIntegridad;
                res.llavePublica = ConfiguracionWompi.llavePublica();
                res.correoCliente = correoCliente;
                res.nombreCliente = nombreCliente;
                res.telefonoCliente = telefonoCliente;

                return res;

            } catch (Exception e) {
                con.rollback();
                if (e instanceof ExcepcionDominio) throw (ExcepcionDominio) e;
                throw new RuntimeException("Error creando intención de pago: " + e.getMessage(), e);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error en base de datos al crear intención de pago: " + e.getMessage(), e);
        }
    }

    /**
     * Confirma el pago de un pedido por su referencia de Wompi verificando su monto y moneda en PostgreSQL.
     *
     * @param referencia    Referencia única del pedido en Wompi (`String`).
     * @param transaccionId Identificador de la transacción en la pasarela (`String`).
     * @param metodoPago    Método de pago empleado (`String`).
     * @param estadoPago    Estado reportado de la transacción (`String`).
     * @return `true` si la confirmación y actualización de inventario fueron exitosas; `false` en caso contrario.
     */
    public boolean confirmarPagoPorReferencia(String referencia, String transaccionId, String metodoPago, String estadoPago) {
        if (referencia == null || referencia.isBlank()) {
            return false;
        }
        long montoCentavos = 0L;
        String moneda = "COP";
        String sql = "SELECT monto_centavos, moneda FROM pedidos WHERE referencia_pago = ?";
        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, referencia.trim());
            try (ResultSet rs = pst.executeQuery()) {
                if (!rs.next()) {
                    return false;
                }
                montoCentavos = rs.getLong("monto_centavos");
                if (rs.getString("moneda") != null) {
                    moneda = rs.getString("moneda");
                }
            }
        } catch (SQLException e) {
            System.err.println("[WOMPI] Error consultando pedido para confirmación: " + e.getMessage());
            return false;
        }

        String idTx = (transaccionId != null && !transaccionId.isBlank()) ? transaccionId.trim() : ("WOMPI-" + referencia.trim());
        String estadoNormalizado = (estadoPago != null && !estadoPago.isBlank()) ? estadoPago.trim().toUpperCase() : "APPROVED";
        String metodoNormalizado = (metodoPago != null && !metodoPago.isBlank()) ? metodoPago.trim() : "WOMPI";

        TransaccionWompi tx = new TransaccionWompi(
                idTx,
                referencia.trim(),
                estadoNormalizado,
                montoCentavos,
                moneda,
                metodoNormalizado
        );
        return procesarTransaccionWompi(tx, "{\"origen\":\"confirmar_endpoint\"}");
    }

    /**
     * Procesa una transacción de Wompi de manera idempotente y transaccional (ACID) en PostgreSQL.
     *
     * @param tx         Datos estructurados de la transacción (`TransaccionWompi`).
     * @param payloadRaw Cuerpo JSON original recibido en el evento (`String`).
     * @return `true` si la transacción fue procesada o ya estaba aprobada; `false` si hubo discordancia o error.
     */
    public boolean procesarTransaccionWompi(TransaccionWompi tx, String payloadRaw) {
        if (tx == null || tx.referencia() == null || tx.referencia().isBlank()) {
            System.err.println("[WOMPI] Transacción recibida sin referencia válida.");
            return false;
        }

        String sqlBloqueo = "SELECT id, estado, estado_pago, codigo_cupon, monto_centavos, monto_total, moneda FROM pedidos WHERE referencia_pago = ? FOR UPDATE";

        try (Connection con = Conexion.obtenerConexion()) {
            con.setAutoCommit(false);
            try {
                int idPedido = -1;
                String estadoActual = null;
                String estadoPagoActual = null;
                String codigoCuponUsado = null;
                long montoCentavosEsperado = 0L;
                double montoTotalPedido = 0.0;
                String monedaEsperada = "COP";

                try (PreparedStatement pst = con.prepareStatement(sqlBloqueo)) {
                    pst.setString(1, tx.referencia());
                    try (ResultSet rs = pst.executeQuery()) {
                        if (rs.next()) {
                            idPedido = rs.getInt("id");
                            estadoActual = rs.getString("estado");
                            estadoPagoActual = rs.getString("estado_pago");
                            codigoCuponUsado = rs.getString("codigo_cupon");
                            montoCentavosEsperado = rs.getLong("monto_centavos");
                            montoTotalPedido = rs.getDouble("monto_total");
                            if (rs.getString("moneda") != null) {
                                monedaEsperada = rs.getString("moneda");
                            }
                        }
                    }
                }

                if (idPedido <= 0) {
                    System.err.println("[WOMPI] No se encontró pedido con referencia: " + tx.referencia());
                    registrarEvento(con, tx.referencia(), tx.id(), tx.estado(), "webhook", "PEDIDO_NO_ENCONTRADO", payloadRaw);
                    con.commit();
                    return false;
                }

                if ("APPROVED".equalsIgnoreCase(estadoPagoActual) || "paid".equalsIgnoreCase(estadoActual)) {
                    System.out.println("[WOMPI] Idempotencia: El pedido #" + idPedido + " (" + tx.referencia() + ") ya fue aprobado anteriormente.");
                    registrarEvento(con, tx.referencia(), tx.id(), tx.estado(), "webhook", "IGNORADO_YA_APROBADO", payloadRaw);
                    con.commit();
                    return true;
                }

                String nuevoEstadoWompi = tx.estado() != null ? tx.estado().toUpperCase() : "PENDING";

                if ("APPROVED".equals(nuevoEstadoWompi)) {
                    if (montoCentavosEsperado > 0 && (tx.montoCentavos() != montoCentavosEsperado || !monedaEsperada.equalsIgnoreCase(tx.moneda()))) {
                        System.err.println("[WOMPI SEGURIDAD] Monto o moneda discordante en webhook para " + tx.referencia()
                                + ". Esperado: " + montoCentavosEsperado + " " + monedaEsperada
                                + ", Recibido: " + tx.montoCentavos() + " " + tx.moneda());
                        registrarEvento(con, tx.referencia(), tx.id(), nuevoEstadoWompi, "webhook", "MONTO_O_MONEDA_DISCORDANTE", payloadRaw);
                        con.commit();
                        return false;
                    }

                    String sqlActualizarPedido = "UPDATE pedidos SET estado = 'paid', estado_pago = 'APPROVED', " +
                            "wompi_transaccion_id = ?, metodo_pago = ?, pagado_en = NOW(), actualizado_en = NOW() WHERE id = ?";
                    try (PreparedStatement pst = con.prepareStatement(sqlActualizarPedido)) {
                        pst.setString(1, tx.id());
                        pst.setString(2, tx.metodoPago() != null ? tx.metodoPago() : "WOMPI");
                        pst.setInt(3, idPedido);
                        pst.executeUpdate();
                    }

                    String sqlItems = "SELECT id, producto_id, cantidad, precio_por_metro, COALESCE(tipo_item, 'TELA') AS tipo_item, retazo_id FROM items_pedido WHERE pedido_id = ? ORDER BY id ASC";
                    InventarioDAO inventarioDAO = new InventarioDAO();
                    RetazoDAO retazoDAO = new RetazoDAO();

                    try (PreparedStatement pstItems = con.prepareStatement(sqlItems)) {
                        pstItems.setInt(1, idPedido);
                        try (ResultSet rsItems = pstItems.executeQuery()) {
                            while (rsItems.next()) {
                                int itemId = rsItems.getInt("id");
                                int idProducto = rsItems.getInt("producto_id");
                                java.math.BigDecimal cantidadBd = rsItems.getBigDecimal("cantidad");
                                java.math.BigDecimal precioBd = rsItems.getBigDecimal("precio_por_metro");
                                String tipoItem = rsItems.getString("tipo_item");
                                Integer retazoId = rsItems.getObject("retazo_id") != null ? rsItems.getInt("retazo_id") : null;

                                if ("RETAZO".equalsIgnoreCase(tipoItem) && retazoId != null && retazoId > 0) {
                                    retazoDAO.marcarRetazoVendido(con, retazoId, idPedido);
                                } else if (idProducto > 0 && cantidadBd != null && cantidadBd.compareTo(java.math.BigDecimal.ZERO) > 0) {
                                    Integer rolloId = inventarioDAO.descontarStockConRollos(con, idProducto, cantidadBd, precioBd);
                                    if (rolloId != null && rolloId > 0) {
                                        try (PreparedStatement pstUpdItem = con.prepareStatement("UPDATE items_pedido SET rollo_id = ? WHERE id = ?")) {
                                            pstUpdItem.setInt(1, rolloId);
                                            pstUpdItem.setInt(2, itemId);
                                            pstUpdItem.executeUpdate();
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (codigoCuponUsado != null && !codigoCuponUsado.isBlank()) {
                        String sqlIncrementarCupon = "UPDATE cupones SET conteo_usos = conteo_usos + 1 WHERE UPPER(codigo) = UPPER(?)";
                        try (PreparedStatement pst = con.prepareStatement(sqlIncrementarCupon)) {
                            pst.setString(1, codigoCuponUsado);
                            pst.executeUpdate();
                        }
                    }

                    registrarMetricasVentaAprobada(con, idPedido, tx.referencia(), montoTotalPedido);
                    registrarEvento(con, tx.referencia(), tx.id(), nuevoEstadoWompi, "webhook", "PAGO_PROCESADO_EXITOSO", payloadRaw);
                    System.out.println("[WOMPI] [EXITO] Pedido #" + idPedido + " (" + tx.referencia() + ") marcado como PAGADO e inventario descontado.");

                } else if ("DECLINED".equals(nuevoEstadoWompi) || "ERROR".equals(nuevoEstadoWompi) || "VOIDED".equals(nuevoEstadoWompi)) {
                    String sqlRechazar = "UPDATE pedidos SET estado = 'cancelled', estado_pago = ?, wompi_transaccion_id = ?, actualizado_en = NOW() WHERE id = ?";
                    try (PreparedStatement pst = con.prepareStatement(sqlRechazar)) {
                        pst.setString(1, nuevoEstadoWompi);
                        pst.setString(2, tx.id());
                        pst.setInt(3, idPedido);
                        pst.executeUpdate();
                    }
                    new RetazoDAO().liberarRetazosDePedido(con, idPedido);
                    registrarEvento(con, tx.referencia(), tx.id(), nuevoEstadoWompi, "webhook", "PAGO_RECHAZADO", payloadRaw);
                    System.out.println("[WOMPI] [RECHAZADO] Pedido #" + idPedido + " marcado como " + nuevoEstadoWompi);
                } else {
                    registrarEvento(con, tx.referencia(), tx.id(), nuevoEstadoWompi, "webhook", "ESTADO_PENDIENTE", payloadRaw);
                }

                con.commit();
                return true;

            } catch (SQLException e) {
                con.rollback();
                System.err.println("[WOMPI] Error procesando transacción de webhook: " + e.getMessage());
                e.printStackTrace();
                return false;
            }
        } catch (SQLException e) {
            System.err.println("[WOMPI] Error de conexión en webhook: " + e.getMessage());
            return false;
        }
    }

    /**
     * Consulta el estado actual y artículos de un pedido por su referencia de pago o ID de transacción Wompi.
     *
     * @param referencia Referencia de pago o identificador de transacción (`String`).
     * @return Mapa con los datos del pedido y artículos o `null` si no existe.
     */
    public Map<String, Object> consultarPedidoPorReferencia(String referencia) {
        String sql = "SELECT p.*, " +
                "COALESCE(json_agg(json_build_object(" +
                "  'id', COALESCE(ip.retazo_id, pr.id), " +
                "  'productId', pr.id, " +
                "  'itemType', COALESCE(ip.tipo_item, 'TELA'), " +
                "  'retazoId', ip.retazo_id, " +
                "  'name', CASE WHEN COALESCE(ip.tipo_item, 'TELA') = 'RETAZO' AND r.id IS NOT NULL " +
                "    THEN 'Retazo ' || pr.nombre || ' (' || r.largo_metros || 'm x ' || r.ancho_metros || 'm)' " +
                "    ELSE pr.nombre END, " +
                "  'quantity', ip.cantidad, " +
                "  'price', ip.precio_por_metro, " +
                "  'subtotal', ip.subtotal, " +
                "  'images', ARRAY(SELECT ipr.url_imagen FROM imagenes_producto ipr WHERE ipr.producto_id = pr.id ORDER BY ipr.orden_visualizacion ASC LIMIT 1)" +
                ") FILTER (WHERE pr.id IS NOT NULL), '[]'::json) as articulos " +
                "FROM pedidos p " +
                "LEFT JOIN items_pedido ip ON p.id = ip.pedido_id " +
                "LEFT JOIN productos pr ON ip.producto_id = pr.id " +
                "LEFT JOIN retazos r ON ip.retazo_id = r.id " +
                "WHERE p.referencia_pago = ? OR p.wompi_transaccion_id = ? " +
                "GROUP BY p.id";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, referencia);
            pst.setString(2, referencia);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    Map<String, Object> res = new HashMap<>();
                    res.put("id", rs.getInt("id"));
                    res.put("userId", rs.getInt("usuario_id"));
                    res.put("amountInCents", rs.getLong("monto_centavos"));
                    res.put("orderNumber", rs.getString("referencia_pago"));
                    res.put("reference", rs.getString("referencia_pago"));
                    res.put("status", rs.getString("estado"));
                    res.put("paymentStatus", rs.getString("estado_pago"));
                    res.put("paymentMethod", rs.getString("metodo_pago"));
                    res.put("wompiTransactionId", rs.getString("wompi_transaccion_id"));
                    res.put("total", rs.getDouble("monto_total"));
                    res.put("subtotal", rs.getDouble("subtotal"));
                    res.put("shipping", rs.getDouble("costo_envio"));
                    res.put("tax", rs.getDouble("monto_impuesto"));
                    res.put("discount", rs.getDouble("monto_descuento"));
                    res.put("date", rs.getTimestamp("creado_en") != null ? rs.getTimestamp("creado_en").toString() : null);

                    Map<String, Object> customer = new HashMap<>();
                    customer.put("fullName", rs.getString("nombre_cliente"));
                    customer.put("email", rs.getString("correo_cliente"));
                    customer.put("phone", rs.getString("telefono_cliente"));
                    customer.put("address", rs.getString("direccion_envio"));
                    customer.put("city", rs.getString("ciudad_envio"));
                    customer.put("state", rs.getString("departamento_envio"));
                    customer.put("notes", rs.getString("notas"));
                    res.put("customerInfo", customer);

                    String articulosJson = rs.getString("articulos");
                    res.put("itemsRaw", articulosJson);

                    return res;
                }
            }
        } catch (SQLException e) {
            System.err.println("[WOMPI] Error consultando pedido por referencia: " + e.getMessage());
        }
        return null;
    }

    /**
     * Recalcula subtotal, descuento de cupón, envío, IVA y total en el servidor desde PostgreSQL
     * para evitar manipulación de precios desde el cliente en {@code POST /api/pedidos}.
     */
    public Map<String, Double> calcularTotalesServidor(List<Map<String, Object>> articulos, String codigoCupon) {
        Map<String, Double> totales = new HashMap<>();
        if (articulos == null || articulos.isEmpty()) {
            return totales;
        }
        try (Connection con = Conexion.obtenerConexion()) {
            java.math.BigDecimal subtotalBd = java.math.BigDecimal.ZERO;
            for (Map<String, Object> art : articulos) {
                String tipoItem = art.get("type") != null ? String.valueOf(art.get("type"))
                        : (art.get("itemType") != null ? String.valueOf(art.get("itemType")) : "TELA");
                if ("RETAZO".equalsIgnoreCase(tipoItem)) {
                    Object retazoIdObj = art.getOrDefault("retazoId", art.get("id"));
                    if (retazoIdObj == null) continue;
                    int retazoId = (retazoIdObj instanceof Number) ? ((Number) retazoIdObj).intValue() : Integer.parseInt(String.valueOf(retazoIdObj));
                    try (PreparedStatement pst = con.prepareStatement("SELECT precio_liquidacion FROM retazos WHERE id = ?")) {
                        pst.setInt(1, retazoId);
                        try (ResultSet rs = pst.executeQuery()) {
                            if (rs.next()) {
                                subtotalBd = subtotalBd.add(rs.getBigDecimal("precio_liquidacion"));
                            }
                        }
                    }
                } else {
                    Object pIdObj = art.getOrDefault("productId", art.getOrDefault("idProducto", art.get("id")));
                    Object cantObj = art.getOrDefault("quantity", art.getOrDefault("cantidad", art.get("meters")));
                    if (pIdObj == null || cantObj == null) continue;
                    int idProd = (pIdObj instanceof Number) ? ((Number) pIdObj).intValue() : Integer.parseInt(String.valueOf(pIdObj));
                    double cantRaw = (cantObj instanceof Number) ? ((Number) cantObj).doubleValue() : Double.parseDouble(String.valueOf(cantObj));
                    java.math.BigDecimal cantBd = java.math.BigDecimal.valueOf(Math.max(0.0, cantRaw)).setScale(2, java.math.RoundingMode.HALF_UP);
                    try (PreparedStatement pst = con.prepareStatement("SELECT precio FROM productos WHERE id = ?")) {
                        pst.setInt(1, idProd);
                        try (ResultSet rs = pst.executeQuery()) {
                            if (rs.next()) {
                                java.math.BigDecimal precioUnit = rs.getBigDecimal("precio");
                                if (precioUnit != null) {
                                    subtotalBd = subtotalBd.add(precioUnit.multiply(cantBd));
                                }
                            }
                        }
                    }
                }
            }
            double subtotal = subtotalBd.setScale(2, java.math.RoundingMode.HALF_UP).doubleValue();
            double descuento = 0.0;
            if (codigoCupon != null && !codigoCupon.trim().isEmpty()) {
                try (PreparedStatement pst = con.prepareStatement(
                        "SELECT tipo_descuento, valor_descuento, compra_minima, activo, expira_en, usos_maximos, conteo_usos FROM cupones WHERE UPPER(codigo) = UPPER(?)")) {
                    pst.setString(1, codigoCupon.trim());
                    try (ResultSet rs = pst.executeQuery()) {
                        if (rs.next() && rs.getBoolean("activo")) {
                            java.sql.Timestamp expira = rs.getTimestamp("expira_en");
                            int usosMax = rs.getInt("usos_maximos");
                            int conteoUsos = rs.getInt("conteo_usos");
                            double compraMin = rs.getDouble("compra_minima");
                            boolean vigente = (expira == null || expira.after(new java.sql.Timestamp(System.currentTimeMillis())))
                                    && (usosMax <= 0 || conteoUsos < usosMax)
                                    && (subtotal >= compraMin);
                            if (vigente) {
                                String tipoDesc = rs.getString("tipo_descuento");
                                double valDesc = rs.getDouble("valor_descuento");
                                if ("percentage".equalsIgnoreCase(tipoDesc) || "porcentaje".equalsIgnoreCase(tipoDesc)) {
                                    descuento = Math.round((subtotal * (valDesc / 100.0)) * 100.0) / 100.0;
                                } else {
                                    descuento = Math.min(subtotal, valDesc);
                                }
                            }
                        }
                    }
                }
            }
            double subtotalConDesc = Math.max(0.0, subtotal - descuento);
            double tasaIva = 19.0;
            double umbralEnvioGratis = 150000.0;
            double costoEnvioEstandar = 15000.0;
            try (PreparedStatement pst = con.prepareStatement("SELECT tasa_impuesto, umbral_envio_gratis, costo_envio_estandar FROM configuracion_sistema WHERE id = 1");
                 ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    tasaIva = rs.getDouble("tasa_impuesto");
                    umbralEnvioGratis = rs.getDouble("umbral_envio_gratis");
                    costoEnvioEstandar = rs.getDouble("costo_envio_estandar");
                }
            } catch (SQLException ignored) {}
            double envio = (subtotalConDesc >= umbralEnvioGratis || subtotalConDesc == 0) ? 0.0 : costoEnvioEstandar;
            double iva = Math.round((subtotalConDesc * (tasaIva / 100.0)) * 100.0) / 100.0;
            double total = Math.round((subtotalConDesc + envio + iva) * 100.0) / 100.0;
            totales.put("subtotal", subtotal);
            totales.put("descuento", descuento);
            totales.put("costoEnvio", envio);
            totales.put("impuestos", iva);
            totales.put("total", total);
        } catch (Exception e) {
            System.err.println("[PEDIDOS] Error recalculando totales en servidor: " + e.getMessage());
        }
        return totales;
    }

    /**
     * Actualiza las tablas de métricas de ventas diarias y actividad reciente cuando un pago es aprobado.
     *
     * @param con        Conexión JDBC transaccional activa (`Connection`).
     * @param idPedido   Identificador del pedido aprobado (`int`).
     * @param referencia Referencia de pago del pedido (`String`).
     * @param montoTotal Monto total pagado (`double`).
     */
    private void registrarMetricasVentaAprobada(Connection con, int idPedido, String referencia, double montoTotal) {
        java.sql.Savepoint sp = null;
        try {
            if (!con.getAutoCommit()) {
                sp = con.setSavepoint();
            }
            String sqlVentaDiaria = "INSERT INTO ventas_diarias (fecha_venta, ventas_totales, pedidos_totales) " +
                    "VALUES (CURRENT_DATE, ?, 1) " +
                    "ON CONFLICT (fecha_venta) DO UPDATE SET " +
                    "ventas_totales = ventas_diarias.ventas_totales + EXCLUDED.ventas_totales, " +
                    "pedidos_totales = ventas_diarias.pedidos_totales + 1";
            try (PreparedStatement pstVd = con.prepareStatement(sqlVentaDiaria)) {
                pstVd.setDouble(1, montoTotal);
                pstVd.executeUpdate();
            }

            String sqlActividad = "INSERT INTO actividad_reciente (tipo_actividad, descripcion, monto) VALUES ('venta', ?, ?)";
            try (PreparedStatement pstAct = con.prepareStatement(sqlActividad)) {
                pstAct.setString(1, "Pago Wompi aprobado para pedido #" + idPedido + " (" + referencia + ")");
                pstAct.setDouble(2, montoTotal);
                pstAct.executeUpdate();
            }
        } catch (SQLException e) {
            if (sp != null) {
                try { con.rollback(sp); } catch (SQLException ignored) {}
            }
        }
    }

    /**
     * Registra un evento en la bitácora de auditoría `eventos_pago_wompi` usando un Savepoint seguro.
     *
     * @param con           Conexión JDBC activa (`Connection`).
     * @param referencia    Referencia de pago (`String`).
     * @param transaccionId Identificador de transacción en Wompi (`String`).
     * @param estado        Estado reportado (`String`).
     * @param origen        Origen del evento (`String`).
     * @param resultado     Resultado interno del procesamiento (`String`).
     * @param cargaUtil     Carga útil JSON cruda (`String`).
     */
    private void registrarEvento(Connection con, String referencia, String transaccionId, String estado, String origen, String resultado, String cargaUtil) {
        String sql = "INSERT INTO eventos_pago_wompi (referencia_pago, transaccion_id, estado, origen, resultado, carga_util) VALUES (?, ?, ?, ?, ?, ?)";
        java.sql.Savepoint sp = null;
        try {
            if (!con.getAutoCommit()) {
                sp = con.setSavepoint();
            }
            try (PreparedStatement pst = con.prepareStatement(sql)) {
                pst.setString(1, truncar(referencia, 64));
                pst.setString(2, truncar(transaccionId, 100));
                pst.setString(3, truncar(estado, 30));
                pst.setString(4, truncar(origen, 30));
                pst.setString(5, truncar(resultado, 60));
                pst.setString(6, cargaUtil);
                pst.executeUpdate();
            }
        } catch (SQLException e) {
            if (sp != null) {
                try { con.rollback(sp); } catch (SQLException ignored) {}
            }
            System.err.println("[WOMPI] Error registrando bitácora de evento (resguardado): " + e.getMessage());
        }
    }

    /**
     * Trunca una cadena de texto a la longitud máxima permitida por la columna SQL.
     *
     * @param valor       Texto de entrada (`String`).
     * @param maxLongitud Longitud máxima permitida (`int`).
     * @return Cadena truncada o `null` si la entrada es nula.
     */
    private static String truncar(String valor, int maxLongitud) {
        if (valor == null) return null;
        return valor.length() > maxLongitud ? valor.substring(0, maxLongitud) : valor;
    }

    /**
     * Estructura interna auxiliar que representa una línea de pedido validada y calculada desde PostgreSQL.
     */
    private static class ItemCalculado {
        int idProducto;
        String nombre;
        double metros;
        double precioUnitario;
        double subtotal;
        String tipoItem;
        Integer retazoId;

        ItemCalculado(int idProducto, String nombre, double metros, double precioUnitario, double subtotal, String tipoItem, Integer retazoId) {
            this.idProducto = idProducto;
            this.nombre = nombre;
            this.metros = metros;
            this.precioUnitario = precioUnitario;
            this.subtotal = subtotal;
            this.tipoItem = tipoItem != null ? tipoItem : "TELA";
            this.retazoId = retazoId;
        }
    }
}
