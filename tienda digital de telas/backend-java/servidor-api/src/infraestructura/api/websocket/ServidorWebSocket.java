package infraestructura.api.websocket;

import com.google.gson.Gson;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// Servidor WebSocket RFC 6455 para broadcast de stock, pedidos y alertas.
public class ServidorWebSocket {
    private static final Gson gson = new Gson();
    private static final List<ClienteWebSocket> clientes = new CopyOnWriteArrayList<>();
    private static ServerSocket serverSocket;
    private static ExecutorService poolConexiones;
    private static volatile boolean enEjecucion = false;
    private static int puertoActivo = 8082;

    // Inicia ServerSocket WebSocket en hilo demonio.
    public static synchronized void iniciar(int puerto) {
        if (enEjecucion) {
            return;
        }
        puertoActivo = puerto;
        enEjecucion = true;
        poolConexiones = Executors.newCachedThreadPool();

        Thread hiloServidor = new Thread(() -> {
            try {
                serverSocket = new ServerSocket(puertoActivo);
                System.out.println("Servidor WebSocket (En Vivo / Tiempo Real) activo en ws://localhost:" + puertoActivo);

                while (enEjecucion && !serverSocket.isClosed()) {
                    try {
                        Socket socket = serverSocket.accept();
                        ClienteWebSocket cliente = new ClienteWebSocket(
                                socket,
                                ServidorWebSocket::procesarMensajeEntrante,
                                clientes::remove
                        );
                        clientes.add(cliente);
                        poolConexiones.execute(cliente);

                        // Envia evento CONECTADO de bienvenida.
                        cliente.enviarTexto(gson.toJson(new MensajeWebSocket("CONECTADO", Map.of(
                                "mensaje", "Conexión en vivo con D&D Textil activa",
                                "puerto", puertoActivo
                        ))));
                    } catch (IOException e) {
                        if (!enEjecucion) break;
                    }
                }
            } catch (Exception e) {
                if (enEjecucion) {
                    System.err.println("Aviso WebSocket: no se pudo enlazar el puerto " + puertoActivo + " (" + e.getMessage() + ")");
                }
            } finally {
                detener();
            }
        }, "ServidorWebSocket-Listener");

        hiloServidor.setDaemon(true);
        hiloServidor.start();
    }

    // Despacha mensajes entrantes de clientes WebSocket.
    private static void procesarMensajeEntrante(String mensaje) {
        if ("ping".equalsIgnoreCase(mensaje.trim())) {
            transmitir("PONG", Map.of("hora", System.currentTimeMillis()));
        }
    }

    // Difunde evento JSON a todos los clientes activos.
    public static void transmitir(String tipo, Object datos) {
        if (!enEjecucion || clientes.isEmpty()) {
            return;
        }
        boolean requiereAutenticacion = "NUEVO_PEDIDO".equals(tipo)
                || "PEDIDO_ACTUALIZADO".equals(tipo)
                || "NOTIFICACION".equals(tipo);
        String json = gson.toJson(new MensajeWebSocket(tipo, datos));
        for (ClienteWebSocket cliente : clientes) {
            if (cliente.estaActivo()) {
                if (!requiereAutenticacion || cliente.estaAutenticado()) {
                    cliente.enviarTexto(json);
                }
            } else {
                clientes.remove(cliente);
            }
        }
    }

    // Broadcast STOCK_ACTUALIZADO.
    public static void transmitirStock(int idProducto, Double stock) {
        transmitir("STOCK_ACTUALIZADO", Map.of(
                "idProducto", idProducto,
                "stock", stock != null ? stock : 0.0
        ));
    }

    // Broadcast PEDIDO_ACTUALIZADO.
    public static void transmitirPedido(int idPedido, String estado) {
        transmitir("PEDIDO_ACTUALIZADO", Map.of(
                "idPedido", idPedido,
                "estado", estado
        ));
    }

    // Broadcast NOTIFICACION global.
    public static void transmitirNotificacion(String titulo, String mensaje, String tipoAlerta) {
        transmitir("NOTIFICACION", Map.of(
                "titulo", titulo,
                "mensaje", mensaje,
                "tipo", tipoAlerta != null ? tipoAlerta : "info"
        ));
    }

    // Retorna conteo de clientes conectados.
    public static int obtenerConexionesActivas() {
        return clientes.size();
    }

    // Retorna copia de clientes activos conectados.
    public static List<ClienteWebSocket> obtenerClientes() {
        return Collections.unmodifiableList(clientes);
    }

    // Detiene servidor y cierra sockets activos.
    public static synchronized void detener() {
        enEjecucion = false;
        for (ClienteWebSocket cliente : clientes) {
            cliente.cerrar();
        }
        clientes.clear();
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (Exception ignored) {}
        if (poolConexiones != null) {
            poolConexiones.shutdownNow();
        }
    }
}
