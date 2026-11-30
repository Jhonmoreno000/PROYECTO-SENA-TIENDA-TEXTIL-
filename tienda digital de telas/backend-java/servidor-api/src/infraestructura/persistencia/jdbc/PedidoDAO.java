package infraestructura.persistencia.jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import dominio.modelos.Pedido;
import infraestructura.configuracion.Conexion;

// DAO JDBC transaccional (ACID) para pedidos, multi-vendedor y facturacion.
public class PedidoDAO {

    // Lista todos los pedidos con items, cliente y desglose de comision.
    public List<Pedido> consultarPedidos(String clausulaWhere, Integer parametro) {
        Map<Integer, Pedido> mapaPedidos = new LinkedHashMap<>();

        String consulta = "SELECT o.*, pv.nombre_tienda, " +
                "oi.id AS item_id, oi.producto_id, oi.cantidad, oi.precio_por_metro, oi.subtotal AS item_subtotal, " +
                "COALESCE(oi.tipo_item, 'TELA') AS tipo_item, oi.retazo_id, " +
                "r.codigo_retazo, r.largo_metros AS retazo_largo, r.ancho_metros AS retazo_ancho, " +
                "p.nombre AS nombre_producto, " +
                "(SELECT ip.url_imagen FROM imagenes_producto ip WHERE ip.producto_id = p.id ORDER BY ip.orden_visualizacion ASC LIMIT 1) AS url_imagen " +
                "FROM pedidos o " +
                "LEFT JOIN perfiles_vendedor pv ON pv.vendedor_id = o.vendedor_id " +
                "LEFT JOIN items_pedido oi ON o.id = oi.pedido_id " +
                "LEFT JOIN productos p ON oi.producto_id = p.id " +
                "LEFT JOIN retazos r ON oi.retazo_id = r.id " +
                (clausulaWhere != null && !clausulaWhere.isBlank() ? " " + clausulaWhere : "") + " " +
                "ORDER BY o.id ASC, oi.id ASC";

        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement pst = con.prepareStatement(consulta)) {

            if (parametro != null) {
                pst.setInt(1, parametro);
            }

            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    int idPedido = rs.getInt("id");
                    Pedido pedido = mapaPedidos.get(idPedido);
                    if (pedido == null) {
                        pedido = mapearCabeceraPedido(rs);
                        mapaPedidos.put(idPedido, pedido);
                    }
                    agregarLineaDesdeResultSet(rs, pedido);
                }
            }

        } catch (SQLException e) {
            System.err.println("[ERROR] Error obteniendo pedidos: " + e.getMessage());
            e.printStackTrace();
        }

        List<Pedido> resultado = new ArrayList<>(mapaPedidos.values());
        for (Pedido p : resultado) {
            p.setEventosSeguimiento(obtenerEventosSeguimiento(p.getId()));
        }
        return resultado;
    }

    // Lista todos los pedidos (uso administrativo).
    public List<Pedido> obtenerTodosLosPedidos() {
        return consultarPedidos(null, null);
    }

    // Lista pedidos filtrados por cliente comprador.
    public List<Pedido> obtenerPedidosPorUsuario(int idUsuario) {
        return consultarPedidos("WHERE o.usuario_id = ?", idUsuario);
    }

    // Lista sub-pedidos asignados a un vendedor.
    public List<Pedido> obtenerPedidosPorVendedor(int idVendedor) {
        return consultarPedidos("WHERE o.vendedor_id = ?", idVendedor);
    }

    // Sobrecarga: crea pedido con metadatos de envio por defecto.
    public int crearPedido(int idCliente, double total, List<Map<String, Object>> articulos) {
        return crearPedido(idCliente, total, articulos, null, null, null, null, null, null, null);
    }

    // Sobrecarga: crea pedido con datos de comprador sin documento.
    public int crearPedido(int idCliente, double total, List<Map<String, Object>> articulos,
                           String nombreCliente, String correoCliente, String telefonoCliente,
                           String direccionEnvio, String ciudadEnvio, String departamentoEnvio) {
        return crearPedido(idCliente, total, articulos, nombreCliente, correoCliente, telefonoCliente,
                           direccionEnvio, ciudadEnvio, departamentoEnvio, null);
    }

    // Sobrecarga: crea pedido completo incluyendo documento de identidad.
    public int crearPedido(int idCliente, double total, List<Map<String, Object>> articulos,
                           String nombreCliente, String correoCliente, String telefonoCliente,
                           String direccionEnvio, String ciudadEnvio, String departamentoEnvio,
                           String documentoCliente) {
        Map<String, Object> metadatos = new HashMap<>();
        if (nombreCliente != null) metadatos.put("nombreCliente", nombreCliente);
        if (correoCliente != null) metadatos.put("correoCliente", correoCliente);
        if (telefonoCliente != null) metadatos.put("telefonoCliente", telefonoCliente);
        if (direccionEnvio != null) metadatos.put("direccionEnvio", direccionEnvio);
        if (ciudadEnvio != null) metadatos.put("ciudadEnvio", ciudadEnvio);
        if (departamentoEnvio != null) metadatos.put("departamentoEnvio", departamentoEnvio);
        if (documentoCliente != null) metadatos.put("documentoCliente", documentoCliente);
        return crearPedidoConMetadatos(idCliente, total, articulos, metadatos);
    }

    // Crea pedido o split multi-vendedor ACID con bloqueo pesimista FOR UPDATE.
    public int crearPedidoConMetadatos(int idCliente, double total, List<Map<String, Object>> articulos, Map<String, Object> metadatos) {
        int idPedido = -1;
        Map<String, Object> meta = metadatos != null ? metadatos : new HashMap<>();

        String nombreCliente = comoTexto(meta.getOrDefault("nombreCliente", meta.get("clientName")));
        String correoCliente = comoTexto(meta.getOrDefault("correoCliente", meta.get("clientEmail")));
        String telefonoCliente = comoTexto(meta.getOrDefault("telefonoCliente", meta.get("clientPhone")));
        String direccionEnvio = comoTexto(meta.getOrDefault("direccionEnvio", meta.get("shippingAddress")));
        String ciudadEnvio = comoTexto(meta.getOrDefault("ciudadEnvio", meta.get("shippingCity")));
        String departamentoEnvio = comoTexto(meta.getOrDefault("departamentoEnvio", meta.get("shippingDepartment")));
        String documentoCliente = comoTexto(meta.getOrDefault("documentoCliente", meta.get("document")));
        String metodoPago = comoTexto(meta.getOrDefault("metodoPago", meta.get("paymentMethod")));
        String estadoPago = comoTexto(meta.getOrDefault("estadoPago", meta.get("paymentStatus")));
        String codigoCupon = comoTexto(meta.getOrDefault("codigoCupon", meta.get("couponCode")));
        String notas = comoTexto(meta.getOrDefault("notas", meta.get("notes")));

        double subtotal = comoDouble(meta.get("subtotal"), total);
        double costoEnvio = comoDouble(meta.getOrDefault("costoEnvio", meta.get("shippingCost")), 0.0);
        double montoImpuesto = comoDouble(meta.getOrDefault("impuestos", meta.get("tax")), 0.0);
        double montoDescuento = comoDouble(meta.getOrDefault("descuento", meta.get("discount")), 0.0);

        try (Connection con = Conexion.obtenerConexion()) {
            con.setAutoCommit(false);
            try {
                if (idCliente > 0 && (nombreCliente == null || nombreCliente.isBlank()
                        || correoCliente == null || correoCliente.isBlank()
                        || telefonoCliente == null || telefonoCliente.isBlank())) {
                    String sqlUsuario = "SELECT nombre, correo, telefono FROM usuarios WHERE id = ?";
                    try (PreparedStatement pstU = con.prepareStatement(sqlUsuario)) {
                        pstU.setInt(1, idCliente);
                        try (ResultSet rsU = pstU.executeQuery()) {
                            if (rsU.next()) {
                                if (nombreCliente == null || nombreCliente.isBlank()) nombreCliente = rsU.getString("nombre");
                                if (correoCliente == null || correoCliente.isBlank()) correoCliente = rsU.getString("correo");
                                if (telefonoCliente == null || telefonoCliente.isBlank()) telefonoCliente = rsU.getString("telefono");
                            }
                        }
                    }
                }

                if (idCliente > 0 && (direccionEnvio == null || direccionEnvio.isBlank())) {
                    String sqlDir = "SELECT direccion, ciudad, departamento FROM direcciones_usuario WHERE usuario_id = ? ORDER BY es_predeterminada DESC, id ASC LIMIT 1";
                    try (PreparedStatement pstD = con.prepareStatement(sqlDir)) {
                        pstD.setInt(1, idCliente);
                        try (ResultSet rsD = pstD.executeQuery()) {
                            if (rsD.next()) {
                                direccionEnvio = rsD.getString("direccion");
                                if (ciudadEnvio == null || ciudadEnvio.isBlank()) ciudadEnvio = rsD.getString("ciudad");
                                if (departamentoEnvio == null || departamentoEnvio.isBlank()) departamentoEnvio = rsD.getString("departamento");
                            }
                        }
                    } catch (SQLException ignored) {}
                }

                if (nombreCliente == null || nombreCliente.isBlank()) nombreCliente = "Usuario #" + idCliente;
                if (correoCliente == null || correoCliente.isBlank()) correoCliente = "usuario" + idCliente + "@ddtextil.local";
                if (telefonoCliente == null || telefonoCliente.isBlank()) telefonoCliente = "N/A";
                if (direccionEnvio == null || direccionEnvio.isBlank()) direccionEnvio = "N/A";
                if (ciudadEnvio == null || ciudadEnvio.isBlank()) ciudadEnvio = "N/A";
                if (departamentoEnvio == null || departamentoEnvio.isBlank()) departamentoEnvio = "N/A";
                if (documentoCliente == null || documentoCliente.isBlank()) documentoCliente = "N/A";
                if (metodoPago == null || metodoPago.isBlank()) metodoPago = "wompi";
                if (estadoPago == null || estadoPago.isBlank()) estadoPago = "pending";

                int idVendedor = 1;
                if (articulos != null && !articulos.isEmpty()) {
                    Object objVendedor = articulos.get(0).getOrDefault("sellerId", articulos.get(0).get("idVendedor"));
                    if (objVendedor instanceof Number) {
                        idVendedor = ((Number) objVendedor).intValue();
                    } else {
                        Object objProd0 = articulos.get(0).getOrDefault("productId", articulos.get(0).getOrDefault("idProducto", articulos.get(0).get("id")));
                        if (objProd0 != null) {
                            try (PreparedStatement pstV = con.prepareStatement("SELECT vendedor_id FROM productos WHERE id = ?")) {
                                pstV.setInt(1, Integer.parseInt(String.valueOf(objProd0)));
                                try (ResultSet rsV = pstV.executeQuery()) {
                                    if (rsV.next() && rsV.getInt("vendedor_id") > 0) {
                                        idVendedor = rsV.getInt("vendedor_id");
                                    }
                                }
                            } catch (Exception ignored) {}
                        }
                    }
                }

                double tasaComision = obtenerTasaComisionVendedor(con, idVendedor);
                double baseComision = subtotal > 0 ? subtotal : total;
                double montoComisionAdmin = Math.round((baseComision * (tasaComision / 100.0)) * 100.0) / 100.0;
                double gananciaNetaVendedor = Math.round((baseComision - montoComisionAdmin) * 100.0) / 100.0;
                String grupoCheckout = comoTexto(meta.getOrDefault("grupoCheckout", meta.get("checkoutGroup")));

                // Inserta cabecera del pedido y bloquea productos FOR UPDATE
                String sqlPedido = "INSERT INTO pedidos (" +
                        "usuario_id, vendedor_id, monto_total, subtotal, costo_envio, monto_impuesto, monto_descuento, " +
                        "codigo_cupon, metodo_pago, estado_pago, notas, " +
                        "nombre_cliente, correo_cliente, telefono_cliente, " +
                        "direccion_envio, ciudad_envio, departamento_envio, documento_cliente, " +
                        "grupo_checkout, porcentaje_comision, monto_comision_admin, ganancia_neta_vendedor, " +
                        "estado, creado_en, actualizado_en) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'pending', NOW(), NOW())";

                try (PreparedStatement pst = con.prepareStatement(sqlPedido, Statement.RETURN_GENERATED_KEYS)) {
                    pst.setInt(1, idCliente);
                    pst.setInt(2, idVendedor);
                    pst.setDouble(3, total);
                    pst.setDouble(4, subtotal);
                    pst.setDouble(5, costoEnvio);
                    pst.setDouble(6, montoImpuesto);
                    pst.setDouble(7, montoDescuento);
                    pst.setString(8, codigoCupon);
                    pst.setString(9, metodoPago);
                    pst.setString(10, estadoPago);
                    pst.setString(11, notas);
                    pst.setString(12, nombreCliente);
                    pst.setString(13, correoCliente);
                    pst.setString(14, telefonoCliente);
                    pst.setString(15, direccionEnvio);
                    pst.setString(16, ciudadEnvio);
                    pst.setString(17, departamentoEnvio);
                    pst.setString(18, documentoCliente);
                    pst.setString(19, grupoCheckout);
                    pst.setDouble(20, tasaComision);
                    pst.setDouble(21, montoComisionAdmin);
                    pst.setDouble(22, gananciaNetaVendedor);
                    pst.executeUpdate();

                    try (ResultSet rs = pst.getGeneratedKeys()) {
                        if (rs.next()) idPedido = rs.getInt(1);
                    }
                }

                if (idPedido > 0 && articulos != null && !articulos.isEmpty()) {
                    List<Map<String, Object>> articulosOrdenados = new ArrayList<>(articulos);
                    articulosOrdenados.sort(Comparator.comparingInt(art -> {
                        Object objProd = art.getOrDefault("productId", art.getOrDefault("idProducto", art.get("id")));
                        if (objProd instanceof Number) return ((Number) objProd).intValue();
                        try {
                            return Integer.parseInt(String.valueOf(objProd));
                        } catch (Exception e) {
                            return 0;
                        }
                    }));

                    InventarioDAO inventarioDAO = new InventarioDAO();
                    RetazoDAO retazoDAO = new RetazoDAO();
                    String sqlActualizarVentasTienda = "UPDATE perfiles_vendedor SET total_ventas_metros = COALESCE(total_ventas_metros, 0) + ? WHERE vendedor_id = ?";
                    String sqlActualizarMetrosProd = "UPDATE productos SET metros_vendidos = COALESCE(metros_vendidos, 0) + ?, actualizado_en = NOW() WHERE id = ?";
                    String sqlArticulo = "INSERT INTO items_pedido (pedido_id, producto_id, cantidad, precio_por_metro, subtotal, tipo_item, retazo_id, rollo_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

                    try (PreparedStatement pstActualizarMetrosProd = con.prepareStatement(sqlActualizarMetrosProd);
                         PreparedStatement pstTiendaMetros = con.prepareStatement(sqlActualizarVentasTienda);
                         PreparedStatement pstItem = con.prepareStatement(sqlArticulo)) {
                        for (Map<String, Object> articulo : articulosOrdenados) {
                            String tipoItem = comoTexto(articulo.getOrDefault("type", articulo.getOrDefault("itemType", articulo.get("tipoItem"))));
                            boolean esRetazo = "RETAZO".equalsIgnoreCase(tipoItem);

                            if (esRetazo) {
                                Object objRetazo = articulo.getOrDefault("retazoId", articulo.get("id"));
                                int retazoId = (objRetazo instanceof Number) ? ((Number) objRetazo).intValue() : Integer.parseInt(String.valueOf(objRetazo));
                                int idProdRetazo = 0;
                                java.math.BigDecimal precioRetazo = java.math.BigDecimal.ZERO;
                                try (PreparedStatement pstR = con.prepareStatement("SELECT producto_id, precio_liquidacion FROM retazos WHERE id = ? FOR UPDATE")) {
                                    pstR.setInt(1, retazoId);
                                    try (ResultSet rsR = pstR.executeQuery()) {
                                        if (!rsR.next()) {
                                            throw new SQLException("El retazo #" + retazoId + " no existe.");
                                        }
                                        idProdRetazo = rsR.getInt("producto_id");
                                        precioRetazo = rsR.getBigDecimal("precio_liquidacion");
                                    }
                                }
                                retazoDAO.marcarRetazoVendido(con, retazoId, idPedido);

                                pstItem.setInt(1, idPedido);
                                pstItem.setInt(2, idProdRetazo);
                                pstItem.setBigDecimal(3, java.math.BigDecimal.ONE.setScale(2, java.math.RoundingMode.HALF_UP));
                                pstItem.setBigDecimal(4, precioRetazo);
                                pstItem.setBigDecimal(5, precioRetazo);
                                pstItem.setString(6, "RETAZO");
                                pstItem.setInt(7, retazoId);
                                pstItem.setNull(8, java.sql.Types.INTEGER);
                                pstItem.addBatch();
                            } else {
                                Object objProd = articulo.getOrDefault("productId", articulo.getOrDefault("idProducto", articulo.get("id")));
                                Object objCant = articulo.getOrDefault("quantity", articulo.getOrDefault("cantidad", articulo.get("meters")));
                                Object objPrecio = articulo.getOrDefault("unitPrice", articulo.getOrDefault("precioUnitario", articulo.get("price")));

                                int idProd = (objProd instanceof Number) ? ((Number) objProd).intValue() : Integer.parseInt(String.valueOf(objProd));
                                double cantRaw = (objCant instanceof Number) ? ((Number) objCant).doubleValue() : Double.parseDouble(String.valueOf(objCant));
                                java.math.BigDecimal cantDec = java.math.BigDecimal.valueOf(cantRaw).setScale(2, java.math.RoundingMode.HALF_UP);
                                java.math.BigDecimal precioDec = null;
                                if (objPrecio != null) {
                                    double pRaw = (objPrecio instanceof Number) ? ((Number) objPrecio).doubleValue() : Double.parseDouble(String.valueOf(objPrecio));
                                    if (pRaw >= 0) {
                                        precioDec = java.math.BigDecimal.valueOf(pRaw).setScale(2, java.math.RoundingMode.HALF_UP);
                                    }
                                }

                                int idVendProd = idVendedor;
                                try (PreparedStatement pstP = con.prepareStatement("SELECT precio, vendedor_id FROM productos WHERE id = ?")) {
                                    pstP.setInt(1, idProd);
                                    try (ResultSet rsP = pstP.executeQuery()) {
                                        if (rsP.next()) {
                                            if (precioDec == null) {
                                                precioDec = rsP.getBigDecimal("precio");
                                            }
                                            idVendProd = rsP.getInt("vendedor_id");
                                        }
                                    }
                                }
                                if (precioDec == null) precioDec = java.math.BigDecimal.ZERO;

                                Integer rolloCortadoId = inventarioDAO.descontarStockConRollos(con, idProd, cantDec, precioDec);
                                java.math.BigDecimal subtotalLinea = cantDec.multiply(precioDec).setScale(2, java.math.RoundingMode.HALF_UP);

                                pstActualizarMetrosProd.setBigDecimal(1, cantDec);
                                pstActualizarMetrosProd.setInt(2, idProd);
                                pstActualizarMetrosProd.executeUpdate();

                                if (idVendProd > 0) {
                                    pstTiendaMetros.setBigDecimal(1, cantDec);
                                    pstTiendaMetros.setInt(2, idVendProd);
                                    pstTiendaMetros.executeUpdate();
                                }

                                pstItem.setInt(1, idPedido);
                                pstItem.setInt(2, idProd);
                                pstItem.setBigDecimal(3, cantDec);
                                pstItem.setBigDecimal(4, precioDec);
                                pstItem.setBigDecimal(5, subtotalLinea);
                                pstItem.setString(6, "TELA");
                                pstItem.setNull(7, java.sql.Types.INTEGER);
                                if (rolloCortadoId != null && rolloCortadoId > 0) {
                                    pstItem.setInt(8, rolloCortadoId);
                                } else {
                                    pstItem.setNull(8, java.sql.Types.INTEGER);
                                }
                                pstItem.addBatch();
                            }
                        }
                        pstItem.executeBatch();
                    }
                }

                registrarMetricasPedido(con, idPedido, total);
                con.commit();
            } catch (Exception excepcion) {
                try {
                    con.rollback();
                } catch (SQLException exRollback) {
                    System.err.println("[ERROR] Error revirtiendo transacción: " + exRollback.getMessage());
                }
                System.err.println("[ERROR] Error creando pedido. Transacción revertida: " + excepcion.getMessage());
                return -1;
            }
        } catch (SQLException e) {
            System.err.println("[ERROR] Error de conexión al crear pedido: " + e.getMessage());
            e.printStackTrace();
        }
        return idPedido;
    }

    // Obtiene tasa de comision del vendedor (default 10%).
    private double obtenerTasaComisionVendedor(Connection con, int idVendedor) {
        String sql = "SELECT COALESCE(tasa_comision, 10.00) AS tasa FROM usuarios WHERE id = ?";
        try (PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setInt(1, idVendedor);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    double tasa = rs.getDouble("tasa");
                    if (tasa >= 0 && tasa <= 100) return tasa;
                }
            }
        } catch (SQLException ignored) {}
        return 10.0;
    }

    // Divide carrito multi-vendedor en sub-pedidos por vendedor en una transaccion.
    public List<Integer> crearPedidosMultiVendedor(int idCliente, double total, List<Map<String, Object>> articulos, Map<String, Object> metadatos) {
        List<Integer> idsCreados = new ArrayList<>();
        if (articulos == null || articulos.isEmpty()) {
            int unico = crearPedidoConMetadatos(idCliente, total, articulos, metadatos);
            if (unico > 0) idsCreados.add(unico);
            return idsCreados;
        }

        // Agrupar líneas de pedido según el vendedor real registrado en productos
        Map<Integer, List<Map<String, Object>>> gruposPorVendedor = new LinkedHashMap<>();
        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement pstProd = con.prepareStatement("SELECT vendedor_id, precio FROM productos WHERE id = ?")) {
            for (Map<String, Object> art : articulos) {
                Object objProd = art.getOrDefault("productId", art.getOrDefault("idProducto", art.get("id")));
                int idProd = (objProd instanceof Number) ? ((Number) objProd).intValue() : Integer.parseInt(String.valueOf(objProd));
                int idVend = 1;
                pstProd.setInt(1, idProd);
                try (ResultSet rs = pstProd.executeQuery()) {
                    if (rs.next() && rs.getInt("vendedor_id") > 0) {
                        idVend = rs.getInt("vendedor_id");
                    }
                }
                art.put("sellerId", idVend);
                gruposPorVendedor.computeIfAbsent(idVend, k -> new ArrayList<>()).add(art);
            }
        } catch (Exception e) {
            int unico = crearPedidoConMetadatos(idCliente, total, articulos, metadatos);
            if (unico > 0) idsCreados.add(unico);
            return idsCreados;
        }

        if (gruposPorVendedor.size() <= 1) {
            int unico = crearPedidoConMetadatos(idCliente, total, articulos, metadatos);
            if (unico > 0) idsCreados.add(unico);
            return idsCreados;
        }

        // Split multi-vendedor proporcional
        Map<String, Object> metaBase = metadatos != null ? new HashMap<>(metadatos) : new HashMap<>();
        String grupoCheckout = "CHK-" + System.currentTimeMillis();
        double subtotalGlobal = comoDouble(metaBase.get("subtotal"), total);
        double envioGlobal = comoDouble(metaBase.getOrDefault("costoEnvio", metaBase.get("shippingCost")), 0.0);
        double impuestoGlobal = comoDouble(metaBase.getOrDefault("impuestos", metaBase.get("tax")), 0.0);
        double descuentoGlobal = comoDouble(metaBase.getOrDefault("descuento", metaBase.get("discount")), 0.0);

        double sumaSubtotalesItems = 0.0;
        Map<Integer, Double> subtotalPorVendedor = new LinkedHashMap<>();
        for (Map.Entry<Integer, List<Map<String, Object>>> entry : gruposPorVendedor.entrySet()) {
            double sub = 0.0;
            for (Map<String, Object> art : entry.getValue()) {
                double cant = comoDouble(art.getOrDefault("quantity", art.getOrDefault("cantidad", art.get("meters"))), 1.0);
                double unit = comoDouble(art.getOrDefault("unitPrice", art.getOrDefault("precioUnitario", art.get("price"))), 0.0);
                sub += cant * unit;
            }
            subtotalPorVendedor.put(entry.getKey(), sub);
            sumaSubtotalesItems += sub;
        }
        double denom = sumaSubtotalesItems > 0 ? sumaSubtotalesItems : Math.max(1.0, subtotalGlobal);

        for (Map.Entry<Integer, List<Map<String, Object>>> entry : gruposPorVendedor.entrySet()) {
            double subV = subtotalPorVendedor.getOrDefault(entry.getKey(), 0.0);
            double proporcion = subV / denom;
            Map<String, Object> subMeta = new HashMap<>(metaBase);
            subMeta.put("grupoCheckout", grupoCheckout);
            subMeta.put("subtotal", Math.round(subV * 100.0) / 100.0);
            subMeta.put("costoEnvio", Math.round((envioGlobal * proporcion) * 100.0) / 100.0);
            subMeta.put("impuestos", Math.round((impuestoGlobal * proporcion) * 100.0) / 100.0);
            subMeta.put("descuento", Math.round((descuentoGlobal * proporcion) * 100.0) / 100.0);
            double subTotalPedido = Math.round((total * proporcion) * 100.0) / 100.0;

            int idSub = crearPedidoConMetadatos(idCliente, subTotalPedido, entry.getValue(), subMeta);
            if (idSub > 0) {
                idsCreados.add(idSub);
            }
        }
        return idsCreados;
    }

    // Consulta pedido individual por ID con sus items.
    public Pedido obtenerPedidoPorId(int idPedido) {
        String consulta = "SELECT o.*, pv.nombre_tienda, " +
                "oi.id AS item_id, oi.producto_id, oi.cantidad, oi.precio_por_metro, oi.subtotal AS item_subtotal, " +
                "COALESCE(oi.tipo_item, 'TELA') AS tipo_item, oi.retazo_id, " +
                "r.codigo_retazo, r.largo_metros AS retazo_largo, r.ancho_metros AS retazo_ancho, " +
                "p.nombre AS nombre_producto, " +
                "(SELECT ip.url_imagen FROM imagenes_producto ip WHERE ip.producto_id = p.id ORDER BY ip.orden_visualizacion ASC LIMIT 1) AS url_imagen " +
                "FROM pedidos o " +
                "LEFT JOIN perfiles_vendedor pv ON pv.vendedor_id = o.vendedor_id " +
                "LEFT JOIN items_pedido oi ON o.id = oi.pedido_id " +
                "LEFT JOIN productos p ON oi.producto_id = p.id " +
                "LEFT JOIN retazos r ON oi.retazo_id = r.id " +
                "WHERE o.id = ? " +
                "ORDER BY oi.id ASC";
        Pedido pedido = null;
        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement pst = con.prepareStatement(consulta)) {
            pst.setInt(1, idPedido);
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    if (pedido == null) {
                        pedido = mapearCabeceraPedido(rs);
                    }
                    agregarLineaDesdeResultSet(rs, pedido);
                }
            }
        } catch (SQLException e) {
            System.err.println("[ERROR] Error obteniendo pedido: " + e.getMessage());
        }
        if (pedido != null) {
            pedido.setEventosSeguimiento(obtenerEventosSeguimiento(idPedido));
        }
        return pedido;
    }

    // Consulta bitacora real de eventos de seguimiento de un pedido.
    public List<Map<String, Object>> obtenerEventosSeguimiento(int idPedido) {
        List<Map<String, Object>> eventos = new ArrayList<>();
        String sql = "SELECT id, pedido_id, estado, titulo, descripcion, ubicacion, responsable, " +
                "codigo_rollo, transportadora, numero_guia, creado_en " +
                "FROM eventos_seguimiento_pedido WHERE pedido_id = ? ORDER BY creado_en ASC, id ASC";
        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setInt(1, idPedido);
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> ev = new HashMap<>();
                    ev.put("id", rs.getInt("id"));
                    ev.put("orderId", rs.getInt("pedido_id"));
                    ev.put("status", rs.getString("estado"));
                    ev.put("estado", rs.getString("estado"));
                    ev.put("title", rs.getString("titulo"));
                    ev.put("titulo", rs.getString("titulo"));
                    ev.put("description", rs.getString("descripcion"));
                    ev.put("descripcion", rs.getString("descripcion"));
                    ev.put("location", rs.getString("ubicacion"));
                    ev.put("ubicacion", rs.getString("ubicacion"));
                    ev.put("responsible", rs.getString("responsable"));
                    ev.put("responsable", rs.getString("responsable"));
                    ev.put("rollCode", rs.getString("codigo_rollo"));
                    ev.put("codigoRollo", rs.getString("codigo_rollo"));
                    ev.put("carrier", rs.getString("transportadora"));
                    ev.put("transportadora", rs.getString("transportadora"));
                    ev.put("trackingNumber", rs.getString("numero_guia"));
                    ev.put("numeroGuia", rs.getString("numero_guia"));
                    ev.put("timestamp", rs.getTimestamp("creado_en") != null ? rs.getTimestamp("creado_en").toString() : "");
                    ev.put("creadoEn", rs.getTimestamp("creado_en") != null ? rs.getTimestamp("creado_en").toString() : "");
                    eventos.add(ev);
                }
            }
        } catch (SQLException e) {
            System.err.println("[ERROR] Error consultando seguimiento de pedido: " + e.getMessage());
        }
        return eventos;
    }

    // Actualiza unicamente el estado logistico del pedido.
    public boolean actualizarEstadoPedido(int idPedido, String estado) {
        return actualizarPedido(idPedido, estado, null, null);
    }

    // Actualiza estado logistico, numero de guia y notas de despacho.
    public boolean actualizarPedido(int idPedido, String estado, String numeroGuia, String notas) {
        return actualizarPedido(idPedido, estado, null, numeroGuia, notas, null, null, 0, null);
    }

    // Actualiza pedido, inserta hito en eventos_seguimiento_pedido y registra auditoria_sistema.
    public boolean actualizarPedido(int idPedido, String estado, String transportadora, String numeroGuia,
                                    String notas, String codigoRollo, String responsable, int idActor, String rolActor) {
        String consulta = "UPDATE pedidos SET " +
                "estado = COALESCE(?, estado), " +
                "transportadora = COALESCE(?, transportadora), " +
                "numero_guia = COALESCE(?, numero_guia), " +
                "notas = COALESCE(?, notas), " +
                "actualizado_en = NOW() " +
                "WHERE id = ?";
        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement pst = con.prepareStatement(consulta)) {
            pst.setString(1, estado);
            pst.setString(2, transportadora);
            pst.setString(3, numeroGuia);
            pst.setString(4, notas);
            pst.setInt(5, idPedido);
            int filasAfectadas = pst.executeUpdate();
            if (filasAfectadas > 0 && estado != null) {
                registrarEventoSeguimiento(con, idPedido, estado, transportadora, numeroGuia, notas, codigoRollo, responsable);
                registrarAuditoriaPedido(con, idActor, rolActor, idPedido, estado, transportadora, numeroGuia);
            }
            return filasAfectadas > 0;
        } catch (SQLException e) {
            System.err.println("[ERROR] Error actualizando estado de pedido: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // Inserta un nuevo hito real en la tabla eventos_seguimiento_pedido.
    private void registrarEventoSeguimiento(Connection con, int idPedido, String estado, String transportadora,
                                            String numeroGuia, String notas, String codigoRollo, String responsable) {
        String titulo = switch (estado.toLowerCase()) {
            case "paid", "pagado", "confirmed", "confirmado" -> "Pago confirmado y orden verificada";
            case "cutting", "en corte" -> "En estación de corte textil";
            case "packed", "empacado" -> "Empaque sellado y etiquetado QR";
            case "shipped", "enviado" -> "Despachado con transportadora";
            case "delivered", "entregado" -> "Pedido entregado al cliente";
            case "cancelled", "cancelado" -> "Pedido cancelado";
            default -> "Actualización de estado: " + estado;
        };
        String desc = (notas != null && !notas.isBlank()) ? notas : titulo;
        String sql = "INSERT INTO eventos_seguimiento_pedido " +
                "(pedido_id, estado, titulo, descripcion, ubicacion, responsable, codigo_rollo, transportadora, numero_guia) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setInt(1, idPedido);
            pst.setString(2, estado);
            pst.setString(3, titulo);
            pst.setString(4, desc);
            pst.setString(5, transportadora != null ? ("Centro Logístico - " + transportadora) : "Planta Textil D&D");
            pst.setString(6, (responsable != null && !responsable.isBlank()) ? responsable : "Operador Logístico");
            pst.setString(7, codigoRollo);
            pst.setString(8, transportadora);
            pst.setString(9, numeroGuia);
            pst.executeUpdate();
        } catch (SQLException ignored) {}
    }

    // Registra cambio de estado del pedido en la tabla auditoria_sistema.
    private void registrarAuditoriaPedido(Connection con, int idActor, String rolActor, int idPedido,
                                          String estado, String transportadora, String numeroGuia) {
        String sql = "INSERT INTO auditoria_sistema (usuario_id, rol, accion, recurso, ip_origen, detalles) " +
                "VALUES (?, ?, 'ACTUALIZACION_ESTADO_PEDIDO', ?, '127.0.0.1', ?)";
        try (PreparedStatement pst = con.prepareStatement(sql)) {
            if (idActor > 0) pst.setInt(1, idActor); else pst.setNull(1, java.sql.Types.INTEGER);
            pst.setString(2, rolActor != null ? rolActor : "vendedor");
            pst.setString(3, "/api/pedidos/" + idPedido + "/estado");
            pst.setString(4, "Pedido #" + idPedido + " actualizado a '" + estado + "'"
                    + (transportadora != null ? (" | Transportadora: " + transportadora) : "")
                    + (numeroGuia != null ? (" | Guía: " + numeroGuia) : ""));
            pst.executeUpdate();
        } catch (SQLException ignored) {}
    }

    // Lista resumen de facturas emitidas desde pedidos.
    public List<Map<String, Object>> obtenerResumenFacturas() {
        List<Map<String, Object>> facturas = new ArrayList<>();
        String consulta = "SELECT p.id, p.usuario_id, p.monto_total, p.estado, p.creado_en, " +
                "p.nombre_cliente, p.correo_cliente " +
                "FROM pedidos p ORDER BY p.id DESC";
        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement pst = con.prepareStatement(consulta);
             ResultSet rs = pst.executeQuery()) {
            while (rs.next()) {
                Map<String, Object> fac = new HashMap<>();
                fac.put("orderId", rs.getInt("id"));
                fac.put("clientId", rs.getInt("usuario_id"));
                fac.put("clientName", rs.getString("nombre_cliente"));
                fac.put("clientEmail", rs.getString("correo_cliente"));
                fac.put("total", rs.getDouble("monto_total"));
                fac.put("status", rs.getString("estado"));
                fac.put("date", rs.getTimestamp("creado_en") != null ? rs.getTimestamp("creado_en").toString() : "");
                facturas.add(fac);
            }
        } catch (SQLException e) {
            System.err.println("[ERROR] Error listando facturas: " + e.getMessage());
        }
        return facturas;
    }

    // Consulta cabecera del pedido para generacion de factura PDF.
    public Map<String, Object> obtenerCabeceraFactura(int idPedido) {
        String consulta = "SELECT nombre_cliente, correo_cliente, telefono_cliente, direccion_envio, metodo_pago, " +
                "subtotal, monto_descuento, costo_envio, monto_impuesto, documento_cliente " +
                "FROM pedidos WHERE id = ?";
        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement pst = con.prepareStatement(consulta)) {
            pst.setInt(1, idPedido);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    Map<String, Object> datos = new HashMap<>();
                    datos.put("nombreCliente", rs.getString("nombre_cliente"));
                    datos.put("correoCliente", rs.getString("correo_cliente"));
                    datos.put("telefonoCliente", rs.getString("telefono_cliente"));
                    datos.put("direccionEnvio", rs.getString("direccion_envio"));
                    datos.put("metodoPago", rs.getString("metodo_pago"));
                    datos.put("subtotal", rs.getDouble("subtotal"));
                    datos.put("descuento", rs.getDouble("monto_descuento"));
                    datos.put("envio", rs.getDouble("costo_envio"));
                    datos.put("impuesto", rs.getDouble("monto_impuesto"));
                    try {
                        datos.put("documentoCliente", rs.getString("documento_cliente"));
                    } catch (SQLException ignored) {}
                    return datos;
                }
            }
        } catch (SQLException e) {
            System.err.println("[ERROR] Error obteniendo cabecera de factura: " + e.getMessage());
        }
        return null;
    }

    // Consulta items del pedido para tabla de factura PDF.
    public List<Map<String, Object>> obtenerArticulosFactura(int idPedido) {
        List<Map<String, Object>> articulos = new ArrayList<>();
        String consulta = "SELECT ip.producto_id, ip.cantidad, ip.precio_por_metro, ip.subtotal, pr.nombre " +
                "FROM items_pedido ip " +
                "LEFT JOIN productos pr ON ip.producto_id = pr.id " +
                "WHERE ip.pedido_id = ? ORDER BY ip.id ASC";
        try (Connection con = Conexion.obtenerConexion();
             PreparedStatement pst = con.prepareStatement(consulta)) {
            pst.setInt(1, idPedido);
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> item = new HashMap<>();
                    item.put("productId", rs.getInt("producto_id"));
                    item.put("quantity", rs.getDouble("cantidad"));
                    item.put("unitPrice", rs.getDouble("precio_por_metro"));
                    item.put("name", rs.getString("nombre") != null ? rs.getString("nombre") : "Tela Textil");
                    articulos.add(item);
                }
            }
        } catch (SQLException e) {
            System.err.println("[ERROR] Error obteniendo artículos de factura: " + e.getMessage());
        }
        return articulos;
    }

    // Mapea cabecera de Pedido desde ResultSet.
    private Pedido mapearCabeceraPedido(ResultSet rs) throws SQLException {
        Pedido pedido = new Pedido();
        pedido.setId(rs.getInt("id"));
        pedido.setIdCliente(rs.getInt("usuario_id"));
        pedido.setIdVendedor(rs.getInt("vendedor_id"));
        pedido.setNombreCliente(rs.getString("nombre_cliente"));
        pedido.setCorreoCliente(rs.getString("correo_cliente"));
        pedido.setTelefonoCliente(rs.getString("telefono_cliente"));
        pedido.setTotal(rs.getDouble("monto_total"));
        pedido.setSubtotal(rs.getDouble("subtotal"));
        pedido.setCostoEnvio(rs.getDouble("costo_envio"));
        pedido.setImpuestos(rs.getDouble("monto_impuesto"));
        pedido.setDescuento(rs.getDouble("monto_descuento"));
        pedido.setCodigoCupon(rs.getString("codigo_cupon"));
        pedido.setEstado(rs.getString("estado"));
        pedido.setMetodoPago(rs.getString("metodo_pago"));
        pedido.setEstadoPago(rs.getString("estado_pago"));
        pedido.setDireccionEnvio(rs.getString("direccion_envio"));
        pedido.setCiudadEnvio(rs.getString("ciudad_envio"));
        pedido.setDepartamentoEnvio(rs.getString("departamento_envio"));
        pedido.setNumeroGuia(rs.getString("numero_guia"));
        try {
            pedido.setTransportadora(rs.getString("transportadora"));
        } catch (SQLException ignored) {}
        pedido.setNotas(rs.getString("notas"));
        try {
            pedido.setGrupoCheckout(rs.getString("grupo_checkout"));
            pedido.setPorcentajeComision(rs.getDouble("porcentaje_comision"));
            pedido.setMontoComisionAdmin(rs.getDouble("monto_comision_admin"));
            pedido.setGananciaNetaVendedor(rs.getDouble("ganancia_neta_vendedor"));
            pedido.setNombreTienda(rs.getString("nombre_tienda"));
        } catch (SQLException ignored) {}
        if (rs.getTimestamp("creado_en") != null) {
            pedido.setFecha(rs.getTimestamp("creado_en").toString().split(" ")[0]);
        }
        pedido.setCantidadArticulos(0);
        pedido.setTotalMeters(0.0);
        return pedido;
    }

    // Agrega item desde ResultSet al mapa de items del pedido.
    private void agregarLineaDesdeResultSet(ResultSet rs, Pedido pedido) throws SQLException {
        int idProducto = rs.getInt("producto_id");
        if (rs.wasNull()) {
            return;
        }
        java.math.BigDecimal cantBd = rs.getBigDecimal("cantidad");
        double cantidadMetros = cantBd != null ? cantBd.setScale(2, java.math.RoundingMode.HALF_UP).doubleValue() : rs.getDouble("cantidad");
        double precioUnitario = rs.getDouble("precio_por_metro");
        double subtotalItem = rs.getDouble("item_subtotal");
        String nombreProducto = rs.getString("nombre_producto");
        String urlImagen = rs.getString("url_imagen");
        String tipoItem = "TELA";
        Integer retazoId = null;
        String codigoRetazo = null;
        try {
            if (rs.getString("tipo_item") != null) tipoItem = rs.getString("tipo_item");
            if (rs.getObject("retazo_id") != null) retazoId = rs.getInt("retazo_id");
            codigoRetazo = rs.getString("codigo_retazo");
        } catch (SQLException ignored) {}

        String nombreMostrado = nombreProducto != null ? nombreProducto : ("Producto #" + idProducto);
        if ("RETAZO".equalsIgnoreCase(tipoItem)) {
            try {
                double largo = rs.getDouble("retazo_largo");
                double ancho = rs.getDouble("retazo_ancho");
                nombreMostrado = "Retazo " + nombreMostrado + " (" + String.format(java.util.Locale.US, "%.2fm x %.2fm", largo, ancho) + ")";
            } catch (SQLException ignored) {
                nombreMostrado = "Retazo " + nombreMostrado;
            }
        }

        pedido.agregarIdProducto(idProducto);
        pedido.setCantidadArticulos(pedido.getCantidadArticulos() + 1);
        if (!"RETAZO".equalsIgnoreCase(tipoItem)) {
            pedido.setTotalMeters(aplicacion.servicios.ServicioCorteTextil.redondear2(pedido.getTotalMeters() + cantidadMetros).doubleValue());
        }

        if (!pedido.getProductNames().contains(nombreMostrado)) {
            pedido.getProductNames().add(nombreMostrado);
        }

        Map<String, Object> linea = new HashMap<>();
        linea.put("id", rs.getInt("item_id"));
        linea.put("productId", idProducto);
        linea.put("itemType", tipoItem);
        if (retazoId != null) linea.put("retazoId", retazoId);
        if (codigoRetazo != null) linea.put("remnantCode", codigoRetazo);
        linea.put("name", nombreMostrado);
        linea.put("quantity", cantidadMetros);
        linea.put("meters", cantidadMetros);
        linea.put("unitPrice", precioUnitario);
        linea.put("price", precioUnitario);
        linea.put("subtotal", subtotalItem > 0 ? subtotalItem : aplicacion.servicios.ServicioCorteTextil.redondear2(cantidadMetros * precioUnitario).doubleValue());
        if (urlImagen != null) {
            linea.put("image", urlImagen);
        }
        pedido.getLineItems().add(linea);
    }

    // Actualiza ventas_diarias y actividad_reciente tras crear pedido.
    private void registrarMetricasPedido(Connection con, int idPedido, double total) {
        java.sql.Savepoint sp = null;
        try {
            if (!con.getAutoCommit()) {
                sp = con.setSavepoint();
            }
            String sqlVd = "INSERT INTO ventas_diarias (fecha_venta, ventas_totales, pedidos_totales) " +
                    "VALUES (CURRENT_DATE, ?, 1) " +
                    "ON CONFLICT (fecha_venta) DO UPDATE SET " +
                    "ventas_totales = ventas_diarias.ventas_totales + EXCLUDED.ventas_totales, " +
                    "pedidos_totales = ventas_diarias.pedidos_totales + 1";
            try (PreparedStatement pstVd = con.prepareStatement(sqlVd)) {
                pstVd.setDouble(1, total);
                pstVd.executeUpdate();
            }

            String sqlAct = "INSERT INTO actividad_reciente (tipo, nombre_usuario, accion) VALUES ('venta', 'Sistema', ?)";
            try (PreparedStatement pstAct = con.prepareStatement(sqlAct)) {
                pstAct.setString(1, "Nuevo pedido registrado #" + idPedido + " por $" + Math.round(total));
                pstAct.executeUpdate();
            }
        } catch (SQLException e) {
            if (sp != null) {
                try { con.rollback(sp); } catch (SQLException ignored) {}
            }
        }
    }

    // Convierte objeto generico a String recortado o null.
    private String comoTexto(Object valor) {
        if (valor == null) return null;
        String texto = String.valueOf(valor).trim();
        return texto.isEmpty() ? null : texto;
    }

    // Convierte Number o String numerico a double seguro.
    private double comoDouble(Object valor, double porDefecto) {
        if (valor == null) return porDefecto;
        if (valor instanceof Number) return ((Number) valor).doubleValue();
        try {
            return Double.parseDouble(String.valueOf(valor).trim());
        } catch (NumberFormatException e) {
            return porDefecto;
        }
    }
}
