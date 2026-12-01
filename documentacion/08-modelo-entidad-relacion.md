# Modelo Entidad-Relación (DER) — D&D Textil

> Fuente: `BASE DE DATOS/01_esquema_espanol.sql` (33 tablas) y la tabla `retazos`, que crean `MigradorEsquemaPagos` al arrancar el backend y el script `03_migracion_retazos_y_precision.sql` (este script también agrega `retazo_id` y `rollo_id` a los artículos de pedido y de carrito). Verificado el 30/11/2026 contra la base en ejecución (`information_schema`) sobre el commit `d5175f2`. Este documento es la referencia del DER para `04-base-de-datos-diseno-y-esquema.md` y `BASE DE DATOS/README.md`.

## 1. Resumen

| Dato | Valor |
| :--- | :--- |
| Tablas | 34 (33 en `01_esquema_espanol.sql` + `retazos`) |
| Llaves foráneas (FK) | 38 |
| Relaciones lógicas sin FK | 2 |
| Tablas con relaciones FK | 22 |
| Tablas independientes (sin FK) | 12 |

**Tablas por módulo**

| Módulo | Tablas |
| :--- | :--- |
| Usuarios y acceso | `usuarios`, `direcciones_usuario`, `actividad_reciente`, `auditoria_sistema` |
| Marketplace | `perfiles_vendedor`, `resenas_vendedor`, `alertas_vendedor` |
| Catálogo | `categorias`, `productos`, `imagenes_producto`, `resenas` |
| Inventario | `lotes_inventario`, `rollos_textil`, `retazos`, `eventos_merma`, `umbrales_stock`, `inventario_telas_erp` |
| Ventas | `items_carrito`, `pedidos`, `items_pedido`, `eventos_seguimiento_pedido`, `cupones`, `categorias_cupon`, `eventos_pago_wompi` |
| Soporte | `tickets_soporte`, `reportes_errores` |
| Contenido del inicio y configuración | `secciones_inicio`, `diapositivas_carrusel`, `banner_global`, `configuracion_sistema` |
| Analítica (ERP) | `metricas_ventas_erp`, `ventas_diarias`, `ventas_region`, `notificaciones_sistema_erp` |

## 2. Diagramas

Vista general (entidades y relaciones), útil para presentaciones:

![DER vista general](diagramas/der_simple.png)

Vista completa con atributos, tipos y llaves, útil para el informe técnico:

![DER completo](diagramas/der_completo.png)

Las versiones vectoriales están en `diagramas/der_simple.svg` y `diagramas/der_completo.svg`. Se regeneran con `diagramas/fuentes/generar_der.py` (ver el comentario de uso al inicio del script).

**Cómo leer la notación (pata de gallo):** la barra `|` indica *uno*, el círculo `o` indica *cero* (opcional) y la pata de gallo indica *muchos*. El símbolo más cercano a la tabla es el máximo; el más lejano, el mínimo. La línea punteada marca una relación que el código usa pero que la base de datos no obliga con una FOREIGN KEY.

### 2.0. Modelo Entidad-Relación conceptual (notación de Chen)

Este modelo muestra el negocio sin detalles de implementación: rectángulos para las entidades, rombos para las relaciones, óvalos para los atributos (subrayado = clave) y el triángulo «ES UN» para la especialización de `USUARIO` según su rol (cliente, vendedor o administrador; disjunta y total). El doble borde marca las entidades débiles (`IMAGEN_PRODUCTO`, `ITEM_PEDIDO`, `EVENTO_SEGUIMIENTO`) y sus relaciones identificadoras. La línea punteada es la relación lógica `CUPON`–`PEDIDO`, que el pedido guarda como `codigo_cupon` sin FOREIGN KEY. Las cardinalidades (1, N, M) están en rojo.

![MER conceptual en notación de Chen](diagramas/mer_chen.png)

- **Qué incluye:** 21 entidades de negocio y 32 relaciones, sacadas de las 38 FK del esquema en ejecución (commit `d5175f2`, verificado el 01/12/2026). Las tablas puente `resenas`, `resenas_vendedor`, `items_carrito` y `categorias_cupon` se dibujan como relaciones N:M (`RESEÑA`, `CALIFICA`, `AGREGA AL CARRITO`, `APLICA A`), con sus atributos propios.
- **Qué se simplifica:** el carrito también puede apartar un retazo (`items_carrito.retazo_id`) y la reseña de tienda puede citar el pedido (`resenas_vendedor.pedido_id`); para que el diagrama se pueda leer, esas FK opcionales solo se describen en la sección 3.
- **Qué no aparece:** las 12 tablas sin relaciones de negocio (contenido del inicio, configuración, auditoría, pagos Wompi y analítica ERP), listadas en la sección 3.2.

La versión vectorial es `diagramas/mer_chen.svg`. Se regenera con `python diagramas/fuentes/generar_mer_chen.py mer_chen.dot` y luego `dot -Kneato -Tsvg mer_chen.dot -o mer_chen.svg` (Graphviz).

### 2.1. Diagrama en Mermaid (se dibuja directamente en GitHub)

```mermaid
erDiagram
    USUARIOS ||--o{ DIRECCIONES_USUARIO : "guarda"
    USUARIOS |o--o{ ACTIVIDAD_RECIENTE : "genera"
    USUARIOS ||--o| PERFILES_VENDEDOR : "tiene perfil"
    PEDIDOS |o--o{ RESENAS_VENDEDOR : "se califica en"
    USUARIOS ||--o{ RESENAS_VENDEDOR : "califica"
    USUARIOS ||--o{ RESENAS_VENDEDOR : "recibe reseña"
    PRODUCTOS |o--o{ ALERTAS_VENDEDOR : "se alerta en"
    USUARIOS ||--o{ ALERTAS_VENDEDOR : "recibe alerta"
    CATEGORIAS |o--o{ PRODUCTOS : "clasifica"
    USUARIOS |o--o{ PRODUCTOS : "publica"
    PRODUCTOS ||--o{ IMAGENES_PRODUCTO : "tiene"
    PRODUCTOS ||--o{ RESENAS : "recibe"
    USUARIOS ||--o{ RESENAS : "escribe"
    PRODUCTOS |o--o{ LOTES_INVENTARIO : "recibe"
    PRODUCTOS ||--o{ ROLLOS_TEXTIL : "se almacena en"
    PRODUCTOS |o--o{ EVENTOS_MERMA : "registra merma"
    USUARIOS |o--o{ EVENTOS_MERMA : "registra"
    PRODUCTOS ||--o{ ITEMS_CARRITO : "está en"
    USUARIOS ||--o{ ITEMS_CARRITO : "agrega"
    USUARIOS |o--o{ PEDIDOS : "realiza"
    USUARIOS |o--o{ PEDIDOS : "despacha"
    PEDIDOS ||--|{ ITEMS_PEDIDO : "contiene"
    PRODUCTOS |o--o{ ITEMS_PEDIDO : "se vende en"
    CATEGORIAS |o--o{ CATEGORIAS_CUPON : "admite"
    CUPONES |o--o{ CATEGORIAS_CUPON : "aplica a"
    USUARIOS |o--o{ TICKETS_SOPORTE : "atiende"
    PEDIDOS |o--o{ TICKETS_SOPORTE : "se reclama en"
    USUARIOS |o--o{ TICKETS_SOPORTE : "abre"
    USUARIOS |o--o{ REPORTES_ERRORES : "atiende"
    PRODUCTOS |o--o{ REPORTES_ERRORES : "se reporta en"
    USUARIOS |o--o{ REPORTES_ERRORES : "reporta"
    PRODUCTOS ||--o{ RETAZOS : "se liquida en"
    ROLLOS_TEXTIL |o--o{ RETAZOS : "deja"
    PEDIDOS |o--o{ RETAZOS : "vende"
    RETAZOS |o--o{ ITEMS_PEDIDO : "se vende como"
    ROLLOS_TEXTIL |o--o{ ITEMS_PEDIDO : "se corta de"
    RETAZOS |o--o{ ITEMS_CARRITO : "está en"
    PEDIDOS ||--o{ EVENTOS_SEGUIMIENTO_PEDIDO : "registra hito"
    CUPONES |o..o{ PEDIDOS : "usa (sin FK)"
    SECCIONES_INICIO |o..o{ DIAPOSITIVAS_CARRUSEL : "pertenece a (sin FK)"
    USUARIOS {
        int id PK
        varchar nombre
        varchar correo UK
        varchar telefono
        varchar contrasena_hash
        varchar rol
        bool activo
        bool suspendido
        text motivo_suspension
        numeric tasa_comision
        timestamp registrado_en
        timestamp ultimo_acceso
    }
    DIRECCIONES_USUARIO {
        int id PK
        int usuario_id FK
        varchar etiqueta
        varchar nombre_destinatario
        varchar telefono
        text direccion
        varchar ciudad
        varchar departamento
        varchar codigo_postal
        bool predeterminada
        timestamp creado_en
    }
    ACTIVIDAD_RECIENTE {
        int id PK
        varchar tipo
        int usuario_id FK
        varchar nombre_usuario
        text accion
        timestamp creado_en
    }
    AUDITORIA_SISTEMA {
        int id PK
        int usuario_id
        varchar rol
        varchar accion
        varchar recurso
        varchar ip_origen
        text detalles
        timestamp fecha_creacion
    }
    PERFILES_VENDEDOR {
        int vendedor_id PK,FK
        varchar nombre_tienda
        varchar slug_tienda UK
        text descripcion_bio
        text url_avatar
        text url_portada
        varchar ciudad
        varchar pais
        varchar especialidad
        bool verificado
        text politica_envio
        numeric calificacion_promedio
        int total_resenas
        numeric total_ventas_metros
        timestamp actualizado_en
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
        varchar tipo_alerta
        varchar titulo
        text mensaje
        varchar sugerencia_accion
        numeric descuento_sugerido
        bool leida
        bool aplicada
        timestamp creado_en
    }
    CATEGORIAS {
        int id PK
        varchar nombre UK
        text descripcion
        timestamp creado_en
    }
    PRODUCTOS {
        int id PK
        varchar nombre
        int categoria_id FK
        numeric precio
        int vendedor_id FK
        text descripcion
        varchar material
        varchar ancho
        varchar peso
        text cuidados
        numeric stock
        bool destacado
        bool activo
        varchar estado_moderacion
        text motivo_rechazo
        bool es_nueva_coleccion
        bool es_exclusivo
        bool es_oferta
        numeric porcentaje_descuento
        numeric metros_vendidos
        numeric calificacion_promedio
        int total_resenas
        timestamp creado_en
        timestamp actualizado_en
    }
    IMAGENES_PRODUCTO {
        int id PK
        int producto_id FK
        text url_imagen
        int orden_visualizacion
    }
    RESENAS {
        int id PK
        int producto_id FK
        int usuario_id FK
        int calificacion
        text comentario
        timestamp creado_en
    }
    LOTES_INVENTARIO {
        int id PK
        int producto_id FK
        varchar numero_lote
        numeric metros_recibidos
        numeric metros_actuales
        numeric costo_por_metro
        varchar proveedor
        varchar estado
        date fecha_recepcion
        text notas
        timestamp creado_en
    }
    ROLLOS_TEXTIL {
        int id PK
        int producto_id FK
        varchar codigo_rollo UK
        numeric metraje_inicial
        numeric metraje_remanente
        varchar lote_tintoreria
        varchar estado
        varchar ubicacion_bodega
        timestamp creado_en
        timestamp actualizado_en
    }
    EVENTOS_MERMA {
        int id PK
        int producto_id FK
        varchar id_lote
        numeric metros_perdidos
        varchar motivo
        text descripcion
        numeric impacto_costo
        varchar responsable
        int usuario_id FK
        timestamp creado_en
    }
    UMBRALES_STOCK {
        int id PK
        varchar tipo_tela UK
        numeric metros_minimos
        bool alerta_activa
    }
    INVENTARIO_TELAS_ERP {
        int id PK
        varchar sku UK
        varchar nombre_tela
        varchar categoria
        varchar proveedor
        numeric metros_actuales
        numeric metros_minimos
        numeric costo_por_metro
        date fecha_ultima_reposicion
    }
    ITEMS_CARRITO {
        int id PK
        int usuario_id FK
        int producto_id FK
        int retazo_id FK
        varchar tipo_item
        numeric cantidad
        timestamp agregado_en
        timestamp actualizado_en
    }
    PEDIDOS {
        int id PK
        int usuario_id FK
        int vendedor_id FK
        varchar nombre_cliente
        varchar correo_cliente
        varchar telefono_cliente
        varchar documento_cliente
        text direccion_envio
        varchar ciudad_envio
        varchar departamento_envio
        numeric monto_total
        numeric subtotal
        numeric monto_impuesto
        numeric costo_envio
        numeric monto_descuento
        varchar codigo_cupon
        varchar estado
        varchar metodo_pago
        varchar estado_pago
        varchar referencia_pago UK
        bigint monto_centavos
        varchar moneda
        varchar wompi_transaccion_id
        timestamp pagado_en
        varchar transportadora
        varchar numero_guia
        varchar grupo_checkout
        numeric porcentaje_comision
        numeric monto_comision_admin
        numeric ganancia_neta_vendedor
        text notas
        timestamp creado_en
        timestamp actualizado_en
    }
    ITEMS_PEDIDO {
        int id PK
        int pedido_id FK
        int producto_id FK
        int retazo_id FK
        int rollo_id FK
        varchar tipo_item
        numeric cantidad
        numeric precio_por_metro
        numeric subtotal
    }
    RETAZOS {
        int id PK
        varchar codigo_retazo UK
        int producto_id FK
        int rollo_id FK
        numeric largo_metros
        numeric ancho_metros
        numeric precio_original
        numeric precio_liquidacion
        numeric porcentaje_descuento
        varchar estado
        varchar lote_tintoreria
        varchar ubicacion_bodega
        text notas
        int pedido_id FK
        timestamp creado_en
        timestamp vendido_en
        timestamp actualizado_en
    }
    EVENTOS_SEGUIMIENTO_PEDIDO {
        int id PK
        int pedido_id FK
        varchar estado
        varchar titulo
        text descripcion
        varchar ubicacion
        varchar responsable
        varchar codigo_rollo
        varchar transportadora
        varchar numero_guia
        timestamp creado_en
    }
    CUPONES {
        int id PK
        varchar codigo UK
        varchar tipo_descuento
        numeric valor_descuento
        timestamp expira_en
        numeric compra_minima
        int usos_maximos
        bool solo_primera_vez
        int conteo_usos
        bool activo
        timestamp creado_en
    }
    CATEGORIAS_CUPON {
        int id PK
        int cupon_id FK
        int categoria_id FK
    }
    EVENTOS_PAGO_WOMPI {
        int id PK
        varchar referencia_pago
        varchar transaccion_id
        varchar estado
        varchar origen
        varchar resultado
        text carga_util
        timestamp recibido_en
    }
    TICKETS_SOPORTE {
        int id PK
        int usuario_id FK
        int pedido_id FK
        varchar nombre_usuario
        varchar correo_usuario
        varchar categoria
        varchar asunto
        text descripcion
        varchar estado
        varchar prioridad
        int asignado_a FK
        timestamp creado_en
        timestamp actualizado_en
        timestamp resuelto_en
    }
    REPORTES_ERRORES {
        int id PK
        int vendedor_id FK
        varchar nombre_vendedor
        varchar correo_reportante
        varchar titulo
        varchar area
        varchar severidad
        int producto_id FK
        varchar nombre_producto
        text descripcion
        text pasos
        varchar estado
        varchar prioridad
        int asignado_a FK
        timestamp reportado_en
        timestamp resuelto_en
    }
    SECCIONES_INICIO {
        int id PK
        varchar clave UK
        varchar titulo
        varchar subtitulo
        bool activo
        int orden
        timestamp creado_en
    }
    DIAPOSITIVAS_CARRUSEL {
        int id PK
        varchar titulo
        varchar subtitulo
        text imagen
        varchar cta
        varchar clave_seccion
        bool activo
        int orden
        timestamp creado_en
    }
    BANNER_GLOBAL {
        int id PK
        bool activo
        text mensaje
        varchar tipo_banner
        timestamp actualizado_en
    }
    CONFIGURACION_SISTEMA {
        int id PK
        varchar clave UK
        text valor
        timestamp actualizado_en
    }
    METRICAS_VENTAS_ERP {
        int id PK
        date fecha_registro UK
        numeric ventas_reales
        numeric ventas_objetivo
        numeric margen_ganancia
        timestamp creado_en
    }
    VENTAS_DIARIAS {
        int id PK
        date fecha_venta UK
        numeric ventas_totales
        int pedidos_totales
        timestamp creado_en
    }
    VENTAS_REGION {
        int id PK
        varchar region UK
        varchar capital
        numeric ventas_totales
        int pedidos_totales
        numeric porcentaje
        timestamp creado_en
    }
    NOTIFICACIONES_SISTEMA_ERP {
        int id PK
        varchar tipo
        varchar titulo
        text mensaje
        bool leido
        timestamp creado_en
    }
```

## 3. Relaciones

| # | Tabla padre | Tabla hija (columna FK) | Cardinalidad | Significado | Al borrar el padre |
| :-: | :--- | :--- | :-: | :--- | :--- |
| 1 | `usuarios` | `direcciones_usuario.usuario_id` | 1 : 0..N | usuarios **guarda** direcciones_usuario | se borran en cascada |
| 2 | `usuarios` | `actividad_reciente.usuario_id` | 0..1 : 0..N | usuarios **genera** actividad_reciente | queda en NULL |
| 3 | `usuarios` | `perfiles_vendedor.vendedor_id` | 1 : 0..1 | usuarios **tiene perfil** perfiles_vendedor | se borran en cascada |
| 4 | `pedidos` | `resenas_vendedor.pedido_id` | 0..1 : 0..N | pedidos **se califica en** resenas_vendedor | queda en NULL |
| 5 | `usuarios` | `resenas_vendedor.usuario_id` | 1 : 0..N | usuarios **califica** resenas_vendedor | se borran en cascada |
| 6 | `usuarios` | `resenas_vendedor.vendedor_id` | 1 : 0..N | usuarios **recibe reseña** resenas_vendedor | se borran en cascada |
| 7 | `productos` | `alertas_vendedor.producto_id` | 0..1 : 0..N | productos **se alerta en** alertas_vendedor | se borran en cascada |
| 8 | `usuarios` | `alertas_vendedor.vendedor_id` | 1 : 0..N | usuarios **recibe alerta** alertas_vendedor | se borran en cascada |
| 9 | `categorias` | `productos.categoria_id` | 0..1 : 0..N | categorias **clasifica** productos | queda en NULL |
| 10 | `usuarios` | `productos.vendedor_id` | 0..1 : 0..N | usuarios **publica** productos | queda en NULL |
| 11 | `productos` | `imagenes_producto.producto_id` | 1 : 0..N | productos **tiene** imagenes_producto | se borran en cascada |
| 12 | `productos` | `resenas.producto_id` | 1 : 0..N | productos **recibe** resenas | se borran en cascada |
| 13 | `usuarios` | `resenas.usuario_id` | 1 : 0..N | usuarios **escribe** resenas | se borran en cascada |
| 14 | `productos` | `lotes_inventario.producto_id` | 0..1 : 0..N | productos **recibe** lotes_inventario | se borran en cascada |
| 15 | `productos` | `rollos_textil.producto_id` | 1 : 0..N | productos **se almacena en** rollos_textil | se borran en cascada |
| 16 | `productos` | `eventos_merma.producto_id` | 0..1 : 0..N | productos **registra merma** eventos_merma | se borran en cascada |
| 17 | `usuarios` | `eventos_merma.usuario_id` | 0..1 : 0..N | usuarios **registra** eventos_merma | queda en NULL |
| 18 | `productos` | `items_carrito.producto_id` | 1 : 0..N | productos **está en** items_carrito | se borran en cascada |
| 19 | `usuarios` | `items_carrito.usuario_id` | 1 : 0..N | usuarios **agrega** items_carrito | se borran en cascada |
| 20 | `usuarios` | `pedidos.usuario_id` | 0..1 : 0..N | usuarios **realiza** pedidos | queda en NULL |
| 21 | `usuarios` | `pedidos.vendedor_id` | 0..1 : 0..N | usuarios **despacha** pedidos | queda en NULL |
| 22 | `pedidos` | `items_pedido.pedido_id` | 1 : 1..N | pedidos **contiene** items_pedido | se borran en cascada |
| 23 | `productos` | `items_pedido.producto_id` | 0..1 : 0..N | productos **se vende en** items_pedido | queda en NULL |
| 24 | `categorias` | `categorias_cupon.categoria_id` | 0..1 : 0..N | categorias **admite** categorias_cupon | se borran en cascada |
| 25 | `cupones` | `categorias_cupon.cupon_id` | 0..1 : 0..N | cupones **aplica a** categorias_cupon | se borran en cascada |
| 26 | `usuarios` | `tickets_soporte.asignado_a` | 0..1 : 0..N | usuarios **atiende** tickets_soporte | queda en NULL |
| 27 | `pedidos` | `tickets_soporte.pedido_id` | 0..1 : 0..N | pedidos **se reclama en** tickets_soporte | queda en NULL |
| 28 | `usuarios` | `tickets_soporte.usuario_id` | 0..1 : 0..N | usuarios **abre** tickets_soporte | queda en NULL |
| 29 | `usuarios` | `reportes_errores.asignado_a` | 0..1 : 0..N | usuarios **atiende** reportes_errores | queda en NULL |
| 30 | `productos` | `reportes_errores.producto_id` | 0..1 : 0..N | productos **se reporta en** reportes_errores | queda en NULL |
| 31 | `usuarios` | `reportes_errores.vendedor_id` | 0..1 : 0..N | usuarios **reporta** reportes_errores | queda en NULL |
| 32 | `productos` | `retazos.producto_id` | 1 : 0..N | productos **se liquida en** retazos | se borran en cascada |
| 33 | `rollos_textil` | `retazos.rollo_id` | 0..1 : 0..N | rollos_textil **deja** retazos | queda en NULL |
| 34 | `pedidos` | `retazos.pedido_id` | 0..1 : 0..N | pedidos **vende** retazos | queda en NULL |
| 35 | `retazos` | `items_pedido.retazo_id` | 0..1 : 0..N | retazos **se vende como** items_pedido | queda en NULL |
| 36 | `rollos_textil` | `items_pedido.rollo_id` | 0..1 : 0..N | rollos_textil **se corta de** items_pedido | queda en NULL |
| 37 | `retazos` | `items_carrito.retazo_id` | 0..1 : 0..N | retazos **está en** items_carrito | queda en NULL |
| 38 | `pedidos` | `eventos_seguimiento_pedido.pedido_id` | 1 : 0..N | pedidos **registra hito** eventos_seguimiento_pedido | se borran en cascada |

Notas sobre las relaciones:

- `usuarios` participa con distintos papeles: como **cliente** (`pedidos.usuario_id`, `resenas`, `items_carrito`, `resenas_vendedor.usuario_id`), como **vendedor** (`productos.vendedor_id`, `pedidos.vendedor_id`, `perfiles_vendedor`, `alertas_vendedor`, `reportes_errores.vendedor_id`) y como **personal de soporte** (`asignado_a` en tickets y reportes). El papel depende de la columna `rol`.
- `perfiles_vendedor.vendedor_id` es a la vez llave primaria y foránea: cada vendedor tiene como máximo un perfil de tienda.
- `resenas_vendedor` tiene `UNIQUE (vendedor_id, usuario_id)`: un cliente califica una tienda una sola vez.
- `categorias_cupon` es una tabla intermedia que resuelve la relación muchos a muchos entre `cupones` y `categorias`.
- `items_pedido` guarda `precio_por_metro` al momento de la compra, así el histórico no cambia si luego sube el precio del producto. `tipo_item` distingue una tela por metro (`TELA`) de un retazo de precio cerrado (`RETAZO`, con `retazo_id`).
- `retazos` guarda sobrantes de menos de 1 m (`CHECK largo_metros < 1.00`) con su precio de liquidación; su `estado` solo admite `DISPONIBLE`, `RESERVADO` o `VENDIDO`.
- La cardinalidad 1..N de `pedidos → items_pedido` es una regla de negocio (no hay pedidos vacíos); la base de datos no la puede forzar.

### 3.1. Relaciones lógicas (sin FOREIGN KEY)

| Tabla hija.columna | Apunta a | Riesgo |
| :--- | :--- | :--- |
| `pedidos.codigo_cupon` | `cupones.codigo` | Se puede guardar un código de cupón que no existe o que luego se borra. |
| `diapositivas_carrusel.clave_seccion` | `secciones_inicio.clave` | Una diapositiva puede quedar asociada a una sección inexistente y no mostrarse. |

### 3.2. Tablas independientes

Estas tablas no tienen llaves foráneas porque se consultan por clave, fecha, referencia o código:

- **Usuarios y acceso:** `auditoria_sistema`
- **Inventario:** `umbrales_stock`, `inventario_telas_erp`
- **Ventas:** `eventos_pago_wompi`
- **Contenido del inicio y configuración:** `secciones_inicio`, `diapositivas_carrusel`, `banner_global`, `configuracion_sistema`
- **Analítica (ERP):** `metricas_ventas_erp`, `ventas_diarias`, `ventas_region`, `notificaciones_sistema_erp`

`auditoria_sistema.usuario_id` no tiene FK a propósito, para conservar el rastro aunque se borre el usuario.

## 4. Observaciones del esquema (para corregir o justificar)

1. **`retazos` no está en `01_esquema_espanol.sql`.** La crean `MigradorEsquemaPagos` (al arrancar el backend) y `03_migracion_retazos_y_precision.sql`. Una instalación con Docker tiene la tabla, pero sin los retazos de demostración ni las vistas y triggers de `04`, porque Docker solo ejecuta `01` y `02` (ver documento 06, sección 8.4). Conviene mover el `CREATE TABLE retazos` a `01`.
2. **FK opcionales que deberían ser obligatorias.** `lotes_inventario.producto_id`, `eventos_merma.producto_id` y las dos columnas de `categorias_cupon` admiten NULL; un lote o una merma sin producto no tiene sentido.
3. **Falta una restricción UNIQUE compuesta.** `items_carrito` ya tiene `UNIQUE (usuario_id, producto_id)`, pero nada impide repetir la misma pareja en `categorias_cupon(cupon_id, categoria_id)`.
4. **Valores libres en columnas de estado.** `usuarios.rol` tiene `CHECK`, pero `pedidos.estado`, `pedidos.estado_pago` y `tickets_soporte.estado` son `VARCHAR` sin `CHECK`; un error de escritura crea un estado nuevo.
5. **Inventario duplicado.** `inventario_telas_erp` repite datos de `productos` y `lotes_inventario` (nombre, categoría como texto, costo por metro) sin relación con ellas.
