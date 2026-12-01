# Arquitectura del Frontend y Gestion de Roles de Usuario
**Proyecto:** Plataforma Distribuida de Comercializacion y Control Logistico Textil (D&D Textil)  
**Programa de Formacion:** Tecnologo en Analisis y Desarrollo de Software (ADSO) - SENA  
**Tecnologias:** React 18, Vite 5, TailwindCSS 3, Context API, React Router DOM v6  
**Version:** 2.0.0 - Documentacion Tecnica Oficial  

---

## 1. Arquitectura de la Interfaz de Usuario (Frontend)

El frontend de **D&D Textil** esta estructurado como una aplicacion de pagina unica (**Single Page Application - SPA**) utilizando **React 18** y el empaquetador de alto desempeno **Vite 5**. La arquitectura delega el renderizado al navegador del cliente mediante el DOM virtual, eliminando las recargas de pagina tradicionales y proporcionando transiciones fluidas de 60 cuadros por segundo.

### 1.1. Stack Tecnologico Principal
- **React 18.3.1:** Biblioteca base que implementa el paradigma funcional y de componentes declarativos. Aprovecha tecnicas de actualizacion granular del arbol de componentes (*reconciliation*) para actualizar unicamente los nodos que sufren cambios de estado.
- **Vite 5.4.11:** Empaquetador modular que utiliza modulos ECMAScript nativos (ESM) en desarrollo, acelerando el arranque en caliente (*Hot Module Replacement - HMR*) en menos de 100 milisegundos.
- **TailwindCSS 3.4.1:** Motor de estilos atomicos basado en utilidades de generacion Just-In-Time (JIT). Facilita el diseno consistente de interfaces bajo la estetica *Glassmorphism* (fondos translucidos, bordes tenues y desenfoques `backdrop-blur`).
- **Context API de React:** Sistema nativo de propagacion de estado global para sesiones de usuario (`ContextoAutenticacion`), compras multi-vendedor (`ContextoCarrito`), catalogo (`ContextoProducto`) y KPIs reales (`ContextoMetricas`).
- **React Router DOM 6.22.0:** Sistema de enrutamiento del lado del cliente con proteccion condicional de rutas segun el rol del usuario autenticado.

### 1.2. Vista Previa de la Interfaz Principal (Landing Page)

![D&D Textil - Vista Principal](../images/tienda-preview.png)

---

## 2. Estructura de Directorios del Frontend (`tienda digital de telas/src/`)

El codigo fuente del frontend se organiza de forma modular para garantizar alta cohesión y bajo acoplamiento:

```text
tienda digital de telas/src/
 |
 +-- componentes/             # Componentes visuales y layouts reutilizables (Glassmorphism 60-30-10)
 |    +-- common/             # BotonWhatsAppFlotante, LogoutLoader, ModalSSOCorreo
 |    +-- dashboard/          # BarChart, ErpAreaChart, ErpMetricCard, MetricCard, NotificationFeed, CommandPalette
 |    +-- layouts/            # LayoutPanel (sidebar y cabecera unificada de paneles)
 |    +-- Encabezado.jsx      # Barra de navegación con detector de sesión, tiendas y carrito
 |    +-- PieDePagina.jsx     # Pie de página institucional y enlaces legales
 |    +-- TarjetaProducto.jsx # Tarjeta optimizada con distintivos VIP, Más Vendido, Descuento y Tienda
 |    +-- PerfilTiendaFacebook.jsx # Vista social reutilizable de tienda (portada, avatar, bio, reseñas)
 |    +-- ProtectedRoute.jsx  # Guardia RBAC con modo estricto (`strict={true}`) para rol cliente
 |    +-- ProductGrid.jsx     # Grilla paginada e incremental sin lag con filtros normalizados NFD
 |    +-- Toast.jsx           # Notificaciones flotantes de éxito y error
 |
 +-- contextos/               # Proveedores de estado global reactivo
 |    +-- ContextoAutenticacion.jsx # Token HMAC-SHA256, perfil y vigencia en sesión
 |    +-- ContextoCarrito.jsx       # Sincronización multi-vendedor, subtotales y cupones
 |    +-- ContextoProducto.jsx      # Catálogo, tiendas reales, caché y filtros
 |    +-- ContextoMetricas.jsx      # KPIs reales de ventas, comisiones, rotación y mermas
 |    +-- ContextoNotificacion.jsx  # Alertas y notificaciones del navegador
 |
 +-- datos/                   # Definición de enlaces laterales por rol
 |    +-- enlacesCliente.js   # Navegación de panel cliente
 |    +-- enlacesVendedor.js  # Navegación de vendedor (/vendedor/mi-tienda, /vendedor/alertas, etc.)
 |    +-- enlacesAdmin.js     # Navegación admin (Auditoría Lotes/Mermas, Notificar Stock Bajo, etc.)
 |
 +-- paginas/                 # 64 rutas organizadas por rol y módulo (`App.jsx`)
 |    +-- Inicio.jsx, Catalogo.jsx, DetalleProducto.jsx, Carrito.jsx, Pago.jsx, ConfirmacionPedido.jsx
 |    +-- DirectorioTiendas.jsx, PerfilTiendaPublico.jsx # Vitrina multi-vendedor `/tiendas` y `/tienda/:id`
 |    +-- Retazos.jsx           # Catálogo de retazos en liquidación `/retazos`
 |    +-- About.jsx, Contact.jsx, IniciarSesion.jsx, Registro.jsx, BugReport.jsx
 |    +-- payment/            # Pasarela multi-método Wompi, PSE, Nequi, Tarjeta 3D, QR Textil
 |    +-- cliente/            # PanelCliente, HistorialPedidos, SeguimientoPedido, ProjectCalculator, Wishlist, Perfil, AddressBook, Soporte
 |    +-- vendedor/           # PanelVendedor, MiTiendaVendedor, AlertasOportunidad, PedidosVendedor, StockAlerts
 |    +-- admin/              # ResumenAdmin, ProductosAdmin, MetricasVendedor, ControlLotes, CalculadoraMerma, ConfiguracionStock, ColaAprobacion, Analiticas/*
 |
 +-- servicios/               # Integraciones externas (servicioWompi.js, servicioOAuth.js)
 +-- utilidades/              # Interceptor JWT, animaciones, inventario, métricas, sesiones y formateadores COP/metros
```

---

## 3. Matriz de Roles y Permisos de Navegacion (RBAC)

La plataforma cuenta con cuatro roles de usuario claramente diferenciados, con permisos explicitos sobre las rutas y vistas del sistema:

| Rol de Usuario | Prefijo de Ruta | Vistas y Capacidades Autorizadas | Restricciones de Seguridad |
| :--- | :--- | :--- | :--- |
| **Visitante** | `/`, `/catalogo`, `/tiendas`, `/tienda/:id`, `/producto/:id`, `/carrito` | Catálogo, directorio y perfiles de tiendas, comparador, favoritos y carrito. | No puede pagar ni publicar reseñas de tiendas: el checkout lo envía a `/login`. |
| **Cliente** | `/cliente/*` | Único rol que compra (`/checkout`, `/pago`, `/confirmacion`); pedidos propios, factura PDF, rastreo (`/cliente/pedidos/rastreo`), calculadora de metraje, lista de deseos, tickets y reseñas de telas y tiendas. | Bloqueado para ver pedidos ajenos y para entrar a los paneles de gestión. |
| **Vendedor** | `/vendedor/*` | Perfil público de su tienda (`/vendedor/mi-tienda`), publicación de telas con precio, descuento y stock propios, alertas VIP y de auditoría (`/vendedor/alertas`), pedidos de su tienda y alertas de stock. | Solo opera sobre recursos con su `vendedor_id`. No puede comprar. |
| **Administrador** | `/admin/*` (y las pantallas `/vendedor/*`) | Usuarios y roles, comisión por vendedor, moderación (`changes_requested` llega a `/vendedor/alertas`), auditoría de lotes y mermas en solo lectura, avisos de stock bajo y reportes de mermas, umbrales, cupones, contenido, analítica y configuración. | La API le responde `403` al cambiar precios, stock, lotes, rollos o mermas de un vendedor, y no puede comprar. |

---

## 4. Mapa de Navegacion del Ecosistema

A continuación se presenta el **Diagrama del Mapa de Navegación del Frontend**, ilustrando la segmentación entre las rutas públicas de libre acceso, el filtro de protección RBAC (`ProtectedRoute`) y los tableros de control especializados para cada rol:

```mermaid
flowchart TD
    classDef publicStyle fill:#1e293b,stroke:#475569,stroke-width:2px,color:#ffffff,font-family:sans-serif;
    classDef authStyle fill:#0284c7,stroke:#0369a1,stroke-width:2px,color:#ffffff,font-family:sans-serif;
    classDef clientStyle fill:#059669,stroke:#047857,stroke-width:2px,color:#ffffff,font-family:sans-serif;
    classDef sellerStyle fill:#d97706,stroke:#b45309,stroke-width:2px,color:#ffffff,font-family:sans-serif;
    classDef operStyle fill:#7c3aed,stroke:#6d28d9,stroke-width:2px,color:#ffffff,font-family:sans-serif;
    classDef adminStyle fill:#dc2626,stroke:#b91c1c,stroke-width:2px,color:#ffffff,font-family:sans-serif;

    subgraph ZonaPublica ["Zona Pública (Acceso Libre)"]
        direction TB
        Home["Inicio (/)<br/>Carrusel, Catálogo Destacado"]:::publicStyle
        Catalogo["Catálogo (/catalogo)<br/>Filtros por fibra, ancho y precio"]:::publicStyle
        Detalle["Ficha Técnica (/producto/:id)<br/>Simulador de metros y fotos"]:::publicStyle
        Carrito["Carrito (/carrito)<br/>Cupones y subtotales"]:::publicStyle
        Checkout["Checkout (/checkout)<br/>Datos de envío y Pasarela Wompi"]:::publicStyle
        Login["Autenticación (/login, /registro)<br/>OAuth y credenciales directas"]:::publicStyle
        Institucional["Institucional (/nosotros, /contacto, /tiendas)"]:::publicStyle

        Home --> Catalogo --> Detalle --> Carrito --> Checkout
        Home --> Institucional
        Home --> Login
    end

    subgraph GuardiaSeguridad ["Middleware de Seguridad"]
        ProtectedRoute["ProtectedRoute (React Router DOM)<br/>• Valida Token HMAC-SHA256 en ContextoAutenticacion<br/>• Verifica Rol RBAC y modo strict cliente"]:::authStyle
    end

    subgraph ZonaProtegida ["Zona Protegida (Paneles por Rol)"]
        direction TB

        subgraph PanelCliente ["Rol: Cliente / Confeccionista (/cliente/*)"]
            Cli1["Historial de Pedidos"]:::clientStyle
            Cli2["Rastreo de Envío"]:::clientStyle
            Cli3["Calculadora de Metraje"]:::clientStyle
            Cli4["Tickets de Soporte"]:::clientStyle
        end

        subgraph PanelVendedor ["Rol: Vendedor (/vendedor/*)"]
            Ven1["Métricas Comerciales"]:::sellerStyle
            Ven2["Publicación de Telas"]:::sellerStyle
            Ven3["Alertas Stock Crítico (< 5m)"]:::sellerStyle
        end

        subgraph PanelTiendaMarketplace ["Vistas Públicas Marketplace (/tiendas, /tienda/:id)"]
            TiendaDir["/tiendas (DirectorioTiendas)<br/>/tienda/:id (PerfilTiendaPublico)"]:::clientStyle
        end

        subgraph PanelAdmin ["Rol: Administrador (/admin/*)"]
            Adm1["Tablero ERP Comisiones (10 %)"]:::adminStyle
            Adm2["Gestión y Suspensión Usuarios"]:::adminStyle
            Adm3["Auditoría Lotes y Mermas (Solo Lectura)"]:::adminStyle
            Adm4["Alertas Reales y Cupones"]:::adminStyle
        end
    end

    Login -->|Sesión Iniciada| ProtectedRoute
    ProtectedRoute -->|"rol === 'cliente'"| PanelCliente
    ProtectedRoute -->|"rol === 'vendedor'"| PanelVendedor
    Publico -->|"Explora vitrinas y perfiles"| PanelTiendaMarketplace
    ProtectedRoute -->|"rol === 'admin'"| PanelAdmin
```

---

### 4.1. Vistas Publicas y Compra Segura (RBAC Estricto)
- **Inicio (`/`):** Exposicion del catalogo destacado, colecciones de temporada, slider y banner global configurable.
- **Tiendas Proveedoras (`/tiendas`) y Perfil Público (`/tienda/:id`):** Directorio real de los 4 proveedores textiles y vitrina tipo red social con portada, avatar, biografía, ciudad, políticas y reseñas verificadas (`perfiles_vendedor`, `resenas_vendedor`).
- **Catalogo de Telas (`/catalogo`):** Scroll paginado optimizado sin lag, exclusividad VIP desbloqueada para clientes recurrentes, filtros por categoría/precio y distintivos de teoría del color 60-30-10.
- **Detalle de Producto (`/producto/:id`):** Fotografía de alta resolución, ancho util, gramaje, cuidados textiles, calificación del vendedor, comparativa competitiva multi-vendedor (`GET /api/productos/{id}/competencia`) y selector de metraje.
- **Carrito Multi-Vendedor (`/carrito`):** Agrupación de telas de distintas tiendas proveedoras, subtotales y aplicación de cupones.
- **Retazos (`/retazos`):** Sobrantes de rollo de menos de 1 m con precio cerrado (40 % de descuento por defecto), búsqueda por tela o código y botón para agregarlos al carrito. El inicio muestra una sección «Retazos Exclusivos» (`SeccionRetazosInicio`). Lee `GET /api/retazos`; si no hay retazos en la base muestra datos de demostración.
- **Proceso de Pago (`/checkout`, `/pago`, `/confirmacion`):** Protegido estrictamente con `<ProtectedRoute roles="cliente" strict={true}>`. Usa `POST /api/pagos/intencion`, que hoy crea un solo pedido aunque el carrito tenga telas de varias tiendas (la división con comisión de `PedidoDAO` no se usa; ver el documento 14, BUG-MKT-02).
- **Sobre Nosotros (`/nosotros`) y Contacto (`/contacto`):** Páginas institucionales y formulario de soporte/contacto conectado al backend.
- **Acceso (`/login` y `/registro`):** Formularios validados con cuentas reales y soporte OAuth con Google/Microsoft.

### 4.2. Vistas Protegidas por Rol (64 Rutas Totales en `App.jsx`)
- **Cliente (`/cliente/*`):** Panel personal con historial de pedidos, descarga de facturas electrónicas en PDF (`/cliente/pedidos`), rastreo con los hitos del envío (`/cliente/pedidos/rastreo` y `/cliente/seguimiento?id=`), libreta de direcciones y calculadora textil (`/cliente/coleccion/calculadora`).
- **Vendedor (`/vendedor/*`):** Publicación de telas, precios propios, editor visual tipo red social (`/vendedor/mi-tienda`), bandeja real de alertas VIP/auditoría/mermas (`/vendedor/alertas`), gestión de stock (`/vendedor/stock`), bodega con lotes de tintorería, rollos físicos, mesa de corte con etiqueta QR y registro de mermas (`/vendedor/bodega`, alias `/vendedor/corte`), gestión y seguimiento de pedidos con guía, transportadora y bitácora (`/vendedor/pedidos`) y reclamos de clientes (`/vendedor/reclamos`).
- **Administrador (`/admin/*`):** Seguimiento global de pedidos con comisión y eventos de auditoría (`/admin/pedidos`), moderación (`changes_requested` hacia `/vendedor/alertas`), auditoría antifraude en modo solo lectura sobre precios/lotes/mermas (`HTTP 403` ante mutación), envío de notificaciones reales de stock/mermas y analítica financiera alimentada 100 % desde PostgreSQL.

### 4.3. Teoría del Color (60-30-10), Glassmorphism y Política Cero Hardcoding
1. **Psicología del Color 60-30-10:** 60 % fondos neutros suaves (`slate-50` / `slate-950` con glassmorphism constante), 30 % textos y superficies estructurales (`slate-800` / blanco translúcido con alto contraste WCAG AA) y 10 % acentos funcionales psicológicos (naranja cálido en CTAs de conversión, esmeralda en verificaciones y disponibilidad, ámbar en exclusividad VIP y alertas preventivas, rojo reservado para críticos).
> **Estado actual (30/11/2026):** la base de datos inicial guarda en `system_config` primario `#D97706` (ámbar), secundario `#1E3A8A` (azul) y acento `#0F172A`, y `ContextoMetricas` los aplica sobre la escala de `tailwind.config.js`. Ya no se ve violeta, pero no son exactamente los colores del manual de identidad (naranja `#F97316`, pizarra `#0F172A`, naranja oscuro `#EA580C`). Ver la sección 06 del documento 17.

2. **Eliminación Total de Datos Hardcodeados:** Todas las analíticas administrativas, comisiones, inventarios, calificaciones y alertas del frontend consumen directamente los endpoints REST respaldados por PostgreSQL.
- **Administrador (`/admin/*`):** Panel integral de supervisión, auditoría de usuarios, aprobación de lotes textiles y configuración global.

---

## 5. Motor y Formulas de la Calculadora de Metraje Inteligente

Ubicada en `/cliente/coleccion/calculadora` (`ProjectCalculator.jsx`), la **Calculadora de Metraje** estima los metros de tela para seis proyectos. Las medidas se escriben en centímetros; $A$ es el ancho de la tela en metros (1,10 / 1,40 / 1,50 / 2,80 / 3,00) y $\lceil x \rceil$ redondea hacia arriba el número de paños. El margen de seguridad depende del proyecto:

### Formulas Matematicas Implementadas:

| Proyecto | Fórmula (resultado en metros) | Margen |
| :--- | :--- | :---: |
| Falda Circular | $r = \frac{\text{cintura}}{2\pi} + \text{largo}$; $D = 2r$; $\lceil D / 100A \rceil \times D/100 \times 1.10$ | 10 % |
| Falda Recta | $\lceil (\text{cadera} + 10)/100A \rceil \times \text{largo}/100 \times 1.15$ | 15 % |
| Cortinas | $\lceil (\text{ancho ventana}/100 \times f)/A \rceil \times (\text{alto} + 30)/100$, con fruncido $f$ = 1,5 / 2 / 3 | 30 cm de dobladillo, sin % |
| Mantel | $(\text{largo} + 2\,\text{caída})/100 \times \lceil (\text{ancho} + 2\,\text{caída})/100A \rceil \times 1.10$ | 10 % |
| Cojines | filas $= \lceil 2n / \lfloor A / ((\text{lado}+3)/100) \rfloor \rceil$; filas $\times (\text{lado}+3)/100 \times 1.10$ | 10 % |
| Vestido Sencillo | $\lceil (\text{busto} + 20)/100A \rceil \times \text{largo}/100 \times 1.25$ | 25 % |

Si se escribe el precio por metro (opcional), la pantalla también estima el costo.

---

## 6. Arquitectura del Cliente Movil (Android con Capacitor)

La carpeta `tienda digital de telas/android/` es un proyecto **Capacitor** (`capacitor.config.json`: `appId` `com.tiendatextil.app`, `appName` `D&DTextil`, `webDir` `dist`). No hay una app nativa aparte ni código Kotlin: `MainActivity.java` solo arranca el `BridgeActivity` de Capacitor, que muestra en un WebView la misma SPA compilada con `npm run build`.

Para generar el APK: `npm run build`, `npx cap sync android` y abrir la carpeta `android/` en Android Studio.

---

## Anexo de Arquitectura Frontend: Gestión Reactiva de Vigencia de Sesión y Aislamiento de Estado

En la capa cliente (`tienda digital de telas/src`), la seguridad y privacidad entre sesiones en un mismo navegador se refuerzan mediante tres mecanismos coordinados:

1. **Utilidad de Vigencia de Token (`src/utilidades/sesion.js`):**
   - Decodifica de forma segura la sección de carga Base64URL del token firmado para extraer la marca de expiración (`exp`) en milisegundos (`expiracionDeToken`, `tokenVigente`, `sesionVigente`).
2. **Cierre Automático por Expiración (`ContextoAutenticacion.jsx`):**
   - Al hidratar el usuario desde `localStorage` y durante la sesión activa, un temporizador reactivo (`setTimeout`) programa el cierre automático de sesión en el instante en que vence el token. El interceptor `utilidades/interceptorSesion.js` agrega la cabecera `Authorization: Bearer <token>` a todas las peticiones hacia la API propia.
3. **Limpieza de Métricas entre Sesiones (`ContextoMetricas.jsx`):**
   - Cuando el usuario cierra sesión o cambia de cuenta, el contexto limpia de inmediato los arreglos de pedidos en memoria para evitar que datos de una sesión previa sean visibles por otro usuario en el mismo equipo.

### Centro de Notificaciones del Panel

Las notificaciones del panel del administrador se leen con `GET /api/metricas/notificaciones` (tabla `notificaciones_sistema_erp`, sin validación de rol). No existe un endpoint para crear notificaciones o marcarlas como leídas en el backend. Las alertas de cada vendedor se manejan aparte con `GET/PUT /api/vendedor/alertas` (tabla `alertas_vendedor`).
