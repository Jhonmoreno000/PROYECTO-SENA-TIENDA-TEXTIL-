package infraestructura.api;

import java.io.File;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.Executors;

import com.sun.net.httpserver.HttpServer;

import aplicacion.servicios.ServicioAutenticacion;
import dominio.repositorios.RepositorioUsuario;
import infraestructura.api.manejadores.ManejadorArchivosEstaticos;
import infraestructura.api.manejadores.ManejadorAutenticacion;
import infraestructura.api.manejadores.ManejadorCarrito;
import infraestructura.api.manejadores.ManejadorCarrusel;
import infraestructura.api.manejadores.ManejadorConfiguracion;
import infraestructura.api.manejadores.ManejadorCupones;
import infraestructura.api.manejadores.ManejadorFactura;
import infraestructura.api.manejadores.ManejadorInventario;
import infraestructura.api.manejadores.ManejadorPagosWompi;
import infraestructura.api.manejadores.ManejadorPedidos;
import infraestructura.api.manejadores.ManejadorProductos;
import infraestructura.api.manejadores.ManejadorResenas;
import infraestructura.api.manejadores.ManejadorRetazos;
import infraestructura.api.manejadores.ManejadorSalud;
import infraestructura.api.manejadores.ManejadorSeccionesInicio;
import infraestructura.api.manejadores.ManejadorSoporte;
import infraestructura.api.manejadores.ManejadorTiendas;
import infraestructura.api.manejadores.ManejadorUsuarios;
import infraestructura.persistencia.jdbc.JdbcRepositorioUsuarioImpl;
import infraestructura.seguridad.VerificadorIdentidadSSOHttp;

// Servidor HTTP principal (/api/*) y arranque del canal WebSocket.
public class ServidorApi {

    // Constructor privado (servidor estatico).
    private ServidorApi() {}

    // Inicializa pool HTTP, rutas API y WebSocket.
    public static void iniciarServidor(int puerto) throws IOException {
        HttpServer servidor = HttpServer.create(new InetSocketAddress(puerto), 0);

        File directorioSubidas = new File("uploads");
        if (!directorioSubidas.exists()) {
            directorioSubidas.mkdir();
        }

        // Inyeccion manual de dependencias
        RepositorioUsuario repositorioUsuario = new JdbcRepositorioUsuarioImpl();
        ServicioAutenticacion servicioAutenticacion = new ServicioAutenticacion(repositorioUsuario, new VerificadorIdentidadSSOHttp());
        ManejadorAutenticacion manejadorAutenticacion = new ManejadorAutenticacion(servicioAutenticacion);

        // Instancias de manejadores HTTP
        ManejadorProductos manejadorProductos = new ManejadorProductos();
        ManejadorResenas manejadorResenas = new ManejadorResenas();
        ManejadorCarrusel manejadorCarrusel = new ManejadorCarrusel();
        ManejadorSeccionesInicio manejadorSeccionesInicio = new ManejadorSeccionesInicio();
        ManejadorUsuarios manejadorUsuarios = new ManejadorUsuarios(repositorioUsuario);
        ManejadorPedidos manejadorPedidos = new ManejadorPedidos();
        ManejadorFactura manejadorFactura = new ManejadorFactura();
        ManejadorCupones manejadorCupones = new ManejadorCupones();
        ManejadorConfiguracion manejadorConfiguracion = new ManejadorConfiguracion();
        ManejadorSoporte manejadorSoporte = new ManejadorSoporte();
        ManejadorCarrito manejadorCarrito = new ManejadorCarrito();
        ManejadorInventario manejadorInventario = new ManejadorInventario();
        ManejadorArchivosEstaticos manejadorArchivosEstaticos = new ManejadorArchivosEstaticos();
        ManejadorSalud manejadorSalud = new ManejadorSalud();
        ManejadorPagosWompi manejadorPagosWompi = new ManejadorPagosWompi();
        ManejadorRetazos manejadorRetazos = new ManejadorRetazos();
        ManejadorTiendas manejadorTiendas = new ManejadorTiendas();

        // Ejecuta migraciones idempotentes de pagos, retazos y marketplace
        infraestructura.persistencia.jdbc.MigradorEsquemaPagos.ejecutar();
        infraestructura.persistencia.jdbc.MigradorEsquemaMarketplace.ejecutar();

        // Registro de rutas REST (alias ES/EN)
        servidor.createContext("/health/live", manejadorSalud);
        servidor.createContext("/health/ready", manejadorSalud);
        servidor.createContext("/api/health", manejadorSalud);
        servidor.createContext("/api/salud", manejadorSalud);
        // Autenticación
        servidor.createContext("/api/login", manejadorAutenticacion);
        servidor.createContext("/api/iniciar-sesion", manejadorAutenticacion);
        servidor.createContext("/api/register", manejadorAutenticacion);
        servidor.createContext("/api/registro", manejadorAutenticacion);
        servidor.createContext("/api/autenticacion/sso", manejadorAutenticacion);
        servidor.createContext("/api/sso", manejadorAutenticacion);

        // Productos
        servidor.createContext("/api/products", manejadorProductos);
        servidor.createContext("/api/productos", manejadorProductos);

        // Retazos (Piezas unicas con descuento)
        servidor.createContext("/api/retazos", manejadorRetazos);
        servidor.createContext("/api/remnants", manejadorRetazos);

        // Reseñas
        servidor.createContext("/api/reviews", manejadorResenas);
        servidor.createContext("/api/resenas", manejadorResenas);

        // Carrusel
        servidor.createContext("/api/carousel", manejadorCarrusel);
        servidor.createContext("/api/carrusel", manejadorCarrusel);

        // Secciones de Inicio
        servidor.createContext("/api/home-sections", manejadorSeccionesInicio);
        servidor.createContext("/api/secciones-inicio", manejadorSeccionesInicio);

        // Usuarios
        servidor.createContext("/api/users", manejadorUsuarios);
        servidor.createContext("/api/usuarios", manejadorUsuarios);

        // Pedidos
        servidor.createContext("/api/orders", manejadorPedidos);
        servidor.createContext("/api/pedidos", manejadorPedidos);

        // Pasarela de pagos Wompi
        servidor.createContext("/api/payments", manejadorPagosWompi);
        servidor.createContext("/api/pagos", manejadorPagosWompi);

        // Facturación
        servidor.createContext("/api/invoices", manejadorFactura);
        servidor.createContext("/api/facturas", manejadorFactura);

        // Cupones
        servidor.createContext("/api/coupons", manejadorCupones);
        servidor.createContext("/api/cupones", manejadorCupones);

        // Configuración
        servidor.createContext("/api/config", manejadorConfiguracion);
        servidor.createContext("/api/configuracion", manejadorConfiguracion);

        // Soporte y Reportes
        servidor.createContext("/api/support", manejadorSoporte);
        servidor.createContext("/api/soporte", manejadorSoporte);

        // Carrito
        servidor.createContext("/api/cart", manejadorCarrito);
        servidor.createContext("/api/carrito", manejadorCarrito);

        // Inventario, corte, etiquetas y metricas
        servidor.createContext("/api/inventory", manejadorInventario);
        servidor.createContext("/api/inventario", manejadorInventario);
        servidor.createContext("/api/metrics", manejadorInventario);
        servidor.createContext("/api/metricas", manejadorInventario);
        servidor.createContext("/api/activity", manejadorInventario);
        servidor.createContext("/api/actividad", manejadorInventario);
        servidor.createContext("/api/auditoria", manejadorInventario);
        servidor.createContext("/api/audit", manejadorInventario);
        servidor.createContext("/api/banner", manejadorInventario);

        // Archivos estáticos
        servidor.createContext("/uploads", manejadorArchivosEstaticos);

        // Marketplace multivendedor (tiendas, alertas y VIP)
        servidor.createContext("/api/tiendas", manejadorTiendas);
        servidor.createContext("/api/stores", manejadorTiendas);
        servidor.createContext("/api/vendedor/alertas", manejadorTiendas);
        servidor.createContext("/api/seller/alerts", manejadorTiendas);
        servidor.createContext("/api/clientes/elegibilidad-vip", manejadorTiendas);
        servidor.createContext("/api/clients/vip-eligibility", manejadorTiendas);

        // Pool de hilos virtual/cacheado HTTP
        int numeroHilos = Math.max(32, Runtime.getRuntime().availableProcessors() * 8);
        servidor.setExecutor(Executors.newFixedThreadPool(numeroHilos));

        servidor.start();
        System.out.println("Servidor API (Alto Rendimiento Concurrente: " + numeroHilos + " hilos) corriendo en puerto: " + puerto);

        // Arranca servidor WebSocket RFC 6455 en puerto dedicado (PORT+1 / 8082).
        int puertoWs = infraestructura.configuracion.ConfiguracionEntorno.obtenerEntero("WS_PORT", 8082);
        infraestructura.api.websocket.ServidorWebSocket.iniciar(puertoWs);
    }
}
