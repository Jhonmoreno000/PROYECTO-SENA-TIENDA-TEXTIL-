-- ==============================================================================
-- D&D Textil - Triggers, Funciones, Procedimientos Almacenados y Vistas
-- Archivo: BASE DE DATOS/04_triggers_procedimientos_vistas.sql
-- Script idempotente compatible con la lógica transaccional del backend Java.
-- ==============================================================================

-- ------------------------------------------------------------------------------
-- 1. FUNCIONES Y TRIGGERS DE INTEGRIDAD Y AUDITORÍA
-- ------------------------------------------------------------------------------

-- 1.1 Función para actualizar automáticamente la columna actualizado_en
CREATE OR REPLACE FUNCTION fn_actualizar_timestamp()
RETURNS TRIGGER AS $$
BEGIN
    NEW.actualizado_en = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

DROP TRIGGER IF EXISTS trg_actualizar_fecha_productos ON productos;
CREATE TRIGGER trg_actualizar_fecha_productos
BEFORE UPDATE ON productos
FOR EACH ROW
EXECUTE FUNCTION fn_actualizar_timestamp();

DROP TRIGGER IF EXISTS trg_actualizar_fecha_pedidos ON pedidos;
CREATE TRIGGER trg_actualizar_fecha_pedidos
BEFORE UPDATE ON pedidos
FOR EACH ROW
EXECUTE FUNCTION fn_actualizar_timestamp();

DROP TRIGGER IF EXISTS trg_actualizar_fecha_retazos ON retazos;
CREATE TRIGGER trg_actualizar_fecha_retazos
BEFORE UPDATE ON retazos
FOR EACH ROW
EXECUTE FUNCTION fn_actualizar_timestamp();

-- 1.2 Trigger de integridad: impedir stock negativo en productos
CREATE OR REPLACE FUNCTION fn_validar_stock_producto()
RETURNS TRIGGER AS $$
BEGIN
    IF NEW.stock IS NOT NULL AND NEW.stock < 0 THEN
        RAISE EXCEPTION 'Integridad textil: el stock del producto "%" (ID %) no puede ser negativo (%).',
            NEW.nombre, NEW.id, NEW.stock;
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

DROP TRIGGER IF EXISTS trg_validar_stock_no_negativo ON productos;
CREATE TRIGGER trg_validar_stock_no_negativo
BEFORE INSERT OR UPDATE OF stock ON productos
FOR EACH ROW
EXECUTE FUNCTION fn_validar_stock_producto();

-- 1.3 Trigger de auditoría automática al cambiar estado o estado_pago de pedidos
CREATE OR REPLACE FUNCTION fn_auditar_cambio_pedido()
RETURNS TRIGGER AS $$
BEGIN
    IF (OLD.estado IS DISTINCT FROM NEW.estado) OR (OLD.estado_pago IS DISTINCT FROM NEW.estado_pago) THEN
        INSERT INTO auditoria_sistema (usuario_id, rol, accion, recurso, detalles)
        VALUES (
            NEW.usuario_id,
            'SISTEMA_BD',
            'CAMBIO_ESTADO_PEDIDO',
            'pedidos/' || NEW.id,
            'Pedido #' || NEW.id ||
            ' | estado: ' || COALESCE(OLD.estado, 'NULL') || ' -> ' || COALESCE(NEW.estado, 'NULL') ||
            ' | estado_pago: ' || COALESCE(OLD.estado_pago, 'NULL') || ' -> ' || COALESCE(NEW.estado_pago, 'NULL')
        );
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

DROP TRIGGER IF EXISTS trg_auditar_cambio_estado_pedido ON pedidos;
CREATE TRIGGER trg_auditar_cambio_estado_pedido
AFTER UPDATE OF estado, estado_pago ON pedidos
FOR EACH ROW
EXECUTE FUNCTION fn_auditar_cambio_pedido();

-- ------------------------------------------------------------------------------
-- 2. FUNCIONES Y PROCEDIMIENTOS ALMACENADOS (PL/pgSQL)
-- ------------------------------------------------------------------------------

-- 2.1 Función utilitaria para calcular precio neto con descuento
CREATE OR REPLACE FUNCTION fn_precio_con_descuento(
    p_precio NUMERIC,
    p_descuento NUMERIC
)
RETURNS NUMERIC AS $$
DECLARE
    v_desc NUMERIC;
BEGIN
    IF p_precio IS NULL OR p_precio < 0 THEN
        RETURN 0.00;
    END IF;
    v_desc := LEAST(GREATEST(COALESCE(p_descuento, 0), 0), 100);
    RETURN ROUND((p_precio * (1 - v_desc / 100.0))::numeric, 2);
END;
$$ LANGUAGE plpgsql IMMUTABLE;

-- 2.2 Procedimiento almacenado para recalcular métricas de un vendedor/tienda
CREATE OR REPLACE PROCEDURE sp_recalcular_metricas_vendedor(
    IN p_vendedor_id INTEGER
)
LANGUAGE plpgsql
AS $$
DECLARE
    v_promedio NUMERIC(3,2);
    v_total_resenas INTEGER;
    v_metros_vendidos NUMERIC(12,2);
BEGIN
    SELECT COALESCE(ROUND(AVG(calificacion)::numeric, 2), 0.00), COUNT(*)
    INTO v_promedio, v_total_resenas
    FROM resenas_vendedor
    WHERE vendedor_id = p_vendedor_id;

    SELECT COALESCE(SUM(metros_vendidos), 0.00)
    INTO v_metros_vendidos
    FROM productos
    WHERE vendedor_id = p_vendedor_id;

    UPDATE perfiles_vendedor
    SET calificacion_promedio = v_promedio,
        total_resenas = v_total_resenas,
        total_ventas_metros = v_metros_vendidos,
        actualizado_en = CURRENT_TIMESTAMP
    WHERE vendedor_id = p_vendedor_id;
END;
$$;

-- 2.3 Procedimiento almacenado para convertir un sobrante (< 1.00 m) en retazo
CREATE OR REPLACE PROCEDURE sp_convertir_sobrante_a_retazo(
    IN p_producto_id INTEGER,
    IN p_largo_metros NUMERIC,
    IN p_descuento NUMERIC DEFAULT 40.00,
    IN p_lote VARCHAR DEFAULT 'LT-MANUAL',
    IN p_notas TEXT DEFAULT 'Retazo generado mediante procedimiento almacenado'
)
LANGUAGE plpgsql
AS $$
DECLARE
    v_precio_metro NUMERIC(12,2);
    v_ancho_txt VARCHAR(50);
    v_ancho_num NUMERIC(10,2) := 1.50;
    v_precio_orig NUMERIC(12,2);
    v_precio_liq NUMERIC(12,2);
    v_codigo VARCHAR(60);
BEGIN
    IF p_largo_metros IS NULL OR p_largo_metros <= 0 OR p_largo_metros >= 1.00 THEN
        RAISE EXCEPTION 'El largo del retazo debe ser mayor a 0 y menor a 1.00 m (recibido: %).', p_largo_metros;
    END IF;

    SELECT precio, ancho
    INTO v_precio_metro, v_ancho_txt
    FROM productos
    WHERE id = p_producto_id;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'No existe el producto con ID %.', p_producto_id;
    END IF;

    IF v_ancho_txt ~ '[0-9]+(\.[0-9]+)?' THEN
        v_ancho_num := (regexp_match(v_ancho_txt, '[0-9]+(\.[0-9]+)?'))[1]::NUMERIC(10,2);
    END IF;

    v_precio_orig := ROUND((v_precio_metro * p_largo_metros)::numeric, 2);
    v_precio_liq := fn_precio_con_descuento(v_precio_orig, p_descuento);
    v_codigo := 'RET-SP-' || p_producto_id || '-' || TO_CHAR(CLOCK_TIMESTAMP(), 'YYYYMMDDHH24MISSMS');

    INSERT INTO retazos (
        codigo_retazo, producto_id, largo_metros, ancho_metros,
        precio_original, precio_liquidacion, porcentaje_descuento,
        estado, lote_tintoreria, notas
    ) VALUES (
        v_codigo, p_producto_id, ROUND(p_largo_metros, 2), v_ancho_num,
        v_precio_orig, v_precio_liq, ROUND(COALESCE(p_descuento, 40.00), 2),
        'DISPONIBLE', p_lote, p_notas
    );
END;
$$;

-- ------------------------------------------------------------------------------
-- 3. VISTAS DE NEGOCIO Y REPORTES
-- ------------------------------------------------------------------------------

-- 3.1 Vista de catálogo de retazos disponibles con ahorro calculado
CREATE OR REPLACE VIEW v_catalogo_retazos_disponibles AS
SELECT
    r.id,
    r.codigo_retazo,
    r.producto_id,
    p.nombre AS nombre_tela,
    COALESCE(c.nombre, 'General') AS categoria,
    p.material,
    r.largo_metros,
    r.ancho_metros,
    r.precio_original,
    r.precio_liquidacion,
    r.porcentaje_descuento,
    (r.precio_original - r.precio_liquidacion) AS ahorro_cop,
    r.estado,
    r.lote_tintoreria,
    r.creado_en
FROM retazos r
JOIN productos p ON r.producto_id = p.id
LEFT JOIN categorias c ON p.categoria_id = c.id
WHERE UPPER(r.estado) = 'DISPONIBLE' AND p.activo = true;

-- 3.2 Vista resumen de ventas y comisiones por tienda / vendedor
CREATE OR REPLACE VIEW v_resumen_ventas_vendedor AS
SELECT
    u.id AS vendedor_id,
    COALESCE(pv.nombre_tienda, u.nombre) AS nombre_tienda,
    u.nombre AS nombre_vendedor,
    COALESCE(pv.ciudad, 'Colombia') AS ciudad,
    COALESCE(pv.calificacion_promedio, 0.00) AS calificacion_promedio,
    COALESCE(pv.total_ventas_metros, 0.00) AS total_ventas_metros,
    COUNT(ped.id) AS total_pedidos,
    COALESCE(SUM(ped.monto_total), 0.00) AS ventas_brutas_cop,
    COALESCE(SUM(ped.monto_comision_admin), 0.00) AS comision_plataforma_cop,
    COALESCE(SUM(ped.ganancia_neta_vendedor), 0.00) AS ganancia_neta_cop
FROM usuarios u
LEFT JOIN perfiles_vendedor pv ON pv.vendedor_id = u.id
LEFT JOIN pedidos ped ON ped.vendedor_id = u.id AND ped.estado_pago IN ('paid', 'APPROVED')
WHERE LOWER(u.rol) = 'vendedor'
GROUP BY u.id, pv.nombre_tienda, u.nombre, pv.ciudad, pv.calificacion_promedio, pv.total_ventas_metros;

-- 3.3 Vista de inventario crítico para alertas de reposición
CREATE OR REPLACE VIEW v_inventario_critico AS
SELECT
    p.id AS producto_id,
    p.nombre AS nombre_tela,
    COALESCE(c.nombre, 'General') AS categoria,
    p.stock AS stock_metros,
    p.precio AS precio_por_metro,
    COALESCE(pv.nombre_tienda, u.nombre, 'Sin tienda') AS tienda,
    CASE
        WHEN p.stock <= 0 THEN 'AGOTADO'
        WHEN p.stock < 5 THEN 'CRITICO'
        ELSE 'BAJO'
    END AS nivel_alerta
FROM productos p
LEFT JOIN categorias c ON p.categoria_id = c.id
LEFT JOIN usuarios u ON p.vendedor_id = u.id
LEFT JOIN perfiles_vendedor pv ON pv.vendedor_id = p.vendedor_id
WHERE p.activo = true AND p.stock <= 10
ORDER BY p.stock ASC, p.id ASC;
