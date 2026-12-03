# Índice General de Documentación Técnica — D&D Textil
**Proyecto:** Plataforma Digital de Comercialización y Control Logístico Textil (**D&D Textil**)  
**Programa de Formación:** Tecnólogo en Análisis y Desarrollo de Software (ADSO) — SENA  
**Estándares Aplicados:** IEEE 830, ISO/IEC 25010, Modelo C4 (Simon Brown), BDD (Gherkin), Clean Architecture, Domain-Driven Design (DDD), OWASP API Security, PCI-DSS v4.0, Ley 1581 de 2012 (Habeas Data)  
**Versión:** 3.0.0 — Documentación Técnica Oficial

---

## Presentación del Proyecto

La plataforma **D&D Textil** es una tienda digital **B2B/B2C** y sistema de control logístico diseñado para la industria textil. Resuelve problemas históricos del sector como cortes fragmentados, desviaciones de lote de tintorería, mermas sin control y liquidación de retazos, conectando la bodega y mesa de corte con la tienda en línea.

El cuerpo documental oficial está centralizado en `documentacion/` y sincronizado con la arquitectura actual: **React 18 + Vite 5**, **Backend Java 21 (`ManejadorBase` + 17 manejadores HTTP, WebSockets en el puerto 8082, `ProtectorFuerzaBruta`, servicios de aplicación, DAOs JDBC y `MigradorEsquemaPagos`)** y **PostgreSQL 17**.

---

## Índice de Módulos Documentales (`documentacion/` y Raíz)

### 0. [Modelo de Negocio (B2B/B2C + Venta Directa)](MODELO_DE_NEGOCIO.md)
*   **Modelo B2B/B2C Directo:** Comercialización de telas por metro con precisión decimal, liquidación automática de retazos (`< 1.0 m`), escalas mayoristas por volumen y trazabilidad de bodega por rollo y lote de tintorería.

### 1. [01. Especificación de Requerimientos de Software (IEEE 830 y BDD)](documentacion/01-especificacion-requerimientos-ieee830.md)
*   **Requerimientos Funcionales:** Cubre RBAC y sesiones, catálogo técnico granular, inventario continuo por rollos y lotes, retazos liquidados y pagos Wompi con compensación Saga.
*   **Requerimientos No Funcionales (RNF-01 a RNF-05) y BDD (Gherkin):** Criterios medibles de rendimiento, concurrencia `FOR UPDATE`, seguridad y escalabilidad.

### 2. [02. Arquitectura de Software, Modelo C4 y Backend Java 21](documentacion/02-arquitectura-software-c4-y-backend.md)
*   **Backend en Java 21 nativo:** Servidor HTTP con pool concurrente de hilos, JDBC con pool de conexiones propio (`Conexion.java`), Google Gson y arquitectura por capas (`dominio`, `aplicacion`, `infraestructura`).
*   **Inventario de componentes:** Modelos de dominio, servicios (`ServicioCorteTextil`, `ServicioAutenticacion`, `ServicioFactura`, `ServicioCloudinary`, etc.), DAOs JDBC y `ManejadorBase` + 17 manejadores HTTP.
*   **Catálogo completo de endpoints REST** y orquestación Saga/Wompi.

### 3. [03. Arquitectura del Frontend y Gestión de Roles de Usuario](documentacion/03-arquitectura-frontend-y-roles.md)
*   **Frontend React 18 + Vite 5 + TailwindCSS 3:** Sistema de diseño Glassmorphism bajo **psicología del color 60-30-10** accesible (WCAG), catálogo, retazos y paneles sin datos hardcodeados.
*   **Matriz RBAC:** Visitante, Cliente (checkout, rastreo, facturas), Vendedor (gestión de telas, bodega/corte QR y pedidos) y Administrador (moderación, inventario, cupones, usuarios y analítica).

### 4. [04. Diseño, Estructura y Esquema de Base de Datos Relacional](documentacion/04-base-de-datos-diseno-y-esquema.md) y [README de Base de Datos](BASE%20DE%20DATOS/README.md)
*   **PostgreSQL 17 (3FN):** Definido en `BASE DE DATOS/01_esquema_espanol.sql` (complementado por `03_migracion_retazos_y_precision.sql`, `04_triggers_procedimientos_vistas.sql` y `MigradorEsquemaPagos`), incorporando `auditoria_sistema`, `rollos_textil`, `retazos`, `eventos_pago_wompi` y `direcciones_usuario`.
*   **Semillas (`02_datos_iniciales.sql`):** Catálogo textil, lotes, rollos, retazos, pedidos con trazabilidad y reseñas.

### 5. [05. Políticas de Seguridad, Resiliencia y Calidad de Software](documentacion/05-politicas-seguridad-resiliencia-y-calidad.md)
*   **Estándar ISO/IEC 25010, PCI-DSS v4.0 y Ley 1581 de 2012:** Tokens `HmacSHA256` verificados contra estado vivo en BD, contraseñas con hashing seguro/PBKDF2, cero almacenamiento de PAN/CVV, cabeceras de seguridad y mitigación OWASP API Security Top 10.

### 6. [06. Manual Técnico de Instalación, Configuración y Despliegue](documentacion/06-manual-tecnico-instalacion-y-despliegue.md)
*   **Infraestructura Docker Compose:** Topología `db` (`postgres:17`), `backend` (`eclipse-temurin:21-jre`) y `frontend` (`nginx:alpine`), variables `.env`, compilación manual Java 21 / Node 20 y healthchecks.

### 7. [07. Motor Textil, Reglas de Negocio y Suite de Pruebas Automatizadas](documentacion/07-motor-textil-reglas-negocio-y-pruebas.md)
*   **Dominio Textil y 5 Suites Java 21 (59 pruebas):** `PruebasReglasNegocioTextil` (14), `PruebasSeguridadIntegridad` (21), `PruebasConcurrenciaYPagos` (11), `PruebasContratoApi` (9) y `PruebasWebSocket` (4), junto a `ejecutar-pruebas-frontend.mjs` (**46 pruebas**).

### 8. [08. Modelo Entidad-Relación](documentacion/08-modelo-entidad-relacion.md)
*   **DER actualizado:** Esquema relacional incluyendo catálogo, bodega/rollos, retazos, auditoría y pagos Wompi.

### 9. [09. Mapa de Navegación por Rol](documentacion/09-mapa-de-navegacion.md)
*   **Navegación completa:** Flujos de tienda pública, catálogo/retazos, checkout y vistas protegidas de Cliente, Vendedor y Administrador.

### 10. [10. Casos de Uso](documentacion/10-casos-de-uso.md)
*   Diagramas y fichas de casos de uso para tienda, bodega/corte QR, retazos y administración.

### 11. [11. Diagrama de Clases](documentacion/11-diagrama-de-clases.md)
*   Vista por capas del backend Java 21 (`dominio`, `aplicacion`, `infraestructura`).

### 12. [12. Diagramas de Secuencia](documentacion/12-diagramas-de-secuencia.md)
*   Flujos de inicio de sesión, registro, compra, factura y motor de corte.

### 13. [13. Manual de Usuario Oficial (Markdown + PDF)](documentacion/13-manual-de-usuario.md)
*   Guía operativa por rol (**Visitante**, **Cliente**, **Vendedor** y **Administrador**). Disponible en **[PDF Oficial](documentacion/Manual_de_usuario_DD_Textil.pdf)**.

### 14. [14. Plan Maestro y Reporte de Pruebas ISO/IEC 25010](documentacion/14-plan-y-reporte-de-pruebas-iso25010.md)
*   Dictamen QA oficial con **105 pruebas automatizadas (59 backend en 5 suites + 46 frontend)** y verificación de la aplicación.

### 15. [15. Glosario Técnico y Catálogo Maestro Textil](documentacion/15-glosario-tecnico-y-catalogo-maestro-textil.md)
*   Terminología industrial textil, propiedades de las telas sembradas y fórmulas de confección.

### 16. [16. Guion de Demostración para Sustentación SENA ADSO](documentacion/16-guion-demostracion-sustentacion-sena.md)
*   Guion práctico de sustentación de la plataforma, bodega/corte QR, retazos y ejecución de las pruebas automatizadas.

### 17. [Contrato de Interfaz OpenAPI v3.0](documentacion/openapi_tienda_textil.yaml)
*   Especificación OpenAPI 3.0.3 de todos los endpoints (con alias en inglés) y esquemas.

### 18. [Matriz de Requerimientos v3](documentacion/Matriz_de_requerimientos_v3.xlsx) y [Pruebas de Carga](pruebas-carga/README.md)
*   Matriz de requisitos v3 (RF, RNF y trazabilidad) y suite de carga k6 / PowerShell / Bash. La v2 se conserva como histórico.

---

## Certificación de Conformidad Técnica

Documentación sincronizada con el código actual tras la eliminación del módulo marketplace (**105 casos de prueba automatizados: 59 backend + 46 frontend**).
