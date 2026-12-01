# Diagrama de clases — D&D Textil

> Generado desde el backend compilado (`javap` sobre `tienda digital de telas/backend-java/servidor-api/src`), así que los atributos y métodos son exactamente los del código. Se presentan dos vistas: el **modelo de dominio** (las clases de datos) y la **arquitectura por capas** (quién llama a quién).

## 1. Modelo de dominio

![Modelo de dominio](diagramas/clases_dominio.png)

El paquete `dominio.modelos` tiene 22 clases (21 clases de datos y el record `TransaccionWompi`). Las tres del marketplace son `PerfilVendedor` (perfil público de la tienda), `ResenaVendedor` (calificación de un cliente a una tienda) y `AlertaVendedor` (sugerencias y avisos de auditoría para el vendedor); además `Producto`, `Pedido`, `LoteInventario` y `EventoMerma` ganaron los campos de tienda, comisión y vendedor. Son clases de datos: atributos privados, constructor vacío, getters y setters. La única con comportamiento propio es `Pedido.agregarIdProducto(int)`. Las relaciones no se modelan con referencias entre objetos sino con atributos `id`, igual que las llaves foráneas de la base de datos (ver `08-modelo-entidad-relacion.md`).

```mermaid
classDiagram
    direction LR
    class Usuario {
        -int id
        -String nombre
        -String correo
        -String telefono
        -String rol
        -boolean activo
        -boolean suspendido
        -String motivoSuspension
        -Double porcentajeComision
        -String fechaRegistro
        -String ultimoAcceso
        -String estado
    }
    class Producto {
        -String id
        -String nombre
        -String categoria
        -double precio
        -int idVendedor
        -String nombreVendedor
        -String descripcion
        -String material
        -String ancho
        -String peso
        -String cuidado
        -double existencias
        -boolean destacado
        -boolean activo
        -String estadoModeracion
        -String motivoRechazo
        -boolean esNuevaColeccion
        -boolean esExclusivo
        -boolean esOferta
        -double porcentajeDescuento
        -double metrosVendidos
        -double calificacionPromedio
        -int totalResenas
        -String nombreTienda
        -String avatarTienda
        -double calificacionVendedor
        -int totalResenasVendedor
        -boolean esMasVendido
        -String fechaCreacion
        -List~String~ imagenes
    }
    class Resena {
        -int id
        -int idProducto
        -int idUsuario
        -String nombreUsuario
        -int calificacion
        -String comentario
        -String fechaCreacion
    }
    class ItemCarrito {
        -int id
        -int idUsuario
        -int idProducto
        -double cantidad
        -String fechaAgregado
        -String fechaModificacion
        -String nombreProducto
        -double precioProducto
        -String imagenProducto
    }
    class Pedido {
        -int id
        -int idCliente
        -int idVendedor
        -String nombreCliente
        -String correoCliente
        -String telefonoCliente
        -double total
        -double subtotal
        -double costoEnvio
        -double impuestos
        -double descuento
        -String codigoCupon
        -String estado
        -String metodoPago
        -String estadoPago
        -String direccionEnvio
        -String ciudadEnvio
        -String departamentoEnvio
        -String numeroGuia
        -String grupoCheckout
        -double porcentajeComision
        -double montoComisionAdmin
        -double gananciaNetaVendedor
        -String nombreTienda
        -String notas
        -String fecha
        -int cantidadArticulos
        -double totalMeters
        -List~Integer~ idsProductos
        -List~String~ productNames
        -List~Map~String, Object~~ lineItems
    }
    class Cupon {
        -int id
        -String codigo
        -String tipoDescuento
        -double valorDescuento
        -String fechaExpiracion
        -boolean activo
        -int conteoUso
        -Reglas reglas
    }
    class LoteInventario {
        -String id
        -Integer idProducto
        -String numeroLote
        -String tipoTela
        -String proveedor
        -double metrosIniciales
        -double metrosActuales
        -Double costoPorMetro
        -String estado
        -String notas
        -String fechaCreacion
        -String ultimaActualizacion
        -Integer idVendedor
        -String nombreVendedor
        -String nombreTienda
        -String correoVendedor
        -String nombreProducto
    }
    class EventoMerma {
        -int id
        -Integer idProducto
        -String idLote
        -double metros
        -String motivo
        -String descripcion
        -Double impactoCosto
        -String responsable
        -String fechaEvento
        -String fechaCreacion
        -int idUsuario
        -Integer idVendedor
        -String nombreVendedor
        -String nombreTienda
        -String correoVendedor
        -String nombreProducto
    }
    class UmbralStock {
        -int id
        -String tipoTela
        -double metrosMinimos
        -boolean alertaHabilitada
    }
    class RolloTextil {
        -int id
        -int productoId
        -String nombreProducto
        -String codigoRollo
        -double metrajeInicial
        -double metrajeRemanente
        -String loteTintoreria
        -String estado
        -String ubicacionBodega
    }
    class Retazo {
        -int id
        -String codigoRetazo
        -int productoId
        -Integer rolloId
        -double largoMetros
        -double anchoMetros
        -double precioOriginal
        -double precioLiquidacion
        -double porcentajeDescuento
        -String estado
        -String loteTintoreria
        -Integer pedidoId
    }
    class TicketSoporte {
        -int id
        -Integer idCliente
        -String nombreCliente
        -String correoCliente
        -Integer idPedido
        -String asunto
        -String descripcion
        -String mensaje
        -String prioridad
        -String estado
        -String categoria
        -Integer asignadoA
        -String fechaCreacion
        -String fechaModificacion
        -String fechaResolucion
    }
    class ReporteError {
        -int id
        -Integer idVendedor
        -String nombreVendedor
        -String usuario
        -String correo
        -Integer idProducto
        -String nombreProducto
        -String area
        -String titulo
        -String descripcion
        -String pasos
        -String estado
        -String prioridad
        -String severidad
        -Integer asignadoA
        -String fechaReporte
        -String fecha
        -String createdAt
        -String fechaResolucion
    }
    class ActividadReciente {
        -int id
        -String tipo
        -int idUsuario
        -String nombreUsuario
        -String accion
        -Double monto
        -String fechaCreacion
        -String icono
    }
    class SeccionInicio {
        -String clave
        -String titulo
        -String subtitulo
        -boolean activa
        -int orden
    }
    class DiapositivaCarrusel {
        -int id
        -String titulo
        -String subtitulo
        -String imagen
        -String textoBoton
        -String claveSeccion
        -boolean activo
        -int orden
    }
    class BannerGlobal {
        -int id
        -boolean habilitado
        -String mensaje
        -String tipoBanner
        -String fechaActualizacion
    }
    class VentaDiaria {
        -int id
        -String fechaVenta
        -double totalVentas
        -int totalPedidos
        -String fechaCreacion
    }
    class VentaRegion {
        -int id
        -String departamento
        -double ventas
        -int pedidos
        -double porcentaje
        -String capital
    }
    class TransaccionWompi {
        <<record>>
        -String id
        -String referencia
        -String estado
        -long montoCentavos
        -String moneda
        -String metodoPago
    }
    class CuponReglas {
        -Double compraMinima
        -Integer usosMaximos
        -boolean soloPrimeraCompra
    }
    class PerfilVendedor {
        -int idVendedor
        -String nombreVendedor
        -String correo
        -String telefono
        -String nombreTienda
        -String slugTienda
        -String descripcionBio
        -String urlAvatar
        -String urlPortada
        -String ciudad
        -String pais
        -String especialidad
        -boolean verificado
        -String politicaEnvio
        -double calificacionPromedio
        -int totalResenas
        -double totalVentasMetros
        -int productosActivos
        -double tasaComision
        -String actualizadoEn
    }
    class ResenaVendedor {
        -int id
        -int idVendedor
        -int idUsuario
        -String nombreUsuario
        -Integer idPedido
        -int calificacion
        -String comentario
        -String fechaCreacion
    }
    class AlertaVendedor {
        -int id
        -int idVendedor
        -Integer idProducto
        -String nombreProducto
        -String tipoAlerta
        -String titulo
        -String mensaje
        -String sugerenciaAccion
        -double descuentoSugerido
        -boolean leida
        -boolean aplicada
        -String fechaCreacion
    }
    Cupon *-- "1" CuponReglas : reglas
    PerfilVendedor "0..1" --> "1" Usuario : vendedor
    ResenaVendedor "0..*" --> "1" Usuario : tienda calificada
    ResenaVendedor "0..*" --> "1" Usuario : autor
    ResenaVendedor "0..*" --> "0..1" Pedido : pedido
    AlertaVendedor "0..*" --> "1" Usuario : vendedor
    AlertaVendedor "0..*" --> "0..1" Producto : producto
    LoteInventario "0..*" --> "0..1" Usuario : vendedor
    EventoMerma "0..*" --> "0..1" Usuario : vendedor
    Producto "0..*" --> "0..1" Usuario : vendedor
    Resena "0..*" --> "1" Producto : califica
    Resena "0..*" --> "1" Usuario : autor
    ItemCarrito "0..*" --> "1" Usuario : dueño
    ItemCarrito "0..*" --> "1" Producto : producto
    Pedido "0..*" --> "0..1" Usuario : cliente
    Pedido "0..*" --> "1..*" Producto : productos
    LoteInventario "0..*" --> "0..1" Producto : producto
    EventoMerma "0..*" --> "0..1" Producto : producto
    ReporteError "0..*" --> "0..1" Producto : producto
    TransaccionWompi "0..*" ..> "1" Pedido : referencia
    EventoMerma "0..*" --> "0..1" LoteInventario : lote
    RolloTextil "0..*" --> "1" Producto : producto
    Retazo "0..*" --> "1" Producto : producto
    Retazo "0..*" --> "0..1" RolloTextil : sobrante de
    TicketSoporte "0..*" --> "0..1" Usuario : cliente
    TicketSoporte "0..*" --> "0..1" Pedido : pedido
    ReporteError "0..*" --> "0..1" Usuario : vendedor
    ActividadReciente "0..*" --> "0..1" Usuario : usuario
    DiapositivaCarrusel "0..*" --> "0..1" SeccionInicio : sección
```

## 2. Arquitectura por capas

![Arquitectura por capas](diagramas/clases_capas.png)

| Capa (paquete) | Responsabilidad | Clases |
| :--- | :--- | :--- |
| `infraestructura.api` | Recibe las peticiones HTTP, aplica CORS, límite de 1200 peticiones/min por IP y registro en JSON (`ManejadorBase`), y delega en el manejador de cada ruta. | `ServidorApi`, `ManejadorBase` y 18 manejadores (incluido `ManejadorRetazos`) |
| `aplicacion.servicios` | Reglas de negocio que no son simple lectura/escritura. | 8 servicios; los del diagrama son `ServicioAutenticacion`, `ServicioFactura`, `ServicioCorteTextil` y `ServicioExclusividadVIP` (además `ServicioCriptoWompi`, `ServicioEtiquetasBodega`, `ServicioNotificacionesEmail` y `VerificadorIdentidadSSO`) |
| `dominio` | Modelos, la interfaz `RepositorioUsuario` y `ExcepcionDominio`. | 23 modelos (incluido `Retazo`), 1 interfaz, 1 excepción |
| `infraestructura.persistencia.jdbc` | Acceso a PostgreSQL con JDBC y SQL escrito a mano. | 13 DAO (incluido `RetazoDAO`), `JdbcRepositorioUsuarioImpl` y los migradores `MigradorEsquemaPagos` y `MigradorEsquemaMarketplace` |
| `infraestructura.configuracion` | Abre las conexiones con los datos de `DB_URL`, `DB_USER` y `DB_PASSWORD`. | `Conexion` |

### 2.1. Manejadores, rutas y tablas

| Manejador | Rutas (también existen en inglés) | Usa | Tablas que toca |
| :--- | :--- | :--- | :--- |
| `ManejadorArchivosEstaticos` | `/uploads` | — | — |
| `ManejadorAutenticacion` | `/api/iniciar-sesion`, `/api/registro` | `ServicioAutenticacion` | `usuarios` |
| `ManejadorCarrito` | `/api/carrito` | `CarritoDAO` | `imagenes_producto`, `items_carrito`, `productos` |
| `ManejadorCarrusel` | `/api/carrusel` | `CarruselDAO` | `diapositivas_carrusel` |
| `ManejadorConfiguracion` | `/api/configuracion` | `ConfiguracionDAO` | `configuracion_sistema` |
| `ManejadorCupones` | `/api/cupones` | `CuponDAO` | `cupones` |
| `ManejadorFactura` | `/api/facturas` | `PedidoDAO`, `ServicioFactura` | `pedidos`, `items_pedido`, `productos` |
| `ManejadorInventario` | `/api/inventario`, `/api/metricas`, `/api/actividad`, `/api/banner` | `InventarioDAO`, `TiendaVendedorDAO` (alertas al vendedor), `ServicioCorteTextil`, `ServicioEtiquetasBodega` | `actividad_reciente`, `banner_global`, `eventos_merma`, `inventario_telas_erp`, `lotes_inventario`, `metricas_ventas_erp`, `notificaciones_sistema_erp`, `productos`, `umbrales_stock`, `ventas_diarias`, `ventas_region`, `alertas_vendedor` |
| `ManejadorPedidos` | `/api/pedidos` | `PedidoDAO` | `items_pedido`, `pedidos`, `productos`, `eventos_seguimiento_pedido`, `auditoria_sistema` |
| `ManejadorProductos` | `/api/productos` (incluye `/{id}/competencia` y `/{id}/moderar`) | `ProductoDAO`, `TiendaVendedorDAO`, `InventarioDAO` | `categorias`, `imagenes_producto`, `productos`, `perfiles_vendedor` |
| `ManejadorResenas` | `/api/resenas` | `ResenasDAO` | `resenas`, `usuarios` |
| `ManejadorRetazos` | `/api/retazos` (alias `/api/remnants`) | `RetazoDAO` | `retazos`, `productos`, `rollos_textil` |
| `ManejadorSalud` | `/health/live`, `/health/ready`, `/api/salud` | — | — |
| `ManejadorSeccionesInicio` | `/api/secciones-inicio` | `SeccionesInicioDAO` | `secciones_inicio` |
| `ManejadorSoporte` | `/api/soporte` | `SoporteDAO` | `reportes_errores`, `tickets_soporte` |
| `ManejadorUsuarios` | `/api/usuarios` | `JdbcRepositorioUsuarioImpl` | `usuarios` |
| `ManejadorPagosWompi` | `/api/pagos` (`intencion`, `confirmar`, `estado`, `configuracion`, `webhook`) | `PagoWompiDAO`, `ProductoDAO`, `ServicioExclusividadVIP`, `ServicioCriptoWompi` | `pedidos`, `items_pedido`, `productos`, `cupones`, `eventos_pago_wompi`, `ventas_diarias`, `actividad_reciente` |
| `ManejadorTiendas` | `/api/tiendas`, `/api/vendedor/alertas`, `/api/clientes/elegibilidad-vip` | `TiendaVendedorDAO`, `ProductoDAO`, `ServicioExclusividadVIP` | `perfiles_vendedor`, `resenas_vendedor`, `alertas_vendedor`, `usuarios`, `productos` |

```mermaid
classDiagram
    direction LR
    class ManejadorBase {
        <<abstract>>
        +handle(HttpExchange) void
        #registrarLogJson(String, String, String, HttpExchange, int) void
        #procesarPeticion(HttpExchange) void
        #enviarRespuestaJson(HttpExchange, int, String) void
        #enviarRespuestaError(HttpExchange, int, String) void
        #obtenerParametroConsulta(HttpExchange, String) String
    }
    ManejadorBase <|-- ManejadorArchivosEstaticos
    ManejadorBase <|-- ManejadorAutenticacion
    ManejadorBase <|-- ManejadorCarrito
    ManejadorBase <|-- ManejadorCarrusel
    ManejadorBase <|-- ManejadorConfiguracion
    ManejadorBase <|-- ManejadorCupones
    ManejadorBase <|-- ManejadorFactura
    ManejadorBase <|-- ManejadorInventario
    ManejadorBase <|-- ManejadorPedidos
    ManejadorBase <|-- ManejadorProductos
    ManejadorBase <|-- ManejadorRetazos
    ManejadorBase <|-- ManejadorResenas
    ManejadorBase <|-- ManejadorSalud
    ManejadorBase <|-- ManejadorSeccionesInicio
    ManejadorBase <|-- ManejadorSoporte
    ManejadorBase <|-- ManejadorUsuarios
    ManejadorBase <|-- ManejadorTiendas
    class ServicioAutenticacion {
        +iniciarSesion(String, String) Usuario
        +registrarCliente(String, String, String, boolean) void
        +registrarCliente(String, String, String) void
        +contieneDatosTarjetaSensibles(String) boolean
        +generarHashContrasena(String) String
    }
    class ServicioCorteTextil {
        +validarMetrajeContinuo(List~RolloTextil~, double, String) ResultadoValidacionCorte
        +procesarCorteYRemanente(RolloTextil, double, double) ResultadoProcesamientoCorte
        +calcularPrecioEscalonado(double, double) TarifaCalculada
    }
    class ServicioExclusividadVIP {
        +evaluarElegibilidad(int) Map
        +esClienteFrecuente(int) boolean
    }
    class ServicioFactura {
        +generarFactura(int, String, String, String, String, String, List~Map~, double, double, double, double, double, String) byte[]
    }
    class RepositorioUsuario {
        <<interface>>
        +buscarPorCorreoYActivo(String) Optional~Usuario~
        +buscarPorCorreoYValidarContrasena(String, String) Optional~Usuario~
        +guardar(Usuario, String) boolean
        +actualizarUltimoAcceso(int) void
    }
    RepositorioUsuario <|.. JdbcRepositorioUsuarioImpl
    ServicioAutenticacion --> RepositorioUsuario
    ManejadorAutenticacion --> ServicioAutenticacion
    ManejadorCarrito --> CarritoDAO
    ManejadorCarrusel --> CarruselDAO
    ManejadorConfiguracion --> ConfiguracionDAO
    ManejadorCupones --> CuponDAO
    ManejadorFactura --> PedidoDAO
    ManejadorFactura --> ServicioFactura
    ManejadorInventario --> InventarioDAO
    ManejadorPedidos --> PedidoDAO
    ManejadorProductos --> ProductoDAO
    ManejadorResenas --> ResenasDAO
    ManejadorSeccionesInicio --> SeccionesInicioDAO
    ManejadorSoporte --> SoporteDAO
    ManejadorUsuarios --> JdbcRepositorioUsuarioImpl
    ManejadorTiendas --> TiendaVendedorDAO
    ManejadorTiendas --> ProductoDAO
    ManejadorTiendas --> ServicioExclusividadVIP
    ManejadorProductos --> TiendaVendedorDAO
    ManejadorInventario --> TiendaVendedorDAO : alertas al vendedor
    ManejadorPagosWompi --> ServicioExclusividadVIP
    TiendaVendedorDAO ..> Conexion
    CarritoDAO ..> Conexion
    CarruselDAO ..> Conexion
    ConfiguracionDAO ..> Conexion
    CuponDAO ..> Conexion
    InventarioDAO ..> Conexion
    JdbcRepositorioUsuarioImpl ..> Conexion
    PedidoDAO ..> Conexion
    ProductoDAO ..> Conexion
    ResenasDAO ..> Conexion
    SeccionesInicioDAO ..> Conexion
    SoporteDAO ..> Conexion
    class TokenSesion
    class ProtectorFuerzaBruta
    class VerificadorIdentidadSSOHttp
    class ServidorWebSocket
    class ManejadorPagosWompi
    class PagoWompiDAO
    ManejadorBase <|-- ManejadorPagosWompi
    ManejadorPagosWompi --> PagoWompiDAO
    PagoWompiDAO ..> Conexion
    ManejadorBase ..> TokenSesion : verifica
    ManejadorAutenticacion ..> TokenSesion : emite
    ManejadorAutenticacion ..> ProtectorFuerzaBruta
    ServicioAutenticacion ..> VerificadorIdentidadSSOHttp
    ManejadorPedidos ..> ServidorWebSocket : eventos
    ManejadorProductos ..> ServidorWebSocket : eventos
    ManejadorInventario --> ServicioCorteTextil
```

## 3. Observaciones de diseño

1. **Inversión de dependencias solo en autenticación.** `ServicioAutenticacion` depende de la interfaz `RepositorioUsuario` y recibe la implementación desde `ServidorApi`. El resto de manejadores crea sus DAO con `new` y no hay interfaces para ellos.
2. **Servicios casi vacíos.** La mayoría de manejadores habla directo con su DAO; la lógica de negocio (cupones, totales, IVA) vive en el frontend.
3. **`ManejadorFactura` ya usa la capa de persistencia (corregido).** Lee las facturas desde `pedidos` mediante `PedidoDAO`; ya no consulta las tablas en inglés.
4. **`ServicioCorteTextil` y `RolloTextil` están conectados a medias.** Existe la tabla `rollos_textil` y `ManejadorInventario` expone el corte en `/api/inventario/corte`, pero la compra del cliente todavía no los usa (ver la hoja «Alcance futuro» de la matriz v3).
5. **Métodos y rutas duplicados en dos idiomas.** Cada DAO repite sus métodos en inglés (`getAllCoupons` junto a `obtenerTodosLosCupones`) y cada ruta existe en español e inglés. Si se elimina el frontend antiguo, basta con un solo idioma.
6. **`InventarioDAO` concentra seis temas** (lotes, merma, umbrales, banner, ventas y actividad). Separarlo haría más fácil probar cada parte.
7. **La división por vendedor vive solo en `PedidoDAO`.** `PedidoDAO.crearPedido` agrupa por vendedor y calcula la comisión, pero el checkout usa `PagoWompiDAO.crearIntencionPago`, que guarda un solo pedido. Mover la división a un servicio compartido evitaría tener dos caminos de compra distintos.

Fuentes editables en PlantUML: `diagramas/fuentes/clases_dominio.puml` y `diagramas/fuentes/clases_capas.puml`.

### Consolidación de Persistencia de Usuarios en `JdbcRepositorioUsuarioImpl`

Con la unificación de la capa de acceso a datos JDBC:
- `JdbcRepositorioUsuarioImpl` centraliza tanto el contrato de dominio (`RepositorioUsuario`) como las operaciones extendidas de administración (`actualizarUsuarioCompleto`, `eliminarUsuario`) y libreta de direcciones (`obtenerDireccionesUsuario`, `agregarDireccionUsuario`, `actualizarDireccionUsuario`, `eliminarDireccionUsuario`).
- No existe un `ConfiguracionSistemaDAO`: la configuración la maneja `ConfiguracionDAO`, y las notificaciones del panel se leen de `notificaciones_sistema_erp` mediante `InventarioDAO.obtenerNotificacionesErp()` (`GET /api/metricas/notificaciones`).
