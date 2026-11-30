-- ============================================================================
-- 02_datos_iniciales.sql — Población Completa de Datos Iniciales (33 Tablas)
-- D&D Textil Marketplace Multi-Vendedor (PostgreSQL 17)
-- ============================================================================

SET client_encoding = 'UTF8';

-- 1. CATEGORÍAS TEXTILES (Tabla 2)
INSERT INTO categorias (id, nombre, descripcion) VALUES
(1, 'Algodon', 'Telas de fibra natural de algodón peinado y orgánico'),
(2, 'Seda', 'Sedas naturales, gasas e importaciones de alta costura'),
(3, 'Lino', 'Linos frescos, orgánicos y tropicales para sastrería'),
(4, 'Lana', 'Lanas merino y tejidos térmicos de abrigo'),
(5, 'Poliester', 'Textiles técnicos, deportivos y microfibras de alto desempeño'),
(6, 'Terciopelo', 'Terciopelos de gala, tapicería y decoración de autor'),
(7, 'Dril', 'Driles industriales, elásticos y antifluidos para dotación'),
(8, 'Mezclilla', 'Denim rígido y elástico tejido en telar tradicional')
ON CONFLICT (id) DO UPDATE SET
    nombre = EXCLUDED.nombre,
    descripcion = EXCLUDED.descripcion;

SELECT pg_catalog.setval('public.categorias_id_seq', GREATEST(8, (SELECT COALESCE(MAX(id), 1) FROM categorias)), true);

-- 2. USUARIOS REALES DEL SISTEMA (Tabla 1)
INSERT INTO usuarios (nombre, correo, telefono, contrasena_hash, rol, activo, suspendido, tasa_comision) VALUES
('Anderson Moreno', 'admin@ddtextil.com', '+57 300 100 2030', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'administrador', true, false, NULL),
('Carlos Pérez', 'vendedor@ddtextil.com', '+57 301 482 1940', '56976bf24998ca63e35fe4f1e2469b5751d1856003e8d16fef0aafef496ed044', 'vendedor', true, false, 10.00),
('María González', 'maria.gonzalez@ddtextil.com', '+57 312 654 8821', '56976bf24998ca63e35fe4f1e2469b5751d1856003e8d16fef0aafef496ed044', 'vendedor', true, false, 10.00),
('Juan Cliente', 'cliente@gmail.com', '+57 300 123 4567', '09a31a7001e261ab1e056182a71d3cf57f582ca9a29cff5eb83be0f0549730a9', 'cliente', true, false, NULL),
('Cliente Demo', 'cliente@ddtextil.com', '+57 302 705 8951', '09a31a7001e261ab1e056182a71d3cf57f582ca9a29cff5eb83be0f0549730a9', 'cliente', true, false, NULL),
('Andrés Restrepo', 'andres.restrepo@hilosdelvalle.com', '+57 318 742 3319', '56976bf24998ca63e35fe4f1e2469b5751d1856003e8d16fef0aafef496ed044', 'vendedor', true, false, 10.00),
('Valentina Castro', 'valentina.castro@telasdelcaribe.com', '+57 300 915 4472', '56976bf24998ca63e35fe4f1e2469b5751d1856003e8d16fef0aafef496ed044', 'vendedor', true, false, 10.00),
('Camila Ruiz', 'camila.ruiz@correo.com', '+57 315 809 2214', '09a31a7001e261ab1e056182a71d3cf57f582ca9a29cff5eb83be0f0549730a9', 'cliente', true, false, NULL),
('Santiago Mendoza', 'santiago.mendoza@confeccionessur.co', '+57 311 450 9981', '09a31a7001e261ab1e056182a71d3cf57f582ca9a29cff5eb83be0f0549730a9', 'cliente', true, false, NULL)
ON CONFLICT (correo) DO UPDATE SET
    telefono = COALESCE(NULLIF(usuarios.telefono, ''), EXCLUDED.telefono),
    tasa_comision = COALESCE(usuarios.tasa_comision, EXCLUDED.tasa_comision);

SELECT pg_catalog.setval('public.usuarios_id_seq', GREATEST(9, (SELECT COALESCE(MAX(id), 1) FROM usuarios)), true);

-- 3. PERFILES PÚBLICOS DE VENDEDORES (Tabla 29)
INSERT INTO perfiles_vendedor (
    vendedor_id, nombre_tienda, slug_tienda, descripcion_bio, url_avatar, url_portada,
    ciudad, pais, especialidad, verificado, politica_envio, calificacion_promedio, total_resenas, total_ventas_metros
) VALUES
(
    (SELECT id FROM usuarios WHERE correo = 'vendedor@ddtextil.com'),
    'Textiles Pérez & Cía',
    'textiles-perez-cia',
    'Proveedores mayoristas y al detal de algodones peinados, driles industriales y sedas importadas con más de 15 años vistiendo confecciones en toda Latinoamérica.',
    '/images/hero-detail-1.webp',
    '/images/carousel-nueva-coleccion.webp',
    'Medellín',
    'Colombia',
    'Algodón Peinado, Dril y Seda Importada',
    true,
    'Despachos express en 24 horas hábiles desde Medellín. Cortes exactos certificados sin merma.',
    4.67, 3, 728.50
),
(
    (SELECT id FROM usuarios WHERE correo = 'maria.gonzalez@ddtextil.com'),
    'Casa Textil González',
    'casa-textil-gonzalez',
    'Boutique textil especializada en linos orgánicos certificados, lanas merino y gasas de alta costura para diseñadores y talleres exigentes.',
    '/images/hero-detail-2.webp',
    '/images/carousel-telas-exclusivas.webp',
    'Bogotá',
    'Colombia',
    'Lino Orgánico, Lana Merino y Alta Costura',
    true,
    'Envío asegurado nacional e internacional desde Bogotá. Muestras físicas disponibles bajo pedido.',
    5.00, 2, 622.00
),
(
    (SELECT id FROM usuarios WHERE correo = 'andres.restrepo@hilosdelvalle.com'),
    'Hilos del Valle Textil',
    'hilos-del-valle-textil',
    'Fábrica y distribuidora vallecaucana líder en mezclilla denim heavy, driles antifluido y textiles técnicos de alto rendimiento para dotación y moda urbana.',
    '/images/hero-detail-3.webp',
    '/images/hero-telas-premium.webp',
    'Cali',
    'Colombia',
    'Denim Heavy, Dril Técnico y Poliéster Deportivo',
    true,
    'Entrega en 24-48h a todo el país con control de calidad rollo a rollo y descuento por volumen.',
    4.50, 2, 425.00
),
(
    (SELECT id FROM usuarios WHERE correo = 'valentina.castro@telasdelcaribe.com'),
    'Telas & Seda del Caribe',
    'telas-y-seda-del-caribe',
    'Curaduría de linos tropicales frescos, terciopelos de autor y sedas satinadas inspiradas en la luz del Caribe colombiano para diseñadores de ocasión.',
    '/uploads/product_10_1775766963190.webp',
    '/images/carousel-ofertas-especiales.webp',
    'Barranquilla',
    'Colombia',
    'Lino Tropical, Terciopelo y Seda Satinada',
    true,
    'Despacho refrigerado contra humedad en empaque sellado. Envíos prioritarios a costa e interior.',
    5.00, 2, 340.00
)
ON CONFLICT (vendedor_id) DO UPDATE SET
    nombre_tienda = EXCLUDED.nombre_tienda,
    descripcion_bio = EXCLUDED.descripcion_bio,
    url_avatar = EXCLUDED.url_avatar,
    url_portada = EXCLUDED.url_portada,
    ciudad = EXCLUDED.ciudad,
    especialidad = EXCLUDED.especialidad,
    politica_envio = EXCLUDED.politica_envio;

-- 4. CATÁLOGO DE PRODUCTOS (Tabla 3)
INSERT INTO productos (id, nombre, categoria_id, precio, vendedor_id, descripcion, material, ancho, peso, cuidados, stock, destacado, activo, estado_moderacion, es_nueva_coleccion, es_exclusivo, es_oferta, porcentaje_descuento, metros_vendidos, calificacion_promedio, total_resenas) VALUES
(1, 'Algodón Premium', 1, 25000.00, (SELECT id FROM usuarios WHERE correo = 'vendedor@ddtextil.com'), 'Tela de algodón 100% natural, ideal para camisas y blusas.', 'Algodón 100%', '1.50m', '150g/m2', 'Lavar en frío, no blanquear', 100.00, true, true, 'approved', true, false, false, 0.00, 245.50, 4.90, 14),
(2, 'Seda Italiana', 2, 85000.00, (SELECT id FROM usuarios WHERE correo = 'vendedor@ddtextil.com'), 'Seda pura con acabado brillante, perfecta para vestidos de gala.', 'Seda pura', '1.40m', '80g/m2', 'Limpieza en seco únicamente', 50.00, true, true, 'approved', false, true, false, 0.00, 132.00, 4.85, 9),
(3, 'Lino Orgánico', 3, 45000.00, (SELECT id FROM usuarios WHERE correo = 'maria.gonzalez@ddtextil.com'), 'Lino fresco y transpirable para ropa de verano.', 'Lino orgánico', '1.50m', '200g/m2', 'No usar secadora', 80.00, false, true, 'approved', true, false, false, 0.00, 198.00, 4.95, 16),
(4, 'Lana Merino', 4, 65000.00, (SELECT id FROM usuarios WHERE correo = 'maria.gonzalez@ddtextil.com'), 'Lana suave y cálida, ideal para abrigos de invierno.', 'Lana merino', '1.60m', '300g/m2', 'Lavar a mano con agua tibia', 30.00, true, true, 'approved', false, true, false, 0.00, 84.00, 4.80, 7),
(5, 'Dril Elástico', 7, 35000.00, (SELECT id FROM usuarios WHERE correo = 'vendedor@ddtextil.com'), 'Dril resistente con toque de elasticidad para pantalones.', 'Algodón/Lycra 95/5', '1.50m', '250g/m2', 'Lavar a máquina en ciclo suave', 120.00, false, true, 'approved', false, false, true, 15.00, 175.00, 4.75, 11),
(6, 'Gasa de Seda', 2, 72000.00, (SELECT id FROM usuarios WHERE correo = 'maria.gonzalez@ddtextil.com'), 'Gasa ligera y transparente para pañuelos y cortinas.', 'Seda/Poliéster', '1.40m', '45g/m2', 'Lavar a mano', 60.00, true, true, 'approved', false, true, false, 0.00, 96.00, 4.90, 8),
(7, 'Tela Polar', 5, 22000.00, (SELECT id FROM usuarios WHERE correo = 'vendedor@ddtextil.com'), 'Tela polar suave para cobijas y chaquetas.', 'Poliéster 100%', '1.50m', '280g/m2', 'Lavar a máquina, no planchar', 150.00, false, true, 'approved', false, false, true, 12.00, 160.00, 4.65, 10),
(8, 'Oxford Camisa', 1, 38000.00, (SELECT id FROM usuarios WHERE correo = 'maria.gonzalez@ddtextil.com'), 'Tela oxford clásica para camisas formales.', 'Algodón peinado', '1.50m', '130g/m2', 'Planchar a temperatura media', 90.00, false, true, 'approved', true, false, false, 0.00, 210.00, 4.88, 12),
(9, 'Retazo Algodón', 1, 15000.00, (SELECT id FROM usuarios WHERE correo = 'vendedor@ddtextil.com'), 'Retazo de algodón premium en liquidación (-40%), ideal para muestras y confección pequeña.', 'Algodón', '1.40m', '150g/m2', 'Lavar a máquina', 3.00, false, true, 'approved', false, false, true, 40.00, 64.00, 4.70, 5),
(10, 'Seda Cruda', 2, 95000.00, (SELECT id FROM usuarios WHERE correo = 'vendedor@ddtextil.com'), 'Seda cruda sin teñir, última pieza disponible.', 'Seda pura', '1.10m', '60g/m2', 'Limpieza en seco', 8.00, false, true, 'approved', false, true, false, 0.00, 52.00, 4.95, 4),
(11, 'Lino Arrugado', 3, 38000.00, (SELECT id FROM usuarios WHERE correo = 'vendedor@ddtextil.com'), 'Lino con textura arrugada natural.', 'Lino', '1.50m', '180g/m2', 'Planchar en caliente', 25.00, false, true, 'approved', false, false, true, 10.00, 115.00, 4.60, 6),
(12, 'Lana Bebé', 4, 72000.00, (SELECT id FROM usuarios WHERE correo = 'maria.gonzalez@ddtextil.com'), 'Lana ultra suave para ropa de bebé. Quedan pocos metros.', 'Lana merino', '1.30m', '200g/m2', 'Lavar a mano', 5.00, false, true, 'approved', true, false, false, 0.00, 34.00, 4.85, 5),
(13, 'Algodón Estampado', 1, 28000.00, (SELECT id FROM usuarios WHERE correo = 'maria.gonzalez@ddtextil.com'), 'Algodón con estampado floral, edición limitada.', 'Algodón', '1.45m', '130g/m2', 'Lavar a máquina', 12.00, false, true, 'approved', true, false, false, 0.00, 48.00, 4.75, 4),
(14, 'Mezclilla Denim Heavy 14oz', 8, 41000.00, (SELECT id FROM usuarios WHERE correo = 'andres.restrepo@hilosdelvalle.com'), 'Mezclilla rígida tejida en telar tradicional de 14 onzas para jeans, chaquetas y overoles.', 'Algodón 100%', '1.50m', '420g/m2', 'Lavar al revés con colores oscuros', 140.00, true, true, 'approved', true, false, false, 0.00, 165.00, 4.90, 9),
(15, 'Dril Técnico Antifluido', 7, 32500.00, (SELECT id FROM usuarios WHERE correo = 'andres.restrepo@hilosdelvalle.com'), 'Dril industrial con repelencia a líquidos ideal para dotación empresarial y ropa utilitaria.', 'Algodón 65% / Poliéster 35%', '1.55m', '260g/m2', 'No usar suavizante para preservar acabado', 180.00, false, true, 'approved', false, false, true, 12.00, 140.00, 4.75, 7),
(16, 'Poliéster Deportivo Dry-Fit', 5, 19500.00, (SELECT id FROM usuarios WHERE correo = 'andres.restrepo@hilosdelvalle.com'), 'Microfibra transpirable de secado ultrarrápido con protección UV para líneas deportivas.', 'Microfibra Poliéster', '1.60m', '145g/m2', 'Lavado en agua fría', 210.00, false, true, 'approved', true, false, false, 0.00, 120.00, 4.80, 6),
(17, 'Lino Tropical Caribeño', 3, 43000.00, (SELECT id FROM usuarios WHERE correo = 'valentina.castro@telasdelcaribe.com'), 'Lino liviano de fibra larga pensado para guayaberas, vestidos frescos y sastrería de clima cálido.', 'Lino 85% / Viscosa 15%', '1.48m', '170g/m2', 'Planchado a vapor suave', 95.00, true, true, 'approved', true, false, true, 10.00, 178.00, 4.95, 11),
(18, 'Terciopelo Esmeralda Real', 6, 92000.00, (SELECT id FROM usuarios WHERE correo = 'valentina.castro@telasdelcaribe.com'), 'Terciopelo denso de pelo corto y brillo sedoso para alta costura y decoración de lujo.', 'Seda / Rayón Viscosa', '1.40m', '340g/m2', 'Limpieza profesional en seco', 36.00, true, true, 'approved', false, true, false, 0.00, 74.00, 4.90, 5),
(19, 'Seda Satinada Champagne', 2, 79000.00, (SELECT id FROM usuarios WHERE correo = 'valentina.castro@telasdelcaribe.com'), 'Seda satinada fluida con caída elegante en tono champaña natural para novias y gala.', 'Seda Mulberry', '1.40m', '90g/m2', 'Lavar en seco únicamente', 54.00, false, true, 'approved', false, false, false, 0.00, 88.00, 4.85, 6)
ON CONFLICT (id) DO UPDATE SET
    vendedor_id = EXCLUDED.vendedor_id,
    precio = EXCLUDED.precio,
    stock = EXCLUDED.stock,
    activo = EXCLUDED.activo,
    porcentaje_descuento = EXCLUDED.porcentaje_descuento,
    metros_vendidos = EXCLUDED.metros_vendidos,
    calificacion_promedio = EXCLUDED.calificacion_promedio,
    total_resenas = EXCLUDED.total_resenas;

SELECT pg_catalog.setval('public.productos_id_seq', GREATEST(19, (SELECT COALESCE(MAX(id), 1) FROM productos)), true);

-- 5. IMÁGENES DE PRODUCTOS (Tabla 4)
DELETE FROM imagenes_producto;
INSERT INTO imagenes_producto (producto_id, url_imagen, orden_visualizacion) VALUES
(1, '/uploads/product_12_1775767112691.jpg', 0),
(2, '/uploads/product_16_1775766690228.webp', 0),
(3, '/uploads/product_14_1775766898975.webp', 0),
(4, '/uploads/product_14_1775766898975.webp', 0),
(5, '/uploads/product_10_1775767265179.jpg', 0),
(6, '/uploads/product_16_1775766690228.webp', 0),
(7, '/uploads/product_15_1775767332095.jpg', 0),
(8, '/uploads/product_12_1775767112691.jpg', 0),
(9, '/uploads/product_9_1775766848979.jpg', 0),
(10, '/uploads/product_10_1775766963190.webp', 0),
(11, '/uploads/product_11_1775767027618.jpg', 0),
(12, '/uploads/product_15_1775767332095.jpg', 0),
(13, '/uploads/product_13_1777056293881.jpg', 0),
(14, '/uploads/product_11_1775767027618.jpg', 0),
(15, '/uploads/product_10_1775767265179.jpg', 0),
(16, '/uploads/product_15_1775767332095.jpg', 0),
(17, '/uploads/product_14_1775766898975.webp', 0),
(18, '/uploads/product_10_1775766963190.webp', 0),
(19, '/uploads/product_16_1775766690228.webp', 0);

-- 6. LOTES DE INVENTARIO (Tabla 5)
INSERT INTO lotes_inventario (id, producto_id, numero_lote, metros_recibidos, metros_actuales, costo_por_metro, proveedor, estado, fecha_recepcion, notas) VALUES
(1, 1, 'LOT-2026-ALG01', 120.00, 100.00, 15000.00, 'Textiles Pérez & Cía', 'active', '2026-06-01', 'Lote inicial de Algodón Premium'),
(2, 2, 'LOT-2026-SED01', 60.00, 50.00, 52000.00, 'Textiles Pérez & Cía', 'active', '2026-06-05', 'Seda importada grado A'),
(3, 3, 'LOT-2026-LIN01', 100.00, 80.00, 28000.00, 'Casa Textil González', 'active', '2026-06-10', 'Lino orgánico certificado'),
(4, 4, 'LOT-2026-LAN01', 40.00, 30.00, 42000.00, 'Casa Textil González', 'low', '2026-06-12', 'Lote de Lana Merino'),
(5, 5, 'LOT-2026-DRL01', 150.00, 120.00, 21000.00, 'Textiles Pérez & Cía', 'active', '2026-06-15', 'Dril elástico industrial'),
(6, 9, 'LOT-2026-RET09', 45.00, 3.00, 7440.00, 'Textiles Pérez & Cía', 'critical', '2026-06-18', 'Lote con stock crítico para reposición prioritaria'),
(7, 12, 'LOT-2026-LNB12', 40.00, 5.00, 44640.00, 'Casa Textil González', 'critical', '2026-06-20', 'Lana Bebé en nivel crítico de inventario'),
(8, 14, 'LOT-2026-DNM14', 180.00, 140.00, 25420.00, 'Hilos del Valle Textil', 'active', '2026-06-22', 'Lote principal Mezclilla Denim Heavy 14oz'),
(9, 17, 'LOT-2026-LTC17', 120.00, 95.00, 26660.00, 'Telas & Seda del Caribe', 'active', '2026-06-25', 'Lino Tropical Caribeño lote costero')
ON CONFLICT (id) DO UPDATE SET
    metros_actuales = EXCLUDED.metros_actuales,
    proveedor = EXCLUDED.proveedor,
    estado = EXCLUDED.estado;

SELECT pg_catalog.setval('public.lotes_inventario_id_seq', GREATEST(9, (SELECT COALESCE(MAX(id), 1) FROM lotes_inventario)), true);

-- 7. ROLLOS TEXTILES FÍSICOS Y RETAZOS (Tabla 26)
INSERT INTO rollos_textil (codigo_rollo, producto_id, metraje_inicial, metraje_remanente, lote_tintoreria, estado, ubicacion_bodega) VALUES
('ROL-001', 3, 50.00, 45.00, 'LOT-2026-LIN01', 'disponible', 'PAS-02-EST-04'),
('ROL-002', 1, 100.00, 100.00, 'LOT-2026-ALG01', 'disponible', 'PAS-01-EST-01'),
('ROL-003', 2, 60.00, 50.00, 'LOT-2026-SED01', 'disponible', 'PAS-03-EST-02'),
('ROL-004', 4, 40.00, 30.00, 'LOT-2026-LAN01', 'disponible', 'PAS-04-EST-01'),
('ROL-005', 5, 150.00, 120.00, 'LOT-2026-DRL01', 'disponible', 'PAS-01-EST-05'),
('ROL-006', 14, 150.00, 140.00, 'LOT-2026-DNM14', 'disponible', 'PAS-05-EST-01'),
('ROL-007', 17, 100.00, 95.00, 'LOT-2026-LTC17', 'disponible', 'PAS-06-EST-02'),
('ROL-008', 9, 10.00, 0.85, 'LOT-2026-RET09', 'retazo_liquidado', 'PAS-01-LIQ-01')
ON CONFLICT (codigo_rollo) DO UPDATE SET
    metraje_remanente = EXCLUDED.metraje_remanente,
    estado = EXCLUDED.estado,
    ubicacion_bodega = EXCLUDED.ubicacion_bodega;

-- 8. EVENTOS REALES DE MERMA (Tabla 6)
DELETE FROM eventos_merma;
INSERT INTO eventos_merma (producto_id, id_lote, metros_perdidos, motivo, descripcion, impacto_costo, responsable, usuario_id) VALUES
(1, 'LOT-2026-ALG01', 4.50, 'cutting_error', 'Descuadre inicial de mesa en trazado de lote Algodón Premium.', 67500.00, 'Carlos Pérez', (SELECT id FROM usuarios WHERE correo = 'vendedor@ddtextil.com')),
(5, 'LOT-2026-DRL01', 3.20, 'factory_defect', 'Falla de tejeduría en orillo registrada al recibir rollo de Dril Elástico.', 67200.00, 'Carlos Pérez', (SELECT id FROM usuarios WHERE correo = 'vendedor@ddtextil.com')),
(4, 'LOT-2026-LAN01', 2.80, 'quality_control', 'Muestras técnicas de laboratorio textil extraídas de Lana Merino.', 117600.00, 'María González', (SELECT id FROM usuarios WHERE correo = 'maria.gonzalez@ddtextil.com')),
(14, 'LOT-2026-DNM14', 5.00, 'damaged', 'Humedad superficial detectada en extremo de rollo Mezclilla Denim 14oz.', 127100.00, 'Andrés Restrepo', (SELECT id FROM usuarios WHERE correo = 'andres.restrepo@hilosdelvalle.com')),
(17, 'LOT-2026-LTC17', 2.50, 'cutting_error', 'Ajuste por sesgo de trama en punta inicial de Lino Tropical Caribeño.', 66650.00, 'Valentina Castro', (SELECT id FROM usuarios WHERE correo = 'valentina.castro@telasdelcaribe.com'));

-- 9. UMBRALES DE STOCK (Tabla 7)
INSERT INTO umbrales_stock (tipo_tela, metros_minimos, alerta_activa) VALUES
('Algodón Premium', 20.00, true),
('Seda Italiana', 15.00, true),
('Lino Orgánico', 25.00, true),
('Lana Merino', 10.00, true),
('Dril Elástico', 30.00, true),
('Mezclilla Denim Heavy 14oz', 35.00, true),
('Lino Tropical Caribeño', 20.00, true),
('Terciopelo Esmeralda Real', 12.00, true)
ON CONFLICT (tipo_tela) DO UPDATE SET
    metros_minimos = EXCLUDED.metros_minimos,
    alerta_activa = EXCLUDED.alerta_activa;

-- 10. CUPONES Y CATEGORÍAS DE CUPÓN (Tablas 8 y 9)
INSERT INTO cupones (codigo, tipo_descuento, valor_descuento, compra_minima, usos_maximos, conteo_usos, activo) VALUES
('DESCUENTO10', 'percentage', 10.00, 100000.00, 100, 4, true),
('BIENVENIDA20', 'percentage', 20.00, 150000.00, 50, 2, true),
('MAYORISTA15', 'percentage', 15.00, 300000.00, 200, 6, true)
ON CONFLICT (codigo) DO UPDATE SET
    valor_descuento = EXCLUDED.valor_descuento,
    compra_minima = EXCLUDED.compra_minima,
    activo = EXCLUDED.activo;

SELECT pg_catalog.setval('public.cupones_id_seq', GREATEST(3, (SELECT COALESCE(MAX(id), 1) FROM cupones)), true);

DELETE FROM categorias_cupon;
INSERT INTO categorias_cupon (cupon_id, categoria_id) VALUES
((SELECT id FROM cupones WHERE codigo = 'DESCUENTO10'), 1),
((SELECT id FROM cupones WHERE codigo = 'DESCUENTO10'), 3),
((SELECT id FROM cupones WHERE codigo = 'BIENVENIDA20'), 2),
((SELECT id FROM cupones WHERE codigo = 'MAYORISTA15'), 7),
((SELECT id FROM cupones WHERE codigo = 'MAYORISTA15'), 8)
ON CONFLICT DO NOTHING;

-- 11. LIBRETA DE DIRECCIONES DE USUARIOS (Tabla 28)
DELETE FROM direcciones_usuario;
INSERT INTO direcciones_usuario (usuario_id, etiqueta, nombre_destinatario, telefono, direccion, ciudad, departamento, codigo_postal, predeterminada) VALUES
((SELECT id FROM usuarios WHERE correo = 'cliente@gmail.com'), 'Taller Principal', 'Juan Cliente', '+57 300 123 4567', 'Cra 43A # 1-50 Torre Empresarial Poblado Of. 402', 'Medellín', 'Antioquia', '050021', true),
((SELECT id FROM usuarios WHERE correo = 'cliente@ddtextil.com'), 'Bodega Confección', 'Cliente Demo D&D', '+57 302 705 8951', 'Calle 82 # 11-37 Zona T Local 104', 'Bogotá', 'Cundinamarca', '110221', true),
((SELECT id FROM usuarios WHERE correo = 'camila.ruiz@correo.com'), 'Atelier Camila Ruiz', 'Camila Ruiz', '+57 315 809 2214', 'Av. 6N # 28N-102 Barrio Santa Mónica', 'Cali', 'Valle del Cauca', '760046', true),
((SELECT id FROM usuarios WHERE correo = 'santiago.mendoza@confeccionessur.co'), 'Planta Industrial Sur', 'Santiago Mendoza', '+57 311 450 9981', 'Cra 54 # 72-125 El Prado', 'Barranquilla', 'Atlántico', '080020', true);

-- 12. PEDIDOS REALES MULTI-VENDEDOR CON TRAZABILIDAD Y COMISIONES (Tabla 10)
INSERT INTO pedidos (
    usuario_id, vendedor_id, nombre_cliente, correo_cliente, telefono_cliente, documento_cliente,
    direccion_envio, ciudad_envio, departamento_envio, monto_total, subtotal, monto_impuesto, costo_envio,
    monto_descuento, codigo_cupon, estado, metodo_pago, estado_pago, referencia_pago, monto_centavos,
    moneda, wompi_transaccion_id, pagado_en, transportadora, numero_guia, grupo_checkout,
    porcentaje_comision, monto_comision_admin, ganancia_neta_vendedor, notas, creado_en, actualizado_en
) VALUES
(
    (SELECT id FROM usuarios WHERE correo = 'cliente@gmail.com'),
    (SELECT id FROM usuarios WHERE correo = 'vendedor@ddtextil.com'),
    'Juan Cliente', 'cliente@gmail.com', '+57 300 123 4567', '1037612890',
    'Cra 43A # 1-50 Torre Empresarial Poblado Of. 402', 'Medellín', 'Antioquia',
    505750.00, 425000.00, 80750.00, 0.00, 0.00, NULL,
    'delivered', 'wompi', 'APPROVED', 'PED-101-1794340001', 50575000,
    'COP', 'WMP-TRX-900101', CURRENT_TIMESTAMP - INTERVAL '3 days',
    'Coordinadora Mercantil', 'CRD-7845120091', 'CHK-2026-0001',
    10.00, 42500.00, 382500.00,
    'Corte continuo certificado de rollo ROL-003 sin empalmes.',
    CURRENT_TIMESTAMP - INTERVAL '3 days', CURRENT_TIMESTAMP - INTERVAL '1 day'
),
(
    (SELECT id FROM usuarios WHERE correo = 'cliente@ddtextil.com'),
    (SELECT id FROM usuarios WHERE correo = 'vendedor@ddtextil.com'),
    'Cliente Demo', 'cliente@ddtextil.com', '+57 302 705 8951', '1018452310',
    'Calle 82 # 11-37 Zona T Local 104', 'Bogotá', 'Cundinamarca',
    416500.00, 350000.00, 66500.00, 0.00, 0.00, NULL,
    'shipped', 'card', 'APPROVED', 'PED-102-1794340002', 41650000,
    'COP', 'WMP-TRX-900102', CURRENT_TIMESTAMP - INTERVAL '2 days',
    'Servientrega Premier', 'SRV-9920148823', 'CHK-2026-0002',
    10.00, 35000.00, 315000.00,
    'Despachado en tubo rígido protector desde bodega Medellín.',
    CURRENT_TIMESTAMP - INTERVAL '2 days', CURRENT_TIMESTAMP - INTERVAL '12 hours'
),
(
    (SELECT id FROM usuarios WHERE correo = 'cliente@gmail.com'),
    (SELECT id FROM usuarios WHERE correo = 'maria.gonzalez@ddtextil.com'),
    'Juan Cliente', 'cliente@gmail.com', '+57 300 123 4567', '1037612890',
    'Cra 43A # 1-50 Torre Empresarial Poblado Of. 402', 'Medellín', 'Antioquia',
    535500.00, 450000.00, 85500.00, 0.00, 0.00, NULL,
    'cutting', 'nequi', 'APPROVED', 'PED-103-1794340003', 53550000,
    'COP', 'WMP-TRX-900103', CURRENT_TIMESTAMP - INTERVAL '18 hours',
    'TCC Carga Textil', 'TCC-5540192834', 'CHK-2026-0003',
    10.00, 45000.00, 405000.00,
    'En mesa de corte láser sobre rollo maestro ROL-001.',
    CURRENT_TIMESTAMP - INTERVAL '18 hours', CURRENT_TIMESTAMP - INTERVAL '6 hours'
),
(
    (SELECT id FROM usuarios WHERE correo = 'cliente@ddtextil.com'),
    (SELECT id FROM usuarios WHERE correo = 'maria.gonzalez@ddtextil.com'),
    'Cliente Demo', 'cliente@ddtextil.com', '+57 302 705 8951', '1018452310',
    'Calle 82 # 11-37 Zona T Local 104', 'Bogotá', 'Cundinamarca',
    309400.00, 260000.00, 49400.00, 0.00, 0.00, NULL,
    'delivered', 'pse', 'APPROVED', 'PED-104-1794340004', 30940000,
    'COP', 'WMP-TRX-900104', CURRENT_TIMESTAMP - INTERVAL '4 days',
    'Inter Rapidísimo', 'INT-2400918273', 'CHK-2026-0004',
    10.00, 26000.00, 234000.00,
    'Entregado en portería principal con acta de conformidad de metraje.',
    CURRENT_TIMESTAMP - INTERVAL '4 days', CURRENT_TIMESTAMP - INTERVAL '2 days'
),
(
    (SELECT id FROM usuarios WHERE correo = 'camila.ruiz@correo.com'),
    (SELECT id FROM usuarios WHERE correo = 'andres.restrepo@hilosdelvalle.com'),
    'Camila Ruiz', 'camila.ruiz@correo.com', '+57 315 809 2214', '1144092318',
    'Av. 6N # 28N-102 Barrio Santa Mónica', 'Cali', 'Valle del Cauca',
    487900.00, 410000.00, 77900.00, 0.00, 0.00, NULL,
    'packed', 'wompi', 'APPROVED', 'PED-105-1794340005', 48790000,
    'COP', 'WMP-TRX-900105', CURRENT_TIMESTAMP - INTERVAL '10 hours',
    'Coordinadora Mercantil', 'CRD-7845199402', 'CHK-2026-0005',
    10.00, 41000.00, 369000.00,
    'Rollo ROL-006 cortado y sellado al vacío con etiqueta térmica QR.',
    CURRENT_TIMESTAMP - INTERVAL '10 hours', CURRENT_TIMESTAMP - INTERVAL '2 hours'
)
ON CONFLICT (referencia_pago) DO UPDATE SET
    transportadora = EXCLUDED.transportadora,
    numero_guia = EXCLUDED.numero_guia,
    estado = EXCLUDED.estado,
    notas = EXCLUDED.notas,
    porcentaje_comision = EXCLUDED.porcentaje_comision,
    monto_comision_admin = EXCLUDED.monto_comision_admin,
    ganancia_neta_vendedor = EXCLUDED.ganancia_neta_vendedor;

SELECT pg_catalog.setval('public.pedidos_id_seq', GREATEST(5, (SELECT COALESCE(MAX(id), 1) FROM pedidos)), true);

-- 13. ÍTEMS DE PEDIDO (Tabla 11)
DELETE FROM items_pedido;
INSERT INTO items_pedido (pedido_id, producto_id, cantidad, precio_por_metro, subtotal) VALUES
((SELECT id FROM pedidos WHERE referencia_pago = 'PED-101-1794340001'), 2, 5.00, 85000.00, 425000.00),
((SELECT id FROM pedidos WHERE referencia_pago = 'PED-102-1794340002'), 5, 10.00, 35000.00, 350000.00),
((SELECT id FROM pedidos WHERE referencia_pago = 'PED-103-1794340003'), 3, 10.00, 45000.00, 450000.00),
((SELECT id FROM pedidos WHERE referencia_pago = 'PED-104-1794340004'), 4, 4.00, 65000.00, 260000.00),
((SELECT id FROM pedidos WHERE referencia_pago = 'PED-105-1794340005'), 14, 10.00, 41000.00, 410000.00);

-- 14. BITÁCORA REAL DE SEGUIMIENTO DE PEDIDOS (Tabla 33)
DELETE FROM eventos_seguimiento_pedido;
INSERT INTO eventos_seguimiento_pedido (pedido_id, estado, titulo, descripcion, ubicacion, responsable, codigo_rollo, transportadora, numero_guia, creado_en) VALUES
((SELECT id FROM pedidos WHERE referencia_pago = 'PED-101-1794340001'), 'paid', 'Pago aprobado en Wompi', 'Transacción WMP-TRX-900101 verificada con firma SHA-256.', 'Pasarela Wompi Colombia', 'Sistema Automático Wompi', NULL, NULL, NULL, CURRENT_TIMESTAMP - INTERVAL '72 hours'),
((SELECT id FROM pedidos WHERE referencia_pago = 'PED-101-1794340001'), 'cutting', 'Corte continuo en mesa', 'Corte de 5.00 m continuos ejecutado sobre rollo ROL-003 (Lote LOT-2026-SED01).', 'Bodega Textiles Pérez & Cía - Medellín', 'Carlos Pérez', 'ROL-003', NULL, NULL, CURRENT_TIMESTAMP - INTERVAL '66 hours'),
((SELECT id FROM pedidos WHERE referencia_pago = 'PED-101-1794340001'), 'packed', 'Empaque sellado y etiquetado QR', 'Tela protegida en tubo rígido anti-humedad con etiqueta térmica QR verificada.', 'Bodega Textiles Pérez & Cía - Medellín', 'Carlos Pérez', 'ROL-003', 'Coordinadora Mercantil', 'CRD-7845120091', CURRENT_TIMESTAMP - INTERVAL '60 hours'),
((SELECT id FROM pedidos WHERE referencia_pago = 'PED-101-1794340001'), 'shipped', 'Despachado con transportadora', 'Entregado a Coordinadora Mercantil con guía CRD-7845120091.', 'Hub Logístico Medellín', 'Coordinadora Mercantil', 'ROL-003', 'Coordinadora Mercantil', 'CRD-7845120091', CURRENT_TIMESTAMP - INTERVAL '48 hours'),
((SELECT id FROM pedidos WHERE referencia_pago = 'PED-101-1794340001'), 'delivered', 'Pedido entregado al cliente', 'Recibido conforme en Cra 43A # 1-50 Of. 402 (Medellín).', 'Medellín, Antioquia', 'Juan Cliente', 'ROL-003', 'Coordinadora Mercantil', 'CRD-7845120091', CURRENT_TIMESTAMP - INTERVAL '24 hours'),

((SELECT id FROM pedidos WHERE referencia_pago = 'PED-102-1794340002'), 'paid', 'Pago aprobado en Wompi', 'Transacción WMP-TRX-900102 acreditada exitosamente.', 'Pasarela Wompi Colombia', 'Sistema Automático Wompi', NULL, NULL, NULL, CURRENT_TIMESTAMP - INTERVAL '48 hours'),
((SELECT id FROM pedidos WHERE referencia_pago = 'PED-102-1794340002'), 'cutting', 'Corte continuo en mesa', 'Corte de 10.00 m de Dril Elástico desde rollo maestro ROL-005 (Lote LOT-2026-DRL01).', 'Bodega Textiles Pérez & Cía - Medellín', 'Carlos Pérez', 'ROL-005', NULL, NULL, CURRENT_TIMESTAMP - INTERVAL '36 hours'),
((SELECT id FROM pedidos WHERE referencia_pago = 'PED-102-1794340002'), 'packed', 'Empaque sellado y etiquetado QR', 'Empaque industrial sellado y rotulado con código QR.', 'Bodega Textiles Pérez & Cía - Medellín', 'Carlos Pérez', 'ROL-005', 'Servientrega Premier', 'SRV-9920148823', CURRENT_TIMESTAMP - INTERVAL '24 hours'),
((SELECT id FROM pedidos WHERE referencia_pago = 'PED-102-1794340002'), 'shipped', 'En tránsito nacional', 'Viajando hacia Bogotá con Servientrega Premier (Guía SRV-9920148823).', 'Ruta Medellín - Bogotá', 'Servientrega Premier', 'ROL-005', 'Servientrega Premier', 'SRV-9920148823', CURRENT_TIMESTAMP - INTERVAL '12 hours'),

((SELECT id FROM pedidos WHERE referencia_pago = 'PED-103-1794340003'), 'paid', 'Pago aprobado vía Nequi Wompi', 'Transacción WMP-TRX-900103 verificada.', 'Pasarela Wompi Colombia', 'Sistema Automático Wompi', NULL, NULL, NULL, CURRENT_TIMESTAMP - INTERVAL '18 hours'),
((SELECT id FROM pedidos WHERE referencia_pago = 'PED-103-1794340003'), 'cutting', 'En mesa de corte textil', 'Iniciado corte continuo de 10.00 m de Lino Orgánico sobre rollo ROL-001 (Lote LOT-2026-LIN01).', 'Atelier Casa Textil González - Bogotá', 'María González', 'ROL-001', 'TCC Carga Textil', 'TCC-5540192834', CURRENT_TIMESTAMP - INTERVAL '6 hours'),

((SELECT id FROM pedidos WHERE referencia_pago = 'PED-104-1794340004'), 'paid', 'Pago PSE confirmado', 'Transacción WMP-TRX-900104 aprobada.', 'Pasarela Wompi Colombia', 'Sistema Automático Wompi', NULL, NULL, NULL, CURRENT_TIMESTAMP - INTERVAL '96 hours'),
((SELECT id FROM pedidos WHERE referencia_pago = 'PED-104-1794340004'), 'cutting', 'Corte continuo verificado', 'Corte de 4.00 m de Lana Merino sobre rollo ROL-004 (Lote LOT-2026-LAN01).', 'Atelier Casa Textil González - Bogotá', 'María González', 'ROL-004', NULL, NULL, CURRENT_TIMESTAMP - INTERVAL '84 hours'),
((SELECT id FROM pedidos WHERE referencia_pago = 'PED-104-1794340004'), 'packed', 'Empaque térmico completado', 'Rollo empacado con protección antihumedad y etiqueta QR.', 'Atelier Casa Textil González - Bogotá', 'María González', 'ROL-004', 'Inter Rapidísimo', 'INT-2400918273', CURRENT_TIMESTAMP - INTERVAL '76 hours'),
((SELECT id FROM pedidos WHERE referencia_pago = 'PED-104-1794340004'), 'shipped', 'Despachado en reparto urbano', 'Asignado a Inter Rapidísimo con guía INT-2400918273.', 'Centro Logístico Bogotá', 'Inter Rapidísimo', 'ROL-004', 'Inter Rapidísimo', 'INT-2400918273', CURRENT_TIMESTAMP - INTERVAL '60 hours'),
((SELECT id FROM pedidos WHERE referencia_pago = 'PED-104-1794340004'), 'delivered', 'Entregado satisfactoriamente', 'Entregado en Calle 82 # 11-37 Local 104 (Bogotá).', 'Bogotá D.C.', 'Cliente Demo', 'ROL-004', 'Inter Rapidísimo', 'INT-2400918273', CURRENT_TIMESTAMP - INTERVAL '48 hours'),

((SELECT id FROM pedidos WHERE referencia_pago = 'PED-105-1794340005'), 'paid', 'Pago aprobado en Wompi', 'Transacción WMP-TRX-900105 confirmada.', 'Pasarela Wompi Colombia', 'Sistema Automático Wompi', NULL, NULL, NULL, CURRENT_TIMESTAMP - INTERVAL '10 hours'),
((SELECT id FROM pedidos WHERE referencia_pago = 'PED-105-1794340005'), 'cutting', 'Corte industrial Denim 14oz', 'Corte continuo de 10.00 m ejecutado sobre rollo ROL-006 (Lote LOT-2026-DNM14).', 'Planta Hilos del Valle Textil - Cali', 'Andrés Restrepo', 'ROL-006', NULL, NULL, CURRENT_TIMESTAMP - INTERVAL '5 hours'),
((SELECT id FROM pedidos WHERE referencia_pago = 'PED-105-1794340005'), 'packed', 'Empacado y listo para recolección', 'Etiqueta térmica QR adherida; guía CRD-7845199402 generada con Coordinadora Mercantil.', 'Planta Hilos del Valle Textil - Cali', 'Andrés Restrepo', 'ROL-006', 'Coordinadora Mercantil', 'CRD-7845199402', CURRENT_TIMESTAMP - INTERVAL '2 hours');

-- 15. BITÁCORA DE EVENTOS DE PAGO WOMPI (Tabla 27)
DELETE FROM eventos_pago_wompi;
INSERT INTO eventos_pago_wompi (referencia_pago, transaccion_id, estado, origen, resultado, carga_util) VALUES
('PED-101-1794340001', 'WMP-TRX-900101', 'APPROVED', 'WEBHOOK', 'CONFIRMED_ACID', '{"event":"transaction.updated","reference":"PED-101-1794340001","status":"APPROVED","amount_in_cents":50575000,"currency":"COP"}'),
('PED-102-1794340002', 'WMP-TRX-900102', 'APPROVED', 'WEBHOOK', 'CONFIRMED_ACID', '{"event":"transaction.updated","reference":"PED-102-1794340002","status":"APPROVED","amount_in_cents":41650000,"currency":"COP"}'),
('PED-103-1794340003', 'WMP-TRX-900103', 'APPROVED', 'CONFIRM_API', 'CONFIRMED_ACID', '{"event":"transaction.updated","reference":"PED-103-1794340003","status":"APPROVED","amount_in_cents":53550000,"currency":"COP"}'),
('PED-104-1794340004', 'WMP-TRX-900104', 'APPROVED', 'WEBHOOK', 'CONFIRMED_ACID', '{"event":"transaction.updated","reference":"PED-104-1794340004","status":"APPROVED","amount_in_cents":30940000,"currency":"COP"}'),
('PED-105-1794340005', 'WMP-TRX-900105', 'APPROVED', 'WEBHOOK', 'CONFIRMED_ACID', '{"event":"transaction.updated","reference":"PED-105-1794340005","status":"APPROVED","amount_in_cents":48790000,"currency":"COP"}');

-- 16. ÍTEMS DE CARRITO PERSISTENTE (Tabla 12)
INSERT INTO items_carrito (usuario_id, producto_id, cantidad) VALUES
((SELECT id FROM usuarios WHERE correo = 'cliente@gmail.com'), 1, 4.50),
((SELECT id FROM usuarios WHERE correo = 'cliente@gmail.com'), 14, 6.00),
((SELECT id FROM usuarios WHERE correo = 'cliente@ddtextil.com'), 3, 3.00),
((SELECT id FROM usuarios WHERE correo = 'camila.ruiz@correo.com'), 17, 8.00)
ON CONFLICT (usuario_id, producto_id) DO UPDATE SET
    cantidad = EXCLUDED.cantidad;

-- 17. RESEÑAS DE PRODUCTOS (Tabla 13)
INSERT INTO resenas (producto_id, usuario_id, calificacion, comentario) VALUES
(1, (SELECT id FROM usuarios WHERE correo = 'cliente@gmail.com'), 5, 'Algodón peinado de excelente gramaje, no encoge tras el prelavado.'),
(2, (SELECT id FROM usuarios WHERE correo = 'cliente@ddtextil.com'), 5, 'Caída y brillo espectaculares para vestidos de noche, metraje continuo perfecto.'),
(3, (SELECT id FROM usuarios WHERE correo = 'cliente@gmail.com'), 5, 'El lino orgánico llegó en un solo corte continuo tal como lo pedimos en taller.'),
(5, (SELECT id FROM usuarios WHERE correo = 'camila.ruiz@correo.com'), 4, 'Dril elástico muy resistente para pantalonería, excelente recuperación.'),
(14, (SELECT id FROM usuarios WHERE correo = 'camila.ruiz@correo.com'), 5, 'Denim de 14 onzas legítimo, costuras limpias y color índigo profundo.'),
(17, (SELECT id FROM usuarios WHERE correo = 'santiago.mendoza@confeccionessur.co'), 5, 'Ideal para guayaberas de alta gama en clima cálido.')
ON CONFLICT (producto_id, usuario_id) DO UPDATE SET
    calificacion = EXCLUDED.calificacion,
    comentario = EXCLUDED.comentario;

-- 18. RESEÑAS DIRECTAS A VENDEDORES (Tabla 30)
INSERT INTO resenas_vendedor (vendedor_id, usuario_id, pedido_id, calificacion, comentario) VALUES
((SELECT id FROM usuarios WHERE correo = 'vendedor@ddtextil.com'), (SELECT id FROM usuarios WHERE correo = 'cliente@gmail.com'), (SELECT id FROM pedidos WHERE referencia_pago = 'PED-101-1794340001'), 5, 'Excelente proveedor, el algodón llegó con el metraje exacto y empacado al vacío sin arrugas.'),
((SELECT id FROM usuarios WHERE correo = 'vendedor@ddtextil.com'), (SELECT id FROM usuarios WHERE correo = 'cliente@ddtextil.com'), (SELECT id FROM pedidos WHERE referencia_pago = 'PED-102-1794340002'), 5, 'Muy buena atención y despacho rápido desde Medellín. Recomendado para producción en serie.'),
((SELECT id FROM usuarios WHERE correo = 'vendedor@ddtextil.com'), (SELECT id FROM usuarios WHERE correo = 'camila.ruiz@correo.com'), NULL, 4, 'Excelente rendimiento del dril elástico en corte industrial; el envío tardó un día adicional pero llegó intacto.'),
((SELECT id FROM usuarios WHERE correo = 'maria.gonzalez@ddtextil.com'), (SELECT id FROM usuarios WHERE correo = 'cliente@gmail.com'), (SELECT id FROM pedidos WHERE referencia_pago = 'PED-103-1794340003'), 5, 'El lino orgánico de Casa Textil González tiene una caída incomparable. Muy cumplidos.'),
((SELECT id FROM usuarios WHERE correo = 'maria.gonzalez@ddtextil.com'), (SELECT id FROM usuarios WHERE correo = 'cliente@ddtextil.com'), (SELECT id FROM pedidos WHERE referencia_pago = 'PED-104-1794340004'), 5, 'Calidad superior en lanas merino, siempre responden rápido todas las dudas técnicas.'),
((SELECT id FROM usuarios WHERE correo = 'andres.restrepo@hilosdelvalle.com'), (SELECT id FROM usuarios WHERE correo = 'cliente@gmail.com'), NULL, 5, 'La mezclilla heavy 14oz conserva el teñido perfecto después de lavandería industrial.'),
((SELECT id FROM usuarios WHERE correo = 'andres.restrepo@hilosdelvalle.com'), (SELECT id FROM usuarios WHERE correo = 'camila.ruiz@correo.com'), (SELECT id FROM pedidos WHERE referencia_pago = 'PED-105-1794340005'), 4, 'Muy buen dril antifluido para dotaciones clínicas, corte limpio de punta a punta.'),
((SELECT id FROM usuarios WHERE correo = 'valentina.castro@telasdelcaribe.com'), (SELECT id FROM usuarios WHERE correo = 'cliente@ddtextil.com'), NULL, 5, 'El lino tropical caribeño es fresquísimo para camisería de verano y viene sin fallas de urdimbre.'),
((SELECT id FROM usuarios WHERE correo = 'valentina.castro@telasdelcaribe.com'), (SELECT id FROM usuarios WHERE correo = 'camila.ruiz@correo.com'), NULL, 5, 'La seda satinada champagne tiene un brillo delicado espectacular, ideal para colección de fiesta.')
ON CONFLICT (vendedor_id, usuario_id) DO UPDATE SET
    calificacion = EXCLUDED.calificacion,
    comentario = EXCLUDED.comentario;

UPDATE perfiles_vendedor pv SET
    calificacion_promedio = COALESCE((SELECT ROUND(AVG(rv.calificacion)::numeric, 2) FROM resenas_vendedor rv WHERE rv.vendedor_id = pv.vendedor_id), 0.00),
    total_resenas = COALESCE((SELECT COUNT(*) FROM resenas_vendedor rv WHERE rv.vendedor_id = pv.vendedor_id), 0),
    total_ventas_metros = COALESCE((SELECT SUM(COALESCE(p.metros_vendidos, 0)) FROM productos p WHERE p.vendedor_id = pv.vendedor_id AND p.activo = true), 0.00);

-- 19. ALERTAS INTELIGENTES Y DE AUDITORÍA PARA VENDEDORES (Tabla 31)
DELETE FROM alertas_vendedor;
INSERT INTO alertas_vendedor (vendedor_id, producto_id, tipo_alerta, titulo, mensaje, sugerencia_accion, descuento_sugerido, leida, aplicada) VALUES
((SELECT id FROM usuarios WHERE correo = 'vendedor@ddtextil.com'), 1, 'demanda_vip', 'Alta demanda de clientes frecuentes en Algodón', 'Clientes recurrentes buscan telas premium de Algodón. Activa exclusividad o una oferta especial en tu tela líder para capturar compras VIP.', 'activar_exclusivo', 10.00, false, false),
((SELECT id FROM usuarios WHERE correo = 'vendedor@ddtextil.com'), 9, 'stock_bajo', 'Alerta Administrativa: Stock crítico en Retazo Algodón', 'Tu producto Retazo Algodón tiene solo 3.00 m disponibles (bajo el umbral mínimo de 20.00 m). Programa reposición de lote en bodega.', 'reponer_stock', 0.00, false, false),
((SELECT id FROM usuarios WHERE correo = 'maria.gonzalez@ddtextil.com'), 8, 'competencia_precio', 'Competencia activa en categoría Algodón', 'Otro proveedor lidera el volumen de ventas en Algodón. Activa un descuento del 12% en Oxford Camisa para mejorar tu posicionamiento competitivo.', 'activar_descuento', 12.00, false, false),
((SELECT id FROM usuarios WHERE correo = 'maria.gonzalez@ddtextil.com'), 12, 'stock_bajo', 'Alerta Administrativa: Stock crítico en Lana Bebé', 'Lana Bebé registra 5.00 m remanentes en lote LOT-2026-LNB12. Registra nuevo rollo para evitar quiebre de stock.', 'reponer_stock', 0.00, false, false),
((SELECT id FROM usuarios WHERE correo = 'andres.restrepo@hilosdelvalle.com'), 14, 'demanda_vip', 'Tendencia en Denim Heavy para clientes recurrentes', 'Tus compradores de dotación y moda urbana consultan telas exclusivas. Considera promover tu línea Denim o activar un descuento competitivo.', 'activar_descuento', 10.00, false, false),
((SELECT id FROM usuarios WHERE correo = 'valentina.castro@telasdelcaribe.com'), 19, 'demanda_vip', 'Alta demanda VIP en Sedas de Gala', 'Clientes frecuentes VIP están buscando sedas satinadas importadas. Activa exclusividad VIP en Seda Satinada Champagne para maximizar margen.', 'activar_exclusivo', 0.00, false, false);

-- 20. TICKETS DE SOPORTE Y RECLAMOS DE PEDIDOS (Tabla 14)
DELETE FROM tickets_soporte;
INSERT INTO tickets_soporte (usuario_id, pedido_id, nombre_usuario, correo_usuario, categoria, asunto, descripcion, estado, prioridad, asignado_a) VALUES
((SELECT id FROM usuarios WHERE correo = 'cliente@ddtextil.com'), (SELECT id FROM pedidos WHERE referencia_pago = 'PED-102-1794340002'), 'Cliente Demo', 'cliente@ddtextil.com', 'Envío y Logística', 'Confirmación de hora de entrega guía SRV-9920148823', 'Solicito confirmar si Servientrega entregará el rollo de Dril Elástico en la jornada de la mañana en la bodega de Bogotá.', 'in_progress', 'medium', (SELECT id FROM usuarios WHERE correo = 'vendedor@ddtextil.com')),
((SELECT id FROM usuarios WHERE correo = 'cliente@gmail.com'), (SELECT id FROM pedidos WHERE referencia_pago = 'PED-103-1794340003'), 'Juan Cliente', 'cliente@gmail.com', 'Corte y Metraje', 'Solicitud de etiqueta QR con lote de tintorería en Lino Orgánico', 'Por favor incluir en el paquete la etiqueta térmica con el número de lote LOT-2026-LIN01 para trazabilidad de confección.', 'open', 'high', (SELECT id FROM usuarios WHERE correo = 'maria.gonzalez@ddtextil.com')),
((SELECT id FROM usuarios WHERE correo = 'camila.ruiz@correo.com'), (SELECT id FROM pedidos WHERE referencia_pago = 'PED-105-1794340005'), 'Camila Ruiz', 'camila.ruiz@correo.com', 'Facturación DIAN', 'Descarga de factura electrónica PDF con NIT de taller', 'Confirmar emisión de factura electrónica con CUFE para el pedido #5 de Mezclilla Denim Heavy.', 'resolved', 'low', (SELECT id FROM usuarios WHERE correo = 'admin@ddtextil.com'));

-- 21. REPORTES OPERATIVOS Y DE CALIDAD (Tabla 15)
DELETE FROM reportes_errores;
INSERT INTO reportes_errores (vendedor_id, nombre_vendedor, correo_reportante, titulo, area, severidad, producto_id, nombre_producto, descripcion, pasos, estado, prioridad, asignado_a) VALUES
((SELECT id FROM usuarios WHERE correo = 'vendedor@ddtextil.com'), 'Carlos Pérez', 'vendedor@ddtextil.com', 'Variación de tono en orillo de lote importado', 'Control de Calidad Textil', 'medium', 2, 'Seda Italiana', 'Se detectó ligera variación de brillo en los primeros 40 cm del rollo ROL-003.', '1. Inspeccionar rollo ROL-003 en mesa de luz.\n2. Descartar punta inicial antes de despacho.', 'in_progress', 'high', (SELECT id FROM usuarios WHERE correo = 'admin@ddtextil.com')),
((SELECT id FROM usuarios WHERE correo = 'andres.restrepo@hilosdelvalle.com'), 'Andrés Restrepo', 'andres.restrepo@hilosdelvalle.com', 'Ajuste de calibración en medidor electrónico de metraje', 'Mesa de Corte y Bodega', 'low', 14, 'Mezclilla Denim Heavy 14oz', 'Verificación preventiva de rodillo contador en estación de corte #2.', '1. Pasar patrón de 10.00 m.\n2. Validar tolerancia +/- 0.01 m.', 'resolved', 'medium', (SELECT id FROM usuarios WHERE correo = 'admin@ddtextil.com'));

-- 22. CONFIGURACIÓN DEL SISTEMA, SECCIONES, CARRUSEL Y BANNER (Tablas 16, 17, 18 y 19)
INSERT INTO configuracion_sistema (clave, valor) VALUES
('system_config', '{"siteName":"D&D Textil","defaultDarkMode":false,"primaryColor":"#D97706","secondaryColor":"#1E3A8A","accentColor":"#0F172A","taxRate":0.19,"shippingCost":15000,"freeShippingThreshold":200000,"lowStockThreshold":20,"maintenanceMode":false,"platformCommissionRate":10.0}'),
('product_discounts', '{"volumeDiscounts":[{"minMeters":15,"discountPercent":15,"tier":"MAYORISTA"},{"minMeters":50,"discountPercent":25,"tier":"ROLLO_CERRADO"}],"remnantDiscountPercent":40}')
ON CONFLICT (clave) DO UPDATE SET
    valor = EXCLUDED.valor,
    actualizado_en = CURRENT_TIMESTAMP;

INSERT INTO secciones_inicio (clave, titulo, subtitulo, activo, orden) VALUES
('nuevas', 'Nuevas Colecciones', 'Lo último en tendencias de moda y textiles', true, 1),
('exclusivas', 'Telas Exclusivas', 'Materiales de alta costura e importación especial', true, 2),
('ofertas', 'Ofertas Especiales', 'Descuentos por metraje y liquidación de inventario', true, 3)
ON CONFLICT (clave) DO UPDATE SET
    titulo = EXCLUDED.titulo,
    subtitulo = EXCLUDED.subtitulo,
    activo = EXCLUDED.activo,
    orden = EXCLUDED.orden;

INSERT INTO diapositivas_carrusel (id, titulo, subtitulo, imagen, cta, clave_seccion, activo, orden) VALUES
(1, 'Nueva Colección 2026', 'Tendencias exclusivas en telas premium', '/images/carousel-nueva-coleccion.webp', 'Ver Más', 'nuevas', true, 1),
(2, 'Telas Exclusivas', 'Diseños únicos para proyectos especiales', '/images/carousel-telas-exclusivas.webp', 'Explorar', 'exclusivas', true, 2),
(3, 'Ofertas Especiales', 'Descuentos increíbles en telas seleccionadas', '/images/carousel-ofertas-especiales.webp', 'Ver Ofertas', 'ofertas', true, 3)
ON CONFLICT (id) DO UPDATE SET
    titulo = EXCLUDED.titulo,
    subtitulo = EXCLUDED.subtitulo,
    imagen = EXCLUDED.imagen,
    cta = EXCLUDED.cta,
    clave_seccion = EXCLUDED.clave_seccion,
    activo = EXCLUDED.activo,
    orden = EXCLUDED.orden;

SELECT pg_catalog.setval('public.diapositivas_carrusel_id_seq', GREATEST(3, (SELECT COALESCE(MAX(id), 1) FROM diapositivas_carrusel)), true);

DELETE FROM banner_global;
INSERT INTO banner_global (id, activo, mensaje, tipo_banner) VALUES
(1, true, '¡Envío gratis en compras superiores a $200.000 COP y hasta 25% DCTO en rollo cerrado (≥50 m)!', 'info');
SELECT pg_catalog.setval('public.banner_global_id_seq', 1, true);

-- 23. MÉTRICAS DE VENTAS, REGIONES, ACTIVIDAD Y ERP (Tablas 20, 21, 22, 23, 24 y 25)
INSERT INTO ventas_diarias (fecha_venta, ventas_totales, pedidos_totales) VALUES
(CURRENT_DATE - INTERVAL '6 days', 1850000.00, 6),
(CURRENT_DATE - INTERVAL '5 days', 2420000.00, 8),
(CURRENT_DATE - INTERVAL '4 days', 1980000.00, 5),
(CURRENT_DATE - INTERVAL '3 days', 3150000.00, 11),
(CURRENT_DATE - INTERVAL '2 days', 2760000.00, 9),
(CURRENT_DATE - INTERVAL '1 day', 3490000.00, 12),
(CURRENT_DATE, 2890000.00, 10)
ON CONFLICT (fecha_venta) DO UPDATE SET
    ventas_totales = EXCLUDED.ventas_totales,
    pedidos_totales = EXCLUDED.pedidos_totales;

INSERT INTO metricas_ventas_erp (fecha_registro, ventas_reales, ventas_objetivo, margen_ganancia) VALUES
(CURRENT_DATE - INTERVAL '4 days', 1980000.00, 2200000.00, 31.50),
(CURRENT_DATE - INTERVAL '3 days', 3150000.00, 2800000.00, 34.20),
(CURRENT_DATE - INTERVAL '2 days', 2760000.00, 2600000.00, 32.80),
(CURRENT_DATE - INTERVAL '1 day', 3490000.00, 3000000.00, 35.10),
(CURRENT_DATE, 2890000.00, 3100000.00, 33.40)
ON CONFLICT (fecha_registro) DO UPDATE SET
    ventas_reales = EXCLUDED.ventas_reales,
    ventas_objetivo = EXCLUDED.ventas_objetivo,
    margen_ganancia = EXCLUDED.margen_ganancia;

INSERT INTO ventas_region (region, capital, ventas_totales, pedidos_totales, porcentaje) VALUES
('Bogotá D.C.', 'Bogotá', 43955905.83, 145, 35.50),
('Antioquia', 'Medellín', 20517276.65, 82, 18.20),
('Valle del Cauca', 'Cali', 29667382.08, 98, 22.40),
('Atlántico', 'Barranquilla', 33479140.61, 64, 15.10),
('Santander', 'Bucaramanga', 33396670.43, 41, 8.80)
ON CONFLICT (region) DO UPDATE SET
    capital = EXCLUDED.capital,
    ventas_totales = EXCLUDED.ventas_totales,
    pedidos_totales = EXCLUDED.pedidos_totales,
    porcentaje = EXCLUDED.porcentaje;

DELETE FROM actividad_reciente;
INSERT INTO actividad_reciente (tipo, usuario_id, nombre_usuario, accion) VALUES
('venta', (SELECT id FROM usuarios WHERE correo = 'vendedor@ddtextil.com'), 'Carlos Pérez', 'Despacho de Seda Italiana x5.00m (Guía CRD-7845120091)'),
('corte', (SELECT id FROM usuarios WHERE correo = 'maria.gonzalez@ddtextil.com'), 'María González', 'Corte continuo iniciado sobre rollo ROL-001 (10.00m Lino Orgánico)'),
('corte', (SELECT id FROM usuarios WHERE correo = 'andres.restrepo@hilosdelvalle.com'), 'Andrés Restrepo', 'Empaque con etiqueta térmica QR para pedido #5 (ROL-006)'),
('sistema', (SELECT id FROM usuarios WHERE correo = 'admin@ddtextil.com'), 'Anderson Moreno', 'Auditoría de stock bajo y mermas notificada a vendedores'),
('usuario', (SELECT id FROM usuarios WHERE correo = 'camila.ruiz@correo.com'), 'Camila Ruiz', 'Compra aprobada en Wompi por $487.900 COP');

DELETE FROM notificaciones_sistema_erp;
INSERT INTO notificaciones_sistema_erp (tipo, titulo, mensaje, leido) VALUES
('warning', 'Stock Crítico en Lotes', 'Los lotes LOT-2026-RET09 y LOT-2026-LNB12 se encuentran por debajo del umbral de seguridad.', false),
('success', 'Despachos al Día', '5 pedidos activos cuentan con trazabilidad de rollo y guía verificada.', false),
('info', 'Liquidación de Retazos Activa', 'Rollo ROL-008 (0.85 m) reclasificado automáticamente con 40% de descuento.', false);

INSERT INTO inventario_telas_erp (sku, nombre_tela, categoria, proveedor, metros_actuales, metros_minimos, costo_por_metro, fecha_ultima_reposicion) VALUES
('ALG-001', 'Algodón Egipcio Blanco', 'Algodón', 'Textiles Pérez & Cía', 1200.50, 100.00, 25000.00, '2026-06-14'),
('SED-042', 'Seda Pura Escarlata', 'Seda', 'Textiles Pérez & Cía', 35.00, 50.00, 85000.00, '2026-05-30'),
('LIN-112', 'Lino Rústico Crudo', 'Lino', 'Casa Textil González', 450.00, 80.00, 42000.00, '2026-06-19'),
('TER-998', 'Terciopelo Azul Noche', 'Terciopelo', 'Telas & Seda del Caribe', 15.00, 30.00, 110000.00, '2026-05-15'),
('DRL-201', 'Dril Elástico Natural', 'Dril', 'Hilos del Valle Textil', 380.00, 50.00, 38000.00, '2026-06-24'),
('LAN-055', 'Lana Merino Gris', 'Lana', 'Casa Textil González', 120.00, 20.00, 65000.00, '2026-06-09')
ON CONFLICT (sku) DO UPDATE SET
    proveedor = EXCLUDED.proveedor,
    metros_actuales = EXCLUDED.metros_actuales;

-- 24. BITÁCORA FORENSE DE AUDITORÍA DEL SISTEMA (Tabla 32)
DELETE FROM auditoria_sistema;
INSERT INTO auditoria_sistema (usuario_id, rol, accion, recurso, ip_origen, detalles) VALUES
((SELECT id FROM usuarios WHERE correo = 'admin@ddtextil.com'), 'administrador', 'MODERACION_PRODUCTO', '/api/productos/1/moderar', '127.0.0.1', 'Producto #1 (Algodón Premium) verificado como aprobado en catálogo.'),
((SELECT id FROM usuarios WHERE correo = 'admin@ddtextil.com'), 'administrador', 'NOTIFICACION_STOCK_BAJO', '/api/inventario/notificar-stock', '127.0.0.1', 'Notificación preventiva enviada a Textiles Pérez & Cía por lote LOT-2026-RET09 (3.00 m).'),
((SELECT id FROM usuarios WHERE correo = 'vendedor@ddtextil.com'), 'vendedor', 'CORTE_ROLLO_BEST_FIT', '/api/inventario/corte', '127.0.0.1', 'Corte continuo de 5.00 m ejecutado sobre rollo ROL-003 para pedido #1.'),
((SELECT id FROM usuarios WHERE correo = 'vendedor@ddtextil.com'), 'vendedor', 'DESPACHO_PEDIDO_GUIA', '/api/pedidos/2/estado', '127.0.0.1', 'Pedido #2 marcado como enviado con Servientrega Premier (Guía SRV-9920148823).'),
((SELECT id FROM usuarios WHERE correo = 'maria.gonzalez@ddtextil.com'), 'vendedor', 'INICIO_CORTE_PEDIDO', '/api/pedidos/3/estado', '127.0.0.1', 'Pedido #3 en estación de corte sobre rollo ROL-001 (Lino Orgánico).');

-- Actualizar estadísticas del catálogo para que pgAdmin 4 / DBeaver / Postgres Explorer muestren el conteo real de filas
VACUUM ANALYZE;
