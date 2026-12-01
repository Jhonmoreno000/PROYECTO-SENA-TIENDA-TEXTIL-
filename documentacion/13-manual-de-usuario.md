# Manual de Usuario — D&D Textil (Tienda Digital de Telas)

> **Documento Oficial de Usuario Final y Operación por Roles**  
> **Versión:** 3.1 (Marketplace multi-vendedor, 29 de noviembre de 2026)  
> **Proyecto:** D&D Textil — Marketplace digital de telas  
> **Programa de formación:** Tecnólogo en Análisis y Desarrollo de Software (ADSO) — SENA  
> **Dirigido a:** Clientes, vendedores (tiendas proveedoras) y administradores  
> **Archivo PDF Oficial:** [Manual_de_usuario_DD_Textil.pdf](./Manual_de_usuario_DD_Textil.pdf)

Este manual describe la aplicación tal como funciona en la versión de `main` del 30 de noviembre de 2026 (commit `d5175f2`). Las pantallas se tomaron el 29 de noviembre de 2026 con la base de datos de demostración, antes del módulo de retazos y del cambio de colores; las secciones 2.8, 4.3, 5.4, 5.6, 5.7 y 6.10 describen pantallas nuevas que todavía no tienen captura. Los recuadros **Aviso** señalan funciones que todavía no están completas o que se comportan distinto a lo que muestra la pantalla; el detalle técnico de cada uno está en el documento 14, sección 9.

---

## Tabla de Contenido

1. [Antes de empezar](#1-antes-de-empezar)
2. [Tienda en línea y marketplace](#2-tienda-en-línea-y-marketplace)
   - [2.1. Inicio](#21-inicio)
   - [2.2. Tiendas proveedoras](#22-tiendas-proveedoras)
   - [2.3. Catálogo](#23-catálogo)
   - [2.4. Ficha de la tela y comparador](#24-ficha-de-la-tela-y-comparador)
   - [2.5. Carrito](#25-carrito)
   - [2.6. Crear una cuenta](#26-crear-una-cuenta)
   - [2.7. Iniciar sesión](#27-iniciar-sesión)
   - [2.8. Retazos](#28-retazos)
3. [Comprar telas](#3-comprar-telas)
   - [3.1. Datos de envío](#31-datos-de-envío)
   - [3.2. Forma de pago](#32-forma-de-pago)
   - [3.3. Confirmación](#33-confirmación)
4. [Panel del cliente](#4-panel-del-cliente)
   - [4.1. Mi resumen](#41-mi-resumen)
   - [4.2. Historial de pedidos y facturas](#42-historial-de-pedidos-y-facturas)
   - [4.3. Rastrear un envío](#43-rastrear-un-envío)
   - [4.4. Reportar un problema y mis tickets](#44-reportar-un-problema-y-mis-tickets)
   - [4.5. Calculadora de metraje](#45-calculadora-de-metraje)
   - [4.6. Lista de deseos](#46-lista-de-deseos)
   - [4.7. Mi perfil y libreta de direcciones](#47-mi-perfil-y-libreta-de-direcciones)
5. [Panel del vendedor](#5-panel-del-vendedor)
   - [5.1. Resumen y mis productos](#51-resumen-y-mis-productos)
   - [5.2. Mi tienda](#52-mi-tienda)
   - [5.3. Alertas y auditorías](#53-alertas-y-auditorías)
   - [5.4. Gestión de pedidos](#54-gestión-de-pedidos)
   - [5.5. Alertas de stock](#55-alertas-de-stock)
   - [5.6. Bodega, rollos y mesa de corte](#56-bodega-rollos-y-mesa-de-corte)
   - [5.7. Reclamos de clientes](#57-reclamos-de-clientes)
6. [Panel del administrador](#6-panel-del-administrador)
   - [6.1. Resumen](#61-resumen)
   - [6.2. Usuarios y vendedores](#62-usuarios-y-vendedores)
   - [6.3. Catálogo y moderación](#63-catálogo-y-moderación)
   - [6.4. Carrusel y página de inicio](#64-carrusel-y-página-de-inicio)
   - [6.5. Auditoría de inventario](#65-auditoría-de-inventario)
   - [6.6. Soporte y cupones](#66-soporte-y-cupones)
   - [6.7. Analítica](#67-analítica)
   - [6.8. Facturación y reportes](#68-facturación-y-reportes)
   - [6.9. Configuración](#69-configuración)
   - [6.10. Seguimiento global de pedidos](#610-seguimiento-global-de-pedidos)
7. [Uso desde el celular](#7-uso-desde-el-celular)
8. [Preguntas frecuentes](#8-preguntas-frecuentes)

---

## 1. Antes de empezar

**D&D Textil** es un marketplace en línea de telas por metro: varias tiendas proveedoras publican sus telas en un mismo catálogo y los clientes compran desde una sola tienda. Todo se usa desde el navegador, sin instalar programas.

### Qué necesitas

- Un computador, tablet o celular con conexión a internet.
- Un navegador actualizado (Chrome, Edge, Firefox o Safari).
- La dirección de la tienda. En pruebas locales es `http://localhost:3001`.

### Tipos de usuario

| Rol | Qué puede hacer | Ruta principal |
| :--- | :--- | :--- |
| **Visitante** | Ver el catálogo y las tiendas, comparar telas, guardar favoritos y armar el carrito. Para pagar debe iniciar sesión como cliente. | `/`, `/catalogo`, `/tiendas` |
| **Cliente** | Es el único rol que puede comprar. Además: historial de pedidos, facturas en PDF, rastreo, reseñas de telas y de tiendas, calculadora de metraje, tickets de soporte, perfil y direcciones. | `/cliente` |
| **Vendedor** | Editar el perfil público de su tienda, publicar y editar sus telas (precio, descuento, stock), revisar sus pedidos y atender las alertas que le llegan. | `/vendedor` |
| **Administrador** | Usuarios, comisión de cada vendedor, moderación de telas, contenido del inicio, cupones, soporte, analítica, facturación y configuración. Revisa el inventario de los vendedores en **solo lectura** y les envía avisos; no puede cambiar sus precios ni su inventario. | `/admin` |

### Cuentas de prueba

Las crean los scripts de la base de datos de demostración. Las tres primeras también se cargan con los botones de **Acceso rápido (Demo)** de la pantalla de inicio de sesión.

| Rol | Tienda o perfil | Correo | Contraseña |
| :--- | :--- | :--- | :--- |
| **Administrador** | D&D Textil | `admin@ddtextil.com` | `admin123` |
| **Vendedor** | Textiles Pérez & Cía (Medellín) | `vendedor@ddtextil.com` | `vendedor123` |
| **Cliente** | Cliente Demo | `cliente@ddtextil.com` | `cliente123` |
| **Vendedor** | Casa Textil González (Bogotá) | `maria.gonzalez@ddtextil.com` | `vendedor123` |
| **Vendedor** | Hilos del Valle Textil (Cali) | `andres.restrepo@hilosdelvalle.com` | `vendedor123` |
| **Vendedor** | Telas & Seda del Caribe (Barranquilla) | `valentina.castro@telasdelcaribe.com` | `vendedor123` |
| **Cliente** | — | `cliente@gmail.com` | `cliente123` |

---

## 2. Tienda en línea y marketplace

### 2.1. Inicio

Al abrir la dirección de la tienda verás la portada:

1. **Franja superior:** la promoción vigente (*¡Envío gratis en compras superiores a $200.000 COP a todo el país!*). Se cierra con la **X**.
2. **Menú:** **Inicio**, **Catálogo** (con las opciones **Telas por Metro** y **Retazos**), **Tiendas**, **Nosotros** y **Contacto**. En el celular, la barra inferior muestra **Inicio**, **Catálogo**, **Retazos** y **Tiendas**.
3. **Iconos de la derecha:** luna/sol (modo claro u oscuro), corazón (lista de deseos) y carrito, con un número que indica cuántos productos llevas.
4. **Ingresar:** abre la pantalla de inicio de sesión. Si ya entraste, muestra tu nombre y te lleva a tu panel.
5. **Asesor en línea:** el botón verde de la esquina inferior derecha abre el chat de WhatsApp con la tienda.

### 2.2. Tiendas proveedoras

En **Tiendas** (`/tiendas`) está el directorio de las tiendas que venden en la plataforma (hoy cuatro). Cada tarjeta muestra la portada, el logo, la ciudad, la especialidad, la calificación en estrellas, el número de telas y los metros vendidos. Puedes buscar por nombre, ciudad, especialidad o correo.

Al abrir una tienda (`/tienda/:id`) ves su perfil público con tres pestañas:

- **Telas en venta:** las telas activas de la tienda, con buscador y filtros por tipo de tela.
- **Reseñas del vendedor:** las calificaciones de los clientes. Solo una cuenta de **cliente** puede calificar una tienda.
- **Información y envíos:** presentación, ciudad, contacto y política de envío.

### 2.3. Catálogo

En **Catálogo** (`/catalogo`) encuentras las telas de todas las tiendas:

- **Apartados:** **Todos**, **Nuevas Colecciones**, **Telas Exclusivas** y **Ofertas Especiales**.
- **Telas Exclusivas (VIP):** se desbloquean para clientes frecuentes (3 pedidos pagados o 50 m comprados). Si aún no lo eres, el apartado te dice cuánto te falta.
- **¿Qué estás imaginando crear?:** filtra por proyecto.
- **Ordenar por** y **rango de precio** por metro.
- Las tarjetas muestran distintivos como **Más Vendido**, el **descuento** propio de la tienda y el nombre de la tienda. El corazón guarda la tela en tu lista de deseos.

> **Aviso:** como la confirmación de los pagos falla (ver la sección 3.3), ningún pedido queda pagado y por eso ninguna cuenta de prueba llega hoy a cliente VIP.

### 2.4. Ficha de la tela y comparador

En la página de un producto (`/producto/:id`) ves la galería de fotos (pasa el cursor para ampliar), el precio por metro, la tienda que la vende (con su calificación y el botón **Visitar Tienda**) y la **Información de la Tela**: material, ancho, peso (g/m²), stock y cuidados de lavado. Debajo puedes:

1. **Metros por corte** y **Cantidad de cortes**. El sistema no deja superar el stock.
2. **Agregar al Carrito** o **Comprar Ahora** (agrega y te lleva al carrito).
3. **Favoritos** y **Compartir** (copia el enlace de la tela).
4. **Compara con otros proveedores:** telas de la misma categoría de otras tiendas, con su precio, stock y el botón **Ver oferta**.
5. **Reseñas de Clientes:** con sesión de cliente puedes calificar de 1 a 5 estrellas y dejar un comentario.

### 2.5. Carrito

Haz clic en el icono del carrito para abrir **Carrito de Compras** (`/carrito`). Puede tener telas de varias tiendas.

- Cambia los metros con `-` y `+`, elimina un producto con la papelera o usa **Vaciar carrito**.
- **Cupón:** escribe el código en el campo **CÓDIGO** y pulsa **Aplicar**. En la base de demostración funcionan `DESCUENTO10` y `BIENVENIDA20`.
- **Resumen del pedido:** subtotal, descuento, envío (**$15.000 COP**, gratis desde **$200.000 COP**; el aviso azul indica cuánto falta), **IVA (19 %)** y **Total**.
- Pulsa **Continuar a Envío y Pago**.

El carrito y el cupón se guardan en el navegador, así que no se pierden al recargar la página.

### 2.6. Crear una cuenta

En **Crear Cuenta** (`/registro`):

1. Escribe tu **Nombre Completo**, **Correo Electrónico**, **Contraseña** (mínimo 8 caracteres) y **Confirmar Contraseña**.
2. Marca la casilla de autorización de tratamiento de datos personales (**Ley 1581 de 2012, Habeas Data**). Es obligatoria.
3. Pulsa **Crear Cuenta**. Toda cuenta nueva queda con rol **cliente**.

Debajo aparecen los botones **Google** y **Microsoft**.

> **Aviso:** los botones de Google y Microsoft solo funcionan si el servidor tiene configurados `VITE_GOOGLE_CLIENT_ID` y `VITE_AZURE_CLIENT_ID`. En la instalación de prueba muestran un mensaje de que no están configurados.

### 2.7. Iniciar sesión

En **Bienvenido de nuevo** (`/login`):

1. Escribe tu **Correo Electrónico** y tu **Contraseña** y pulsa **Iniciar Sesión**.
2. También puedes usar **Continuar con Google** o **Continuar con Microsoft** (ver el aviso anterior).
3. **Acceso rápido (Demo):** los botones **Admin**, **Vendedor** y **Cliente** llenan el formulario con las cuentas de prueba.

Si llegaste aquí desde el carrito, después de iniciar sesión vuelves a la compra. Si escribes mal la contraseña cinco veces seguidas, el sistema bloquea ese correo durante 15 minutos.

---

### 2.8. Retazos

**Retazos** (`/retazos`) reúne los sobrantes de rollo de menos de 1 m que se venden con precio cerrado:

- Cada tarjeta muestra la tela, el largo y el ancho del retazo, el precio original tachado, el precio de liquidación y la etiqueta **RETAZO −40 %** (o el descuento que tenga).
- El buscador filtra por tela, material o código de retazo.
- El botón de la tarjeta agrega el retazo al carrito. Un retazo se compra completo: no se elige la cantidad de metros.
- La portada muestra algunos en la sección **Retazos Exclusivos**, con el botón **Explorar todos los Retazos**.

> **Aviso:** si la base de datos no tiene retazos (por ejemplo, una instalación con Docker sin el script `03`), la página muestra retazos de demostración que no existen en el inventario.

---

## 3. Comprar telas

Solo una cuenta de **cliente** puede comprar. Si no has iniciado sesión, al pulsar **Continuar a Envío y Pago** el sistema te lleva a **Iniciar sesión**; con una cuenta de vendedor o administrador la compra está bloqueada y vuelves a tu panel. La compra tiene dos pasos (**Datos de Envío y Facturación** → **Pasarela de Pago**) y una pantalla de confirmación.

### 3.1. Datos de envío

En **Datos de Envío y Facturación** (`/checkout`):

1. **Información de Contacto:** nombre completo, correo electrónico y teléfono móvil (se llenan con los datos de tu perfil).
2. **Dirección de Envío:** dirección de entrega, ciudad o municipio, departamento, código postal y notas (opcional, por ejemplo *"Dejar en portería"*).
3. A la derecha revisa el **Resumen del Pedido** (productos, subtotal, envío, IVA y total).
4. Pulsa **Continuar a Pasarela de Pago**.

### 3.2. Forma de pago

En **Elige tu Forma de Pago** (`/pago`) aparece el total y seis opciones:

| Opción | Detalle en pantalla |
| :--- | :--- |
| **Wompi Bancolombia** (recomendado) | Nequi, PSE, Botón Bancolombia o tarjetas. |
| **Mercado Pago** | Checkout Pro, cuotas, Efecty. |
| **Nequi / Daviplata / Bre-B** | Transferencia con código QR. |
| **ePayco / Efecty / Gana** | Baloto, Gana Antioquia, SuRed. |
| **Tarjeta Crédito / Débito** | Visa, Mastercard, Amex. |
| **PSE / Contraentrega** | Todos los bancos o pago al recibir. |

Para pagar con tarjeta llena el nombre del titular, el número, la fecha `MM/AA`, el `CVV` y el tipo y número de documento. La tarjeta de la izquierda se actualiza mientras escribes. Pulsa **Pagar de forma segura**.

> En esta versión la pantalla de pago es simulada: no se hace ningún cobro real y no se abre la ventana de Wompi. El servidor, en cambio, solo da un pedido por pagado si puede verificar la transacción en Wompi.

### 3.3. Confirmación

Al terminar se muestra **¡Pago Aprobado y Pedido Confirmado!** con la **Referencia de Pago** (`DD-…`), el ID de transacción, la fecha y el detalle del pedido.

> **Aviso:** la pantalla siempre indica pago aprobado, pero en la versión actual el servidor rechaza la confirmación (*"Rechazado por seguridad PCI-DSS"*, porque confunde la referencia de pago con un número de tarjeta). Además, la pasarela simulada no entrega un pago que Wompi pueda verificar. El pedido queda **Pendiente** y así aparece en el historial, el rastreo y la facturación, y el stock no se descuenta.

> **Aviso:** aunque el carrito tenga telas de varias tiendas, hoy se crea **un solo pedido**, asignado a la tienda del último producto. Por eso la otra tienda no ve su parte en **Gestión de Pedidos** y la comisión no se guarda en el pedido.

---

## 4. Panel del cliente

Al iniciar sesión como cliente entras a tu panel (`/cliente`). El menú lateral tiene: **Mi Resumen**, **Compras** (Historial de Pedidos, Rastrear Envío), **Mi Colección** (Lista de Deseos, Calculadora de Metraje), **Ayuda** (Mis Tickets, Reportar Problema) y **Ajustes** (Mi Perfil, Libreta de Direcciones). Abajo están tu nombre, el botón de inicio y **Cerrar sesión**.

### 4.1. Mi resumen

Muestra el saludo, los indicadores **Total Pedidos**, **Pedidos Activos**, **Favoritos** e **Inversión Total**, y los accesos rápidos a pedidos, lista de deseos, calculadora y soporte.

### 4.2. Historial de pedidos y facturas

En **Historial de Pedidos** (`/cliente/pedidos`):

- Arriba ves **Total Pedidos**, **En Proceso** y **Entregados**.
- Busca por número de pedido o de guía, o filtra con **Todos los estados**.
- Cada pedido muestra número, fecha, estado (**Pendiente**, **Pagado**, **En Corte**, **Empacado**, **Enviado**, **Entregado** o **Cancelado**), total y telas.
- **Ver Detalles** despliega los productos y la dirección. **Factura** descarga el PDF (`FAC-000001.pdf`, con CUFE).
- Si el pedido está **Entregado** aparece además **Reportar Problema**.

### 4.3. Rastrear un envío

En **Rastrear Envío** (`/cliente/pedidos/rastreo`):

1. Escribe el número de pedido (por ejemplo `1`) o la guía (por ejemplo `DDT-COL-1`), o elige uno de tus pedidos.
2. Verás la línea de etapas **Pago → Corte → Empaque → Envío → Entrega**, la guía y la transportadora, el historial de estados, el **Resumen Financiero** y el **Destino y Destinatario**.

La misma pantalla se abre en `/cliente/seguimiento?id=<número>` desde el enlace de seguimiento que ve el vendedor en sus reclamos. Los hitos (corte, empaque, despacho y entrega) los registra la tienda desde **Gestión y Seguimiento** (sección 5.4) y se actualizan solos; **Sincronizar ahora** los vuelve a cargar.

> **Aviso:** mientras el pedido esté pendiente, el historial puede mostrar el texto *"Pago aprobado y registrado"*. El estado real es el de la etiqueta junto al número de pedido.

### 4.4. Reportar un problema y mis tickets

En **Reportar Problema** (`/cliente/soporte/nuevo`):

1. Elige el pedido afectado o **Consulta general / Sin pedido específico**. La lista muestra todos tus pedidos, sin importar su estado.
2. Elige el tipo de problema (manchas, hilos sueltos, color o metraje incorrecto, tela dañada o equivocada, retraso, pago o facturación, u otro).
3. Escribe la descripción (máximo 500 caracteres) y adjunta hasta 5 fotos.
4. Pulsa **Enviar Reporte a Soporte**.

En **Mis Tickets** (`/cliente/soporte/tickets`) consultas el estado de tus casos.

### 4.5. Calculadora de metraje

En **Calculadora de Metraje** (`/cliente/coleccion/calculadora`):

1. En **¿Qué vas a hacer?** elige: *Falda Circular*, *Falda Recta*, *Cortinas*, *Mantel*, *Cojines* o *Vestido Sencillo*.
2. Elige el **Ancho de la tela** y, si quieres un costo estimado, escribe el **Precio por metro (opcional)**.
3. Escribe las medidas en centímetros y pulsa **Calcular Metraje**.

El resultado incluye un margen de seguridad (10 % en la mayoría de proyectos) por encogimiento y costuras.

### 4.6. Lista de deseos

En **Lista de Deseos** (`/cliente/coleccion`, también `/favoritos`) están las telas que marcaste con el corazón. Puedes filtrarlas por categoría y quitarlas.

> **Aviso:** la lista de deseos se guarda en el navegador, no en la base de datos. Si cambias de equipo o borras los datos del navegador, no la verás.

### 4.7. Mi perfil y libreta de direcciones

- **Mi Perfil** (`/cliente/configuracion`): cambia tu foto, nombre, correo y teléfono, y pulsa **Guardar Cambios**. En **Seguridad** está **Cambiar contraseña**.
- **Libreta de Direcciones** (`/cliente/configuracion/direcciones`): **Agregar Nueva Dirección**, editarla, eliminarla y marcar una como **Principal**.

---

## 5. Panel del vendedor

Al ingresar como vendedor entras a **ERP Vendedor** (`/vendedor`). El menú tiene **Resumen**, **Mi Tienda (Perfil)**, **Alertas y Auditorías**, **Inventario y Bodega** (Mis Productos; Lotes, Rollos y Corte QR; Alertas de Stock), **Ventas y Logística** (Gestión y Seguimiento), **Soporte y Reclamos** (Reclamos de Clientes, Reportar Novedad) y **Configuración**.

### 5.1. Resumen y mis productos

- **Aviso de auditoría:** si el administrador te envió un aviso de stock bajo o un reporte de mermas, aparece arriba con el botón **Revisar Ahora**.
- **Tu Perfil de Tienda** y **Alertas de Oportunidad:** accesos a **Mi Tienda** y a **Alertas y Auditorías**.
- **Indicadores:** **Ingresos Netos Vendedor** (con el bruto debajo), **Pedidos Procesados**, **Ticket Promedio** y **Estado de Inventario**.
- **Desempeño de Ventas Diarias** y **Productos Estrella**.
- **Control de Inventario y Catálogo** (también en **Mis Productos**, `/vendedor/productos`): tabla con producto, precio, stock y categoría. El lápiz edita y la papelera elimina. **Nuevo Producto** abre *Publicar Nuevo Textil* (nombre, precio, stock, categoría, descripción e imagen).

Solo tú puedes cambiar el precio, el descuento y el stock de tus telas; el administrador no puede modificarlos.

> **Aviso:** el ingreso neto se calcula en el navegador restando el 10 % a todos tus pedidos, incluidos los pendientes; no usa la comisión guardada en cada pedido.

### 5.2. Mi tienda

En **Mi Perfil de Tienda (Vista Social)** (`/vendedor/mi-tienda`) ves tu tienda como la ven los clientes y la editas:

- **Cambiar foto de portada** y **Foto** (logo).
- **Editar Mi Perfil de Tienda:** nombre comercial, especialidad, biografía, ciudad y política de envío.
- **Vista Pública:** abre tu página pública (`/tienda/:id`).
- Debajo están tus telas en venta, tus reseñas y la información de envíos.

### 5.3. Alertas y auditorías

En **Centro de Alertas, Auditorías y Oportunidades** (`/vendedor/alertas`) llegan los avisos guardados en la base de datos. Puedes filtrar con **Todas**, **Auditoría y Stock Admin** y **VIP y Precios**:

- **Aviso de stock bajo** y **reporte de mermas:** los envía el administrador desde la auditoría de inventario. **Ir a Reponer Stock** te lleva a tu inventario y **Marcar como Atendida** la cierra.
- **Oportunidad telas exclusivas VIP:** sugiere convertir una tela en exclusiva para clientes frecuentes (**Activar Exclusiva VIP Ahora**).
- **Oportunidad descuento competitivo:** avisa que otra tienda vende la misma categoría más barata y sugiere un descuento (**Activar Promoción Ahora**).

### 5.4. Gestión de pedidos

En **Gestión y Seguimiento de Pedidos** (`/vendedor/pedidos`) aparecen los indicadores (**Total Pedidos**, **Por Cortar**, **Corte / Empaque**, **En Tránsito** y **Entregados**) y la tabla de tus pedidos con las pestañas **Todos**, **Pagados**, **En Corte**, **Empacados**, **Enviados** y **Entregados**. Cada fila muestra el pedido, el cliente y destino, las telas y metros, el total y el neto, la guía y el estado. En **Acciones Operativas**:

1. **Iniciar Corte:** abre *Iniciar Corte Continuo en Bodega*, donde eliges el rollo y escribes una nota (por ejemplo, *corte continuo verificado sin empalmes*). **Guardar y Notificar en Vivo** registra el hito y el cliente lo ve en su rastreo.
2. **Marcar Empacado:** pasa el pedido a empacado; desde ahí puedes **Imprimir Etiqueta Térmica QR 100x50mm**.
3. **Despachar Guía:** abre *Despachar con Transportadora y Guía*, donde escribes la transportadora y el número de guía (por ejemplo `CRD-7845120091`).
4. La bitácora de cada pedido muestra todos los hitos registrados.

> **Aviso:** si un cliente compró telas de varias tiendas en el mismo carrito, el pedido queda solo a nombre de una de ellas (ver la sección 3.3).

### 5.5. Alertas de stock

En **Alertas de Stock** (`/vendedor/stock`) ves los indicadores **Stock Crítico** (menos de 10 m), **Stock Bajo** (menos de 20 m), **Agotados** y **Reportes Abiertos**, y las listas **Stock Crítico - Acción Urgente** (con **Reponer Urgente**) y **Stock Bajo - Planificar Reposición**.

Para registrar lotes, rollos y mermas usa **Lotes, Rollos y Corte QR** (sección 5.6).

---

### 5.6. Bodega, rollos y mesa de corte

**Bodega, Rollos y Mesa de Corte** (`/vendedor/bodega`; también `/vendedor/corte`) tiene cuatro pestañas:

- **Rollos Físicos y Etiquetas QR:** tabla de rollos con código, tela y tintorería, metros actuales y estado. **Registrar Nuevo Rollo Físico** pide el código (por ejemplo `ROL-LINO-045`), la tela, el lote, los metros y la ubicación (por ejemplo *Pasillo 2 · Estante B*); **Guardar Rollo en Bodega** lo crea e **Imprimir QR** genera su etiqueta.
- **Mesa de Corte Best-Fit:** eliges el rollo en **Selecciona un rollo** y escribes los metros. **Ejecutar Corte Continuo Best-Fit** valida que el corte salga de una sola pieza, descuenta los metros, muestra el nuevo remanente y permite **Imprimir Etiqueta Térmica QR 100×50 mm**. Si el sobrante queda por debajo de 1 m, el rollo pasa a *retazo liquidado (−40 %)*.
- **Lotes de Tintorería:** **Registrar Lote de Tintorería** guarda el lote (por ejemplo `LOT-2026-099`), el proveedor, los metros y el costo por metro.
- **Registro de Mermas:** **Registrar Evento de Merma** anota los metros perdidos, la causa (*Defecto de fábrica*, *Error de corte*, *Daño en almacén* o *Fin de rollo*) y el detalle; la tabla muestra su impacto en costo.

Solo el vendedor dueño puede registrar o cortar sus rollos; el administrador los ve en modo de auditoría.

### 5.7. Reclamos de clientes

En **Reclamos y Garantías de Clientes** (`/vendedor/reclamos`) aparecen los tickets que los clientes abrieron sobre pedidos con tus telas. Desde cada reclamo puedes abrir el seguimiento del pedido y, cuando lo atiendas, pulsar **Marcar Resuelto**. **Reportar Novedad** (en el mismo grupo del menú) abre el formulario de soporte para escribirle al equipo de D&D Textil.

---

## 6. Panel del administrador

El panel **ERP Intelligence** (`/admin`) agrupa las herramientas en el menú lateral: **Resumen**, **Seguimiento y Auditoría**, **Usuarios**, **Catálogo**, **Inventario**, **Moderación**, **Analítica**, **Soporte**, **Facturación**, **Reportes** y **Configuración**.

### 6.1. Resumen

- **Filtros Globales:** periodo y categoría. La etiqueta **PostgreSQL en vivo** indica que los datos vienen de la base de datos.
- **Indicadores:** ingresos, clientes registrados, valor del inventario y pedidos.
- **Ventas reales**, **Centro de Alertas**, **Actividad Reciente** y **Top Vendedores**.

### 6.2. Usuarios y vendedores

- **Gestión de Usuarios** (`/admin/usuarios`): indicadores por rol, filtros **Todos**, **Admins**, **Vendedores** y **Clientes**, y buscador. Cambia el rol con el selector **Rol** y bloquea o reactiva una cuenta con **Suspender**.
- **Vendedores** (`/admin/vendedores`): **Comisión Plataforma (Admin)**, mejor proveedor, reportes y la comparación de ventas por vendedor.
- **Clientes** (`/admin/clientes`): métricas y segmentación de los compradores.

> **Aviso:** la comisión que muestran estos tableros se calcula en el navegador con la tasa de cada vendedor sobre todos sus pedidos; los pedidos no guardan la comisión (ver la sección 3.3).

### 6.3. Catálogo y moderación

- **Auditoría de Catálogo Marketplace** (`/admin/productos`): todas las telas de todas las tiendas, con indicadores, filtros por tipo de tela y buscador. El precio y el descuento aparecen como protegidos. **Auditar** abre la ficha con **Aprobar Publicación**, **Solicitar Cambios** o **Suspender Producto**; las dos últimas exigen escribir el motivo, y la solicitud de cambios llega como alerta al vendedor.
- **Cola de Aprobación** (`/admin/moderacion/aprobacion`): telas pendientes, con **Aprobar** o **Rechazar** (con motivo). Si no hay pendientes se muestra *"¡Todo al día!"*.
- **Rendimiento** (`/admin/moderacion/vendedores`): fuerza de ventas activa, conversión, comisión promedio y suspendidos. En la tabla **Control** de cada vendedor se cambia su **comisión** o se suspende la tienda.

### 6.4. Carrusel y página de inicio

- **Carrusel** (`/admin/carrusel`): **Agregar Slide**, editar o borrar cada diapositiva y cambiar los textos de **Apartados del Inicio**. Los cambios se guardan en la base de datos.
- **Página Inicio** (`/admin/home`): muestra u oculta las secciones de la portada.

### 6.5. Auditoría de inventario

El inventario del administrador es de **solo lectura**: puede revisar los lotes y las mermas de cada tienda y avisarle al vendedor, pero no crear ni modificar lotes, rollos ni mermas (el sistema lo rechaza).

1. **Auditoría de Lotes por Vendedor** (`/admin/inventario/lotes`): indicadores de lotes auditados, sanos, críticos y capital en alerta; filtros por estado y por tienda. Cada tarjeta muestra la tienda, el metraje, la merma y un botón para avisar stock bajo al vendedor.
2. **Auditoría de Mermas por Vendedor** (`/admin/inventario/merma`): impacto total, volumen mermado, incidentes y causa principal. En cada tienda, **Enviar Métricas al Vendedor** le manda el reporte (con una recomendación opcional).
3. **Notificación de Stock Bajo a Vendedores** (`/admin/inventario/alertas`): telas por debajo del umbral, con una nota opcional y **Notificar al Vendedor**. Más abajo están los **umbrales por tipo de tela**, que el administrador sí puede editar.
4. **Historial de Movimientos** (`/admin/inventario/historial`): ventas, mermas y ajustes con buscador, filtros y **Exportar CSV**.

### 6.6. Soporte y cupones

- **Gestión de Tickets** (`/admin/soporte/tickets`): indicadores **Total Tickets**, **Backlog Activo**, **Resueltos Hoy** y **Prioridad Alta**; filtros por estado. Abre un ticket para cambiar su estado.
- **Crear Cupones** (`/admin/soporte/cupones`): **Crear Cupón** abre *Nueva Campaña* con código, tipo (**%** o **COP Fijo**), valor, fecha de expiración y reglas opcionales (compra mínima, usos máximos y *solo para nuevos clientes*). Pulsa **Activar Campaña**. Cada cupón se puede **Desactivar**.

### 6.7. Analítica

- **Mapa de Ventas** (`/admin/analytics/mapa-ventas`): ventas por departamento.
- **Rotación de Inventario** (`/admin/analytics/rotacion`): telas con más y menos movimiento.
- **Análisis de Devoluciones** (`/admin/analytics/devoluciones`): motivos de reclamo más frecuentes.
- **Proyección de Ingresos** (`/admin/analytics/proyeccion`): escenarios proyectado, conservador y optimista.

### 6.8. Facturación y reportes

- **Facturación** (`/admin/facturas`): lista de facturas con buscador por número de pedido o cliente, estado y total. **PDF** descarga la factura.
- **Reportes** (`/admin/reportes`): reportes de fallos técnicos enviados desde **Reportar fallo** (`/reportar-fallo`).

> **Aviso:** desde el 30/11/2026 las facturas exigen sesión y cada cliente solo descarga las suyas, pero cualquier cuenta de vendedor puede descargar la factura de cualquier pedido. Es un defecto de seguridad registrado (BUG-SEC-05).

### 6.9. Configuración

En **Central de Control de Marca** (`/admin/configuracion`):

- **Identidad de Marca:** nombre del e-commerce, colores **Primario**, **Secundario** y **Acento (CTA)**, **Restaurar Valores de Fábrica** y **Modo Oscuro por Defecto**, con **Live Preview**.
- **Parámetros Financieros & Stock:** tasa de impuesto, costo de envío, umbral de envío gratis y umbral de stock bajo.
- **Banner global:** activa la franja superior y define su mensaje y color.
- Pulsa **Guardar Configuración** para aplicar los cambios.

> **Aviso:** las capturas de este manual se ven en violeta porque se tomaron con la configuración anterior. Desde el 30/11/2026 la base de datos inicial trae primario ámbar `#D97706`, secundario azul `#1E3A8A` y acento `#0F172A`. Los colores oficiales de la marca están en el [Manual de identidad visual](./17-manual-de-identidad-visual.md), sección 06; para usarlos, escríbelos aquí y pulsa **Guardar Configuración**.

---

### 6.10. Seguimiento global de pedidos

**Seguimiento Global de Pedidos y Auditoría** (`/admin/pedidos`) muestra todos los pedidos del marketplace en modo de consulta:

- Indicadores de **Pedidos Auditados**, **GMV Liquidado** y cantidad por estado (**Pagados**, **En Corte**, **Empacados**, **Enviados**, **Entregados**).
- Tabla con pedido, tienda vendedora, cliente y destino, total y comisión, estado, transportadora y guía. Se busca por pedido, cliente, tienda, guía o transportadora, y se filtra con **Todos los estados**.
- **Detalle Técnico** abre la trazabilidad del pedido (hitos de corte, empaque y envío) y la tabla de auditoría del sistema (fecha, actor y rol, acción y recurso).

> **Aviso:** la comisión que se muestra se calcula sobre el total; el pedido no guarda la comisión real (ver la sección 3.3).

---

## 7. Uso desde el celular

La tienda se adapta a celulares y tablets:

- Arriba quedan el logo, los iconos (tema, favoritos, carrito, cuenta) y el botón de **menú** (tres líneas) con las páginas.
- Los apartados y filtros del catálogo se acomodan en varias filas.
- En los paneles, el menú lateral se abre y se cierra con el icono de menú.
- Las tablas largas se desplazan horizontalmente con el dedo.

El repositorio incluye además el proyecto **Android** (Capacitor) para empaquetar la tienda como aplicación.

---

## 8. Preguntas frecuentes

### ¿Por qué no puedo pagar si ya tengo productos en el carrito?
Solo las cuentas de **cliente** pueden comprar. Inicia sesión con una cuenta de cliente o crea una en **Registro**. Las cuentas de vendedor y administrador no pueden pagar.

### ¿Los pagos cobran dinero real?
No. La pantalla de pago es simulada. Además, en la versión actual la confirmación del pago falla en el servidor y el pedido queda **Pendiente** aunque la pantalla diga *Pago Aprobado* (ver la sección 3.3).

### ¿Por qué no veo las telas exclusivas?
Se desbloquean para clientes con 3 pedidos pagados o 50 m comprados. Las cuentas de prueba tienen 2 pedidos pagados y las compras nuevas quedan pendientes (ver la sección 3.3), así que ninguna cuenta las desbloquea.

### ¿Por qué no funcionan los botones de Google y Microsoft?
Necesitan los identificadores `VITE_GOOGLE_CLIENT_ID` y `VITE_AZURE_CLIENT_ID` en el archivo `.env` del frontend. Sin ellos el sistema muestra un aviso y se debe entrar con correo y contraseña.

### ¿Puedo reportar un problema de un pedido que acabo de hacer?
Sí. **Reportar Problema** lista todos tus pedidos e incluye la opción de consulta general. El acceso directo desde el historial solo aparece en pedidos **Entregados**.

### ¿Qué hago si aparece un aviso de "Demasiadas peticiones"?
El servidor limita a **1.200 peticiones por minuto por IP**. Espera unos segundos y recarga la página. Si el aviso aparece al iniciar sesión, puede ser el bloqueo de 15 minutos por intentos fallidos.

### ¿Se borra mi carrito si recargo la página?
No. El carrito, el cupón aplicado, la lista de deseos y el tema (claro u oscuro) se guardan en el navegador; si inicias sesión como cliente, el carrito también se guarda en el servidor. La sesión dura 12 horas.
