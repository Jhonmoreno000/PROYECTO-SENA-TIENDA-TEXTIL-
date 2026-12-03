package infraestructura.api.websocket;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.function.Consumer;

// Conexion WebSocket RFC 6455 por socket cliente.
public class ClienteWebSocket implements Runnable {
    private static final String GUID_WEBSOCKET = "258EAFA5-E914-47DA-95CA-C5AB0DC85B11";

    private final Socket socket;
    private final Consumer<String> alRecibirMensaje;
    private final Consumer<ClienteWebSocket> alCerrarConexion;
    private volatile boolean activo = true;
    private volatile boolean autenticado = false;
    private OutputStream salida;

    // Construye sesion WebSocket por socket cliente.
    public ClienteWebSocket(Socket socket, Consumer<String> alRecibirMensaje, Consumer<ClienteWebSocket> alCerrarConexion) {
        this.socket = socket;
        this.alRecibirMensaje = alRecibirMensaje;
        this.alCerrarConexion = alCerrarConexion;
    }

    // Ejecuta handshake RFC 6455 y bucle de lectura de frames entrantes.
    @Override
    public void run() {
        try {
            InputStream entrada = socket.getInputStream();
            this.salida = socket.getOutputStream();

            if (!realizarHandshake(entrada, salida)) {
                cerrar();
                return;
            }

            // Bucle de lectura y desenmascarado de frames RFC 6455.
            while (activo && !socket.isClosed()) {
                int primerByte = entrada.read();
                if (primerByte == -1) {
                    break;
                }

                int opcode = primerByte & 0x0F;
                int segundoByte = entrada.read();
                if (segundoByte == -1) {
                    break;
                }

                boolean enmascarado = (segundoByte & 0x80) != 0;
                long longitudCarga = segundoByte & 0x7F;

                if (longitudCarga == 126) {
                    int b1 = entrada.read();
                    int b2 = entrada.read();
                    if (b1 == -1 || b2 == -1) break;
                    longitudCarga = ((b1 & 0xFF) << 8) | (b2 & 0xFF);
                } else if (longitudCarga == 127) {
                    long len = 0;
                    for (int i = 0; i < 8; i++) {
                        int b = entrada.read();
                        if (b == -1) break;
                        len = (len << 8) | (b & 0xFF);
                    }
                    longitudCarga = len;
                }

                byte[] mascara = new byte[4];
                if (enmascarado) {
                    int leidosMascara = 0;
                    while (leidosMascara < 4) {
                        int r = entrada.read(mascara, leidosMascara, 4 - leidosMascara);
                        if (r == -1) break;
                        leidosMascara += r;
                    }
                }

                if (longitudCarga > 10 * 1024 * 1024) { // Límite defensivo de 10 MB por trama
                    cerrar();
                    break;
                }

                byte[] carga = new byte[(int) longitudCarga];
                int totalLeido = 0;
                while (totalLeido < longitudCarga) {
                    int r = entrada.read(carga, totalLeido, (int) longitudCarga - totalLeido);
                    if (r == -1) break;
                    totalLeido += r;
                }

                if (enmascarado) {
                    for (int i = 0; i < carga.length; i++) {
                        carga[i] = (byte) (carga[i] ^ mascara[i % 4]);
                    }
                }

                // Opcode 0x8: cierre de conexion
                if (opcode == 0x8) { 
                    cerrar();
                    break;
                }
                // Opcode 0x9: responde Pong (0xA)
                else if (opcode == 0x9) {
                    enviarPong(carga);
                }
                // Opcode 0x1: mensaje de texto UTF-8
                else if (opcode == 0x1) {
                    String texto = new String(carga, StandardCharsets.UTF_8);
                    if (alRecibirMensaje != null) {
                        alRecibirMensaje.accept(texto);
                    }
                }
            }
        } catch (Exception e) {
            // Cierre esperado por desconexion o I/O
        } finally {
            cerrar();
        }
    }

    // Valida cabecera Sec-WebSocket-Key y responde HTTP 101 Switching Protocols.
    private boolean realizarHandshake(InputStream entrada, OutputStream salida) throws Exception {
        ByteArrayOutputStream bufferPeticion = new ByteArrayOutputStream();
        byte[] buffer = new byte[1024];
        int bytesLeidos;

        while ((bytesLeidos = entrada.read(buffer)) != -1) {
            bufferPeticion.write(buffer, 0, bytesLeidos);
            String texto = bufferPeticion.toString(StandardCharsets.UTF_8);
            if (texto.contains("\r\n\r\n")) {
                break;
            }
        }

        String peticionCompleta = bufferPeticion.toString(StandardCharsets.UTF_8);
        String claveSec = null;
        String originHeader = null;
        String[] lineas = peticionCompleta.split("\r\n");

        if (lineas.length > 0 && lineas[0].contains("token=")) {
            int idx = lineas[0].indexOf("token=");
            int fin = lineas[0].indexOf(' ', idx);
            String rawToken = fin > idx ? lineas[0].substring(idx + 6, fin) : lineas[0].substring(idx + 6);
            int amp = rawToken.indexOf('&');
            if (amp >= 0) rawToken = rawToken.substring(0, amp);
            try {
                String tokenDecodificado = java.net.URLDecoder.decode(rawToken.trim(), StandardCharsets.UTF_8);
                var identidad = infraestructura.seguridad.TokenSesion.verificar(tokenDecodificado);
                if (identidad.isPresent()) {
                    this.autenticado = true;
                }
            } catch (Exception ignored) {}
        }

        for (String linea : lineas) {
            if (linea.toLowerCase().startsWith("sec-websocket-key:")) {
                claveSec = linea.substring("sec-websocket-key:".length()).trim();
            } else if (linea.toLowerCase().startsWith("origin:")) {
                originHeader = linea.substring("origin:".length()).trim();
            }
        }

        if (claveSec == null) {
            return false;
        }

        String origenPermitido = infraestructura.configuracion.ConfiguracionEntorno.obtener("CORS_ALLOWED_ORIGIN", "*");
        if (origenPermitido != null && !origenPermitido.isBlank() && !"*".equals(origenPermitido.trim())) {
            boolean originOk = false;
            if (originHeader != null) {
                for (String p : origenPermitido.split(",")) {
                    if (p.trim().equalsIgnoreCase(originHeader)) {
                        originOk = true;
                        break;
                    }
                }
            }
            if (!originOk) {
                salida.write("HTTP/1.1 403 Forbidden\r\n\r\n".getBytes(StandardCharsets.UTF_8));
                salida.flush();
                return false;
            }
        }

        MessageDigest digest = MessageDigest.getInstance("SHA-1");
        byte[] hash = digest.digest((claveSec + GUID_WEBSOCKET).getBytes(StandardCharsets.UTF_8));
        String respuestaAccept = Base64.getEncoder().encodeToString(hash);

        String respuestaHttp = "HTTP/1.1 101 Switching Protocols\r\n" +
                "Upgrade: websocket\r\n" +
                "Connection: Upgrade\r\n" +
                "Sec-WebSocket-Accept: " + respuestaAccept + "\r\n\r\n";

        salida.write(respuestaHttp.getBytes(StandardCharsets.UTF_8));
        salida.flush();
        return true;
    }

    // Codifica y envia trama WebSocket de texto UTF-8 (FIN + Opcode 0x1).
    public synchronized void enviarTexto(String mensaje) {
        if (!activo || socket.isClosed() || salida == null) {
            return;
        }
        try {
            byte[] carga = mensaje.getBytes(StandardCharsets.UTF_8);
            int len = carga.length;

            salida.write(0x81); // 0x81 = FIN + Opcode de texto (1)

            if (len <= 125) {
                salida.write(len);
            } else if (len <= 65535) {
                salida.write(126);
                salida.write((len >> 8) & 0xFF);
                salida.write(len & 0xFF);
            } else {
                salida.write(127);
                for (int i = 7; i >= 0; i--) {
                    salida.write((len >> (8 * i)) & 0xFF);
                }
            }

            salida.write(carga);
            salida.flush();
        } catch (Exception e) {
            cerrar();
        }
    }

    // Responde trama de control Pong (0x8A).
    private synchronized void enviarPong(byte[] carga) {
        if (!activo || socket.isClosed() || salida == null) return;
        try {
            salida.write(0x8A); // Pong
            salida.write(carga.length & 0x7F);
            salida.write(carga);
            salida.flush();
        } catch (Exception ignored) {}
    }

    // Cierra socket cliente y notifica baja al servidor WebSocket.
    public void cerrar() {
        activo = false;
        try {
            if (!socket.isClosed()) {
                socket.close();
            }
        } catch (Exception ignored) {}
        if (alCerrarConexion != null) {
            alCerrarConexion.accept(this);
        }
    }

    // Retorna true si el socket cliente permanece abierto.
    public boolean estaActivo() {
        return activo && !socket.isClosed();
    }

    public boolean estaAutenticado() {
        return autenticado;
    }
}
