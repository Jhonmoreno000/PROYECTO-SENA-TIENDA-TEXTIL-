# Guion de Demostracion en Vivo para la Sustentacion SENA ADSO

**Proyecto:** D&D Textil — Marketplace de telas por metro con varias tiendas proveedoras  
**Programa de Formacion:** Tecnologo en Analisis y Desarrollo de Software (ADSO) - SENA  
**Version:** 3.2 (30/11/2026) — revisado contra el commit `d5175f2` de `main`

Este guion solo incluye pasos que funcionan en la version actual. Donde una pantalla promete algo que el sistema todavia no hace, se indica con **Atencion** para que el equipo lo explique antes de que el jurado lo descubra. El detalle de cada defecto esta en el documento 14, seccion 9.

---

## 1. Ficha Tecnica de la Presentacion

* **Duracion estimada:** 20 a 25 minutos (15 de demostracion + 10 de preguntas).
* **Roles que se muestran:** visitante, cliente, vendedor (tienda proveedora) y administrador.
* **Entorno:** frontend React 18 + Vite (puerto 3001, 64 rutas), backend Java 21 con `HttpServer` (puertos 8081 y 8082 para WebSocket) y PostgreSQL 17 (34 tablas). La pantalla de pago es simulada.
* **Apoyo:** los tres videos del [documento 18](18-videos-explicativos.md) (backend, frontend y base de datos) sirven para repasar la arquitectura antes de la sustentacion o como respaldo si falla el entorno.

---

## 2. Checklist Previo

1. **Base de datos lista.** Con un volumen nuevo, Docker carga `01` y `02` sin errores. Aplicar tambien `03` y `04` (documento 06, seccion 8.4) para tener retazos reales, vistas y triggers. Hacerlo el dia anterior, no frente al jurado.
2. **Servicios arriba** (Docker Compose o local):
   ```bash
   docker compose ps
   ```
3. **Sondas de salud del backend:**
   * `curl -s http://localhost:8081/health/live` → `{"status":"UP", ...}`
   * `curl -s http://localhost:8081/health/ready` → estado `UP` con la base de datos conectada.
4. **Cuentas de prueba** (las tres primeras con los botones de **Acceso rapido (Demo)** en `/login`):
   * **Administrador:** `admin@ddtextil.com` / `admin123`
   * **Vendedor (Textiles Perez & Cia):** `vendedor@ddtextil.com` / `vendedor123`
   * **Cliente:** `cliente@ddtextil.com` / `cliente123`
   * **Vendedora (Casa Textil Gonzalez):** `maria.gonzalez@ddtextil.com` / `vendedor123`
5. **Cupones de la base:** `DESCUENTO10` (10 %) y `BIENVENIDA20` (20 %).
6. Tener abiertas dos ventanas del navegador (una normal y una privada) para mostrar dos roles al mismo tiempo.

---

## 3. Escenario 1: Marketplace y Compra (Visitante y Cliente)

**Objetivo:** mostrar el marketplace con varias tiendas y el recorrido de compra por metros.

1. **Tiendas proveedoras** (`/tiendas` → `/tienda/2`): directorio de 4 tiendas con calificacion, ciudad y metros vendidos; perfil publico con portada, pestañas **Telas en venta**, **Reseñas del vendedor** e **Informacion y envios**.
2. **Retazos** (`/retazos`): tarjetas con **RETAZO −40 %**, precio original y de liquidacion; agregar uno al carrito.
3. **Catalogo** (`/catalogo`): apartados, filtro *¿Que estas imaginando crear?*, distintivos **Mas Vendido** y descuento propio de cada tienda.
4. **Ficha de la tela y comparador** (`/producto/1`): material, ancho, peso, stock, metros por corte y la seccion **Compara con otros proveedores** (`GET /api/productos/1/competencia`).
5. **Carrito** (`/carrito`): agregar una tela de Textiles Perez (producto 1) y otra de Casa Textil Gonzalez (producto 3), aplicar `DESCUENTO10` y mostrar subtotal, descuento, envio ($15.000), IVA 19 % y total.
6. **Compra solo para clientes:** pulsar **Continuar a Envio y Pago** sin sesion: el sistema lleva a `/login`. Entrar con **Acceso rapido → Cliente** y continuar. (Opcional: con la cuenta de vendedor, `/checkout` devuelve al panel; la API responde `403`.)
7. **Checkout** (`/checkout` → `/pago`): datos de envio, **Elige tu Forma de Pago** con seis opciones (pasarela simulada), tarjeta con vista 3D y **Pagar de forma segura**. Explicar que el backend recalcula el total con los precios de la base de datos y valida el stock (`POST /api/pagos/intencion`).

> **Atencion:** la pantalla final dice *¡Pago Aprobado y Pedido Confirmado!*, pero `POST /api/pagos/confirmar` responde `400` (el filtro PCI confunde la referencia `DD-<13 digitos>-XXXX` con un numero de tarjeta). Aunque se corrija, la pasarela simulada no entrega un pago que Wompi pueda verificar. El pedido queda **Pendiente** y el stock no baja (BUG-PAY-01, BUG-FUN-03).

> **Atencion:** la compra con telas de dos tiendas crea **un solo pedido**, asignado a la tienda del ultimo producto, sin `grupo_checkout` ni comision guardada (BUG-MKT-02). La division por vendedor existe en `PedidoDAO` (`POST /api/pedidos`), pero el checkout no la usa. No presentar la division como funcionando.

---

## 4. Escenario 2: Postventa del Cliente

1. **Historial de Pedidos** (`/cliente/pedidos`): pedido recien creado, filtros y busqueda.
2. **Factura PDF:** boton **Factura**. El PDF (Apache PDFBox) trae NIT, datos del cliente, metros, precio por metro, IVA 19 % y **CUFE**.
3. **Rastrear Envio** (`/cliente/pedidos/rastreo`): etapas Pago → Corte → Empaque → Envio → Entrega, guia y resumen financiero.
4. **Calificar la tienda:** en `/tienda/2`, pestaña **Reseñas del vendedor**, publicar una calificacion. Solo el rol cliente puede (la API responde `401` sin sesion y `403` con otro rol).
5. **Calculadora de metraje** (`/cliente/coleccion/calculadora`): elegir **Cortinas**, ancho 1,50 m, ventana de 200 × 220 cm y fruncido **Doble (2x)**.
6. **Reportar Problema** (`/cliente/soporte/nuevo`): tipo de problema, descripcion y hasta 5 fotos.

> **Atencion:** desde el 30/11/2026 facturas y reseñas exigen sesion, pero cualquier cuenta de vendedor puede descargar la factura de cualquier pedido (BUG-SEC-05). Mencionarlo como pendiente de seguridad.

---

## 5. Escenario 3: Panel del Vendedor

1. Entrar con **Acceso rapido → Vendedor** (`/vendedor`): aviso de auditoria (si el administrador envio uno), **Ingresos Netos Vendedor**, grafico de ventas y **Control de Inventario y Catalogo**.
2. **Mi Tienda** (`/vendedor/mi-tienda`): editar la biografia o la portada y abrir **Vista Publica** para ver el cambio en `/tienda/2`.
3. **Alertas y Auditorias** (`/vendedor/alertas`): sugerencias **VIP** y de **descuento competitivo**, y los avisos de stock bajo que manda el administrador; **Marcar como Atendida**.
4. **Gestion y Seguimiento** (`/vendedor/pedidos`): con la cuenta de Casa Textil Gonzalez (`maria.gonzalez@ddtextil.com`), el pedido 3 de las semillas esta **En Corte**: **Marcar Empacado** y luego **Despachar Guia** con transportadora y numero de guia; en la ventana del cliente, `/cliente/pedidos/rastreo` muestra los hitos.
5. **Bodega** (`/vendedor/bodega`): rollos con **Imprimir QR**, **Mesa de Corte Best-Fit** (elegir rollo y metros, **Ejecutar Corte Continuo Best-Fit**), lotes de tintoreria y registro de mermas.
6. **Reclamos** (`/vendedor/reclamos`): tickets de clientes con **Marcar Resuelto**.
7. **Nuevo Producto** → *Publicar Nuevo Textil*: crear una tela y mostrarla en el catalogo.

> **Atencion:** el ingreso neto se calcula en el navegador (10 % sobre todos los pedidos, incluidos los pendientes). Como las compras nuevas quedan pendientes, el paso 4 usa un pedido de las semillas; los de Textiles Perez ya estan enviados o entregados.

---

## 6. Escenario 4: Panel del Administrador y Antifraude

1. **Resumen** (`/admin`): indicadores y graficos leidos de PostgreSQL.
2. **Seguimiento y Auditoria** (`/admin/pedidos`): todos los pedidos con tienda, guia y comision; **Detalle Tecnico** con la trazabilidad y la auditoria.
3. **Usuarios** (`/admin/usuarios`): cambiar un rol y suspender una cuenta. El backend vuelve a leer el rol en cada peticion protegida.
4. **Comision por vendedor** (`/admin/moderacion/vendedores`, columna **Comision** de la tabla): cambiar la tasa de un vendedor.
5. **Auditoria del catalogo** (`/admin/productos` → **Auditar**): **Solicitar Cambios** con un motivo y mostrar que llega como alerta en `/vendedor/alertas` (segunda ventana).
6. **Antifraude:** mostrar que el administrador no puede cambiar precios ni inventario de un vendedor. Con `curl`, un `PUT /api/productos/1` con token de administrador responde `403`.
7. **Auditoria de inventario:** **Auditoria de Lotes** y **Auditoria de Mermas** por vendedor; en **Notificar Stock Bajo** pulsar **Notificar al Vendedor** y ver la alerta en el panel del vendedor.
8. **Soporte, analitica y configuracion:** gestion de tickets, cupones, mapa de ventas, facturacion y **Live Preview** de colores.

> **Atencion:** los tableros de comision calculan el 10 % (o la tasa de cada vendedor) en el navegador; los pedidos no guardan la comision (BUG-MKT-02). Los colores de la tienda (ambar y azul) todavia no son los del manual de identidad (BUG-UX-04).

---

## 7. Escenario 5: Reglas Textiles en la API

Estas reglas tambien tienen pantalla en `/vendedor/bodega` (escenario 3); aqui se muestran directo en la API.

1. **Rollos y lotes de tintoreria:** `curl -s http://localhost:8081/api/inventario/rollos` → codigo de rollo, metros restantes, lote y ubicacion.
2. **Etiqueta de bodega de 100 × 50 mm:** `http://localhost:8081/api/inventario/etiqueta?codigo=ROL-001&formato=html` (tambien `formato=svg`).
3. **Corte y retazos** (`ServicioCorteTextil`): desde la version del 29/11/2026, `POST /api/inventario/corte` exige el token del **vendedor dueño** del rollo (`401` sin token, `403` para el administrador u otro vendedor):
   ```bash
   TOKEN=$(curl -s -X POST http://localhost:8081/api/iniciar-sesion -H "Content-Type: application/json" \
     -d '{"email":"vendedor@ddtextil.com","password":"vendedor123"}' | python3 -c "import sys,json;print(json.load(sys.stdin)['token'])")
   curl -s -X POST http://localhost:8081/api/inventario/corte -H "Authorization: Bearer $TOKEN" \
     -H "Content-Type: application/json" -d '{"rollCode":"ROL-002","meters":2}'
   ```
   Valida que el corte salga de un solo rollo y del mismo lote; si el sobrante queda por debajo de 1,0 m se reclasifica como `retazo_liquidado` con 40 % de descuento. Precios escalonados: 15 % desde 15 m y 25 % desde 50 m. `ROL-002` es de un producto de Textiles Perez; con `ROL-001` (de Casa Textil Gonzalez) la respuesta es `403`.
4. **Webhook de Wompi:** `POST /api/pagos/webhook` verifica la firma con `WOMPI_EVENTS_SECRET`, guarda el evento en `eventos_pago_wompi` (idempotencia) y, si aprueba el pago, descuenta el stock. El frontend no abre el widget de Wompi, asi que en la demo no se usa. **Atencion:** sin `WOMPI_EVENTS_SECRET` en sandbox acepta eventos sin firma (BUG-SEC-07).

---

## 8. Escenario 6: Pruebas Automatizadas

1. **Backend (67 pruebas en 6 suites).** Despues de compilar (`javac -encoding UTF-8 -cp "lib/*" -d bin ...`), desde `tienda digital de telas/backend-java/servidor-api`:
   ```bash
   java -cp "bin;lib/*" PruebasReglasNegocioTextil   # 14
   java -cp "bin;lib/*" PruebasSeguridadIntegridad   # 21
   java -cp "bin;lib/*" PruebasConcurrenciaYPagos    # 11
   java -cp "bin;lib/*" PruebasContratoApi           # 9
   java -cp "bin;lib/*" PruebasMarketplace           # 8
   java -cp "bin;lib/*" PruebasWebSocket             # 4
   ```
   En Linux o macOS se usa `bin:lib/*`. Resultado de la ejecucion del 30/11/2026: 67/67.
2. **Frontend (46 pruebas):** desde `tienda digital de telas`, `npm test`. Total del proyecto: 113.
3. **Carga:** `powershell -ExecutionPolicy Bypass -File pruebas-carga/simulador_carga_concurrente.ps1 -TotalPeticiones 100 -Concurrencia 10` y leer el throughput, las latencias y la tasa de error que imprime el script.

> **Atencion:** que las 113 pruebas pasen no significa que no haya fallos: las suites prueban las piezas por separado y no recorren el checkout contra la base de datos. `PruebasMarketplace` comprueba la aritmetica de la comision en un objeto `Pedido`, no la division del checkout. Decirlo antes de que el jurado lo pregunte.

---

## 9. Preguntas Frecuentes del Jurado

| Pregunta | Respuesta del equipo |
| :--- | :--- |
| **¿Por que no usaron Spring Boot?** | Para entender la capa HTTP sin magia de framework: `HttpServer` de Java 21, manejadores propios, un pool de al menos 32 hilos y un pool JDBC propio (`Conexion.java`, 24 conexiones por defecto). El costo es escribir a mano el ruteo, la validacion y la seguridad. |
| **¿Como gana dinero la plataforma?** | Cobra una comision por venta (10 % por defecto, configurable por vendedor). Respuesta honesta: el calculo esta en `PedidoDAO` y en los tableros, pero el checkout actual no guarda la comision en el pedido (BUG-MKT-02). |
| **¿Como evitan vender la misma tela dos veces?** | `PedidoDAO.crearPedido` bloquea cada producto con `SELECT ... FOR UPDATE` y `PruebasConcurrenciaYPagos` lo prueba con varios hilos. El checkout actual usa `PagoWompiDAO`, que valida con `FOR SHARE` y descuenta al aprobar el pago; unificar ambos caminos es un pendiente. |
| **¿Que impide que el administrador altere los precios de una tienda?** | El control antifraude de `ManejadorProductos` y `ManejadorInventario`: el administrador recibe `403` al cambiar precios, lotes, rollos o mermas, y solo puede moderar, auditar y enviar avisos al vendedor. |
| **¿El pago es real?** | No. Todos los medios son simulados y la confirmacion hoy falla por el filtro PCI (pedido en `pending`). El backend ya tiene el receptor de webhook con firma e idempotencia. |
| **¿Como protegen los datos personales?** | Autorizacion de Habeas Data obligatoria en el registro, contraseñas con PBKDF2 y sal, sesion firmada con HMAC por 12 horas, bloqueo de 15 minutos tras intentos fallidos y limite de 1.200 peticiones por minuto. Pendientes: proteger facturas y reseñas con sesion y guardar la fecha de autorizacion. |
| **¿Que falta?** | Corregir la confirmacion de pago y la consulta de estado, dividir el checkout por vendedor con la comision guardada, arreglar la instalacion desde cero de la base, proteger facturas y reseñas, y pantallas del vendedor para lotes y mermas. |

---

## 10. Cierre

D&D Textil reune en un solo marketplace a varias tiendas de telas por metro: directorio y perfil de cada tienda, comparador de precios, carrito con cupones, checkout solo para clientes, factura con CUFE, rastreo, paneles de vendedor con alertas y un panel administrativo que audita sin poder alterar precios ni inventario. El equipo conoce y tiene documentados los defectos que siguen abiertos.

---

## Anexo: Lista de Chequeo con el Manual de Usuario

Antes de empezar, repase el [Manual de Usuario](./13-manual-de-usuario.md) ([PDF](./Manual_de_usuario_DD_Textil.pdf)):

1. Correr `npm test` y una suite del backend para tener el resultado a la vista.
2. Usar los botones de **Acceso rapido (Demo)** de la seccion 2.7 del manual para cambiar de rol sin escribir contraseñas.
3. Leer los recuadros **Aviso** del manual (secciones 2.3, 3.3, 5.1, 6.2 y 6.8) para no sorprenderse en vivo.
