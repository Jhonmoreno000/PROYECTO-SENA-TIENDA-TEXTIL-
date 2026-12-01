# Arquitectura de Software, Modelo C4 y Backend Java
**Proyecto:** Plataforma Distribuida de Comercializacion y Control Logistico Textil (D&D Textil)  
**Programa de Formacion:** Tecnologo en Analisis y Desarrollo de Software (ADSO) - SENA  
**Estandares:** Clean Architecture, Domain-Driven Design (DDD), Modelo C4 (Simon Brown), Principios SOLID  
**Version:** 2.0.0 - Documentacion Tecnica Oficial  

---

## 1. Vision General del Backend

El backend de **D&D Textil** es un servicio corporativo desarrollado en **Java 21 (Vanilla Java)** de alto rendimiento, disenado especificamente para eliminar la sobrecarga de memoria y dependencias de marcos de trabajo pesados como Spring Boot o Jakarta EE. Su arquitectura soporta un Marketplace Multi-Vendedor (Comision + Venta), algoritmo de exclusividad VIP y aislamiento antifraude RBAC sobre `22` modelos de dominio, `8` servicios de aplicacion, `12` DAO JDBC (mas `JdbcRepositorioUsuarioImpl` y 2 migradores de esquema) y `ManejadorBase` con `17` manejadores HTTP. 

### Caracteristicas Fundamentales del Diseno:
1. **Servidor HTTP Embebido de Alto Rendimiento:** Utiliza `com.sun.net.httpserver.HttpServer` configurado con un **Pool de Hilos Concurrente** (`Executors.newFixedThreadPool`) con un minimo de 32 hilos y escalable segun los nucleos de procesamiento (`Runtime.getRuntime().availableProcessors() * 8`). Esto garantiza la atencion simultanea de cientos de peticiones sin congelamiento de sockets.
2. **Pool de Conexiones JDBC propio:** `Conexion.java` mantiene un pool acotado (`ArrayBlockingQueue`) de conexiones fisicas hacia PostgreSQL: 24 por defecto (`DB_POOL_SIZE`, minimo 8), con espera limitada cuando el pool esta lleno y devolucion automatica en bloques `try-with-resources`. No se usa HikariCP (en `lib/` solo estan Gson, PDFBox y el driver de PostgreSQL).
3. **Serializacion y Deserializacion JSON Segura:** Utiliza **Google Gson** para la transformacion bidireccional entre payloads JSON y modelos POJO del dominio, con anotaciones `@SerializedName` que garantizan compatibilidad bilingue y desacoplamiento de nombres de red.
4. **Arquitectura Limpia (Clean Architecture) Hibrida:** El codigo se organiza en tres capas independientes (**Dominio**, **Aplicacion** e **Infraestructura**), aplicando estrictamente el principio de inversion de dependencias para que las reglas de negocio no dependan de la base de datos ni del transporte HTTP.

---

## 2. Estructura Exhaustiva de Capas y Paquetes

La distribucion fisica del codigo fuente en `tienda digital de telas/backend-java/servidor-api/src/` se estructura de la siguiente manera:

```text
src/
 |
 +-- dominio/
 |    +-- modelos/                    # 23 Entidades puras y objetos de valor
 |    |    +-- RolloTextil.java       # Trazabilidad por rollo fisico y tintoreria
 |    |    +-- Retazo.java            # Sobrante de menos de 1 m con precio de liquidacion
 |    |    +-- Producto.java          # Ficha tecnica textil, VIP y moderacion
 |    |    +-- Usuario.java           # Cuenta de usuario con rol RBAC, estado y tasa_comision
 |    |    +-- PerfilVendedor.java    # Perfil de tienda tipo red social (portada, avatar, bio, politicas)
 |    |    +-- ResenaVendedor.java    # Calificaciones y comentarios verificados sobre tiendas
 |    |    +-- AlertaVendedor.java    # Alertas reales de oportunidad VIP, stock bajo y reporte de mermas
 |    |    +-- Pedido.java            # Pedido con grupo_checkout, comision y ganancia neta (los llena PedidoDAO)
 |    |    +-- TransaccionWompi.java  # Eventos de pasarela y conciliacion financiera
 |    |    +-- LoteInventario.java    # Lote de compra a proveedores de tejeduria
 |    |    +-- EventoMerma.java       # Registro de retazos liquidados y mermas tecnicas
 |    |    +-- Cupon.java             # Reglas de cupones de descuento (porcentaje o fijo)
 |    |    +-- ItemCarrito.java       # Items temporales vinculados al carrito de compra
 |    |    +-- Resena.java            # Calificaciones y comentarios de clientes en productos
 |    |    +-- TicketSoporte.java     # Reclamos de garantia y devoluciones
 |    |    +-- UmbralStock.java       # Alertas minimas de metros por tela/categoria
 |    |    +-- ReporteError.java      # Reportes de incidencias tecnicas
 |    |    +-- DiapositivaCarrusel.java # Banners del carrusel dinamico de la tienda
 |    |    +-- SeccionInicio.java     # Secciones modulares de la pagina principal
 |    |    +-- BannerGlobal.java      # Barra de anuncios superior configurable
 |    |    +-- VentaDiaria.java       # Consolidado de ventas diarias para graficos
 |    |    +-- VentaRegion.java       # Distribucion porcentual de despachos por departamento
 |    |    +-- ActividadReciente.java # Pistas de auditoria administrativa
 |    +-- repositorios/               # Interfaces abstractas de persistencia
 |    |    +-- RepositorioUsuario.java # Contrato de persistencia de usuarios
 |    +-- excepciones/                # Excepciones de negocio
 |         +-- ExcepcionDominio.java  # Excepcion controlada para violacion de reglas
 |
 +-- aplicacion/
 |    +-- servicios/                  # 8 Servicios de aplicacion y logica de negocio
 |         +-- ServicioCorteTextil.java        # Motor de validacion continua, mermas y tarifas
 |         +-- ServicioAutenticacion.java      # Hash PBKDF2 con sal (respaldo SHA-256), filtro PCI y validacion de roles
 |         +-- ServicioExclusividadVIP.java    # Algoritmo de elegibilidad VIP y alertas de oportunidad
 |         +-- ServicioCriptoWompi.java        # Firmas de integridad y checksum SHA-256 de webhooks
 |         +-- ServicioFactura.java            # Generador de facturas electronicas simuladas
 |         +-- ServicioEtiquetasBodega.java    # Generacion de etiquetas termicas 100x50mm con QR
 |         +-- ServicioNotificacionesEmail.java # Despacho de correos transaccionales
 |         +-- VerificadorIdentidadSSO.java    # Interfaz para validacion OAuth / OIDC
 |
 +-- infraestructura/
 |    +-- configuracion/              # 4 Configuradores de entorno, DB, SSO y Wompi
 |    |    +-- Conexion.java          # Pool de conexiones propio (ArrayBlockingQueue) y driver PostgreSQL
 |    |    +-- ConfiguracionEntorno.java
 |    |    +-- ConfiguracionSSO.java
 |    |    +-- ConfiguracionWompi.java
 |    +-- seguridad/
 |    |    +-- TokenSesion.java       # Emision y validacion de tokens HMAC-SHA256
 |    |    +-- VerificadorIdentidadSSOHttp.java # Verificacion Google / Microsoft Identity
 |    +-- persistencia/jdbc/          # 13 DAO, JdbcRepositorioUsuarioImpl y 2 migradores de esquema
 |    |    +-- JdbcRepositorioUsuarioImpl.java # Implementacion del contrato RepositorioUsuario
 |    |    +-- ProductoDAO.java                # Catalogo, fichas textiles y comparador de competencia
 |    |    +-- TiendaVendedorDAO.java          # Perfiles de tienda, resenas de vendedor y alertas reales
 |    |    +-- PedidoDAO.java                  # Pedidos con SELECT FOR UPDATE y division por vendedor (POST /api/pedidos)
 |    |    +-- InventarioDAO.java              # Rollos, lotes, mermas y reportes reales
 |    |    +-- RetazoDAO.java                  # Catalogo de retazos, registro manual y cambio de estado
 |    |    +-- PagoWompiDAO.java               # Idempotencia y auditoria de eventos Wompi
 |    |    +-- MigradorEsquemaMarketplace.java # Idempotent DDL de tablas/columnas marketplace
 |    |    +-- MigradorEsquemaPagos.java       # Idempotent DDL de pagos, direcciones, seguimiento y tabla retazos
 |    |    +-- CarritoDAO.java                 # Persistencia de items de carrito por usuario
 |    |    +-- CuponDAO.java                   # Validacion de codigos promocionales
 |    |    +-- SoporteDAO.java                 # Administracion de tickets y reportes de fallo
 |    |    +-- ResenasDAO.java                 # Persistencia de resenas de producto
 |    |    +-- CarruselDAO.java                # Gestion de diapositivas
 |    |    +-- SeccionesInicioDAO.java         # Configuracion de secciones dinamicas
 |    |    +-- ConfiguracionDAO.java           # Parametros globales del sistema
 |    +-- api/
 |         +-- ServidorApi.java       # Servidor HTTP central (Java 21 HttpServer), enrutamiento y DI manual
 |         +-- manejadores/           # ManejadorBase + 18 controladores REST (rutas en espanol con alias en ingles)
 |              +-- ManejadorBase.java              # Limite de peticiones, CORS, Correlation-ID, tamano de cuerpo e identidad del token
 |              +-- ManejadorAutenticacion.java     # /api/iniciar-sesion, /api/registro, /api/autenticacion/sso
 |              +-- ManejadorProductos.java         # /api/productos, /competencia, /moderar (precios protegidos)
 |              +-- ManejadorTiendas.java           # /api/tiendas*, /api/vendedor/alertas*, /api/clientes/elegibilidad-vip
 |              +-- ManejadorPedidos.java           # /api/pedidos (crear solo cliente; division por vendedor en PedidoDAO)
 |              +-- ManejadorPagosWompi.java        # /api/pagos/intencion, /confirmar, /estado, /webhook
 |              +-- ManejadorFactura.java           # /api/facturas, /api/facturas/{id} (PDF)
 |              +-- ManejadorCarrito.java           # /api/carrito
 |              +-- ManejadorCupones.java           # /api/cupones
 |              +-- ManejadorInventario.java        # /api/inventario/* (lotes, rollos, mermas, corte, etiqueta, notificaciones)
 |              +-- ManejadorRetazos.java           # /api/retazos (alias /api/remnants)
 |              +-- ManejadorUsuarios.java          # /api/usuarios, direcciones, rol y estado
 |              +-- ManejadorSoporte.java           # /api/soporte/tickets, /api/soporte/errores
 |              +-- ManejadorResenas.java           # /api/resenas (publicar exige sesion)
 |              +-- ManejadorCarrusel.java          # /api/carrusel
 |              +-- ManejadorSeccionesInicio.java   # /api/secciones-inicio
 |              +-- ManejadorConfiguracion.java     # /api/configuracion
 |              +-- ManejadorArchivosEstaticos.java # /uploads/* con prevencion de path traversal
 |              +-- ManejadorSalud.java             # /health/live, /health/ready, /api/salud
 |
 +-- App.java                         # Punto de entrada de la aplicacion
 +-- SembradorDatosPrueba.java        # Sembrador de datos de prueba (4 vendedores, clientes y administrador)
 +-- PruebasReglasNegocioTextil.java  # Suite 1: Reglas textiles (14 pruebas)
 +-- PruebasSeguridadIntegridad.java  # Suite 2: Seguridad HMAC, RBAC e integridad (21 pruebas)
 +-- PruebasConcurrenciaYPagos.java   # Suite 3: Concurrencia multihilo y Wompi (11 pruebas)
 +-- PruebasContratoApi.java          # Suite 4: Validacion de contrato OpenAPI (9 pruebas)
 +-- PruebasMarketplace.java          # Suite 5: Marketplace, VIP, comisiones y antifraude (8 pruebas)
 +-- PruebasWebSocket.java            # Suite 6: Canal WebSocket del puerto 8082 (4 pruebas)
```

---

## 3. Modelo C4 - Diagramas de Arquitectura

### 3.1. Nivel 1: Diagrama de Contexto del Sistema

A continuación se presenta el **Diagrama de Contexto (Nivel 1)** del Ecosistema D&D Textil, organizado formalmente con delimitación de límites, roles de usuario, plataforma central y servicios externos integrados:

```mermaid
flowchart TD
    classDef personStyle fill:#08427B,stroke:#052e56,stroke-width:2px,color:#ffffff,font-family:sans-serif;
    classDef coreSystem fill:#1168BD,stroke:#0b4884,stroke-width:2px,color:#ffffff,font-family:sans-serif;
    classDef extSystem fill:#4B5563,stroke:#374151,stroke-width:2px,color:#ffffff,font-family:sans-serif;

    subgraph Actores ["Actores del Sistema (Usuarios)"]
        direction LR
        cliente["Cliente / Confeccionista<br/><b>[Persona]</b><br/>Consulta catálogo textil, calcula metrajes,<br/>realiza compras fraccionadas y rastrea envíos."]:::personStyle
        vendedor["Asesor Comercial / Vendedor<br/><b>[Persona]</b><br/>Publica telas en catálogo, monitorea inventario<br/>y analiza comisiones y métricas."]:::personStyle
        vendedorExt["Vendedores / Proveedores Externos<br/><b>[Persona]</b><br/>Editan su perfil de tienda tipo red social,<br/>gestionan precios, rollos, cortes y alertas VIP."]:::personStyle
        admin["Administrador del Sistema<br/><b>[Persona]</b><br/>Monitorea finanzas, modera catálogo,<br/>gestiona cupones y audita seguridad."]:::personStyle
    end

    subgraph Plataforma ["Plataforma Central"]
        sistemaTextil["Ecosistema D&D Textil<br/><b>[Sistema de Software]</b><br/>Plataforma web y móvil para comercialización textil,<br/>reserva concurrente de rollos físicos y gestión logística."]:::coreSystem
    end

    subgraph Externos ["Sistemas Externos"]
        direction LR
        pasarelaPagos["Pasarela de Pagos (Wompi Bancolombia / PSE)<br/><b>[Sistema Externo]</b><br/>Procesa pagos seguros con tarjeta y transferencias;<br/>notifica confirmación mediante Webhooks SHA-256."]:::extSystem
        servicioMensajeria["Servicio de Notificaciones (Twilio / SendGrid)<br/><b>[Sistema Externo]</b><br/>Transmite correos electrónicos y mensajes SMS<br/>con órdenes de corte y guías de despacho."]:::extSystem
    end

    cliente -->|"1. Navega catálogo, compra telas y radica tickets<br/>[HTTPS / JSON]"| sistemaTextil
    vendedor -->|"2. Publica telas y gestiona inventario<br/>[HTTPS / JSON]"| sistemaTextil
    vendedorExt -->|"3. Administra tiendas, telas, precios y rollos<br/>[Panel Vendedor / HTTPS]"| sistemaTextil
    admin -->|"4. Supervisa transacciones, finanzas y usuarios<br/>[HTTPS / JSON]"| sistemaTextil

    sistemaTextil -->|"5. Solicita cobros y procesa confirmaciones<br/>[HTTPS REST / Webhooks]"| pasarelaPagos
    sistemaTextil -->|"6. Envía notificaciones de corte y despacho<br/>[API REST Asíncrona]"| servicioMensajeria
```

---

### 3.2. Nivel 2: Diagrama de Contenedores

A continuación se ilustra la interacción entre los contenedores de software que conforman el ecosistema (SPA en React 18, App Android complementaria, Backend en Java 21, Base de Datos PostgreSQL 17 y Almacenamiento Multimedia):

```mermaid
flowchart TD
    classDef actorStyle fill:#08427B,stroke:#052e56,stroke-width:2px,color:#ffffff,font-family:sans-serif;
    classDef containerStyle fill:#1168BD,stroke:#0b4884,stroke-width:2px,color:#ffffff,font-family:sans-serif;
    classDef dbStyle fill:#1e3a8a,stroke:#172554,stroke-width:2px,color:#ffffff,font-family:sans-serif;
    classDef extStyle fill:#4B5563,stroke:#374151,stroke-width:2px,color:#ffffff,font-family:sans-serif;

    subgraph Usuarios ["Capa de Usuarios"]
        direction LR
        userWeb["Clientes, Vendedores y Administradores<br/><b>[Navegadores de Escritorio / Móviles]</b>"]:::actorStyle
        userBodega["Proveedores Externos (Vendedores)<br/><b>[Navegador Web — /vendedor/*]</b>"]:::actorStyle
    end

    subgraph CapaPresentacion ["1. Capa de Presentación (Frontend & Móvil)"]
        direction LR
        frontendWeb["Single Page Application (SPA)<br/><b>[React 18 + Vite + TailwindCSS]</b><br/>Interfaz reactiva con catálogo interactivo,<br/>simulador de metraje, carrito y paneles de rol.<br/><i>Puerto 3001</i>"]:::containerStyle
        appMovil["App Android<br/><b>[Capacitor + WebView]</b><br/>Empaqueta la misma SPA<br/>para celulares y tablets."]:::containerStyle
    end

    subgraph CapaLogica ["2. Capa de Lógica de Negocio (Backend)"]
        backendApi["Backend Java Corporativo<br/><b>[Java 21 Vanilla + HttpServer]</b><br/>Servidor HTTP con pool concurrente escalable (mín. 32 hilos),<br/>Clean Architecture, Marketplace, motor textil y PBKDF2.<br/><i>Puerto 8081</i>"]:::containerStyle
    end

    subgraph CapaPersistencia ["3. Capa de Almacenamiento y Datos"]
        direction LR
        postgresDb[("Base de Datos Relacional<br/><b>[PostgreSQL 17]</b><br/>34 tablas normalizadas en 3FN y 38 FKs,<br/>transacciones ACID y bloqueos SELECT FOR UPDATE.<br/><i>Puerto 5432</i>")]:::dbStyle
        volumenUploads[("Almacenamiento Multimedia<br/><b>[Volumen Persistente Docker]</b><br/>Persistencia en disco de imágenes de telas y recibos.<br/><i>Ruta: /app/uploads</i>")]:::dbStyle
    end

    subgraph CapaIntegraciones ["4. Servicios Externos Integrados"]
        direction LR
        pasarelaWompi["Pasarela de Pagos (Wompi Bancolombia)<br/><b>[Servicio Externo]</b><br/>Cobro seguro con tarjetas/PSE y webhooks."]:::extStyle
        notificaciones["Servicio de Notificaciones<br/><b>[Servicio Externo]</b><br/>SendGrid / Twilio para correos y SMS."]:::extStyle
    end

    userWeb -->|"Interactúa vía interfaz web<br/>[HTTPS]"| frontendWeb
    userBodega -->|"Administra tienda, precios y rollos<br/>[Panel Vendedor HTTPS]"| frontendWeb

    frontendWeb -->|"Peticiones HTTP REST<br/>[JSON / HTTPS con CORS]"| backendApi
    appMovil -->|"Consultas QR y despacho<br/>[JSON / HTTPS]"| backendApi

    backendApi -->|"Consultas relacionales y reservas atómicas<br/>[JDBC / pool propio]"| postgresDb
    backendApi -->|"Lectura y escritura de fotografías<br/>[I/O Sistema de Archivos]"| volumenUploads

    backendApi -->|"Solicitudes de pago y validación de firma<br/>[HTTPS REST]"| pasarelaWompi
    backendApi -->|"Envío de guías y alertas automáticas<br/>[API REST Asíncrona]"| notificaciones
```

---

### 3.3. Nivel 3: Diagrama de Componentes (Modulo de Inventario y Corte Textil)

A continuación se detalla la arquitectura de componentes interna del Backend Java, reflejando estrictamente la separación de responsabilidades de **Clean Architecture** (Infraestructura HTTP, Casos de Uso, Entidades de Dominio, Persistencia JDBC y Base de Datos):

```mermaid
flowchart TD
    classDef httpStyle fill:#1e3a8a,stroke:#3b82f6,stroke-width:2px,color:#ffffff,font-family:sans-serif;
    classDef appStyle fill:#065f46,stroke:#10b981,stroke-width:2px,color:#ffffff,font-family:sans-serif;
    classDef domainStyle fill:#581c87,stroke:#a855f7,stroke-width:2px,color:#ffffff,font-family:sans-serif;
    classDef daoStyle fill:#7c2d12,stroke:#f97316,stroke-width:2px,color:#ffffff,font-family:sans-serif;
    classDef dbStyle fill:#0f172a,stroke:#64748b,stroke-width:2px,color:#ffffff,font-family:sans-serif;

    subgraph CapaHTTP ["1. Capa de Infraestructura HTTP (Controladores REST)"]
        direction TB
        ManejadorBase["ManejadorBase<br/>• RateLimiting (1200 req/min)<br/>• Validación CORS y Encabezados<br/>• Filtro X-Correlation-ID"]:::httpStyle
        
        subgraph HandlersEspecializados ["Manejadores Especializados (18 Controladores REST)"]
            direction LR
            ManejadorAuth["ManejadorAutenticacion<br/>(/api/login, /api/register)"]:::httpStyle
            ManejadorProd["ManejadorProductos<br/>(/api/productos, competencia, moderar)"]:::httpStyle
            ManejadorTiendas["ManejadorTiendas<br/>(/api/tiendas, /vendedor/alertas, VIP)"]:::httpStyle
            ManejadorPed["ManejadorPedidos & Pagos<br/>(/api/pedidos, /api/pagos)"]:::httpStyle
            ManejadorInv["ManejadorInventario<br/>(/api/inventario, rollos, notificar-stock)"]:::httpStyle
        end
        HandlersEspecializados -.->|Heredan control| ManejadorBase
    end

    subgraph CapaAplicacion ["2. Capa de Aplicación (Servicios y Casos de Uso)"]
        direction LR
        ServicioAuth["ServicioAutenticacion<br/>• hashearContrasena()<br/>• validarCredenciales()"]:::appStyle
        ServicioCorte["ServicioCorteTextil<br/>• validarMetrajeContinuo()<br/>• procesarCorteYRemanente()<br/>• calcularTarifaEscalonada()"]:::appStyle
        ServicioVIP["ServicioExclusividadVIP<br/>• evaluarElegibilidad()<br/>• alertasOportunidad()"]:::appStyle
        ServicioWompi["ServicioCriptoWompi<br/>• generarFirmaIntegridad()<br/>• validarChecksumWebhook()"]:::appStyle
        ServicioFac["ServicioFactura<br/>• generarFacturaXmlSimulada()"]:::appStyle
    end

    subgraph CapaDominio ["3. Capa de Dominio (23 Entidades Puras)"]
        direction LR
        Rollo["RolloTextil & LoteInventario<br/>(codigo, metros, lote_tintoreria)"]:::domainStyle
        Producto["Producto & PerfilVendedor<br/>(precio, ancho, peso, stock, tienda)"]:::domainStyle
        Pedido["Pedido<br/>(grupo_checkout, comision_admin, neto_vendedor)"]:::domainStyle
        Merma["EventoMerma & AlertaVendedor<br/>(mermas, stock_bajo, vip_recomendado)"]:::domainStyle
    end

    subgraph CapaPersistencia ["4. Capa de Persistencia (13 DAO y pool propio)"]
        direction LR
        RepoUsuario["JdbcRepositorioUsuarioImpl<br/>(Cuentas RBAC)"]:::daoStyle
        ProductoDAO["ProductoDAO<br/>(Fichas Textiles y Competencia)"]:::daoStyle
        TiendaDAO["TiendaVendedorDAO<br/>(Perfiles, Reseñas y Alertas)"]:::daoStyle
        PedidoDAO["PedidoDAO<br/>(FOR UPDATE y division por vendedor)"]:::daoStyle
        InventarioDAO["InventarioDAO<br/>(Rollos, Lotes y Mermas)"]:::daoStyle
        PagoWompiDAO["PagoWompiDAO<br/>(Auditoría Webhooks)"]:::daoStyle
        ConexionPool[("Conexion (pool propio)<br/>24 conexiones por defecto")]:::daoStyle
    end

    subgraph MotorPostgres ["5. Base de Datos"]
        PostgresDB[("PostgreSQL 17<br/>34 Tablas 3FN · 38 FKs · SELECT FOR UPDATE")]:::dbStyle
    end

    %% Invocaciones entre capas
    ManejadorAuth -->|Invoca| ServicioAuth
    ManejadorProd -->|Consulta y modera catálogo| ProductoDAO
    ManejadorTiendas -->|Gestiona tiendas y reseñas| TiendaDAO
    ManejadorTiendas -->|Evalúa recurrencia y genera alertas| ServicioVIP
    ManejadorPed -->|Ejecuta validación y corte| ServicioCorte
    ManejadorPed -->|Calcula firma y valida pago| ServicioWompi
    ManejadorPed -->|Genera XML| ServicioFac
    ManejadorInv -->|Aplica reglas de fraccionamiento| ServicioCorte
    ManejadorInv -->|Notifica stock/mermas| TiendaDAO

    ServicioCorte -->|Manipula ciclo de vida| Rollo
    ServicioCorte -->|Genera registro| Merma
    ServicioCorte -->|Actualiza metros| InventarioDAO
    ServicioVIP -->|Consulta frecuencia compras| TiendaDAO
    ServicioAuth -->|Consulta usuarios| RepoUsuario
    ServicioWompi -->|Registra evento con Savepoint| PagoWompiDAO

    ManejadorPed -->|POST /api/pedidos: sub-pedidos y comisión, sin uso desde el checkout| PedidoDAO

    RepoUsuario --> ConexionPool
    ProductoDAO --> ConexionPool
    TiendaDAO --> ConexionPool
    PedidoDAO --> ConexionPool
    InventarioDAO --> ConexionPool
    PagoWompiDAO --> ConexionPool

    ConexionPool -->|Sentencias SQL Preparadas| PostgresDB
```

---

### 3.4. Nivel 4: Diagrama de Despliegue del Sistema (Mapa de Despliegue)

A continuación se ilustra la **Topología Física y de Red del Despliegue**, detallando los nodos de hardware, contenedores Docker, puertos de comunicación, políticas de aislamiento y servicios en la nube:

```mermaid
flowchart TD
    classDef clientNode fill:#08427B,stroke:#052e56,stroke-width:2px,color:#ffffff,font-family:sans-serif;
    classDef hostNode fill:#0f172a,stroke:#334155,stroke-width:2px,color:#ffffff,font-family:sans-serif;
    classDef containerNode fill:#1168BD,stroke:#0b4884,stroke-width:2px,color:#ffffff,font-family:sans-serif;
    classDef dbNode fill:#1e3a8a,stroke:#172554,stroke-width:2px,color:#ffffff,font-family:sans-serif;
    classDef volNode fill:#d97706,stroke:#b45309,stroke-width:2px,color:#ffffff,font-family:sans-serif;
    classDef cloudNode fill:#4B5563,stroke:#374151,stroke-width:2px,color:#ffffff,font-family:sans-serif;

    subgraph DispositivosClientes ["1. Nodos de Cliente y Dispositivos de Acceso"]
        direction LR
        cliWeb["PC / Portátil Cliente<br/><b>[Navegador Web: Chrome/Firefox/Safari]</b><br/>React 18 SPA, Catálogo interactivo,<br/>simulador de metraje y Checkout."]:::clientNode
        cliMovil["Smartphone Cliente / Vendedor<br/><b>[Navegador Móvil / App Android]</b><br/>SPA responsiva y lector de códigos QR<br/>para consulta y despacho de pedidos."]:::clientNode
        cliAdmin["Terminal Administrativa<br/><b>[Navegador de Gestión]</b><br/>Paneles ERP, analítica comercial,<br/>gestión de inventario y moderación."]:::clientNode
    end

    subgraph HostDocker ["2. Servidor Host de Aplicación (Docker Host / VPS / Cloud)"]
        direction TB

        subgraph RedFrontend ["RED DOCKER: frontend-net (Bridge Público - Puerto 3001)"]
            contFrontend["Contenedor: frontend<br/><b>[nginx:alpine]</b><br/>Sirve la Single Page Application (SPA React 18 / Vite).<br/><i>Puerto Expuesto al Host: 3001:80</i>"]:::containerNode
        end

        subgraph RedBackend ["RED DOCKER: backend-net (Bridge Interno Defensivo Aislado)"]
            direction TB
            contBackend["Contenedor: backend-java<br/><b>[Eclipse Temurin JRE/JDK 21]</b><br/>Vanilla Java 21 HttpServer (Pool escalable mín. 32 Hilos)<br/>Clean Architecture, Marketplace, motor textil y PBKDF2.<br/><i>Puerto Expuesto al Host: 8081:8081</i>"]:::containerNode

            contPostgres[("Contenedor: postgres<br/><b>[postgres:17]</b><br/>34 tablas relacionales 3FN y 38 FKs, transacciones ACID,<br/>bloqueos pesimistas SELECT FOR UPDATE e índices B-Tree.<br/><i>Puerto Interno: 5432 (Sin exposición externa)</i>")]:::dbNode
        end

        subgraph AlmacenamientoPersistente ["Volúmenes Persistentes de Host"]
            direction LR
            volData[("postgres_data<br/>Persistencia física de base de datos<br/>/var/lib/postgresql/data")]:::volNode
            volUploads[("uploads_media<br/>Fotografías de telas y comprobantes Base64/PNG<br/>/app/uploads")]:::volNode
        end
    end

    subgraph ServiciosNube ["3. Servicios Externos e Infraestructura Cloud"]
        direction TB
        wompiCloud["Pasarela de Pagos Wompi Bancolombia<br/><b>[Servidor Externo PCI-DSS]</b><br/>Procesamiento de pagos con tarjetas y PSE.<br/>Callbacks y Webhooks firmados con SHA-256."]:::cloudNode
        ssoCloud["Proveedores de Identidad (SSO)<br/><b>[Google Cloud & Microsoft Entra ID]</b><br/>Autenticación federada OAuth 2.0 / OpenID Connect."]:::cloudNode
        notifCloud["Pasarela de Notificaciones Transaccionales<br/><b>[SendGrid Email & Twilio SMS]</b><br/>Envío de facturas por correo y alertas de despacho SMS."]:::cloudNode
    end

    %% Enlaces clientes a host
    cliWeb -->|"HTTP (Puerto 3001)"| contFrontend
    cliMovil -->|"HTTP (Puerto 3001)"| contFrontend
    cliAdmin -->|"HTTP (Puerto 3001)"| contFrontend

    %% Enlace entre frontend y backend
    contFrontend -->|"HTTP REST / JSON (Puerto 8081)<br/>[frontend-net con CORS]"| contBackend
    cliMovil -->|"Lecturas QR directo a API (Puerto 8081)"| contBackend

    %% Enlace backend a persistencia
    contBackend -->|"JDBC (Puerto 5432)<br/>[backend-net aislado]"| contPostgres
    contBackend --- volUploads
    contPostgres --- volData

    %% Enlaces a la nube
    contFrontend -->|"Autenticación SSO (OAuth 2.0)"| ssoCloud
    contBackend -->|"Intención de cobro y validación de firma"| wompiCloud
    wompiCloud -->|"Webhook POST /api/pagos/wompi/webhook"| contBackend
    contBackend -->|"Despacho de correos y SMS"| notifCloud
```

---

### 3.5. Diagrama de Comunicación del Sistema con el Cliente (Flujo Omnicanal e Interacción)

A continuación se detalla el **Flujo de Comunicación Integral entre el Cliente y el Ecosistema**, cubriendo el ciclo de vida completo: navegación en catálogo, cálculo de metrajes, autenticación SSO, pago seguro en Wompi, confirmación transaccional y seguimiento postventa:

#### 3.5.1. Canales de Comunicación y Puntos de Contacto

```mermaid
flowchart TD
    classDef clienteStyle fill:#08427B,stroke:#052e56,stroke-width:2px,color:#ffffff,font-family:sans-serif;
    classDef canalStyle fill:#0284c7,stroke:#0369a1,stroke-width:2px,color:#ffffff,font-family:sans-serif;
    classDef sistemaStyle fill:#1168BD,stroke:#0b4884,stroke-width:2px,color:#ffffff,font-family:sans-serif;
    classDef salidaStyle fill:#059669,stroke:#047857,stroke-width:2px,color:#ffffff,font-family:sans-serif;

    Cliente["Cliente / Confeccionista"]:::clienteStyle

    subgraph CanalesEntrada ["Canales de Interacción Cliente &rarr; Sistema"]
        CanalWeb["Plataforma Web SPA (React 18)<br/>Catálogo, Carrito, Simulador y Checkout"]:::canalStyle
        CanalSSO["Autenticación Federada SSO<br/>Inicio de sesión con Google / Microsoft"]:::canalStyle
        CanalWidget["Widget Wompi Seguro (iFrame)<br/>Captura de tarjetas y PSE sin intermediarios"]:::canalStyle
    end

    subgraph NucleoDAndD ["Núcleo Transaccional D&D Textil"]
        BackendJava["Backend Java 21 + PostgreSQL 17<br/>Validación continua de metraje, marketplace,<br/>exclusividad VIP y transacciones ACID"]:::sistemaStyle
    end

    subgraph CanalesSalida ["Canales de Comunicación Sistema &rarr; Cliente (Notificaciones)"]
        CanalEmail["Correo Electrónico (SendGrid / SMTP)<br/>• Confirmación de pedido y resumen de metraje<br/>• Factura comercial PDF generada en memoria"]:::salidaStyle
        CanalSMS["Mensajería Celular (Twilio SMS / WhatsApp)<br/>• Alerta de rollo en corte<br/>• Número de guía de transporte nacional"]:::salidaStyle
        CanalTracking["Portal de Rastreo en Línea (/cliente/pedidos/rastreo)<br/>• Línea de tiempo interactiva en tiempo real<br/>• Estados: pending &rarr; cutting &rarr; shipped &rarr; delivered"]:::salidaStyle
        CanalSoporte["Módulo de Garantías (/cliente/soporte)<br/>• Radicación y seguimiento de tickets postventa"]:::salidaStyle
    end

    Cliente -->|"1. Navegación, selección y compra"| CanalWeb
    Cliente -->|"2. Autenticación rápida"| CanalSSO
    Cliente -->|"3. Transacción bancaria segura"| CanalWidget

    CanalWeb -->|"Peticiones HTTP REST"| BackendJava
    CanalSSO -->|"Token validado"| BackendJava
    CanalWidget -->|"Webhook firmado SHA-256"| BackendJava

    BackendJava -->|"4. Emisión de comprobantes"| CanalEmail
    BackendJava -->|"5. Alertas de despacho"| CanalSMS
    BackendJava -->|"6. Sincronización de estados"| CanalTracking
    BackendJava -->|"7. Gestión de reclamos"| CanalSoporte

    CanalEmail -.->|"Recepción en bandeja de entrada"| Cliente
    CanalSMS -.->|"Mensaje en dispositivo móvil"| Cliente
    CanalTracking -.->|"Consulta en navegador"| Cliente
    CanalSoporte -.->|"Resolución de garantías"| Cliente
```

---

#### 3.5.2. Diagrama de Secuencia de Comunicación Transaccional y Postventa

> **Alcance:** las fases de widget y webhook de Wompi de este diagrama muestran la integración prevista. Hoy el frontend no abre el widget y el pago se aprueba en el navegador (ver «Flujo de Pago Vigente»).

```mermaid
sequenceDiagram
    autonumber
    actor Cliente as Cliente / Confeccionista
    participant UI as SPA React 18 (Frontend Web / Móvil)
    participant Auth as Proveedor SSO / Auth (Google/Microsoft)
    participant API as Backend Java (ServidorApi / Handlers)
    participant Wompi as Pasarela Wompi Bancolombia
    participant DB as PostgreSQL 17 (Transacciones ACID)
    participant Notif as Servicio de Notificaciones (Email & SMS)

    %% FASE 1: Exploración y Cálculo
    rect rgb(240, 248, 255)
    Note over Cliente, API: FASE 1: Descubrimiento, Catálogo y Simulación de Metraje
    Cliente->>UI: Navega catálogo y abre Calculadora de Metraje
    UI->>API: GET /api/products (Filtro por fibra, ancho, gramaje)
    API-->>UI: Listado de telas disponibles y metros en stock
    UI-->>Cliente: Visualización interactiva y cálculo de tela (+10% margen técnico)
    end

    %% FASE 2: Autenticación
    rect rgb(245, 245, 250)
    Note over Cliente, Auth: FASE 2: Identificación y Autenticación Segura (SSO / Directa)
    Cliente->>UI: Clic en "Iniciar Sesión"(Google / Microsoft / Email)
    UI->>Auth: Redirección OAuth 2.0 / OpenID Connect
    Auth-->>UI: Retorno con Token de Acceso
    UI->>API: POST /api/login (Validación de credenciales / perfil SSO)
    API-->>UI: Token de sesión emitido y perfil cargado en ContextoAutenticacion
    end

    %% FASE 3: Compra y Pasarela
    rect rgb(255, 250, 240)
    Note over Cliente, Wompi: FASE 3: Checkout y Transacción Bancaria con Wompi
    Cliente->>UI: Clic en "Finalizar Compra"en /checkout
    UI->>API: POST /api/pagos/intencion (Items, metros y datos de envío)
    API->>DB: Validar stock continuo y calcular total en servidor
    API-->>UI: Respuesta con Referencia, Monto en centavos y Firma SHA-256
    UI->>Wompi: Apertura del Widget oficial de Wompi (Checkout iFrame Seguro)
    Cliente->>Wompi: Ingresa medio de pago (Tarjeta de Crédito / Transferencia PSE)
    Wompi-->>Cliente: Notificación inmediata de procesamiento bancario
    end

    %% FASE 4: Confirmación y Webhook
    rect rgb(240, 255, 240)
    Note over Wompi, DB: FASE 4: Confirmación Asíncrona Webhook y Descuento de Inventario
    Wompi->>API: Webhook POST /api/pagos/wompi/webhook (Estado: APPROVED, Firma SHA-256)
    API->>API: Validar Checksum criptográfico (MessageDigest.isEqual)
    API->>DB: Iniciar Transacción con Bloqueo SELECT ... FOR UPDATE en Rollo
    API->>DB: Descontar metraje físico, actualizar pedido a 'cutting' y registrar auditoría
    API->>DB: COMMIT Transacción
    API-->>Wompi: HTTP 200 OK (Recepción confirmada)
    end

    %% FASE 5: Notificación y Postventa
    rect rgb(255, 245, 245)
    Note over API, Cliente: FASE 5: Notificaciones Multicanal y Seguimiento Postventa
    API->>Notif: Despachar Notificaciones Transaccionales
    Notif-->>Cliente: Envío de Correo Electrónico: Confirmación de Pedido y Factura XML
    Notif-->>Cliente: Envío de SMS: Notificación de orden de corte y guía de despacho
    Cliente->>UI: Ingresa a /cliente/rastreo
    UI->>API: GET /api/orders/{id}
    API-->>UI: Estado en tiempo real ('cutting' -> 'shipped' -> 'delivered')
    UI-->>Cliente: Visualización de línea de tiempo interactiva
    end
```

---

## 4. Implementacion de los Principios SOLID en el Backend

El backend implementa los cinco principios de diseno de Robert C. Martin:

### 4.1. S - Single Responsibility Principle (Principio de Responsabilidad Unica)
Cada componente posee una sola razon para cambiar:
- `ManejadorAutenticacion`: Se limita a capturar la peticion HTTP, verificar cabeceras CORS, deserializar el cuerpo JSON y enviar la respuesta HTTP correspondiente. No ejecuta hashes ni consultas SQL.
- `ServicioAutenticacion`: Contiene exclusivamente la logica de negocio (hash PBKDF2 con sal y respaldo SHA-256, verificacion de suspension de cuenta y evaluacion de roles).
- `JdbcRepositorioUsuarioImpl`: Maneja de forma estricta las sentencias SQL preparadas (`SELECT`, `INSERT`, `UPDATE`), mapeando los conjuntos de resultados (`ResultSet`) a instancias de `Usuario`.

### 4.2. O - Open/Closed Principle (Principio de Abierto/Cerrado)
El despachador central `ServidorApi.java` esta estructurado para incorporar nuevas rutas de la API sin requerir la modificacion de los manejadores existentes. Nuevos metodos de calculo textil o pasarelas de pago extienden las interfaces de dominio sin alterar los flujos ya probados.

### 4.3. L - Liskov Substitution Principle (Principio de Sustitucion de Liskov)
Todos los controladores del sistema extienden de `ManejadorBase`, el cual implementa el contrato estandar `HttpHandler` de Java. Cualquier manejador concreto (`ManejadorProductos`, `ManejadorPedidos`, `ManejadorInventario`) puede ser sustituido por una version mock de pruebas sin alterar el funcionamiento del servidor.

### 4.4. I - Interface Segregation Principle (Principio de Segregacion de Interfaces)
Las interfaces del dominio (`dominio/repositorios/`) definen metodos estrictamente acotados a su entidad. `RepositorioUsuario` define unicamente operaciones sobre usuarios (`buscarPorCorreo`, `guardar`), evitando que los consumidores queden acoplados a metodos de inventario o facturacion.

### 4.5. D - Dependency Inversion Principle (Principio de Inversion de Dependencia)
Los modulos de alto nivel (casos de uso) no dependen de las clases de acceso a datos de bajo nivel; ambos dependen de abstracciones. En `ServidorApi.java` se realiza la inyeccion de dependencias desacoplando la persistencia de las reglas de negocio:

```java
// 1. Instanciacion de persistencia de bajo nivel (Detalle Tecnico)
RepositorioUsuario repositorioUsuario = new JdbcRepositorioUsuarioImpl();

// 2. Inyeccion de la abstraccion al servicio de alto nivel
ServicioAutenticacion servicioAutenticacion = new ServicioAutenticacion(repositorioUsuario);

// 3. Inyeccion del servicio al controlador HTTP final
ManejadorAutenticacion manejadorAutenticacion = new ManejadorAutenticacion(servicioAutenticacion);
```

---

## 5. Orquestacion Transaccional Saga y Eventos Asincronos

Para gestionar la consistencia en el proceso de compra de tela continua y fraccionada, el sistema implementa una máquina de estados tipo **Saga Coreografiada** con transacciones compensatorias automáticas ante fallos de pago o cancelación:

> **Alcance:** la compensación por webhook rechazado describe el diseño con Wompi. En el flujo vigente el pago es simulado y la confirmación llega desde el navegador por `POST /api/pagos/confirmar`, que hoy falla (ver «Flujo de Pago Vigente»).

```mermaid
sequenceDiagram
    autonumber
    actor Cliente as Cliente (Navegador)
    participant Gateway as ServidorApi / ManejadorPedidos
    participant Motor as ServicioCorteTextil
    participant DB as PostgreSQL (PedidoDAO / InventarioDAO)
    participant Pasarela as Pasarela Wompi Bancolombia

    Cliente->>Gateway: POST /api/orders (Compra 6.0m Lino continuo)
    Gateway->>Motor: validarMetrajeContinuo(rollos, 6.0m, "LOT-A")
    Motor-->>Gateway: Validación Exitosa (Rollo asignado ROL-502)
    
    Gateway->>DB: Iniciar Transacción (SELECT ... FOR UPDATE en ROL-502)
    DB-->>Gateway: Bloqueo Pesimista Confirmado (Fila reservada)
    Gateway->>DB: Descontar 6.0m (Remanente pasa de 12.0m a 6.0m)
    Gateway->>DB: Crear Pedido en estado 'pending'
    
    Gateway->>Pasarela: Solicitar Sesión de Pago ($180.000 COP)
    Pasarela-->>Gateway: Sesión creada (TransactionId: TX-8874)
    Gateway-->>Cliente: Redirección / Apertura Widget Wompi
    
    alt Pago Aprobado por el Banco (Flujo Exitoso)
        Pasarela->>Gateway: Webhook POST /api/pagos/wompi/webhook (Firma SHA-256 válida)
        Gateway->>DB: Actualizar Pedido (estado='cutting', estado_pago='paid')
        Gateway->>DB: Registrar Evento Auditoría en Savepoint
        Gateway->>DB: COMMIT Transacción
        Gateway-->>Pasarela: HTTP 200 OK
        Gateway-->>Cliente: Redirección a Confirmación (Orden generada)
    else Pago Rechazado o Cancelado (Compensación Saga)
        Pasarela->>Gateway: Webhook POST /api/pagos/wompi/webhook (Estado: DECLINED)
        Gateway->>DB: Transacción Compensatoria: Reintegrar 6.0m al Rollo ROL-502
        Gateway->>DB: Actualizar Pedido (estado='cancelled', estado_pago='failed')
        Gateway->>DB: COMMIT Transacción Compensatoria
        Gateway-->>Pasarela: HTTP 200 OK
        Gateway-->>Cliente: Notificación de Pago Declinado (Metraje liberado)
    end
```

---

## 6. Catalogo General de Endpoints de la API REST

El servidor escucha por defecto en el puerto **`8081`** y expone cabeceras CORS para integracion con el cliente web y movil. Cada ruta en español tiene un alias en inglés que llega al mismo manejador (`/api/productos` y `/api/products`, `/api/pedidos` y `/api/orders`, `/api/tiendas` y `/api/stores`, etc.). La tabla usa los nombres en español, que son los que llama el frontend. Revisada contra `ServidorApi`, los manejadores y la API en ejecución el 30/11/2026 (commit `d5175f2`).

| Metodo | Ruta | Descripcion | Control de acceso | Codigos de Respuesta |
| :---: | :--- | :--- | :--- | :---: |
| `POST` | `/api/iniciar-sesion` (alias `/api/login`) | Inicio de sesion; devuelve el usuario y el token firmado de 12 horas. Bloquea el correo o la IP durante 15 minutos tras 5 intentos fallidos | Publica | 200, 400, 429 |
| `POST` | `/api/registro` (alias `/api/register`) | Registro de clientes; exige `aceptaHabeasData = true` y clave de 8 o mas caracteres | Publica | 201, 400 |
| `POST` | `/api/autenticacion/sso` (alias `/api/sso`) | Inicio con Google o Microsoft validando el token con el proveedor | Publica | 200, 401 |
| `GET` | `/api/usuarios`, `/api/usuarios/{id}` | Listado y detalle de usuarios | Token; el listado solo administrador, el detalle el propio usuario o el administrador | 200, 401, 403, 404 |
| `PUT` | `/api/usuarios/{id}` | Edicion de perfil; cambio de rol, comision, suspension o activacion | Token del propio usuario o administrador; rol, comision y estado solo administrador | 200, 400, 401, 403 |
| `DELETE` | `/api/usuarios/{id}` | Eliminacion de un usuario | Solo administrador | 200, 401, 403 |
| `GET/POST/PUT/DELETE` | `/api/usuarios/{id}/direcciones` | Direcciones de envio del usuario | Token del propio usuario o administrador | 200, 201, 400, 401, 403 |
| `GET` | `/api/productos`, `/api/productos/{id}`, `/api/productos/pendientes` | Catalogo, detalle y telas pendientes de aprobacion; las telas exclusivas solo se muestran a clientes VIP | Publica (pendientes: vendedor o administrador) | 200, 403, 404 |
| `GET` | `/api/productos/{id}/competencia` | Telas de otros vendedores en la misma categoria (comparador) | Publica | 200, 404 |
| `POST` | `/api/productos` | Publicacion de una tela | Token de vendedor | 201, 400, 401, 403 |
| `PUT` | `/api/productos/{id}`, `/api/productos/{id}/imagen` | Edicion de la tela (precio, descuento, stock, exclusividad VIP) e imagen en Base64 | Token del vendedor dueño; el administrador recibe 403 (precios protegidos) | 200, 400, 401, 403, 404 |
| `PUT` | `/api/productos/{id}/moderar` | Aprobar, solicitar cambios o suspender; crea una alerta `auditoria_admin` para el vendedor | Solo administrador | 200, 400, 403 |
| `DELETE` | `/api/productos/{id}` | Retiro de una tela | Token del vendedor dueño o administrador | 200, 401, 403, 404 |
| `GET` | `/api/tiendas`, `/api/tiendas/{id}` | Directorio de tiendas y perfil publico con sus telas y reseñas | Publica | 200, 404 |
| `GET/PUT` | `/api/tiendas/mi-perfil` | Perfil de la tienda del vendedor autenticado | Token de vendedor (o administrador) | 200, 401, 403 |
| `GET/POST` | `/api/tiendas/{id}/resenas` | Reseñas de una tienda; publicar solo con rol cliente | GET publica; POST token de cliente | 200, 201, 401, 403 |
| `GET/PUT` | `/api/vendedor/alertas`, `/api/vendedor/alertas/{id}` | Bandeja de alertas del vendedor (VIP, competencia, auditoria, stock bajo, mermas) | Token de vendedor (el administrador puede consultar con `?vendedorId=`) | 200, 401, 403 |
| `GET` | `/api/clientes/elegibilidad-vip` | Nivel VIP del cliente (3 pedidos pagados o 50 m comprados) | Token | 200, 401 |
| `GET` | `/api/pedidos`, `/api/pedidos/{id}` | Pedidos filtrados por rol (ver anexo) | Token; el detalle solo para el cliente, el vendedor del pedido o el administrador | 200, 401, 403, 404 |
| `POST` | `/api/pedidos` | Creacion del pedido con bloqueo pesimista del stock y division por vendedor (`grupo_checkout`); rechaza datos de tarjeta. **El checkout de la tienda no lo usa** | Token de cliente | 201, 400, 401, 403, 500 |
| `PUT` | `/api/pedidos/{id}`, `/api/pedidos/{id}/estado` | Cambio de estado, numero de guia y notas | Token de vendedor o administrador | 200, 400, 401, 403 |
| `GET/POST/PUT/DELETE` | `/api/carrito` | Carrito por usuario (`?userId=`); `DELETE /api/carrito/vaciar/{id}` lo vacia | Token (401 sin sesion) | 200, 400, 401, 403 |
| `GET/POST` | `/api/cupones` | Listado y creacion de cupones | Crear: solo administrador | 200, 201, 400, 403 |
| `PUT` | `/api/cupones/{id}/activar`, `/api/cupones/{id}/desactivar` | Activacion y desactivacion | Solo administrador | 200, 403 |
| `POST` | `/api/pagos/intencion` | Crea el pedido `pending` con el total calculado en el backend (es lo que usa el checkout) | Token de cliente (401 sin token, 403 con otro rol) | 200, 400, 401, 403 |
| `POST` | `/api/pagos/confirmar` | Confirmacion del pago: para Wompi exige un ID de transaccion y lo verifica en la API de Wompi (referencia y monto); contraentrega, transferencia, Nequi, Daviplata y Bre-B quedan pendientes. **Hoy responde 400** (ver «Flujo de Pago Vigente») | Token del cliente dueño del pedido | 200, 400, 401, 402, 403, 404 |
| `GET` | `/api/pagos/configuracion`, `/api/pagos/estado?referencia=` | Configuracion publica y estado de una transaccion (**el estado hoy responde 404** por un error SQL) | Publica | 200, 400, 404 |
| `POST` | `/api/pagos/webhook` | Webhook de Wompi con verificacion de firma e idempotencia; si aprueba el pago, descuenta el stock | Firma SHA-256 con `WOMPI_EVENTS_SECRET`. **Sin ese secreto y con `WOMPI_ENV=sandbox`, acepta eventos sin firma** | 200, 400, 401 |
| `GET` | `/api/facturas`, `/api/facturas/{id}` | Listado de facturas y PDF con CUFE generado con PDFBox | Token. Listado: solo administrador. PDF: el cliente del pedido, el administrador o **cualquier** vendedor | 200, 401, 403, 404 |
| `GET/POST/PUT` | `/api/soporte/tickets`, `/api/soporte/errores` | Tickets de soporte y reportes de fallo | Token (401 sin sesion) | 200, 201, 400, 401, 403 |
| `GET/POST` | `/api/resenas` | Reseñas de un producto (`?productId=`); una por usuario y producto | GET publica; POST con token (401 sin sesion) | 200, 201, 400, 401, 409 |
| `GET` | `/api/retazos`, `/api/retazos/{id}` | Retazos disponibles (o todos con `?todos=true`) y detalle | Publica | 200, 404 |
| `POST/PUT` | `/api/retazos`, `/api/retazos/{id}` | Registro manual de un retazo y cambio de estado o precio | Token de vendedor o administrador | 200, 201, 400, 403 |
| `GET` | `/api/inventario/lotes`, `/rollos`, `/mermas`, `/umbrales`, `/etiqueta` | Lotes, rollos, mermas, umbrales y etiqueta de bodega (HTML o SVG) | Publica | 200, 404 |
| `POST/PUT` | `/api/inventario/lotes`, `/rollos`, `/mermas`, `/corte` | Altas y ajustes de inventario y corte de rollos con `ServicioCorteTextil` | Token del vendedor dueño; el administrador recibe 403 (control antifraude) | 200, 400, 401, 403, 404 |
| `PUT` | `/api/inventario/umbrales`, `/api/banner` | Umbrales globales de stock y banner | Solo administrador | 200, 401, 403 |
| `POST` | `/api/inventario/notificar-stock`, `/api/inventario/enviar-reporte-mermas` | Alertas `stock_bajo` y `reporte_mermas` al vendedor | Solo administrador | 200, 401, 403 |
| `GET` | `/api/metricas/*`, `/api/actividad` | Metricas del panel y actividad reciente | Publica (registrar actividad exige token) | 200, 401 |
| `GET` | `/api/auditoria` | Bitacora de `auditoria_sistema` (actor, rol, accion, recurso, IP); la usa `/admin/pedidos` | **Publica** (defecto BUG-SEC-08: deberia ser solo administrador) | 200 |
| `GET/POST/PUT/DELETE` | `/api/carrusel`, `/api/secciones-inicio`, `/api/configuracion` | Contenido editable del inicio y parametros de la tienda | GET publica; escrituras con token (401 sin sesion) | 200, 400, 401, 403, 404 |
| `GET` | `/health/live`, `/health/ready` (alias `/api/salud`, `/api/health`) | Sondas de vida y de conexion a PostgreSQL | Publica | 200, 503 |
| `GET` | `/uploads/*` | Imagenes subidas (bloquea rutas fuera de la carpeta) | Publica | 200, 403, 404 |

> **Nota:** desde el 30/11/2026 todas las escrituras y los datos personales exigen token (`401` sin sesion). Siguen publicas las lecturas del catalogo, las tiendas, los retazos, el contenido del inicio, la configuracion, el inventario y las metricas. Ver el anexo «Estado real de los controles» del documento 05.


---

## Anexo de Arquitectura Backend: Aislamiento Multi-Tenancy de Pedidos por Rol

El controlador `ManejadorPedidos` y el componente de persistencia `PedidoDAO` aplican aislamiento de datos según la identidad verificada en `TokenSesion.Identidad`:

- **Rol Administrador (`esAdministrador()`):** accede al consolidado completo de órdenes (`obtenerTodosLosPedidos()`) y a cualquier pedido individual para auditoría y soporte.
- **Rol Vendedor (`esVendedor()`):** `GET /api/pedidos` filtra por `pedidos.vendedor_id = ?` (`obtenerPedidosPorVendedor`); el detalle solo se entrega si el `vendedor_id` del pedido es el del vendedor autenticado. Como el checkout actual guarda un solo `vendedor_id` por pedido, en un carrito con telas de varias tiendas solo una de ellas ve el pedido.
- **Rol Cliente:** solo puede listar y consultar pedidos cuyo `usuario_id` coincida con el `idUsuario` de su token.

### Evolución de Plataforma a OpenJDK 21 LTS y Persistencia Directa PostgreSQL

- **Runtime Backend:** El servidor HTTP nativo (`com.sun.net.httpserver.HttpServer`) y el contenedor Docker multi-etapa operan sobre **Eclipse Temurin OpenJDK 21 LTS**.
- **Esquema al arrancar:** `MigradorEsquemaPagos` y `MigradorEsquemaMarketplace` agregan columnas de pagos y seguimiento, y crean de forma idempotente las tablas que falten (entre ellas `retazos`, que no está en `01_esquema_espanol.sql`).

### Canal en Tiempo Real con WebSocket (puerto 8082)

Ademas de la API REST del puerto 8081, el backend levanta un servidor WebSocket propio (`infraestructura.api.websocket.ServidorWebSocket`, RFC 6455, sin librerias externas) en el puerto **8082** (`WS_PORT`). `ServidorApi` lo inicia junto al servidor HTTP y `docker-compose.yml` expone el puerto.

| Evento | Quien lo emite | Cuando |
| :--- | :--- | :--- |
| `NUEVO_PEDIDO` | `ManejadorPedidos` | Se crea un pedido |
| `PEDIDO_ACTUALIZADO` | `ManejadorPedidos` | Cambia el estado de un pedido |
| `STOCK_ACTUALIZADO` | `ManejadorProductos` | Cambia el stock de un producto |
| `NUEVO_PRODUCTO` | `ManejadorProductos` | Se publica un producto |
| `OFERTA_ACTUALIZADA` | `ManejadorProductos` | Se marca o desmarca una oferta |
| `NOTIFICACION` | `ServidorWebSocket.transmitirNotificacion` | Alertas del sistema |

Clases del paquete: `ServidorWebSocket` (acepta conexiones y transmite), `ClienteWebSocket` (una conexion) y `MensajeWebSocket` (tipo y datos del evento). La suite `PruebasWebSocket` cubre el canal.

### Flujo de Pago Vigente

El checkout de la tienda (`Pago.jsx` → `Payment.jsx`) exige sesion con rol **cliente** (`ProtectedRoute` estricto en el frontend y 401/403 en el backend) y usa `ManejadorPagosWompi` y `PagoWompiDAO`:

1. `POST /api/pagos/intencion`: el backend toma el usuario del token, rechaza telas exclusivas si el cliente no es VIP, recalcula el total con los precios de la base de datos, valida el stock con `SELECT … FOR SHARE` (no lo descuenta; los retazos se bloquean con `FOR UPDATE`), crea **un solo** pedido en estado `pending` (sin `grupo_checkout` ni comision, con un unico `vendedor_id`) y devuelve la referencia y la firma de integridad.
2. El frontend presenta las opciones Wompi, Mercado Pago, Nequi / Daviplata / Bre-B, ePayco, tarjeta y PSE / contraentrega en una **pasarela simulada** (`ModalPasarelaInteractiva`). No abre el widget real de Wompi (`abrirWidgetWompi` existe en `servicioWompi.js`, pero `Payment.jsx` no lo usa) y genera IDs de transaccion como `TX-…`.
3. `POST /api/pagos/confirmar`: desde el 30/11/2026 no confia en el estado que envia el navegador. Para Wompi exige un ID de transaccion real y lo consulta en `https://sandbox.wompi.co/v1/transactions/{id}` (o produccion) comprobando referencia y monto; contraentrega, transferencia, Nequi, Daviplata y Bre-B quedan `pending` hasta una confirmacion manual.
4. `POST /api/pagos/webhook`: cuando Wompi notifica una transaccion `APPROVED`, bloquea el pedido con `FOR UPDATE`, lo marca `paid` y descuenta el stock. Es idempotente (`eventos_pago_wompi`).

> **Defectos conocidos (verificados el 30/11/2026 en `d5175f2`):**
> - La confirmacion falla siempre. La referencia tiene el formato `DD-<marca de tiempo de 13 digitos>-XXXX`, y el filtro `ServicioAutenticacion.contieneDatosTarjetaSensibles` (expresion `.*\b(?:\d[ -]*?){13,19}\b.*`) la confunde con un numero de tarjeta. El endpoint responde `400` *"Rechazado por seguridad PCI-DSS"*, el pedido queda `pending` y el frontend muestra igual *"¡Pago Aprobado y Pedido Confirmado!"* porque no revisa la respuesta.
> - Aunque se corrija el filtro, la pasarela simulada envia IDs `TX-…` que el backend rechaza: hay que abrir el widget real de Wompi para que los pagos se aprueben.
> - Sin `WOMPI_EVENTS_SECRET` y con `WOMPI_ENV=sandbox` (valores de `.env.example`), el webhook acepta eventos sin firma: cualquiera puede marcar un pedido como pagado.
> - `GET /api/pagos/estado` responde `404` en todos los casos: en `PagoWompiDAO.consultarPedidoPorReferencia` la clausula `FILTER (WHERE ...)` quedo dentro de `json_agg(...)` y PostgreSQL devuelve un error de sintaxis.
> - **La division por vendedor no ocurre en el checkout:** esta implementada en `PedidoDAO` (`POST /api/pedidos`), que ninguna pantalla llama. Los paneles calculan la comision del 10 % sobre el total en el navegador, incluyendo pedidos pendientes.

Pendiente: corregir el filtro PCI para que no revise la referencia, abrir el widget de Wompi desde `Payment.jsx`, exigir `WOMPI_EVENTS_SECRET` tambien en sandbox, mover el `FILTER` fuera de `json_agg`, mostrar el error en el frontend cuando la confirmacion falle y hacer que el checkout use la division por vendedor de `PedidoDAO`. Mercado Pago y ePayco aparecen en la interfaz, pero no tienen integracion en el backend.

### Persistencia de Usuarios

`JdbcRepositorioUsuarioImpl` concentra el acceso a la tabla `usuarios` y a `direcciones_usuario` (no existe `UsuarioDAO`).
