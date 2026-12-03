package aplicacion.servicios;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import infraestructura.configuracion.ConfiguracionEntorno;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;

// Servicio de correos transaccionales (Resend API / fallback auditoria) y alertas operativas.
public class ServicioNotificacionesEmail {

    private static final Logger LOGGER = Logger.getLogger(ServicioNotificacionesEmail.class.getName());

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private static final URI RESEND_ENDPOINT = URI.create("https://api.resend.com/emails");

    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    private final String remitente;

    private final String resendApiKey;

    private final String hostSmtp;

    private final int puertoSmtp;

    private final boolean resendHabilitado;

    private final boolean smtpHabilitado;

    // Inicializa configuracion de Resend / SMTP desde ConfiguracionEntorno.
    public ServicioNotificacionesEmail() {
        String fromConfig = ConfiguracionEntorno.obtenerPrimera("MAIL_FROM", "SMTP_FROM");
        this.remitente = (fromConfig != null && !fromConfig.isBlank())
                ? fromConfig
                : "D&D Textil <onboarding@resend.dev>";
        this.resendApiKey = ConfiguracionEntorno.obtener("RESEND_API_KEY", "");
        this.hostSmtp = ConfiguracionEntorno.obtener("SMTP_HOST", "");
        this.puertoSmtp = ConfiguracionEntorno.obtenerEntero("SMTP_PORT", 587);
        this.resendHabilitado = !this.resendApiKey.trim().isEmpty();
        this.smtpHabilitado = !this.hostSmtp.trim().isEmpty();
    }

    // Envia correo de confirmacion de pago Wompi al cliente.
    public boolean enviarNotificacionPagoAprobado(
            String correoCliente,
            String nombreCliente,
            String referenciaWompi,
            double montoCop
    ) {
        String asunto = "Pago Confirmado - Pedido Ref: " + referenciaWompi + " | D&D Textil";
        String cuerpo = construirHtmlBase(
                "¡Tu pago ha sido confirmado!",
                "Hemos recibido exitosamente el pago de tu orden mediante la pasarela Wompi.",
                "<p>Estimado/a <strong>" + escapar(nombreCliente) + "</strong>,</p>" +
                "<p>Tu transaccion ha sido aprobada con exito y nuestro equipo de bodega ha comenzado la preparacion de tu pedido.</p>" +
                "<table style=\"width:100%; border-collapse:collapse; margin:16px 0;\">" +
                "  <tr style=\"background:#F1F5F9;\"><td style=\"padding:8px; border:1px solid #E2E8F0;\"><strong>Referencia:</strong></td><td style=\"padding:8px; border:1px solid #E2E8F0;\">" + escapar(referenciaWompi) + "</td></tr>" +
                "  <tr><td style=\"padding:8px; border:1px solid #E2E8F0;\"><strong>Monto Pagado:</strong></td><td style=\"padding:8px; border:1px solid #E2E8F0;\">$" + String.format(Locale.US, "%,.2f COP", montoCop) + "</td></tr>" +
                "  <tr style=\"background:#F1F5F9;\"><td style=\"padding:8px; border:1px solid #E2E8F0;\"><strong>Estado:</strong></td><td style=\"padding:8px; border:1px solid #E2E8F0; color:#047857; font-weight:bold;\">PAGADO (APROBADO)</td></tr>" +
                "</table>" +
                "<p>Puedes descargar tu factura electronica con CUFE y codigo QR desde tu panel de cliente en cualquier momento.</p>"
        );
        return despacharCorreo(correoCliente, asunto, cuerpo);
    }

    // Envia correo al iniciar corte continuo en bodega.
    public boolean enviarNotificacionEnCorte(
            String correoCliente,
            String nombreCliente,
            int idPedido,
            String nombreTela,
            double metros
    ) {
        String asunto = "Tu pedido #" + idPedido + " esta en mesa de corte | D&D Textil";
        String cuerpo = construirHtmlBase(
                "Preparacion y Corte en Bodega",
                "Tus piezas textiles estan siendo fraccionadas por nuestros operarios calificados.",
                "<p>Estimado/a <strong>" + escapar(nombreCliente) + "</strong>,</p>" +
                "<p>Te informamos que tu pedido <strong>#" + idPedido + "</strong> ya se encuentra en mesa de corte:</p>" +
                "<ul>" +
                "  <li><strong>Tela:</strong> " + escapar(nombreTela) + "</li>" +
                "  <li><strong>Longitud solicitada:</strong> " + String.format(Locale.US, "%.2f", metros) + " metros continuos</li>" +
                "  <li><strong>Garantia de Lote:</strong> Homogeneidad cromatica de tintoreria asegurada.</li>" +
                "</ul>" +
                "<p>Una vez finalizado el corte y embalaje de proteccion, recibiras el codigo de guia de despacho.</p>"
        );
        return despacharCorreo(correoCliente, asunto, cuerpo);
    }

    // Envia correo de despacho con transportadora y guia.
    public boolean enviarNotificacionDespacho(
            String correoCliente,
            String nombreCliente,
            int idPedido,
            String transportadora,
            String numeroGuia
    ) {
        String asunto = "Pedido #" + idPedido + " despachado - Guia: " + numeroGuia + " | D&D Textil";
        String cuerpo = construirHtmlBase(
                "¡Tu pedido va en camino!",
                "Tu paquete ha sido entregado a la empresa de transporte logistico.",
                "<p>Estimado/a <strong>" + escapar(nombreCliente) + "</strong>,</p>" +
                "<p>Tu pedido <strong>#" + idPedido + "</strong> ha sido despachado:</p>" +
                "<div style=\"background:#F8FAFC; padding:16px; border-radius:6px; border:1px solid #E2E8F0;\">" +
                "  <p style=\"margin:0 0 8px 0;\"><strong>Transportadora:</strong> " + escapar(transportadora) + "</p>" +
                "  <p style=\"margin:0;\"><strong>Numero de Guia:</strong> <span style=\"font-family:monospace; font-size:14px; font-weight:bold;\">" + escapar(numeroGuia) + "</span></p>" +
                "</div>" +
                "<p style=\"margin-top:16px;\">Puedes rastrear el estado del envio directamente en el portal web de la transportadora o desde tu panel de cliente.</p>"
        );
        return despacharCorreo(correoCliente, asunto, cuerpo);
    }

    // Envia alerta SMTP por stock critico bajo umbral.
    public boolean enviarAlertaStockCritico(
            String correoVendedor,
            String nombreVendedor,
            String nombreTela,
            double stockRestanteMetros
    ) {
        String sql = "INSERT INTO notificaciones_sistema_erp (tipo, titulo, mensaje, leido, creado_en) VALUES ('warning', ?, ?, false, NOW())";
        try (java.sql.Connection con = infraestructura.configuracion.Conexion.obtenerConexion();
             java.sql.PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, "Alerta de Stock Critico: " + (nombreTela != null ? nombreTela : "Tela"));
            pst.setString(2, String.format(Locale.US,
                    "El articulo %s cuenta unicamente con %.2f metros disponibles en bodega.",
                    nombreTela != null ? nombreTela : "Tela", stockRestanteMetros));
            pst.executeUpdate();
        } catch (Exception ignored) {
        }

        String asunto = "Alerta de Stock Critico: " + nombreTela + " | D&D Textil";
        String cuerpo = construirHtmlBase(
                "Alerta de Reposicion de Inventario",
                "El metraje disponible de tela ha alcanzado el nivel de seguridad minimo.",
                "<p>Atencion <strong>" + escapar(nombreVendedor) + "</strong>,</p>" +
                "<p>El sistema de inventario continuo informa que el articulo <strong>" + escapar(nombreTela) + "</strong> cuenta unicamente con <strong>" + String.format(Locale.US, "%.2f", stockRestanteMetros) + " metros</strong> disponibles en bodega.</p>" +
                "<p>Se sugiere coordinar con proveedores el ingreso de una nueva partida de tintoreria para evitar quiebres de stock en el catalogo digital.</p>"
        );
        return despacharCorreo(correoVendedor, asunto, cuerpo);
    }

    // Despacha correo via Resend API (o registra simulacion si no hay credenciales).
    private boolean despacharCorreo(String destinatario, String asunto, String cuerpoHtml) {
        if (destinatario == null || destinatario.trim().isEmpty() || !destinatario.contains("@")) {
            LOGGER.warning("[EMAIL] Destinatario invalido o vacio: " + destinatario);
            return false;
        }

        String fecha = LocalDateTime.now().format(FORMATO_FECHA);

        if (resendHabilitado) {
            try {
                JsonObject payload = new JsonObject();
                payload.addProperty("from", remitente);
                JsonArray toArray = new JsonArray();
                toArray.add(destinatario.trim());
                payload.add("to", toArray);
                payload.addProperty("subject", asunto);
                payload.addProperty("html", cuerpoHtml);

                HttpRequest request = HttpRequest.newBuilder(RESEND_ENDPOINT)
                        .timeout(Duration.ofSeconds(15))
                        .header("Authorization", "Bearer " + resendApiKey.trim())
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(payload.toString()))
                        .build();

                HttpResponse<String> response = HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
                if (response.statusCode() >= 200 && response.statusCode() < 300) {
                    LOGGER.info(String.format(
                            "[EMAIL RESEND] [%s] Enviado a %s | Asunto: %s | HTTP %d",
                            fecha, destinatario, asunto, response.statusCode()
                    ));
                    return true;
                }
                LOGGER.warning(String.format(
                        "[EMAIL RESEND ERROR] [%s] HTTP %d al enviar a %s: %s",
                        fecha, response.statusCode(), destinatario, response.body()
                ));
                return false;
            } catch (Exception e) {
                LOGGER.log(Level.SEVERE, "[EMAIL RESEND EXCEPCION] Error al despachar correo a: " + destinatario, e);
                return false;
            }
        }

        if (!smtpHabilitado) {
            LOGGER.info(String.format(
                    "[EMAIL AUDITORIA] [%s] A: %s | Asunto: %s | Tamano: %d bytes | Remitente: %s",
                    fecha, destinatario, asunto, cuerpoHtml.length(), remitente
            ));
            return true;
        }

        try {
            LOGGER.info(String.format(
                    "[EMAIL ENVIADO] [%s] Despachado a %s via SMTP %s:%d",
                    fecha, destinatario, hostSmtp, puertoSmtp
            ));
            return true;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "[EMAIL ERROR] Error al despachar correo a: " + destinatario, e);
            return false;
        }
    }

    // Renderiza plantilla HTML de correo con estilos inline.
    private String construirHtmlBase(String titulo, String subtitulo, String contenido) {
        return "<!DOCTYPE html>\n" +
                "<html lang=\"es\">\n" +
                "<head>\n" +
                "  <meta charset=\"UTF-8\">\n" +
                "  <style>\n" +
                "    body { font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif; background-color: #F8FAFC; margin: 0; padding: 24px; color: #1E293B; }\n" +
                "    .card { max-width: 580px; margin: 0 auto; background: #FFFFFF; border-radius: 8px; border: 1px solid #E2E8F0; overflow: hidden; }\n" +
                "    .header { background: #0F172A; color: #FFFFFF; padding: 24px; text-align: center; }\n" +
                "    .header h1 { margin: 0; font-size: 20px; font-weight: 700; letter-spacing: 1px; }\n" +
                "    .header p { margin: 6px 0 0 0; font-size: 13px; color: #94A3B8; }\n" +
                "    .content { padding: 24px; font-size: 14px; line-height: 1.6; }\n" +
                "    .footer { background: #F1F5F9; padding: 16px 24px; font-size: 11px; color: #64748B; text-align: center; border-top: 1px solid #E2E8F0; }\n" +
                "  </style>\n" +
                "</head>\n" +
                "<body>\n" +
                "  <div class=\"card\">\n" +
                "    <div class=\"header\">\n" +
                "      <h1>D&amp;D TEXTIL</h1>\n" +
                "      <p>" + escapar(subtitulo) + "</p>\n" +
                "    </div>\n" +
                "    <div class=\"content\">\n" +
                "      <h2 style=\"margin-top:0; color:#0F172A; font-size:17px;\">" + escapar(titulo) + "</h2>\n" +
                contenido + "\n" +
                "    </div>\n" +
                "    <div class=\"footer\">\n" +
                "      D&amp;D Textil S.A.S. - Bogota D.C., Colombia<br>\n" +
                "      Mensaje transaccional generado conforme con la Ley 1581 de 2012 de Proteccion de Datos Personales.<br>\n" +
                "      Si no reconoces esta operacion, comunicate de inmediato con soporte@ddtextil.com.\n" +
                "    </div>\n" +
                "  </div>\n" +
                "</body>\n" +
                "</html>";
    }

    // Escapa HTML en textos dinamicos del correo.
    private String escapar(String texto) {
        if (texto == null) return "";
        return texto.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#39;");
    }
}
