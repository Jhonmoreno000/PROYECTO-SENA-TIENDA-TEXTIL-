# Plan Maestro y Reporte de Pruebas de Software (ISO/IEC 25010) — D&D Textil

> **Estándar de Referencia:** ISO/IEC 25010:2011 (SQuaRE) / IEEE 829  
> **Estado al 30/11/2026 (commit `d5175f2`):** suites automáticas **113 / 113 aprobadas**; la revisión manual de la aplicación encontró **defectos abiertos**, uno de ellos crítico (ver [sección 9](#9-defectos-abiertos-revisión-del-30112026)).  
> **Cobertura Funcional y No Funcional:** Backend Java 21 (6 suites nativas, 67 pruebas) + Frontend React/ESM (46 pruebas) + Pruebas de Carga k6

---

## 1. Estrategia de Aseguramiento de Calidad (QA) y Alcance

El aseguramiento de calidad de **D&D Textil** se diseñó bajo un enfoque de **Verificación Continua sin Dependencias Externas Pesadas**, garantizando que cualquier evaluador del SENA o ingeniero DevSecOps pueda ejecutar el 100 % de las pruebas automatizadas utilizando únicamente el JDK de Java y Node.js.

### 1.1. Dimensiones de Calidad Evaluadas (ISO/IEC 25010)

| Característica ISO/IEC 25010 | Subcaracterística | Mecanismo de Verificación en D&D Textil |
| :--- | :--- | :--- |
| **Adecuación Funcional** | Completitud y Corrección Funcional | Validación de cortes por metraje con redondeo a dos decimales, descuentos por volumen (15 % desde 15 m, 25 % desde 50 m), retazos (< 1,0 m, 40 %) e IVA (19 %). |
| **Eficiencia de Desempeño** | Comportamiento Temporal y Recursos | Pruebas de concurrencia multi-hilo sobre rollos únicos y pruebas de carga k6 con percentil $p(95) < 250\text{ ms}$ (umbral de `pruebas-carga/script_k6_estres_tienda.js`). |
| **Seguridad** | Confidencialidad, Integridad y Autenticidad | Tokens de sesión firmados con `HmacSHA256`, revocación inmediata en base de datos, control de acceso por rol (RBAC), mitigación de SQLi/XSS/Path Traversal y firmas Wompi SHA-256. |
| **Fiabilidad** | Tolerancia a Fallos y Recuperabilidad | Degradación elegante en modo demostración, bloqueo pesimista `SELECT ... FOR UPDATE` en `PedidoDAO`. El checkout vigente (`PagoWompiDAO`) valida stock con `FOR SHARE` y solo lo descuenta al confirmar el pago (ver BUG-FUN-03). |
| **Mantenibilidad** | Modularidad y Capacidad de Prueba | Suites independientes ejecutables por consola con dictámenes deterministas y trazabilidad `X-Correlation-ID`. |

### 1.2. Arquitectura de las Suites de Prueba

```mermaid
flowchart TD
    QA["Pruebas automatizadas D&D Textil (113)"] --> B1["Backend 1: PruebasReglasNegocioTextil (14)"]
    QA --> B2["Backend 2: PruebasSeguridadIntegridad (21)"]
    QA --> B3["Backend 3: PruebasConcurrenciaYPagos (11)"]
    QA --> B4["Backend 4: PruebasContratoApi (9)"]
    QA --> B5["Backend 5: PruebasMarketplace (8)"]
    QA --> B6["Backend 6: PruebasWebSocket (4)"]
    QA --> F1["Frontend: ejecutar-pruebas-frontend.mjs (46)"]
```

**Última ejecución:** 30/11/2026, con OpenJDK 21 y Node.js 22, sobre el código de la rama `main` (commit `d5175f2`). Resultado: 67 de 67 pruebas de backend y 46 de 46 de frontend aprobadas; `npm run lint` sin errores (903 avisos) y `npm run build` correcto. Las suites de backend no necesitan base de datos; las advertencias de secretos no configurados (`SESSION_SECRET`, `WOMPI_INTEGRITY_SECRET`) son esperadas en desarrollo.

---

## 2. Suite Backend 1: Reglas de Negocio del Motor Textil (`PruebasReglasNegocioTextil.java`)

Verifica `ServicioCorteTextil` y `RolloTextil` sin base de datos ni red.

| ID | Prueba (nombre en el código) | Resultado |
| :--- | :--- | :---: |
| **UT-01** | Metraje continuo exitoso en un solo rollo del lote solicitado | **APROBADO** |
| **UT-02** | Rechazo cuando el stock está fragmentado entre varios rollos (sin empates) | **APROBADO** |
| **UT-03** | Rechazo por inconsistencia de lote de tintorería | **APROBADO** |
| **UT-04** | Rechazo cuando el metraje total en bodega es insuficiente | **APROBADO** |
| **UT-05** | Corte con remanente comercializable (≥ 1,0 m): el rollo sigue disponible | **APROBADO** |
| **UT-06** | Reclasificación a retazo liquidado cuando el remanente es < 1,0 m | **APROBADO** |
| **UT-07** | Generación de `EventoMerma` tras un corte con remanente sub-metro | **APROBADO** |
| **UT-08** | Agotamiento total del rollo cuando el corte consume el 100 % | **APROBADO** |
| **UT-09** | Prevención de sobrecorte (pedir más de lo disponible) | **APROBADO** |
| **UT-10** | Tarifa al DETAL (< 15 m, sin descuento) | **APROBADO** |
| **UT-11** | Tarifa MAYORISTA (15 a 49,99 m, 15 % de descuento) | **APROBADO** |
| **UT-12** | Tarifa ROLLO CERRADO (≥ 50 m, 25 % de descuento) | **APROBADO** |
| **UT-13** | Frontera de umbrales (14,99 m frente a 15,0 m) | **APROBADO** |
| **UT-14** | Rechazo de parámetros no positivos en el cálculo de tarifas | **APROBADO** |

---

## 3. Suite Backend 2: Seguridad e Integridad (`PruebasSeguridadIntegridad.java`)

Verifica la sesión firmada (`TokenSesion`), la revalidación del rol y el estado en la base de datos, PBKDF2, el bloqueo por fuerza bruta y las protecciones de entrada. En el código, las pruebas 16 a 18 aparecen numeradas dos veces; aquí se listan en orden de ejecución.

| ID | Prueba (nombre en el código) | Resultado |
| :--- | :--- | :---: |
| **SEC-01** | Hash UTF-8 consistente con caracteres especiales (SHA-256) | **APROBADO** |
| **SEC-02** | Deserialización de reportes de fallo (`title`, `area`, `severity`, `priority`) | **APROBADO** |
| **SEC-03** | Prevención de Path Traversal en archivos estáticos | **APROBADO** |
| **SEC-04** | Resistencia a inyección SQL en la validación de credenciales | **APROBADO** |
| **SEC-05** | Extracción segura de identificadores numéricos de la ruta | **APROBADO** |
| **SEC-06** | Modelo de usuario con rol y estado bilingües | **APROBADO** |
| **SEC-07** | Formato del Correlation ID (UUID v4) | **APROBADO** |
| **SEC-08** | Sondas de salud `/health/live` y `/health/ready` | **APROBADO** |
| **SEC-09** | Bloqueo pesimista (`SELECT … FOR UPDATE`) contra condiciones de carrera | **APROBADO** |
| **SEC-10** | Cumplimiento de Habeas Data (Ley 1581 de 2012) | **APROBADO** |
| **SEC-11** | Detección y rechazo de PAN / CVV (PCI-DSS) | **APROBADO** |
| **SEC-12** | Logs estructurados en JSON | **APROBADO** |
| **SEC-13** | Inicio de sesión SSO con Google y Microsoft | **APROBADO** |
| **SEC-14** | Firma de integridad SHA-256 y webhook de Wompi | **APROBADO** |
| **SEC-15** | Reglas de descuentos y límites de transacción de Wompi | **APROBADO** |
| **SEC-16** | Sesiones firmadas: identidad, integridad, expiración y entradas malformadas | **APROBADO** |
| **SEC-17** | Autorización de pedidos por administrador, vendedor y cliente | **APROBADO** |
| **SEC-18** | Identidad vigente: el rol y el estado de la base de datos prevalecen sobre la sesión | **APROBADO** |
| **SEC-19** | PBKDF2 con sal y compatibilidad con SHA-256 | **APROBADO** |
| **SEC-20** | Selección de rollo *Best-Fit* para reducir merma | **APROBADO** |
| **SEC-21** | Bloqueo por fuerza bruta tras 5 intentos fallidos | **APROBADO** |

---

## 4. Suite Backend 3: Concurrencia, Pagos y DAST (`PruebasConcurrenciaYPagos.java`)

| ID | Prueba (nombre en el código) | Resultado |
| :--- | :--- | :---: |
| **CON-01** | Concurrencia multihilo: sin sobreventa en stock fraccionado | **APROBADO** |
| **CON-02** | Limitador de peticiones ante una ráfaga concurrente | **APROBADO** |
| **CON-03** | Idempotencia de webhooks ante reintentos | **APROBADO** |
| **CON-04** | Estados ante pagos rechazados o fallidos (DECLINED / ERROR / VOIDED) | **APROBADO** |
| **CON-05** | Detección de manipulación del monto o la moneda | **APROBADO** |
| **CON-06** | Cupón expirado | **APROBADO** |
| **CON-07** | Cupón con el límite de usos alcanzado | **APROBADO** |
| **CON-08** | Cupón: compra mínima y tope de subtotal | **APROBADO** |
| **CON-09** | IVA del 19 % y redondeo en centavos COP | **APROBADO** |
| **CON-10** | Sanitización contra XSS | **APROBADO** |
| **CON-11** | Límite de tamaño del cuerpo HTTP (5 MB) contra DoS | **APROBADO** |

---

## 5. Suite Backend 4: Contrato OpenAPI (`PruebasContratoApi.java`)

Contrasta los modelos del backend con `documentacion/openapi_tienda_textil.yaml`.

| ID | Prueba (nombre en el código) | Resultado |
| :--- | :--- | :---: |
| **API-01** | Esquema OpenAPI del componente `Producto` | **APROBADO** |
| **API-02** | Esquema OpenAPI de `Pedido` con sus artículos | **APROBADO** |
| **API-03** | Esquema OpenAPI de `UsuarioPerfil` | **APROBADO** |
| **API-04** | Esquema de las sondas de salud | **APROBADO** |
| **API-05** | Esquema de la intención de pago | **APROBADO** |
| **API-06** | Cabeceras HTTP obligatorias de observabilidad y seguridad | **APROBADO** |
| **API-07** | Respuestas de error según RFC 7807 | **APROBADO** |
| **API-08** | Contratos frontend-backend: `LoteInventario`, `EventoMerma`, `VentaRegion`, `TicketSoporte` | **APROBADO** |
| **API-09** | Factura PDF de varias páginas con metraje fraccionado y etiquetas SVG | **APROBADO** |

---

## 6. Suites Backend 5 y 6: Marketplace y tiempo real

### 6.1. Marketplace (`PruebasMarketplace.java`)

Pruebas en memoria sobre los modelos y servicios del marketplace. No usan base de datos ni recorren el checkout HTTP.

| ID | Prueba (nombre en el código) | Qué comprueba en realidad | Resultado |
| :--- | :--- | :--- | :---: |
| **MKT-01** | Perfil de Tienda Tipo Facebook: campos de portada, avatar, bio y reputación | Los campos de `PerfilVendedor` | **APROBADO** |
| **MKT-02** | Modelo de Comisión Marketplace: ganancia admin y neto vendedor | La aritmética de la comisión en un `Pedido` armado a mano (12 % de $500.000 = $60.000; neto $440.000). No ejecuta la división del checkout | **APROBADO** |
| **MKT-03** | Algoritmo VIP Telas Exclusivas: rechazo limpio a visitantes sin sesión | `ServicioExclusividadVIP` con usuario 0 | **APROBADO** |
| **MKT-04** | Competitividad de Telas: Más Vendido, Descuento propio e identidad de tienda | Campos de competencia en `Producto` | **APROBADO** |
| **MKT-05** | Alertas Inteligentes (VIP/Promos) y Reseñas directas al Vendedor | Modelos `AlertaVendedor` y `ResenaVendedor` | **APROBADO** |
| **MKT-06** | Seguridad de Compras: únicamente rol cliente habilitado para comprar | `TokenSesion.Identidad.esCliente()` para los tres roles | **APROBADO** |
| **MKT-07** | Moderación sin códigos crudos: etiquetas localizadas en español | Traducción de los estados de moderación | **APROBADO** |
| **MKT-08** | Antifraude Inventario: trazabilidad real de vendedor en LoteInventario y EventoMerma | Campos de vendedor y tienda en ambos modelos | **APROBADO** |

### 6.2. Tiempo real (`PruebasWebSocket.java`)

| ID | Prueba (nombre en el código) | Resultado |
| :--- | :--- | :---: |
| **WS-01** | Handshake RFC 6455: cálculo de `Sec-WebSocket-Accept` | **APROBADO** |
| **WS-02** | Serialización del modelo `MensajeWebSocket` | **APROBADO** |
| **WS-03** | Carga útil del evento de nuevo pedido | **APROBADO** |
| **WS-04** | Ciclo de vida de `ServidorWebSocket`: inicio, transmisión sin clientes y detención | **APROBADO** |

---

## 7. Suite del Frontend

### 7.1. Suite Automatizada del Frontend (`tienda digital de telas/ejecutar-pruebas-frontend.mjs`)

Ejecutable directamente con `node "tienda digital de telas/ejecutar-pruebas-frontend.mjs"`:

- **Grupo 1 — Formateadores Monetarios, Fechas y Texto:** valida `formatCurrency` (positivos, cero, negativos, millones, `null`, `NaN`), `formatDate` (fechas ISO en español colombiano) y `truncateText` (cadenas cortas, largas, longitud exacta y vacías).
- **Grupo 2 — Motor Matemático de la Calculadora de Confección:** valida `calcularMetrajeCortina` con distintos factores de fruncido, dobladillos, margen técnico del +10 % y rechazo de dimensiones negativas o cero.
- **Grupo 3 — Dominio Financiero y Checkout Wompi:** valida `convertirACentavosWompi` (conversión exacta a centavos enteros, redondeo de decimales y rechazo de montos negativos) y `generarReferenciaPedido`.
- **Grupo 4 — Vigencia de Tokens y Sesiones en Cliente:** valida `expiracionDeToken`, `tokenVigente` y `sesionVigente` ante tokens vigentes, expirados, bordes temporales exactos, cargas UTF-8 con tildes y 12 variantes de tokens malformados.

---

## 8. Matriz de Trazabilidad y Cierre de Defectos (v1.0 → v3.0)

Durante la auditoría integral de calidad e integración entre repositorios se identificaron, corrigieron y certificaron con pruebas de regresión los siguientes hallazgos:

| Código Defecto | Severidad | Descripción del Hallazgo Original | Solución Implementada y Certificada | Estado |
| :--- | :---: | :--- | :--- | :---: |
| **BUG-SEC-01** | Crítica | Las peticiones autenticadas confiaban en cabeceras manipulables por el cliente sin firma criptográfica del servidor. | Implementación de `TokenSesion` con firma **HMAC-SHA256**, expiración de 12 h y revalidación de rol/estado en base de datos en cada petición (`ManejadorBase`). | **CERRADO** |
| **BUG-SEC-02** | Alta | El endpoint `GET /api/orders` permitía que un rol no administrativo recibiera pedidos de otros clientes o de otros vendedores. | Filtrado estricto en `ManejadorPedidos` y `PedidoDAO`: cada cliente ve solo sus compras y cada vendedor ve únicamente las líneas de sus productos. | **CERRADO** |
| **BUG-SEC-03** | Alta | El endpoint `PUT /api/usuarios/{id}` no exigía verificación de rol administrador en backend. | Restricción exclusiva a identidades vigentes con `esAdministrador() == true` en `ManejadorUsuarios`. | **CERRADO** |
| **BUG-SEC-04** | Crítica | El panel administrativo permitía editar precios de vendedores o alterar lotes y mermas, y visitantes, vendedores y administradores podían iniciar el checkout. | Bloqueo `403` para el administrador en las mutaciones de precio e inventario (`ManejadorProductos`, `ManejadorInventario`), notificaciones a `alertas_vendedor` y `<ProtectedRoute roles="cliente" strict={true}>` en `/checkout`, `/pago` y `/confirmacion`; `/api/pagos/*` exige rol cliente. Verificado el 29/11/2026. | **CERRADO** |
| **BUG-MKT-01** | Alta | El panel administrativo mostraba vendedores ficticios y códigos crudos de moderación (`changes_requested`). | Carga de los 4 proveedores desde PostgreSQL y estados de moderación traducidos, con observación obligatoria en `/moderar`. | **CERRADO** |
| **BUG-UX-01** | Media | Las imágenes locales inexistentes en `/uploads/` recibían el `index.html` con estado `200 OK` en el servidor de desarrollo, rompiendo el `onError` de `<img>`. | Middleware en `vite.config.js` que verifica existencia física en `public/uploads` y devuelve `404 Not Found` inmediato cuando el archivo no existe. | **CERRADO** |
| **BUG-UX-02** | Media | El filtro de proyecto **"Tapicería"** no coincidía con categorías sin tilde (`"Tapiceria"`) y **"Verano"** omitía telas con tilde en `material` (`"Algodón"`). | Normalización NFD sin diacríticos tanto en `category` como en `material` dentro de `ProductGrid.jsx`. | **CERRADO** |
| **BUG-OPS-01** | Media | En `docker-compose.yml`, `DB_URL` del archivo `.env` (`localhost`) sobrescribía el hostname interno `db` de la red Docker. | Fijación explícita de `DB_URL: jdbc:postgresql://db:5432/...` y `PORT: 8081` en el servicio `backend` de `docker-compose.yml`. | **CERRADO** |

**Resultado de la ejecución del 30/11/2026:** backend 67/67 y frontend 46/46.

---

## 9. Defectos Abiertos (revisión del 30/11/2026)

Se levantó la aplicación completa (PostgreSQL con los scripts `01` a `04`, backend y frontend) sobre el commit `d5175f2` y se volvieron a probar, con `curl` y con las cuentas de prueba, todos los defectos registrados el 29/11/2026. Las suites automáticas no detectan estos defectos porque prueban las piezas por separado.

**Cerrados en la versión del 30/11/2026:**

| Código | Hallazgo original | Comprobación del 30/11/2026 | Estado |
| :--- | :--- | :--- | :---: |
| **BUG-OPS-02** | La base de datos no se instalaba desde cero. | `01_esquema_espanol.sql` ya crea `perfiles_vendedor`, `resenas_vendedor` y `alertas_vendedor` antes de sus índices. En una base vacía, `01` y `02` corren sin errores con `ON_ERROR_STOP=1` (33 tablas). | **CERRADO** |
| **BUG-SEC-06** | `POST /api/resenas` aceptaba reseñas sin sesión. | Sin token responde `401` «Debes iniciar sesión para publicar una reseña». | **CERRADO** |

**Siguen abiertos o aparecieron en esta revisión:**

| Código | Severidad | Hallazgo | Evidencia (30/11/2026) | Arreglo sugerido | Estado |
| :--- | :---: | :--- | :--- | :--- | :---: |
| **BUG-PAY-01** | Crítica | `POST /api/pagos/confirmar` responde `400` «Rechazado por seguridad PCI-DSS» en todas las compras. | La referencia `DD-<13 dígitos>-XXXX` coincide con la expresión de `ServicioAutenticacion.contieneDatosTarjetaSensibles`, que revisa todo el cuerpo de la petición. Probado con pago contraentrega y con un ID de transacción Wompi: ambos `400`. El pedido solo cambia de estado si llega el webhook de Wompi. | No aplicar el filtro de PAN al campo de referencia, o exigir que la secuencia no forme parte de un identificador alfanumérico. Agregar a `PruebasSeguridadIntegridad` un caso con una referencia válida. | **ABIERTO** |
| **BUG-SEC-07** | Alta | Si `WOMPI_EVENTS_SECRET` está vacío y `WOMPI_ENV=sandbox`, el webhook acepta eventos sin firma. | Es el valor de `.env.example`. Un `POST /api/pagos/webhook` sin firma válida y con `status: APPROVED` marcó el pedido como pagado y descontó el inventario. El log solo muestra «[WOMPI AVISO] Webhook recibido en sandbox sin validación estricta». | Rechazar el webhook (`401`) cuando falte el secreto, también en sandbox, o aceptarlo solo con una bandera explícita de desarrollo. | **ABIERTO** |
| **BUG-MKT-02** | Alta | El checkout no divide la compra por vendedor ni guarda la comisión. | Un carrito con telas de los vendedores 2 y 3 creó un solo pedido del vendedor 3, sin `grupo_checkout` y con `monto_comision_admin = 0`. La división sigue solo en `PedidoDAO` (`POST /api/pedidos`), que el checkout no usa. | Llevar la división por vendedor y el cálculo de comisión a `PagoWompiDAO.crearIntencionPago` (o a un servicio compartido) y mostrar en los paneles los montos guardados. | **ABIERTO** |
| **BUG-PAY-02** | Alta | `GET /api/pagos/estado?referencia=` responde `404` siempre. | El log sigue mostrando `syntax error at or near "as"` en `PagoWompiDAO.consultarPedidoPorReferencia` (el `FILTER (WHERE ...)` dentro de `json_agg(...)`). | Cerrar el paréntesis de `json_agg` antes de `FILTER`. | **ABIERTO** |
| **BUG-UX-03** | Alta | La pantalla final dice «¡Pago Aprobado y Pedido Confirmado!» aunque la confirmación falle. | `Payment.jsx` (`finalizarOrdenExitosa`) captura el error de `/api/pagos/confirmar`, lo escribe en la consola y continúa. | Mostrar el error y no vaciar el carrito si la respuesta no es `200`. | **ABIERTO** |
| **BUG-SEC-08** | Media | La bitácora de auditoría es pública. | `GET /api/auditoria` sin token responde `200` con el nombre, el rol, la acción, el recurso y la IP de cada evento. La usa la pantalla `/admin/pedidos`. | Exigir token de administrador en esa ruta de `ManejadorInventario`. | **ABIERTO** |
| **BUG-SEC-05** | Media | Cualquier vendedor descarga la factura de cualquier pedido. | Sin sesión ya responde `401` y otro cliente `403`, pero con el token de `vendedor@ddtextil.com` se descargaron las facturas de los pedidos 1 a 5, incluidos los de los vendedores 3 y 6. `ManejadorFactura` deja pasar a todo el rol vendedor. | Permitir al vendedor solo los pedidos con su `vendedor_id` (o con artículos suyos). | **PARCIAL** |
| **BUG-FUN-03** | Media | El inventario solo baja cuando llega el webhook. | Con el webhook `APPROVED` el pedido pasó a `paid` y el stock bajó (2 m de la tela 1). Por `/api/pagos/confirmar` no baja, por BUG-PAY-01. Además, `Payment.jsx` usa una pasarela simulada (`ModalPasarelaInteractiva`) que genera IDs como `TX-…`, y el backend rechaza IDs que no puede verificar en Wompi; como el frontend no abre el widget real de Wompi, ningún webhook llega desde la tienda. | Se corrige al cerrar BUG-PAY-01. | **PARCIAL** |
| **BUG-FUN-04** | Media | Ninguna cuenta de prueba llega a cliente VIP. | Las semillas ya traen pedidos pagados, pero `cliente@gmail.com` y `cliente@ddtextil.com` tienen 2 compras y 14–15 m; el umbral es 3 compras o 50 m. `GET /api/clientes/elegibilidad-vip` responde «Estándar». | Sembrar un tercer pedido pagado para una cuenta demo. | **ABIERTO** |
| **BUG-FUN-05** | Media | `POST /api/pedidos` con stock insuficiente responde `500` «Error al crear el pedido». | Probado de nuevo con 99.999 m: `500`. | Capturar la excepción de dominio en `ManejadorPedidos` y responder `400`. | **ABIERTO** |
| **BUG-UX-04** | Baja | Los colores de la tienda no son los del manual de identidad visual. | Ya no se ve violeta: `system_config` trae primario `#D97706` (ámbar), secundario `#1E3A8A` (azul) y acento `#0F172A`. El manual (documento 17) define naranja `#F97316`, pizarra `#0F172A` y naranja oscuro `#EA580C`. | Usar los valores del documento 17 en la inserción de `system_config` de `01_esquema_espanol.sql`. | **PARCIAL** |
| **BUG-OPS-03** | Baja | Docker no aplica los scripts `03` y `04`. | `docker-compose.yml` monta solo `01` y `02`. Con un volumen nuevo, la base queda sin las 3 vistas, los 5 triggers y los 2 procedimientos de `04_triggers_procedimientos_vistas.sql`, y sin los retazos de demostración de `03`. La tabla `retazos` sí existe porque la crea `MigradorEsquemaPagos`. | Montar `03` y `04` en `docker-entrypoint-initdb.d`, o aplicarlos a mano (documento 06, sección 8.4). | **ABIERTO** |

Los defectos `BUG-FUN-01` y `BUG-FUN-02` de la revisión del 17/11/2026 siguen cerrados.
