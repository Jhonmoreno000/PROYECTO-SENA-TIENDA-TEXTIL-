# Mapa de navegación — D&D Textil

> Generado a partir del código: las 64 rutas de `tienda digital de telas/src/App.jsx` (versión de `main` del 30/11/2026, `d5175f2`), los menús laterales de `src/datos/enlacesCliente.js`, `enlacesVendedor.js` y `enlacesAdmin.js`, y los enlaces del encabezado, directorio de tiendas (`/tiendas`, `/tienda/:id`), carrito y pago exclusivo para clientes (`strict={true}`). Reemplaza la sección 4 de `03-arquitectura-frontend-y-roles.md`.

## 1. Diagrama general

![Mapa de navegación](diagramas/mapa_navegacion.png)

Versión vectorial: `diagramas/mapa_navegacion.svg`. Se regenera con `python3 documentacion/diagramas/fuentes/generar_mapa.py "tienda digital de telas/src" documentacion/diagramas`.

**Reglas de acceso** (componente `ProtectedRoute`):

- Si una ruta protegida se abre sin sesión, redirige a `/login` guardando la ruta pedida. Las rutas de compra (`/checkout`, `/pago`, `/confirmacion`) operan con `roles="cliente" strict={true}` (solo un usuario autenticado como cliente puede pagar).
- Si el usuario tiene sesión pero no el rol requerido, redirige a `/`.
- Al iniciar sesión, `IniciarSesion.jsx` envía a cada rol a su panel: cliente → `/cliente`, vendedor → `/vendedor`, admin → `/admin`.
- El administrador también puede entrar al panel del vendedor (rutas con `roles={['vendedor','admin']}`).

## 2. Diagramas por sección (se dibujan en GitHub)

### 2.1. Sitio público y proceso de compra

```mermaid
flowchart LR
    subgraph PUB["Sitio público Marketplace"]
        r_inicio["Inicio<br/>/"]
        r_catalogo["Catálogo<br/>/catalogo"]
        r_tiendas["Tiendas Proveedoras<br/>/tiendas"]
        r_tienda_id["Perfil Público de Tienda<br/>/tienda/:id"]
        r_producto_id["Detalle de tela<br/>/producto/:id"]
        r_carrito["Carrito<br/>/carrito"]
        r_retazos["Retazos<br/>/retazos"]
        r_nosotros["Nosotros<br/>/nosotros"]
        r_contacto["Contacto<br/>/contacto"]
        r_login["Iniciar sesión<br/>/login"]
        r_registro["Registro<br/>/registro"]
        r_favoritos["Favoritos<br/>/favoritos"]
        r_reportar_fallo["Reportar fallo<br/>/reportar-fallo · sin enlace"]
        r_wishlist["Favoritos (alias)<br/>/wishlist · sin enlace"]
        r_404["Página no encontrada<br/>* · cualquier ruta inexistente"]
    end
    subgraph BUY["Proceso de compra (solo rol cliente · strict)"]
        r_checkout["Datos de envío<br/>/checkout"]
        r_pago["Pago (Wompi y otros medios)<br/>/pago"]
        r_confirmacion["Confirmación del pedido<br/>/confirmacion"]
    end
    r_cliente["Mi Resumen<br/>/cliente"]
    r_vendedor["Panel Principal<br/>/vendedor"]
    r_admin["Resumen<br/>/admin"]
    r_inicio -->|menú| r_catalogo
    r_inicio -->|menú| r_tiendas
    r_inicio -->|menú y sección del inicio| r_retazos
    r_retazos -->|agregar| r_carrito
    r_inicio -->|ícono favoritos| r_favoritos
    r_404 -.->|volver al inicio| r_inicio
    r_inicio -->|menú| r_nosotros
    r_inicio -->|menú| r_contacto
    r_inicio -->|ícono carrito| r_carrito
    r_inicio -->|Ingresar| r_login
    r_tiendas -->|ver tienda| r_tienda_id
    r_tienda_id -->|ver tela| r_producto_id
    r_catalogo -->|ver tela| r_producto_id
    r_producto_id -->|agregar| r_carrito
    r_login -->|crear cuenta| r_registro
    r_registro -.->|cuenta creada| r_inicio
    r_carrito -->|"Solo rol cliente (strict)"| r_checkout
    r_checkout -->|Continuar a Pasarela de Pago| r_pago
    r_pago -->|pago aprobado| r_confirmacion
    r_login -->|rol cliente| r_cliente
    r_login -->|rol vendedor| r_vendedor
    r_login -->|rol admin| r_admin
    classDef orphan stroke-dasharray: 5 5,fill:#fff,color:#555
    class r_reportar_fallo,r_wishlist,r_404 orphan
```

### 2.2. Panel del cliente

```mermaid
flowchart LR
    r_cliente["Mi Resumen<br/>/cliente"]
    subgraph CLIENTE_1["Compras"]
        r_cliente_pedidos["Historial de Pedidos<br/>/cliente/pedidos"]
        r_cliente_pedidos_rastreo["Rastrear Envío<br/>/cliente/pedidos/rastreo"]
    end
    r_cliente_seguimiento["Rastreo de pedido<br/>/cliente/seguimiento · enlace desde Reclamos del vendedor"]
    r_cliente -.-> r_cliente_seguimiento
    r_cliente --> CLIENTE_1
    subgraph CLIENTE_2["Mi Colección"]
        r_cliente_coleccion["Lista de Deseos<br/>/cliente/coleccion"]
        r_cliente_coleccion_calculadora["Calculadora de Metraje<br/>/cliente/coleccion/calculadora"]
    end
    r_cliente --> CLIENTE_2
    subgraph CLIENTE_3["Ayuda"]
        r_cliente_soporte_tickets["Mis Tickets<br/>/cliente/soporte/tickets"]
        r_cliente_soporte_nuevo["Reportar Problema<br/>/cliente/soporte/nuevo"]
    end
    r_cliente --> CLIENTE_3
    subgraph CLIENTE_4["Ajustes"]
        r_cliente_configuracion["Mi Perfil<br/>/cliente/configuracion"]
        r_cliente_configuracion_direcciones["Libreta de Direcciones<br/>/cliente/configuracion/direcciones"]
    end
    r_cliente --> CLIENTE_4
    r_cliente_perfil["Perfil (duplicado)<br/>/cliente/perfil · sin enlace"]
    r_cliente -.-> r_cliente_perfil
    classDef orphan stroke-dasharray: 5 5,fill:#fff,color:#555
    class r_cliente_perfil,r_cliente_seguimiento orphan
    style r_cliente fill:#E8F3EA,stroke:#2F7D45,stroke-width:2px
```

### 2.3. Panel del vendedor

```mermaid
flowchart LR
    r_vendedor["Resumen<br/>/vendedor"]
    r_vendedor_tienda["Mi Tienda (Perfil)<br/>/vendedor/mi-tienda"]
    r_vendedor_alertas["Alertas y Auditorías<br/>/vendedor/alertas"]
    r_vendedor --> r_vendedor_tienda
    r_vendedor --> r_vendedor_alertas
    subgraph VENDEDOR_1["Inventario y Bodega"]
        r_vendedor_productos["Mis Productos<br/>/vendedor/productos"]
        r_vendedor_bodega["Lotes, Rollos y Corte QR<br/>/vendedor/bodega"]
        r_vendedor_stock["Alertas de Stock<br/>/vendedor/stock"]
    end
    r_vendedor --> VENDEDOR_1
    subgraph VENDEDOR_2["Ventas y Logística"]
        r_vendedor_pedidos["Gestión y Seguimiento<br/>/vendedor/pedidos"]
    end
    r_vendedor --> VENDEDOR_2
    subgraph VENDEDOR_3["Soporte y Reclamos"]
        r_vendedor_reclamos["Reclamos de Clientes<br/>/vendedor/reclamos"]
        r_vend_soporte_nuevo["Reportar Novedad<br/>/cliente/soporte/nuevo"]
    end
    r_vendedor --> VENDEDOR_3
    r_vendedor_configuracion["Configuración<br/>/vendedor/configuracion"]
    r_vendedor --> r_vendedor_configuracion
    r_vendedor_corte["Mesa de corte<br/>/vendedor/corte · alias de /vendedor/bodega"]
    r_vendedor_bodega -.-> r_vendedor_corte
    classDef orphan stroke-dasharray: 5 5,fill:#fff,color:#555
    class r_vendedor_corte orphan
    style r_vendedor fill:#FBF1E3,stroke:#A8641A,stroke-width:2px
```

### 2.4. Panel del administrador

```mermaid
flowchart LR
    r_admin["Resumen<br/>/admin"]
    subgraph ADMIN_1["Usuarios"]
        r_admin_usuarios["Gestión de Usuarios<br/>/admin/usuarios"]
        r_admin_vendedores["Vendedores<br/>/admin/vendedores"]
        r_admin_clientes["Clientes<br/>/admin/clientes"]
    end
    r_admin --> ADMIN_1
    subgraph ADMIN_2["Catálogo"]
        r_admin_productos["Productos<br/>/admin/productos"]
        r_admin_carrusel["Carrusel<br/>/admin/carrusel"]
        r_admin_home["Página Inicio<br/>/admin/home"]
    end
    r_admin --> ADMIN_2
    subgraph ADMIN_3["Inventario (Auditoría Antifraude)"]
        r_admin_inventario_lotes["Auditoría de Lotes<br/>/admin/inventario/lotes"]
        r_admin_inventario_merma["Auditoría de Mermas<br/>/admin/inventario/merma"]
        r_admin_inventario_alertas["Notificar Stock Bajo<br/>/admin/inventario/alertas"]
        r_admin_inventario_historial["Historial de Movimientos<br/>/admin/inventario/historial"]
    end
    r_admin --> ADMIN_3
    subgraph ADMIN_4["Moderación"]
        r_admin_moderacion_aprobacion["Cola de Aprobación<br/>/admin/moderacion/aprobacion"]
        r_admin_moderacion_vendedores["Rendimiento<br/>/admin/moderacion/vendedores"]
    end
    r_admin --> ADMIN_4
    subgraph ADMIN_5["Analítica"]
        r_admin_analytics_mapa_ventas["Mapa de Ventas<br/>/admin/analytics/mapa-ventas"]
        r_admin_analytics_rotacion["Rotación de Inventario<br/>/admin/analytics/rotacion"]
        r_admin_analytics_devoluciones["Análisis de Devoluciones<br/>/admin/analytics/devoluciones"]
        r_admin_analytics_proyeccion["Proyección de Ingresos<br/>/admin/analytics/proyeccion"]
    end
    r_admin --> ADMIN_5
    subgraph ADMIN_6["Soporte"]
        r_admin_soporte_tickets["Gestión de Tickets<br/>/admin/soporte/tickets"]
        r_admin_soporte_cupones["Crear Cupones<br/>/admin/soporte/cupones"]
    end
    r_admin --> ADMIN_6
    r_admin_pedidos["Seguimiento y Auditoría<br/>/admin/pedidos"]
    r_admin --> r_admin_pedidos
    r_admin_facturas["Facturación<br/>/admin/facturas"]
    r_admin --> r_admin_facturas
    r_admin_reportes["Reportes<br/>/admin/reportes"]
    r_admin --> r_admin_reportes
    r_admin_configuracion["Configuración<br/>/admin/configuracion"]
    r_admin --> r_admin_configuracion
    r_admin_actividad["Actividad reciente<br/>/admin/actividad · sin enlace"]
    r_admin -.-> r_admin_actividad
    classDef orphan stroke-dasharray: 5 5,fill:#fff,color:#555
    class r_admin_actividad orphan
    style r_admin fill:#E8EEF9,stroke:#3B5BA9,stroke-width:2px
```

## 3. Inventario completo de las 64 rutas (`App.jsx`)

| # | Ruta | Pantalla | Componente | Acceso | Cómo se llega |
| :-: | :--- | :--- | :--- | :--- | :--- |
| 1 | `/` | Inicio | `Inicio` | Pública | Logo y menú superior |
| 2 | `/catalogo` | Catálogo | `Catalogo` | Pública | Menú superior y pie de página |
| 3 | `/retazos` | Retazos en liquidación | `Retazos` | Pública | Menú superior *Retazos*, sección «Retazos Exclusivos» del inicio |
| 4 | `/tiendas` | Tiendas Proveedoras | `DirectorioTiendas` | Pública | Menú superior *Tiendas*, tarjetas de tienda |
| 5 | `/tienda/:id` | Perfil Público de Tienda | `PerfilTiendaPublico` | Pública | Tarjeta de vendedor en `/tiendas` o `/producto/:id` |
| 6 | `/producto/:id` | Detalle de tela y comparador | `DetalleProducto` | Pública | Tarjeta de producto en Catálogo, Tienda o Inicio |
| 7 | `/carrito` | Carrito multi-vendedor | `Carrito` | Pública | Ícono del carrito en el encabezado |
| 8 | `/favoritos` | Favoritos | `Wishlist` | Pública | Ícono de favoritos (corazón) del encabezado |
| 9 | `/wishlist` | Favoritos (alias) | `Wishlist` | Pública | Ningún enlace (solo escribiendo la URL) |
| 10 | `/cliente/favoritos` | Favoritos (alias) | `Wishlist` | Pública | Ningún enlace (solo escribiendo la URL) |
| 11 | `/nosotros` | Nosotros | `About` | Pública | Menú superior y pie de página |
| 12 | `/contacto` | Contacto | `Contact` | Pública | Menú superior y pie de página |
| 13 | `/login` | Iniciar sesión | `IniciarSesion` | Pública | Botón Ingresar del encabezado; redirección de rutas protegidas |
| 14 | `/registro` | Registro | `Registro` | Pública | Enlace desde Iniciar sesión |
| 15 | `/reportar-fallo` | Reportar fallo | `BugReport` | Pública | Ningún enlace (solo escribiendo la URL) |
| 16 | `/checkout` | Datos de envío | `Pago` | **Solo `cliente` (`strict`)** | Botón «Continuar a Envío y Pago» del carrito |
| 17 | `/pago` | Pago (widget de Wompi; Mercado Pago, Nequi / Daviplata / Bre-B, ePayco, PSE y contraentrega quedan pendientes de confirmación) | `Payment` | **Solo `cliente` (`strict`)** | Botón «Continuar a Pasarela de Pago» en Datos de envío |
| 18 | `/confirmacion` | Confirmación del pedido | `ConfirmacionPedido` | **Solo `cliente` (`strict`)** | Automático tras un pago aprobado |
| 19 | `/cliente` | Mi Resumen | `PanelCliente` | `cliente` | Inicio de sesión como cliente; menú de usuario |
| 20 | `/cliente/perfil` | Perfil (duplicado) | `Perfil` | `cliente` | Ningún enlace (solo escribiendo la URL) |
| 21 | `/cliente/pedidos` | Historial de Pedidos | `ClientOrderHistory` | `cliente` | Menú lateral › Compras › Historial de Pedidos |
| 22 | `/cliente/pedidos/rastreo` | Rastrear Envío | `SeguimientoPedido` | `cliente`, `vendedor`, `admin` | Menú lateral › Compras › Rastrear Envío |
| 23 | `/cliente/seguimiento` | Rastreo de pedido (con `?id=`) | `SeguimientoPedido` | `cliente`, `vendedor`, `admin` | Enlace «ver seguimiento» en Reclamos del vendedor |
| 24 | `/cliente/coleccion` | Lista de Deseos | `Wishlist` | Pública / Cliente | Menú lateral › Mi Colección › Lista de Deseos |
| 25 | `/cliente/coleccion/calculadora` | Calculadora de Metraje | `ProjectCalculator` | `cliente`, `vendedor`, `admin` | Menú lateral › Mi Colección › Calculadora de Metraje |
| 26 | `/cliente/soporte/nuevo` | Reportar Problema | `NewReport` | `cliente`, `vendedor`, `admin` | Menú lateral › Ayuda › Reportar Problema |
| 27 | `/cliente/soporte/tickets` | Mis Tickets | `MyTickets` | `cliente`, `vendedor`, `admin` | Menú lateral › Ayuda › Mis Tickets |
| 28 | `/cliente/configuracion` | Mi Perfil | `Perfil` | `cliente` | Menú lateral › Ajustes › Mi Perfil |
| 29 | `/cliente/configuracion/direcciones` | Libreta de Direcciones | `AddressBook` | `cliente` | Menú lateral › Ajustes › Libreta de Direcciones |
| 30 | `/vendedor` | Resumen | `PanelVendedor` | `vendedor`, `admin` | Inicio de sesión como vendedor |
| 31 | `/vendedor/productos` | Mis Productos | `PanelVendedor` | `vendedor`, `admin` | Menú lateral › Inventario y Bodega › Mis Productos |
| 32 | `/vendedor/pedidos` | Gestión y Seguimiento de Pedidos | `PedidosVendedor` | `vendedor`, `admin` | Menú lateral › Ventas y Logística › Gestión y Seguimiento |
| 33 | `/vendedor/bodega` | Bodega, Rollos y Mesa de Corte | `BodegaCorteVendedor` | `vendedor`, `admin` | Menú lateral › Inventario y Bodega › Lotes, Rollos y Corte QR |
| 34 | `/vendedor/corte` | Bodega, Rollos y Mesa de Corte (alias) | `BodegaCorteVendedor` | `vendedor`, `admin` | Ningún enlace (solo escribiendo la URL) |
| 35 | `/vendedor/reclamos` | Reclamos y Garantías de Clientes | `ReclamosVendedor` | `vendedor`, `admin` | Menú lateral › Soporte y Reclamos › Reclamos de Clientes |
| 36 | `/vendedor/stock` | Alertas de Stock | `StockAlerts` | `vendedor`, `admin` | Menú lateral › Inventario y Bodega › Alertas de Stock |
| 37 | `/vendedor/mi-tienda` | Mi Tienda (Editor Social) | `MiTiendaVendedor` | `vendedor`, `admin` | Menú lateral › Mi Tienda (Perfil) |
| 38 | `/vendedor/alertas` | Alertas y Auditorías | `AlertasOportunidad` | `vendedor`, `admin` | Menú lateral › Alertas y Auditorías |
| 39 | `/vendedor/configuracion` | Configuración | `Perfil` | `vendedor`, `admin` | Menú lateral › Configuración |
| 40 | `/admin` | Resumen | `ResumenAdmin` | `admin` | Inicio de sesión como admin; menú de usuario |
| 41 | `/admin/pedidos` | Seguimiento Global de Pedidos y Auditoría | `SeguimientoPedidosAdmin` | `admin` | Menú lateral › Seguimiento y Auditoría |
| 42 | `/admin/usuarios` | Gestión de Usuarios | `GestionUsuarios` | `admin` | Menú lateral › Usuarios › Gestión de Usuarios |
| 43 | `/admin/vendedores` | Vendedores | `MetricasVendedor` | `admin` | Menú lateral › Usuarios › Vendedores |
| 44 | `/admin/clientes` | Clientes | `MetricasCliente` | `admin` | Menú lateral › Usuarios › Clientes |
| 45 | `/admin/productos` | Productos (Auditoría) | `ProductosAdmin` | `admin` | Menú lateral › Catálogo › Productos |
| 46 | `/admin/carrusel` | Carrusel | `GestionarCarrusel` | `admin` | Menú lateral › Catálogo › Carrusel |
| 47 | `/admin/home` | Página Inicio | `GestionarInicio` | `admin` | Menú lateral › Catálogo › Página Inicio |
| 48 | `/admin/facturas` | Facturación | `FacturasAdmin` | `admin` | Menú lateral › Facturación |
| 49 | `/admin/reportes` | Reportes | `ReportesAdmin` | `admin` | Menú lateral › Reportes |
| 50 | `/admin/actividad` | Actividad reciente | `ActividadAdmin` | `admin` | Ningún enlace (solo escribiendo la URL) |
| 51 | `/admin/inventario/lotes` | Auditoría de Lotes | `ControlLotes` | `admin` | Menú lateral › Inventario › Auditoría de Lotes |
| 52 | `/admin/inventario/merma` | Auditoría de Mermas | `CalculadoraMerma` | `admin` | Menú lateral › Inventario › Auditoría de Mermas |
| 53 | `/admin/inventario/alertas` | Notificar Stock Bajo | `ConfiguracionStock` | `admin` | Menú lateral › Inventario › Notificar Stock Bajo |
| 54 | `/admin/inventario/historial` | Historial de Movimientos | `HistorialMovimientos` | `admin` | Menú lateral › Inventario › Historial de Movimientos |
| 55 | `/admin/moderacion/aprobacion` | Cola de Aprobación | `ColaAprobacion` | `admin` | Menú lateral › Moderación › Cola de Aprobación |
| 56 | `/admin/moderacion/vendedores` | Rendimiento | `RendimientoVendedores` | `admin` | Menú lateral › Moderación › Rendimiento |
| 57 | `/admin/analytics/mapa-ventas` | Mapa de Ventas | `MapaVentas` | `admin` | Menú lateral › Analítica › Mapa de Ventas |
| 58 | `/admin/analytics/rotacion` | Rotación de Inventario | `RankingRotacion` | `admin` | Menú lateral › Analítica › Rotación de Inventario |
| 59 | `/admin/analytics/devoluciones` | Análisis de Devoluciones | `AnalisisDevoluciones` | `admin` | Menú lateral › Analítica › Análisis de Devoluciones |
| 60 | `/admin/analytics/proyeccion` | Proyección de Ingresos | `ProyeccionIngresos` | `admin` | Menú lateral › Analítica › Proyección de Ingresos |
| 61 | `/admin/soporte/tickets` | Gestión de Tickets | `GestionTickets` | `admin` | Menú lateral › Soporte › Gestión de Tickets |
| 62 | `/admin/soporte/cupones` | Crear Cupones | `CreacionCupones` | `admin` | Menú lateral › Soporte › Crear Cupones |
| 63 | `/admin/configuracion` | Configuración | `ConfiguracionSistema` | `admin` | Menú lateral › Configuración |
| 64 | `*` | Página 404 | `NoEncontrado` | Pública | Cualquier ruta inexistente |

## 4. Observaciones y Controles de Navegación

1. **Bloqueo estricto de compras para rol `cliente`:** `/checkout`, `/pago` y `/confirmacion` usan `<ProtectedRoute roles="cliente" strict={true}>`, impidiendo que visitantes anónimos, vendedores o administradores ejecuten pagos en plataforma.
2. **Separación antifraude en Inventario del Administrador:** las rutas `/admin/inventario/lotes`, `/admin/inventario/merma` y `/admin/inventario/alertas` operan como tableros de auditoría en modo solo lectura con botones reales para notificar stock bajo y enviar reportes de mermas a cada vendedor (`/vendedor/alertas`).
3. **Ecosistema Marketplace Público y Vendedor:** `/tiendas` (`DirectorioTiendas`), `/tienda/:id` (`PerfilTiendaPublico`), `/vendedor/mi-tienda` (`MiTiendaVendedor`) y `/vendedor/alertas` (`AlertasOportunidad`) integran el flujo social y de oportunidades VIP de extremo a extremo.
4. **Rutas sin enlace.** `/reportar-fallo`, `/cliente/perfil`, `/admin/actividad`, `/wishlist`, `/cliente/favoritos` y `/vendedor/corte` existen en `App.jsx` pero ningún menú, botón ni enlace lleva a ellas. Hay que enlazarlas o eliminarlas.
5. **Pantallas duplicadas.** `/cliente/perfil` y `/cliente/configuracion` cargan el mismo componente `Perfil`; `/vendedor` y `/vendedor/productos` cargan el mismo `PanelVendedor`; `/favoritos`, `/wishlist`, `/cliente/favoritos` y `/cliente/coleccion` cargan el mismo `Wishlist`.
6. **Nombres cruzados en el pago.** `/checkout` usa el archivo `Pago.jsx` (datos de envío) y `/pago` usa `payment/Payment.jsx` (medios de pago). Conviene renombrar los archivos para que coincidan con la ruta.
7. **Un solo pedido por compra.** Aunque el carrito puede tener telas de varias tiendas, `/confirmacion` muestra un solo pedido: el checkout (`POST /api/pagos/intencion`) no divide la compra por vendedor (ver documento 14, defectos abiertos).


---

## Anexo de Navegación Segura: Verificación de Vigencia de Token y Activos Estáticos

1. **Guardia de Navegación con Vigencia Temporal (`ProtectedRoute.jsx`):**
   - Antes de renderizar cualquier ruta privada (`/cliente/*`, `/vendedor/*`, `/admin/*` o `/checkout`), el guardia verifica no solo la presencia del objeto `usuario`, sino también que `sesionVigente(usuario)` sea verdadera. Si el token caducó, redirige limpiamente a `/login`.
2. **Resolución Limpia de Imágenes en `/uploads/*`:**
   - Tanto el manejador de archivos estáticos del backend (`ManejadorArchivosEstaticos`) como el middleware del servidor de desarrollo Vite (`vite.config.js`) devuelven estrictamente `HTTP 404` cuando un recurso bajo `/uploads/` no existe en disco, permitiendo que los componentes visuales (`Imagen Seguras` / `onError`) activen de inmediato la fotografía textil de respaldo sin pantallas rotas.
