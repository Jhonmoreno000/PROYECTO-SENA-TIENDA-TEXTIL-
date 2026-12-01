# Videos explicativos — D&D Textil

Tres videos cortos explican la plataforma por capas. Se recomienda verlos en este orden: primero el **backend**, que es el centro del sistema; luego el **frontend y la app móvil**, que consumen esa API; y al final la **base de datos**, donde se guardan y protegen los datos.

| N.º | Video | Duración | Archivo |
| :-: | :--- | :-: | :--- |
| 1 | Backend Java | 7:20 | [`videos/01-backend.mp4`](videos/01-backend.mp4) (38 MB) |
| 2 | Frontend y App Móvil | 7:44 | [`videos/02-frontend-y-app-movil.mp4`](videos/02-frontend-y-app-movil.mp4) (37 MB) |
| 3 | Base de datos PostgreSQL 17 | 9:37 | [`videos/03-base-de-datos.mp4`](videos/03-base-de-datos.mp4) (50 MB) |

> **Cómo verlos.** Haz clic en la miniatura o en el nombre del archivo para abrirlo. En un editor como VS Code, o al abrir este documento como página web, los reproductores aparecen dentro del texto. Para ver los tres seguidos, abre [`videos/index.html`](videos/index.html) en el navegador después de clonar o descargar el repositorio.

---

## 1. Backend Java

[![Backend Java D&D Textil](videos/miniaturas/01-backend.jpg)](videos/01-backend.mp4)

<video src="videos/01-backend.mp4" poster="videos/miniaturas/01-backend.jpg" controls preload="none" width="100%"></video>

Explica cómo está construido el servidor en Java 21 sin frameworks, cómo atiende cada petición y cómo protege la autenticación y los pagos.

| Minuto | Capítulo | Qué se ve |
| :-: | :--- | :--- |
| 0:00 | Introducción | Temario de los cinco capítulos. |
| 0:45 | 1. Visión del ecosistema | Cómo se conectan el frontend React, la app Android, el backend Java y PostgreSQL. |
| 1:45 | 2. Arquitectura Java | El servidor HTTP nativo frente a un framework pesado y el pool de conexiones a la base de datos. |
| 3:00 | 3. Capas y peticiones | El límite de 1.200 peticiones por minuto por IP, `ManejadorBase` (CORS, límite de peticiones y registros JSON) y las capas infraestructura, aplicación y dominio. |
| 4:30 | 4. Autenticación y pagos | Inicio de sesión con Google y Microsoft (SSO) y el flujo seguro de pago con Wompi. |
| 5:40 | 5. Calidad y pruebas | Suite de pruebas automatizadas, pruebas de carga con k6 y sondas de salud *liveness* y *readiness*. |
| 6:45 | Cierre | Cómo una arquitectura ligera escala sin perder control. |

---

## 2. Frontend y App Móvil

[![Frontend y App Móvil](videos/miniaturas/02-frontend-y-app-movil.jpg)](videos/02-frontend-y-app-movil.mp4)

<video src="videos/02-frontend-y-app-movil.mp4" poster="videos/miniaturas/02-frontend-y-app-movil.jpg" controls preload="none" width="100%"></video>

Muestra cómo un mismo código React sirve la tienda web, la PWA y la app Android, cómo se cargan las pantallas y cómo funcionan el acceso y el pago.

| Minuto | Capítulo | Qué se ve |
| :-: | :--- | :--- |
| 0:00 | Introducción | Temario de los cinco capítulos. |
| 0:45 | 1. Multiplataforma | Un código, tres experiencias: tienda web (React y Vite), PWA y app Android. Construcción con Node 20 y Nginx en el puerto 3001. |
| 1:50 | 2. Arquitectura | Las rutas de `App.jsx`, carga inmediata de las pantallas críticas y carga bajo demanda del resto; paneles por rol, marketplace y Tailwind CSS. |
| 3:13 | 3. Flujo de datos | `interceptorSesion`, que agrega el token a cada petición, y las funciones textiles: venta por metraje desde 0,5 m, calculadora de confección e inventario en vivo por WebSocket. |
| 4:20 | 4. Acceso y checkout | Rutas protegidas por sesión, inicio de sesión con SSO y los métodos de pago (Wompi, Mercado Pago, Nequi, Daviplata, Bre-B, ePayco, PSE y contraentrega). |
| 5:50 | 5. App Android y pruebas | Capacitor en Android, la suite de pruebas del frontend y el flujo de integración continua (ESLint, pruebas, compilación con Vite y Docker). |
| 7:05 | Cierre | Límites y alcance de la arquitectura. |

---

## 3. Base de datos PostgreSQL 17

[![Arquitectura PostgreSQL 17](videos/miniaturas/03-base-de-datos.jpg)](videos/03-base-de-datos.mp4)

<video src="videos/03-base-de-datos.mp4" poster="videos/miniaturas/03-base-de-datos.jpg" controls preload="none" width="100%"></video>

Parte de un problema concreto (dos clientes que compran el último metro al mismo tiempo) y explica cómo el esquema, las reglas y las transacciones lo resuelven.

| Minuto | Capítulo | Qué se ve |
| :-: | :--- | :--- |
| 0:00 | Introducción | El problema del último metro vendido dos veces y el temario. |
| 1:20 | 1. Arquitectura y esquema | Tablas, llaves foráneas y tercera forma normal; diferencia entre producto, rollo y pedido. |
| 2:55 | 2. Conexión y reglas | `NUMERIC` en lugar de `FLOAT` para metros y dinero, y restricciones que impiden stock negativo o descuentos irreales. |
| 4:20 | 3. Coherencia transaccional | La cadena producto → lote → rollo → retazo, `SELECT … FOR UPDATE` contra la sobreventa y el registro de mermas. |
| 6:15 | 4. Pagos seguros | Idempotencia de los eventos de pago y reparto de comisión entre plataforma y vendedor. |
| 7:30 | 5. Seguridad y rendimiento | Índices, protección de contraseñas, cero datos de tarjeta y auditoría. |
| 8:55 | Cierre | La base de datos como fuente de verdad. |

---

## Cifras de los videos frente al código actual

Los videos se grabaron entre el 29 y el 30 de noviembre de 2026. Algunas cifras cambiaron después con la versión de `main` del 30/11/2026 (`d5175f2`). Para la sustentación valen las del código:

| Video | Lo que dice el video | Código actual |
| :--- | :--- | :--- |
| Backend | 44 pruebas automatizadas | 113 pruebas: 67 del backend en 6 suites y 46 del frontend ([documento 14](14-plan-y-reporte-de-pruebas-iso25010.md)). |
| Frontend | 52 vistas y 58 rutas | 64 rutas en `App.jsx`, contando la página 404 ([documento 09](09-mapa-de-navegacion.md)). |
| Frontend | 42 rutas protegidas | Las rutas de los paneles usan `ProtectedRoute` y, desde el 30/11/2026, la API exige token y rol en sus endpoints. |
| Base de datos | 31 tablas | 34 tablas y 38 llaves foráneas con el backend en marcha ([documento 04](04-base-de-datos-diseno-y-esquema.md)). |
| Base de datos | Contraseñas con hash SHA-256 | PBKDF2 con sal; SHA-256 queda solo para validar hashes antiguos. |
| Base de datos | Reparto 10 % plataforma / 90 % vendedor | La tasa de comisión existe por vendedor, pero el checkout todavía no guarda la comisión en el pedido (defecto `BUG-MKT-02`, [documento 14](14-plan-y-reporte-de-pruebas-iso25010.md#9-defectos-abiertos-revisión-del-30112026)). |

## Archivos

```text
documentacion/
 ├── 18-videos-explicativos.md     # este documento
 └── videos/
      ├── index.html               # reproductor con los tres videos en orden
      ├── 01-backend.mp4
      ├── 02-frontend-y-app-movil.mp4
      ├── 03-base-de-datos.mp4
      └── miniaturas/              # portadas JPG de cada video
```

Los tres archivos pesan menos de 100 MB, el límite de GitHub por archivo, así que se pueden subir sin Git LFS. GitHub muestra un aviso con archivos de más de 50 MB, como el de la base de datos, pero lo acepta.
