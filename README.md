<div align="center">

# D&D Textil — Tienda Digital de Telas

### Plataforma B2B/B2C para Comercialización, Corte Continuo y Gestión de Inventario Textil

Plataforma web y móvil para la comercialización de telas por metro y retazos, control logístico de corte continuo con trazabilidad por rollo/lote y gestión de pedidos en tiempo real, construida con React 18, Java 21, PostgreSQL 17 y Docker.

<p>
  <img src="https://img.shields.io/badge/React-20232A?style=for-the-badge&logo=react&logoColor=61DAFB" />
  <img src="https://img.shields.io/badge/Vite-646CFF?style=for-the-badge&logo=vite&logoColor=white" />
  <img src="https://img.shields.io/badge/TailwindCSS-38B2AC?style=for-the-badge&logo=tailwind-css&logoColor=white" />
  <img src="https://img.shields.io/badge/Java_21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" />
  <img src="https://img.shields.io/badge/PostgreSQL_17-316192?style=for-the-badge&logo=postgresql&logoColor=white" />
  <img src="https://img.shields.io/badge/Docker-2496ED?style=for-the-badge&logo=docker&logoColor=white" />
  <img src="https://img.shields.io/badge/ISO%2FIEC_25010-Software_Quality-green?style=for-the-badge" />
  <img src="https://img.shields.io/badge/DevSecOps-OWASP_ASVS-blueviolet?style=for-the-badge" />
  <img src="https://img.shields.io/badge/SENA-Calidad_Aprobada-39A900?style=for-the-badge" />
</p>

<p>
  <img src="https://img.shields.io/github/languages/top/Jhonmoreno000/PROYECTO-SENA-TIENDA-TEXTIL-" />
  <img src="https://img.shields.io/github/languages/count/Jhonmoreno000/PROYECTO-SENA-TIENDA-TEXTIL-" />
  <img src="https://img.shields.io/github/last-commit/Jhonmoreno000/PROYECTO-SENA-TIENDA-TEXTIL-" />
  <img src="https://img.shields.io/github/repo-size/Jhonmoreno000/PROYECTO-SENA-TIENDA-TEXTIL-" />
</p>

<br />

<p align="center">
  <img src="images/tienda-preview.png" alt="D&D Textil - Vista Principal de la Tienda" width="100%" style="border-radius: 12px; box-shadow: 0 8px 30px rgba(0,0,0,0.12);" />
</p>

</div>

---

## Visión general

**D&D Textil** es una tienda digital especializada para clientes minoristas (B2C) y talleres de confección (B2B), con venta de telas por metro (precisión decimal), módulo de liquidación de retazos (`/retazos`), trazabilidad de bodega por rollo/lote con etiquetas QR y seguimiento de pedidos en tiempo real.

**Lo esencial en pocas líneas**

- **Catálogo, Retazos y Calculadora Textil (`/catalogo`, `/retazos`, `/producto/:id`)**: Telas por metro con precisión decimal, liquidación automática de retazos fin de rollo (`< 1.0 m` con 40% OFF), filtros por sección/categoría y diseño Glassmorphism bajo psicología del color **60-30-10** accesible (WCAG).
- **Bodega, Corte Continuo y WebSockets (`8082`)**: Asignación de rollos físicos (`ROL-*`), corte continuo con reclasificación automática de retazos, generación de etiquetas térmicas QR y sincronización en tiempo real de stock, ofertas y pedidos vía WebSocket nativo RFC 6455.
- **Seguridad y Auditoría**: Autenticación PBKDF2 + sesiones `HmacSHA256` verificadas en PostgreSQL, RBAC estricto en endpoints REST y WebSocket, verificación server-side de pagos Wompi, protector contra fuerza bruta y bitácora forense (`auditoria_sistema`).
- **Despliegue completo con Docker Compose**: Tres contenedores listos en un solo comando (`postgres:17`, `backend-java` Java 21, `frontend` React + Nginx), además de soporte para Neon PostgreSQL, Cloudinary, Resend, Render y Vercel.

## Arquitectura

```
┌──────────────────────────┐     ┌──────────────────────────┐
│  Frontend  React + Vite  │     │  Frontend  App Android   │
│  http://localhost:3001   │     │  Capacitor (WebView)     │
└────────────┬─────────────┘     └────────────┬─────────────┘
             │  REST / JSON                    │  REST / JSON
             ▼                                ▼
┌────────────────────────────────────────────────────────────┐
│            Backend  Java 21 (HTTPServer + JDBC)            │
│                http://localhost:8081/api/*                 │
└──────────────┬─────────────────────────────┬───────────────┘
               │  JDBC                       │  HTTPS + webhook
               ▼                             ▼
┌──────────────────────────────┐   ┌──────────────────────────┐
│ PostgreSQL 17 (Docker volume)│   │  Pasarela Wompi (sandbox)│
└──────────────────────────────┘   └──────────────────────────┘
```

| Capa | En cifras verificadas |
| :--- | :--- |
| Frontend | Rutas en `App.jsx` entre tienda pública, catálogo/retazos, checkout y paneles Cliente, Vendedor y Administrador, **sin datos hardcodeados** |
| Backend | **Java 21**: **18 manejadores HTTP** + **ServidorWebSocket** (`RFC 6455`, puerto **8082**) sobre `ManejadorBase` (CORS, tokens `HmacSHA256`, tasa 1200 req/min por IP, `ProtectorFuerzaBruta`, logs JSON), servicios de aplicación, DAOs JDBC y migrador idempotente `MigradorEsquemaPagos` |
| Base de datos | **PostgreSQL 17** definido en [`BASE DE DATOS/01_esquema_espanol.sql`](BASE%20DE%20DATOS/01_esquema_espanol.sql), datos iniciales en [`02_datos_iniciales.sql`](BASE%20DE%20DATOS/02_datos_iniciales.sql) y triggers/vistas en [`04_triggers_procedimientos_vistas.sql`](BASE%20DE%20DATOS/04_triggers_procedimientos_vistas.sql) |

## Características

| Área | Detalle |
| :--- | :--- |
| **Catálogo y Retazos** | Catálogo de telas por metro con precisión decimal (`BigDecimal`), módulo de retazos `/retazos` con liquidación automática (`-40%`) y calculadora textil por proyecto. |
| **Pagos y Checkout** | Checkout con seis medios de pago (Wompi, Mercado Pago, Nequi / Bre-B, ePayco, Tarjeta y PSE / contraentrega), recálculo estricto de totales en servidor y verificación de transacciones Wompi. |
| **Acceso y Seguridad** | Registro con Habeas Data (Ley 1581/2012), inicio de sesión por correo o SSO (**Google** / **Microsoft**), sesiones `HmacSHA256` verificadas contra PostgreSQL y control RBAC. |
| **Cliente** | Historial y rastreo en vivo de pedidos (`/cliente/pedidos/:id`), factura PDF con CUFE, tickets de soporte, lista de deseos, reseñas 1–5 estrellas y calculadora de metraje. |
| **Vendedor** | Gestión de telas, bodega física (`/vendedor/bodega`: lotes, rollos, corte continuo y etiquetas QR), alertas de stock, pedidos y atención de reclamos. |
| **Administrador** | Moderación de productos, gestión de usuarios, control de lotes/mermas/stock, configuración del sistema, carrusel, inicio, cupones, tickets, facturas y analítica ERP. |
| **Despliegue** | `docker compose up -d --build` levanta base de datos, backend Java 21 y frontend Nginx. |

## Inicio rápido

### Requisitos

- Docker Engine v24 o superior
- Docker Compose v2 o superior

### Despliegue

```bash
# Clonar el repositorio
git clone https://github.com/Jhonmoreno000/PROYECTO-SENA-TIENDA-TEXTIL-.git
cd PROYECTO-SENA-TIENDA-TEXTIL-

# Configurar variables de entorno
cp .env.example .env

# Levantar los tres servicios en segundo plano
docker compose up -d --build
```

### Puertos

| Servicio | Acceso |
| :--- | :--- |
| Frontend de la aplicación | http://localhost:3001 (Docker y `npm run dev`) |
| WebSocket (tiempo real) | ws://localhost:8082 |
| Backend API (REST) | http://localhost:8081 |
| Base de Datos PostgreSQL 17 | localhost:5432 |

### Variables de pagos y SSO

Se definen en el archivo `.env`. Sin ellas la tienda funciona en entorno local, pero la pasarela real o el SSO externo requieren configurarlas:

| Variable | Uso |
| :--- | :--- |
| `WOMPI_PUBLIC_KEY` / `WOMPI_PRIVATE_KEY` | Llaves del comercio en Wompi |
| `WOMPI_INTEGRITY_SECRET` / `WOMPI_EVENTS_SECRET` | Firma SHA-256 de pago y verificación del webhook |
| `WOMPI_ENV` | `sandbox` (pruebas) o `production` |
| `VITE_GOOGLE_CLIENT_ID` | Client ID de Google Cloud Console validado por el backend |
| `VITE_AZURE_CLIENT_ID` / `VITE_AZURE_TENANT_ID` | Aplicación de Microsoft Entra ID validada por el backend |

> `docker-compose.yml` incluye valores de desarrollo seguros/sandbox. Reemplázalos en `.env` para producción y nunca subas secretos reales al repositorio.

### Detener y limpiar

```bash
# Detener los contenedores
docker compose down

# Detener y eliminar los datos persistidos (reset total de BD)
docker compose down -v
```

## Credenciales de Prueba Sembradas

Usuarios poblados automáticamente en PostgreSQL para validar los tres roles:

| Rol | Perfil | Correo electrónico | Contraseña | Acceso / Panel |
| :--- | :--- | :--- | :--- | :--- |
| **Administrador** | Administración D&D Textil | `admin@ddtextil.com` | `admin123` | Moderación, inventario, cupones, usuarios y analítica (`/admin`) |
| **Vendedor** | Carlos Pérez | `vendedor@ddtextil.com` | `vendedor123` | Gestión de telas, bodega/corte QR y pedidos (`/vendedor`) |
| **Vendedor** | María González | `maria.gonzalez@ddtextil.com` | `vendedor123` | Gestión de linos, lanas y pedidos (`/vendedor`) |
| **Vendedor** | Andrés Restrepo | `andres.restrepo@hilosdelvalle.com` | `vendedor123` | Gestión de denim, driles y pedidos (`/vendedor`) |
| **Vendedor** | Valentina Castro | `valentina.castro@telasdelcaribe.com` | `vendedor123` | Gestión de sedas, terciopelos y pedidos (`/vendedor`) |
| **Cliente** | Cliente Demo (botón «Acceso rápido») | `cliente@ddtextil.com` | `cliente123` | Checkout, calculadora textil, rastreo y reseñas (`/cliente`) |
| **Cliente** | Cliente Secundario | `cliente@gmail.com` | `cliente123` | Cuenta de compras y calificación (`/cliente`) |
| **Cliente** | Camila Ruiz | `camila.ruiz@correo.com` | `cliente123` | Cuenta de cliente adicional (`/cliente`) |

## Calidad de Software y Suite de Pruebas Automatizadas

El proyecto implementa los estándares **ISO/IEC 25010** y **OWASP ASVS** con pruebas automatizadas en Backend Java 21 (5 suites) y Frontend (Node/ESM):

### Guía de Comandos de Terminal para Pruebas y Validaciones (CLI)

#### 1. Pruebas, Lint y Compilación del Frontend (React + Vite + ESLint)
```bash
cd "tienda digital de telas"
npm ci
npm run lint    # 0 errores
npm test        # 46/46 pruebas aprobadas
npm run build   # Build de producción limpio
```

#### 2. Compilación y Ejecución de las 5 Suites del Backend (Java 21)
```bash
cd "tienda digital de telas/backend-java/servidor-api"

# Compilar (Linux/macOS/Docker):
mkdir -p bin && find src -name "*.java" > sources.txt
javac --release 21 -encoding UTF-8 -cp "lib/*" -d bin @sources.txt

# Ejecutar las 5 suites (59 pruebas en total):
java -cp "bin:lib/*" PruebasReglasNegocioTextil    # 14/14
java -cp "bin:lib/*" PruebasSeguridadIntegridad   # 21/21
java -cp "bin:lib/*" PruebasConcurrenciaYPagos    # 11/11
java -cp "bin:lib/*" PruebasContratoApi           #  9/9
java -cp "bin:lib/*" PruebasWebSocket             #  4/4
```
> En PowerShell nativo de Windows utiliza `;` en lugar de `:` para `-cp "bin;lib/*"`.

#### 3. Validación de Infraestructura y Contenedores (Docker)
```bash
docker compose config
docker compose up -d --build
docker compose ps
curl -I http://localhost:8081/health/live
curl -I http://localhost:8081/health/ready
curl -I http://localhost:3001
```

#### 4. Validación Rápida RBAC y Antifraude vía Terminal (cURL)
```bash
# Rechazo sin sesión en usuarios (esperado: 401):
curl -i http://localhost:8081/api/usuarios

# Rechazo de compra a visitante anónimo (esperado: 401):
curl -i -X POST http://localhost:8081/api/pedidos -H "Content-Type: application/json" -d '{}'

# Rechazo PCI-DSS ante datos crudos de tarjeta (esperado: 400; requiere token de cliente,
# sin token responde 401 antes de revisar el cuerpo):
curl -i -X POST http://localhost:8081/api/pedidos -H "Authorization: Bearer <token_cliente>" -H "Content-Type: application/json" -d '{"pan":"4532012345678910","cvv":"123"}'
```

### Pruebas de Carga y Rendimiento Concurrente

Disponibles en [`pruebas-carga/`](pruebas-carga/README.md):
- **Grafana k6:** `k6 run pruebas-carga/script_k6_estres_tienda.js`
- **PowerShell:** `powershell -ExecutionPolicy Bypass -File pruebas-carga/simulador_carga_concurrente.ps1 -TotalPeticiones 100 -Concurrencia 10`
- **Bash:** `./pruebas-carga/simulador_carga_concurrente.sh http://localhost:8081 100 10`

### Probes de Observabilidad (Health Checks)
- **Liveness Probe:** `GET http://localhost:8081/health/live`
- **Readiness Probe:** `GET http://localhost:8081/health/ready`
- **Reporte Global:** `GET http://localhost:8081/api/health`

## Portal Central de Documentación Técnica

El cuerpo documental oficial está estructurado en `documentacion/` y sincronizado con la arquitectura actual:

* **[Índice General de Documentación](DOCUMENTACION.md)**
* **[Modelo de Negocio (B2B/B2C + Venta Directa)](MODELO_DE_NEGOCIO.md)**
* 01. **[Especificación de Requerimientos de Software (IEEE 830 y BDD)](documentacion/01-especificacion-requerimientos-ieee830.md)**
* 02. **[Arquitectura de Software, Modelo C4 y Backend Java 21](documentacion/02-arquitectura-software-c4-y-backend.md)**
* 03. **[Arquitectura del Frontend y Gestión de Roles de Usuario](documentacion/03-arquitectura-frontend-y-roles.md)**
* 04. **[Diseño, Estructura y Esquema de Base de Datos Relacional](documentacion/04-base-de-datos-diseno-y-esquema.md)** | **[Esquema Relacional](BASE%20DE%20DATOS/README.md)**
* 05. **[Políticas de Seguridad, Resiliencia y Calidad de Software](documentacion/05-politicas-seguridad-resiliencia-y-calidad.md)**
* 06. **[Manual Técnico de Instalación, Configuración y Despliegue](documentacion/06-manual-tecnico-instalacion-y-despliegue.md)**
* 07. **[Motor Textil, Reglas de Negocio y Suite de Pruebas Automatizadas](documentacion/07-motor-textil-reglas-negocio-y-pruebas.md)**
* 08. **[Modelo Entidad-Relación (DER completo)](documentacion/08-modelo-entidad-relacion.md)**
* 09. **[Mapa de Navegación por Rol](documentacion/09-mapa-de-navegacion.md)**
* 10. **[Casos de Uso](documentacion/10-casos-de-uso.md)**
* 11. **[Diagrama de Clases del Backend](documentacion/11-diagrama-de-clases.md)**
* 12. **[Diagramas de Secuencia](documentacion/12-diagramas-de-secuencia.md)**
* 13. **[Manual de Usuario Oficial (Markdown)](documentacion/13-manual-de-usuario.md)** | **[Manual de Usuario (PDF Oficial)](documentacion/Manual_de_usuario_DD_Textil.pdf)**
* 14. **[Plan Maestro y Reporte de Pruebas (ISO/IEC 25010)](documentacion/14-plan-y-reporte-de-pruebas-iso25010.md)**
* 15. **[Glosario Técnico y Catálogo Maestro Textil](documentacion/15-glosario-tecnico-y-catalogo-maestro-textil.md)**
* 16. **[Guion de Demostración para Sustentación SENA ADSO](documentacion/16-guion-demostracion-sustentacion-sena.md)**
* 17. **[Contrato de Interfaz OpenAPI v3.0](documentacion/openapi_tienda_textil.yaml)**
* 18. **[Matriz de Requerimientos v3 (RF, RNF y Trazabilidad)](documentacion/Matriz_de_requerimientos_v3.xlsx)**
* 19. **[Framework de Pruebas de Carga y Rendimiento](pruebas-carga/README.md)**

---

<div align="center">

<sub>Proyecto formativo SENA · D&D Textil · Calidad ISO/IEC 25010 & DevSecOps · 105 pruebas automatizadas (59 backend + 46 frontend)</sub>

</div>
