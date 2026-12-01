# Documentación Técnica de Base de Datos y Arquitectura MVC
**Proyecto:** Plataforma Digital de Telas y Control Logístico (D&D Textil)  
**Programa de Formación:** Tecnólogo en Análisis y Desarrollo de Software (ADSO) - SENA  
**Motor de Base de Datos:** PostgreSQL 17 (UTF-8)  
**Patrón Arquitectónico:** Modelo-Vista-Controlador (MVC) / Arquitectura Limpia  
**Versión:** 2.0.0 Oficial SENA  

---

## 1. Estructura del Directorio `BASE DE DATOS/`

Con el backend en marcha la base tiene **34 tablas** y **38 llaves foráneas**: las 33 de `01` más `retazos`, que crean `MigradorEsquemaPagos` al arrancar y el script `03`. Docker ejecuta solo `01` y `02` al crear el volumen; `03` y `04` se aplican aparte ([manual técnico, sección 8.4](../documentacion/06-manual-tecnico-instalacion-y-despliegue.md)).

Este directorio contiene los artefactos de inicialización, definición DDL, datos semilla y respaldos de la base de datos relacional para el entorno productivo y de desarrollo:

* **`01_esquema_espanol.sql`**: Script DDL principal con 33 tablas en español, incluidas las del marketplace (`perfiles_vendedor`, `resenas_vendedor`, `alertas_vendedor`) y `eventos_seguimiento_pedido`. Corre sin errores en una base vacía.
* **`02_datos_iniciales.sql`**: Script DML con datos iniciales para categorías textiles, telas base de alta rotación, usuarios con roles tipificados (Administrador, Vendedor, Cliente), métricas y configuración global del sistema.
* **`03_migracion_retazos_y_precision.sql`**: Crea la tabla `retazos`, agrega `tipo_item`, `retazo_id` y `rollo_id` a los artículos de pedido y de carrito, pasa los metrajes a `NUMERIC(10,2)` y siembra retazos de demostración. Es idempotente.
* **`04_triggers_procedimientos_vistas.sql`**: 3 vistas, 5 triggers, 4 funciones y 2 procedimientos almacenados (sección 2.3). Es idempotente.
* **`legado/TIENDA DIGITAL TEXTIL.sql`**: Volcado antiguo con las tablas en inglés. Está en una subcarpeta para que Docker no lo ejecute al iniciar la base de datos; el backend no lo usa.
* **`scripts/`**: Respaldo y restauración de la base (ver `scripts/README.md`).
* **`README.md`**: Este documento de especificación formal del **Modelo Relacional** y el patrón **Modelo-Vista-Controlador (MVC)**.

---

## 2. Modelo Relacional Formal

El modelo de datos relacional de **D&D Textil** se encuentra normalizado hasta la **Tercera Forma Normal (3FN)**, eliminando redundancias atómicas y dependencias transitivas. Permite modelar el negocio textil con trazabilidad de compras por metro lineal, inventario fraccionado, alertas de stock mínimo y órdenes de pedido.

### 2.1. Diagrama Gráfico Vectorial del Modelo Relacional

A continuación se presenta el **esquema gráfico completo** de las 34 tablas relacionales (con 38 llaves foráneas), agrupadas por módulo. Se genera con `documentacion/diagramas/fuentes/generar_der.py`.

![Modelo Relacional de Base de Datos - D&D Textil](../documentacion/diagramas/der_simple.svg)

> **Nota:** la versión con todas las columnas está en [der_completo.svg](../documentacion/diagramas/der_completo.svg) y el detalle de cada relación en el [documento 08](../documentacion/08-modelo-entidad-relacion.md). Los archivos de `diagramas/` de esta carpeta (`modelo_relacional.svg` y `modelo_relacional_actualizado.svg`) son versiones anteriores con menos tablas.

---

### 2.2. Notación Formal del Esquema Relacional

En la notación relacional, cada tabla se define con su nombre, atributos, claves primarias (**PK**) subrayadas y claves foráneas (**FK**) con indicación de la tabla referenciada:

1. **`CATEGORIAS`**  
   `CATEGORIAS(`<u>`id`</u>, `nombre` [UK], `descripcion`, `creado_en`)

2. **`USUARIOS`**  
   `USUARIOS(`<u>`id`</u>, `nombre`, `correo` [UK], `telefono`, `contrasena_hash`, `rol`, `activo`, `suspendido`, `motivo_suspension`, `tasa_comision`, `registrado_en`, `ultimo_acceso`)

3. **`PRODUCTOS`**  
   `PRODUCTOS(`<u>`id`</u>, `nombre`, `categoria_id` [FK &rarr; `CATEGORIAS.id`], `precio`, `vendedor_id` [FK &rarr; `USUARIOS.id`], `descripcion`, `material`, `ancho`, `peso`, `cuidados`, `stock`, `destacado`, `activo`, `estado_moderacion`, `motivo_rechazo`, `es_nueva_coleccion`, `es_exclusivo`, `es_oferta`, `porcentaje_descuento`, `metros_vendidos`, `calificacion_promedio`, `total_resenas`, `creado_en`, `actualizado_en`)

4. **`IMAGENES_PRODUCTO`**  
   `IMAGENES_PRODUCTO(`<u>`id`</u>, `producto_id` [FK &rarr; `PRODUCTOS.id`], `url_imagen`, `orden_visualizacion`)

5. **`LOTES_INVENTARIO`**  
   `LOTES_INVENTARIO(`<u>`id`</u>, `producto_id` [FK &rarr; `PRODUCTOS.id`], `numero_lote`, `metros_recibidos`, `metros_actuales`, `costo_por_metro`, `proveedor`, `estado`, `fecha_recepcion`, `notas`, `creado_en`)

6. **`EVENTOS_MERMA`**  
   `EVENTOS_MERMA(`<u>`id`</u>, `producto_id` [FK &rarr; `PRODUCTOS.id`], `id_lote`, `metros_perdidos`, `motivo`, `descripcion`, `impacto_costo`, `responsable`, `usuario_id` [FK &rarr; `USUARIOS.id`], `creado_en`)

7. **`UMBRALES_STOCK`**  
   `UMBRALES_STOCK(`<u>`id`</u>, `tipo_tela` [UK], `metros_minimos`, `alerta_activa`)

8. **`CUPONES`**  
   `CUPONES(`<u>`id`</u>, `codigo` [UK], `tipo_descuento`, `valor_descuento`, `expira_en`, `compra_minima`, `usos_maximos`, `solo_primera_vez`, `conteo_usos`, `activo`, `creado_en`)

9. **`CATEGORIAS_CUPON`**  
   `CATEGORIAS_CUPON(`<u>`id`</u>, `cupon_id` [FK &rarr; `CUPONES.id`], `categoria_id` [FK &rarr; `CATEGORIAS.id`])

10. **`PEDIDOS`**  
   `PEDIDOS(`<u>`id`</u>, `usuario_id` [FK &rarr; `USUARIOS.id`], `vendedor_id` [FK &rarr; `USUARIOS.id`], `nombre_cliente`, `correo_cliente`, `telefono_cliente`, `documento_cliente`, `direccion_envio`, `ciudad_envio`, `departamento_envio`, `monto_total`, `subtotal`, `monto_impuesto`, `costo_envio`, `monto_descuento`, `codigo_cupon`, `estado`, `metodo_pago`, `estado_pago`, `referencia_pago` [UK], `monto_centavos`, `moneda`, `wompi_transaccion_id`, `pagado_en`, `numero_guia`, `grupo_checkout`, `porcentaje_comision`, `monto_comision_admin`, `ganancia_neta_vendedor`, `notas`, `creado_en`, `actualizado_en`)

11. **`ITEMS_PEDIDO`**  
   `ITEMS_PEDIDO(`<u>`id`</u>, `pedido_id` [FK &rarr; `PEDIDOS.id`], `producto_id` [FK &rarr; `PRODUCTOS.id`], `cantidad`, `precio_por_metro`, `subtotal`)

12. **`ITEMS_CARRITO`**  
   `ITEMS_CARRITO(`<u>`id`</u>, `usuario_id` [FK &rarr; `USUARIOS.id`], `producto_id` [FK &rarr; `PRODUCTOS.id`], `cantidad`, `agregado_en`, `actualizado_en`)

13. **`RESENAS`**  
   `RESENAS(`<u>`id`</u>, `producto_id` [FK &rarr; `PRODUCTOS.id`], `usuario_id` [FK &rarr; `USUARIOS.id`], `calificacion`, `comentario`, `creado_en`)

14. **`TICKETS_SOPORTE`**  
   `TICKETS_SOPORTE(`<u>`id`</u>, `usuario_id` [FK &rarr; `USUARIOS.id`], `pedido_id` [FK &rarr; `PEDIDOS.id`], `nombre_usuario`, `correo_usuario`, `categoria`, `asunto`, `descripcion`, `estado`, `prioridad`, `asignado_a` [FK &rarr; `USUARIOS.id`], `creado_en`, `actualizado_en`, `resuelto_en`)

15. **`REPORTES_ERRORES`**  
   `REPORTES_ERRORES(`<u>`id`</u>, `vendedor_id` [FK &rarr; `USUARIOS.id`], `nombre_vendedor`, `correo_reportante`, `titulo`, `area`, `severidad`, `producto_id` [FK &rarr; `PRODUCTOS.id`], `nombre_producto`, `descripcion`, `pasos`, `estado`, `prioridad`, `asignado_a` [FK &rarr; `USUARIOS.id`], `reportado_en`, `resuelto_en`)

16. **`CONFIGURACION_SISTEMA`**  
   `CONFIGURACION_SISTEMA(`<u>`id`</u>, `clave` [UK], `valor`, `actualizado_en`)

17. **`SECCIONES_INICIO`**  
   `SECCIONES_INICIO(`<u>`id`</u>, `clave` [UK], `titulo`, `subtitulo`, `activo`, `orden`, `creado_en`)

18. **`DIAPOSITIVAS_CARRUSEL`**  
   `DIAPOSITIVAS_CARRUSEL(`<u>`id`</u>, `titulo`, `subtitulo`, `imagen`, `cta`, `clave_seccion`, `activo`, `orden`, `creado_en`)

19. **`BANNER_GLOBAL`**  
   `BANNER_GLOBAL(`<u>`id`</u>, `activo`, `mensaje`, `tipo_banner`, `actualizado_en`)

20. **`METRICAS_VENTAS_ERP`**  
   `METRICAS_VENTAS_ERP(`<u>`id`</u>, `fecha_registro` [UK], `ventas_reales`, `ventas_objetivo`, `margen_ganancia`, `creado_en`)

21. **`VENTAS_DIARIAS`**  
   `VENTAS_DIARIAS(`<u>`id`</u>, `fecha_venta` [UK], `ventas_totales`, `pedidos_totales`, `creado_en`)

22. **`VENTAS_REGION`**  
   `VENTAS_REGION(`<u>`id`</u>, `region` [UK], `capital`, `ventas_totales`, `pedidos_totales`, `porcentaje`, `creado_en`)

23. **`ACTIVIDAD_RECIENTE`**  
   `ACTIVIDAD_RECIENTE(`<u>`id`</u>, `tipo`, `usuario_id` [FK &rarr; `USUARIOS.id`], `nombre_usuario`, `accion`, `creado_en`)

24. **`NOTIFICACIONES_SISTEMA_ERP`**  
   `NOTIFICACIONES_SISTEMA_ERP(`<u>`id`</u>, `tipo`, `titulo`, `mensaje`, `leido`, `creado_en`)

25. **`INVENTARIO_TELAS_ERP`**  
   `INVENTARIO_TELAS_ERP(`<u>`id`</u>, `sku` [UK], `nombre_tela`, `categoria`, `proveedor`, `metros_actuales`, `metros_minimos`, `costo_por_metro`, `fecha_ultima_reposicion`)

26. **`ROLLOS_TEXTIL`**  
   `ROLLOS_TEXTIL(`<u>`id`</u>, `producto_id` [FK &rarr; `PRODUCTOS.id`], `codigo_rollo` [UK], `metraje_inicial`, `metraje_remanente`, `lote_tintoreria`, `estado`, `ubicacion_bodega`, `creado_en`, `actualizado_en`)

27. **`EVENTOS_PAGO_WOMPI`**  
   `EVENTOS_PAGO_WOMPI(`<u>`id`</u>, `referencia_pago`, `transaccion_id`, `estado`, `origen`, `resultado`, `carga_util`, `recibido_en`)

28. **`DIRECCIONES_USUARIO`**  
   `DIRECCIONES_USUARIO(`<u>`id`</u>, `usuario_id` [FK &rarr; `USUARIOS.id`], `etiqueta`, `nombre_destinatario`, `telefono`, `direccion`, `ciudad`, `departamento`, `codigo_postal`, `predeterminada`, `creado_en`)

29. **`PERFILES_VENDEDOR`**  
   `PERFILES_VENDEDOR(`<u>`vendedor_id`</u>, `nombre_tienda`, `slug_tienda` [UK], `descripcion_bio`, `url_avatar`, `url_portada`, `ciudad`, `pais`, `especialidad`, `verificado`, `politica_envio`, `calificacion_promedio`, `total_resenas`, `total_ventas_metros`, `actualizado_en`)

30. **`RESENAS_VENDEDOR`**  
   `RESENAS_VENDEDOR(`<u>`id`</u>, `vendedor_id` [FK &rarr; `USUARIOS.id`], `usuario_id` [FK &rarr; `USUARIOS.id`], `pedido_id` [FK &rarr; `PEDIDOS.id`], `calificacion`, `comentario`, `creado_en`)

31. **`ALERTAS_VENDEDOR`**  
   `ALERTAS_VENDEDOR(`<u>`id`</u>, `vendedor_id` [FK &rarr; `USUARIOS.id`], `producto_id` [FK &rarr; `PRODUCTOS.id`], `tipo_alerta`, `titulo`, `mensaje`, `sugerencia_accion`, `descuento_sugerido`, `leida`, `aplicada`, `creado_en`)

32. **`AUDITORIA_SISTEMA`**  
   `AUDITORIA_SISTEMA(`<u>`id`</u>, `usuario_id`, `rol`, `accion`, `recurso`, `ip_origen`, `detalles`, `fecha_creacion`)

33. **`EVENTOS_SEGUIMIENTO_PEDIDO`**  
   `EVENTOS_SEGUIMIENTO_PEDIDO(`<u>`id`</u>, `pedido_id` [FK &rarr; `PEDIDOS.id`], `estado`, `titulo`, `descripcion`, `ubicacion`, `responsable`, `codigo_rollo`, `transportadora`, `numero_guia`, `creado_en`)

34. **`RETAZOS`**  
   `RETAZOS(`<u>`id`</u>, `codigo_retazo` [UK], `producto_id` [FK &rarr; `PRODUCTOS.id`], `rollo_id` [FK &rarr; `ROLLOS_TEXTIL.id`], `largo_metros`, `ancho_metros`, `precio_original`, `precio_liquidacion`, `porcentaje_descuento`, `estado`, `lote_tintoreria`, `ubicacion_bodega`, `notas`, `pedido_id` [FK &rarr; `PEDIDOS.id`], `creado_en`, `vendido_en`, `actualizado_en`)

---

### 2.2. Diagrama Entidad-Relación (DER)

```mermaid
erDiagram
    %% Relaciones de Usuarios y Clientes
    USUARIOS ||--o| PERFILES_VENDEDOR : "posee perfil de tienda"
    USUARIOS ||--o{ PRODUCTOS : "publica (vendedor)"
    USUARIOS ||--o{ PEDIDOS : "realiza (cliente)"
    USUARIOS ||--o{ PEDIDOS : "gestiona (vendedor)"
    USUARIOS ||--o{ DIRECCIONES_USUARIO : "guarda"
    USUARIOS ||--o{ ITEMS_CARRITO : "posee"
    USUARIOS ||--o{ RESENAS : "escribe"
    USUARIOS ||--o{ RESENAS_VENDEDOR : "recibe / escribe"
    USUARIOS ||--o{ ALERTAS_VENDEDOR : "recibe alertas"
    USUARIOS ||--o{ TICKETS_SOPORTE : "radica"

    %% Relaciones de Catalogo e Inventario
    CATEGORIAS ||--o{ PRODUCTOS : "clasifica"
    PRODUCTOS ||--o{ IMAGENES_PRODUCTO : "contiene"
    PRODUCTOS ||--o{ LOTES_INVENTARIO : "abastecido_por"
    PRODUCTOS ||--o{ EVENTOS_MERMA : "registra"
    PRODUCTOS ||--o{ ITEMS_PEDIDO : "incluido_en"
    PRODUCTOS ||--o{ ITEMS_CARRITO : "agregado_en"
    PRODUCTOS ||--o{ RESENAS : "recibe"
    LOTES_INVENTARIO ||--o{ ROLLOS_TEXTIL : "genera_rollos"
    PRODUCTOS ||--o{ RETAZOS : "se_liquida_en"
    ROLLOS_TEXTIL |o--o{ RETAZOS : "deja_sobrante"
    RETAZOS |o--o{ ITEMS_PEDIDO : "se_vende_como"

    %% Relaciones Comerciales y Pagos
    PEDIDOS ||--|{ ITEMS_PEDIDO : "contiene"
    PEDIDOS ||--o{ EVENTOS_SEGUIMIENTO_PEDIDO : "registra_hitos"
    PEDIDOS ||--o{ EVENTOS_PAGO_WOMPI : "audita_transacciones"
    CUPONES ||--o{ CATEGORIAS_CUPON : "restringe"
    CATEGORIAS ||--o{ CATEGORIAS_CUPON : "aplica_a"

    USUARIOS {
        int id PK
        string nombre
        string correo UK
        string contrasena_hash
        string rol
        boolean activo
    }

    CATEGORIAS {
        int id PK
        string nombre UK
        text descripcion
    }

    PRODUCTOS {
        int id PK
        string nombre
        int categoria_id FK
        numeric precio
        int vendedor_id FK
        int stock
        boolean activo
    }

    PEDIDOS {
        int id PK
        int usuario_id FK
        numeric monto_total
        string estado
        string estado_pago
        timestamp creado_en
    }

    ITEMS_PEDIDO {
        int id PK
        int pedido_id FK
        int producto_id FK
        numeric cantidad
        numeric precio_por_metro
    }

    EVENTOS_PAGO_WOMPI {
        int id PK
        string referencia_pago
        string transaccion_id
        string estado
        string origen
        string resultado
        timestamp recibido_en
    }

    PERFILES_VENDEDOR {
        int vendedor_id PK
        string nombre_tienda
        string slug_tienda UK
        string ciudad
        string especialidad
        numeric calificacion_promedio
        numeric total_ventas_metros
    }

    RESENAS_VENDEDOR {
        int id PK
        int vendedor_id FK
        int usuario_id FK
        int pedido_id FK
        int calificacion
        text comentario
        timestamp creado_en
    }

    ALERTAS_VENDEDOR {
        int id PK
        int vendedor_id FK
        int producto_id FK
        string tipo_alerta
        string titulo
        numeric descuento_sugerido
        boolean leida
        boolean aplicada
    }

    CUPONES {
        int id PK
        string codigo UK
        string tipo_descuento
        numeric valor_descuento
        boolean activo
    }
```

---

### 2.3. Vistas, Triggers y Procedimientos Almacenados

`04_triggers_procedimientos_vistas.sql` agrega estos objetos. El backend no los llama directamente: sirven para reportes en SQL y como reglas dentro de la base.

| Tipo | Nombre | Qué hace |
| :--- | :--- | :--- |
| Vista | `v_catalogo_retazos_disponibles` | Retazos disponibles con el ahorro frente al precio original. |
| Vista | `v_resumen_ventas_vendedor` | Pedidos pagados, ventas, comisión y ganancia neta por tienda. |
| Vista | `v_inventario_critico` | Telas activas con 10 m o menos (`AGOTADO`, `CRITICO` o `BAJO`). |
| Trigger | `trg_actualizar_fecha_productos`, `trg_actualizar_fecha_pedidos`, `trg_actualizar_fecha_retazos` | Actualizan `actualizado_en` en cada cambio. |
| Trigger | `trg_validar_stock_no_negativo` | Impide que `productos.stock` quede negativo. |
| Trigger | `trg_auditar_cambio_estado_pedido` | Registra en `auditoria_sistema` cada cambio de estado o de estado de pago de un pedido. |
| Función | `fn_precio_con_descuento` | Precio neto con descuento. |
| Procedimiento | `sp_recalcular_metricas_vendedor` | Recalcula calificación, reseñas y metros vendidos del perfil de una tienda. |
| Procedimiento | `sp_convertir_sobrante_a_retazo` | Convierte un sobrante de menos de 1 m en retazo. |

---

## 3. Arquitectura Modelo-Vista-Controlador (MVC)

El sistema **D&D Textil** implementa una variante robusta y desacoplada del patrón arquitectónico **Modelo-Vista-Controlador (MVC)**, adecuada para plataformas web modernas y aplicaciones distribuidas (ADSO - SENA).

### 3.1. Diagrama Gráfico Vectorial de la Arquitectura MVC

El siguiente diagrama visual ilustra la arquitectura de tres capas, los componentes de software de cada capa, los canales de comunicación HTTP REST/JSON y JDBC, y el flujo de datos transaccional:

![Arquitectura Modelo-Vista-Controlador (MVC) - D&D Textil](diagramas/arquitectura_mvc.svg)

> **Nota:** Puedes hacer clic o abrir directamente el archivo vectorial en alta definición: [arquitectura_mvc.svg](diagramas/arquitectura_mvc.svg).

---

### 3.2. Diagrama de Flujo Arquitectónico MVC (Interacción entre Capas)

```mermaid
flowchart TD
    classDef vistaStyle fill:#065f46,stroke:#10b981,stroke-width:2px,color:#ffffff,font-family:sans-serif;
    classDef controllerStyle fill:#1e40af,stroke:#3b82f6,stroke-width:2px,color:#ffffff,font-family:sans-serif;
    classDef modelStyle fill:#581c87,stroke:#8b5cf6,stroke-width:2px,color:#ffffff,font-family:sans-serif;
    classDef actorStyle fill:#1e293b,stroke:#f59e0b,stroke-width:2px,color:#ffffff,font-family:sans-serif;

    User["Usuario / Navegador Web / App Móvil"]:::actorStyle

    subgraph VISTA ["1. CAPA VISTA (View - React 18 + TailwindCSS)"]
        direction TB
        UI_Store["Marketplace Público & Tiendas<br/>(Catalogo.jsx, DirectorioTiendas.jsx, PerfilTiendaPublico.jsx, Payment.jsx)"]:::vistaStyle
        UI_Admin["Paneles de Gestión por Rol<br/>(ResumenAdmin, MiTiendaVendedor, AlertasOportunidad, PanelCliente)"]:::vistaStyle
        UI_Context["Estado Global Reactivo<br/>(ContextoAutenticacion, ContextoCarrito, ContextoProducto)"]:::vistaStyle
        UI_Store --> UI_Context
        UI_Admin --> UI_Context
    end

    subgraph CONTROLADOR ["2. CAPA CONTROLADOR (Controller - Java 21 HttpServer)"]
        direction TB
        BaseHandler["ManejadorBase<br/>(CORS, Rate Limit 1200 req/min, Correlation-ID, RBAC)"]:::controllerStyle
        Handlers["ManejadorBase + 18 Manejadores REST<br/>(ManejadorProductos, ManejadorTiendas, ManejadorRetazos, ManejadorPedidos, ManejadorInventario)"]:::controllerStyle
        Gson["Transformador JSON<br/>(Google Gson DTOs Bidireccionales)"]:::controllerStyle
        BaseHandler --> Handlers
        Handlers --- Gson
    end

    subgraph MODELO ["3. CAPA MODELO (Model - Java Domain + JDBC DAOs)"]
        direction TB
        Domain["22 Entidades de Negocio y 8 Servicios<br/>(Producto, PerfilVendedor, Pedido, ServicioExclusividadVIP, ServicioCorteTextil)"]:::modelStyle
        DAOs["13 DAO + repositorio de usuarios + 2 migradores JDBC<br/>(ProductoDAO, TiendaVendedorDAO, RetazoDAO, PedidoDAO, InventarioDAO, PagoWompiDAO)"]:::modelStyle
        Hikari["Pool de conexiones propio<br/>(Conexion.java, 24 por defecto)"]:::modelStyle
        Domain --> DAOs
        DAOs --> Hikari
    end

    subgraph PERSISTENCIA ["4. CAPA DE BASE DE DATOS"]
        Postgres[("PostgreSQL 17<br/>34 Tablas Relacionales · 38 FKs · SELECT FOR UPDATE")]:::modelStyle
    end

    %% Flujo ordenado de capas
    User -->|"1. Eventos y Formularios"| VISTA
    VISTA -->|"2. Peticiones HTTP REST / JSON"| CONTROLADOR
    CONTROLADOR -->|"3. Ejecuta Casos de Uso y Validaciones"| MODELO
    MODELO -->|"4. Sentencias SQL Transaccionales"| PERSISTENCIA
    PERSISTENCIA -.->|"5. ResultSet Relacional"| MODELO
    MODELO -.->|"6. Entidades POJO Validadas"| CONTROLADOR
    CONTROLADOR -.->|"7. Respuestas JSON HTTP 200/201"| VISTA
```

---

### 3.1. Componente M: El Modelo (Model)

El **Modelo** es el núcleo de la lógica de negocio y la persistencia de datos. Contiene los datos puros, las reglas de integridad y el acceso a la base de datos:

1. **Persistencia Relacional (PostgreSQL 17):**
   * Almacenamiento seguro, índices B-Tree de alto rendimiento, transacciones ACID y bloqueos a nivel de fila (`SELECT ... FOR UPDATE`) para evitar condiciones de carrera en compras simultáneas de tela.
2. **Entidades de Dominio (`dominio.modelos.*`):**
   * Clases Java encapsuladas (`Producto`, `Pedido`, `Usuario`, `ItemCarrito`, `LoteInventario`, `UmbralStock`, `VentaRegion`, `ActividadReciente`).
   * Manejo bilingüe con anotaciones `@SerializedName` de Google Gson para serialización transparente.
3. **Objetos de Acceso a Datos (`infraestructura.persistencia.jdbc.*`):**
   * DAOs especializados (`ProductoDAO`, `TiendaVendedorDAO`, `PedidoDAO`, `InventarioDAO`, `CarritoDAO`, `JdbcRepositorioUsuarioImpl`, `CuponDAO`, `PagoWompiDAO`).
   * Consultas SQL parametrizadas mediante `PreparedStatement` para mitigar ataques de inyección SQL (OWASP Top 10).

---

### 3.2. Componente V: La Vista (View)

La **Vista** es la interfaz visual reactiva con la que interactúan los diferentes actores del sistema (Clientes, Vendedores, Administradores):

1. **Frontend React 18 + Vite:**
   * Estructura SPA (Single Page Application) modular y desacoplada del backend.
   * Estilizado con Tailwind CSS bajo principios de ergonomía visual y accesibilidad (WCAG 2.1).
2. **Componentes Clave de Vista:**
   * `src/paginas/Catalogo.jsx`: Renderizado del catálogo textil con scroll incremental, exclusividad VIP y comparación multivendedor.
   * `src/paginas/DirectorioTiendas.jsx` y `PerfilTiendaPublico.jsx`: Directorio público y perfil de tienda tipo red social.
   * `src/paginas/vendedor/MiTiendaVendedor.jsx` y `AlertasOportunidad.jsx`: Editor en vivo de perfil comercial y bandeja de alertas reales.
   * `src/paginas/admin/ResumenAdmin.jsx`: Panel de control con métricas reales de comisiones administrativas y ventas globales.
   * `src/paginas/admin/Inventario/ConfiguracionStock.jsx`: Alertas reales de stock crítico para notificar a cada vendedor sin mutar su inventario.
3. **Consumo Desacoplado:**
   * La Vista no accede jamás de forma directa a la base de datos; delega toda obtención de información mediante peticiones asíncronas `fetch()` hacia la API REST.

---

### 3.3. Componente C: El Controlador (Controller)

El **Controlador** actúa como puente intermediario e inteligente entre la Vista y el Modelo. Recibe las peticiones HTTP, orquesta las validaciones de seguridad y coordina el flujo de respuesta:

1. **Manejador Base (`ManejadorBase.java`):**
   * Hereda de `HttpHandler` del servidor embebido de Java.
   * Aplica políticas DevSecOps globales: cabeceras CORS dinámicas, Rate Limiting per cápita (1200 req/min por IP), inyección de `X-Correlation-ID` para trazabilidad y logs estructurados en JSON.
2. **Controladores Especializados (`infraestructura.api.manejadores.*`):**
   * `ManejadorProductos`: Gestiona las rutas `/api/productos` (GET, POST, PUT, DELETE).
   * `ManejadorPedidos`: Orquesta la creación transaccional de órdenes, validando stock disponible y calculando totales con impuestos.
   * `ManejadorInventario`: Procesa métricas de lotes, mermas, umbrales y ventas regionales.
   * `ManejadorCarrito`: Gestiona las adiciones, actualizaciones y vaciado del carrito de compras.
   * `ManejadorSalud`: Expone `/health/live` y `/health/ready` para auditoría y observabilidad en Docker.

---

### 3.4. Ciclo de Vida de una Petición (Ejemplo: Compra de Tela)

A continuación se ilustra la interacción coordinada entre la Vista, el Controlador, el Modelo y la Base de Datos con el endpoint `POST /api/pedidos` (`PedidoDAO`).

> **Nota:** el checkout de la tienda no usa este endpoint sino `POST /api/pagos/intencion` (`PagoWompiDAO`), que valida el stock sin descontarlo y no divide el pedido por vendedor (ver `documentacion/12-diagramas-de-secuencia.md` y los defectos abiertos del documento 14).

```mermaid
sequenceDiagram
    autonumber
    actor Cliente as Usuario (Navegador)
    participant Vista as Vista (React: Catalogo / Carrito)
    participant Controlador as Controlador (Java: ManejadorPedidos)
    participant Modelo as Modelo (PedidoDAO / ProductoDAO)
    participant BD as PostgreSQL 17 (DB)

    Cliente->>Vista: Clic en "Confirmar Pedido"
    Vista->>Controlador: POST /api/pedidos (JSON: clienteId, articulos, total)
    Note over Controlador: ManejadorBase valida CORS, Rate Limit y genera Correlation-ID
    Controlador->>Modelo: crearPedido(clienteId, total, articulos)
    Modelo->>BD: BEGIN TRANSACTION
    Modelo->>BD: SELECT id, stock FROM productos WHERE id = ? FOR UPDATE
    BD-->>Modelo: Stock actual disponible
    alt Stock suficiente
        Modelo->>BD: INSERT INTO pedidos (...) VALUES (...)
        Modelo->>BD: INSERT INTO items_pedido (...) VALUES (...)
        Modelo->>BD: UPDATE productos SET stock = stock - ? WHERE id = ?
        Modelo->>BD: COMMIT TRANSACTION
        Modelo-->>Controlador: idPedido generado (> 0)
        Controlador-->>Vista: HTTP 201 Created {"success": true, "orderId": 12}
        Vista-->>Cliente: Notificación exitosa y factura generada
    else Stock insuficiente
        Modelo->>BD: ROLLBACK TRANSACTION
        Modelo-->>Controlador: -1 (la excepción de stock se registra en el log)
        Controlador-->>Vista: HTTP 500 {"error": "Error al crear el pedido"}
        Vista-->>Cliente: Alerta visual de metros no disponibles
    end
```

---

## 4. Guía de Ejecución y Pruebas con Docker

Para levantar y probar la base de datos junto con el backend y frontend en un entorno contenedorizado e idéntico a producción:

```bash
# 1. Posicionarse en la raíz del proyecto
cd PROYECTO-SENA-TIENDA-TEXTIL-

# 2. Iniciar los contenedores con Docker Compose
docker compose up -d

# 2b. Aplicar los scripts 03 y 04 (Docker solo ejecuta 01 y 02 al crear el volumen)
docker compose exec -T db psql -U postgres -d tienda_digital_textiles_db -v ON_ERROR_STOP=1 < "BASE DE DATOS/03_migracion_retazos_y_precision.sql"
docker compose exec -T db psql -U postgres -d tienda_digital_textiles_db -v ON_ERROR_STOP=1 < "BASE DE DATOS/04_triggers_procedimientos_vistas.sql"

# 3. Comprobar que los contenedores estén activos y saludables
docker compose ps

# 4. Probar endpoints del Modelo y Controlador
curl -s http://localhost:8081/health/live
curl -s http://localhost:8081/api/productos
curl -s http://localhost:8081/api/inventory/thresholds
curl -s http://localhost:8081/api/metrics/regions

# 5. Verificar logs del backend en tiempo real
docker compose logs -f backend
```

---

*Documento técnico oficial para la sustentación y entrega de evidencias de Base de Datos y Arquitectura de Software (SENA ADSO).*
