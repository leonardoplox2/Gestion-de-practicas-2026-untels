package pe.edu.untels.sgpp.practicas.infraestructura.notificaciones;

import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.client.RestClient;
import pe.edu.untels.sgpp.practicas.dominio.Notificador;
import pe.edu.untels.sgpp.practicas.dominio.PlazaRepositorio;
import pe.edu.untels.sgpp.practicas.infraestructura.identidad.TokenDeServicio;

/**
 * CU-34: entrega los avisos al microservicio notificaciones (ADR 0005) con el token de la cuenta de servicio.
 * Se envían recién cuando la transacción se confirma, para no avisar de algo que se revirtió. Si notificaciones
 * no responde, el trámite del usuario no falla: el aviso se pierde y queda registrado en el log.
 */
@Component
class ClienteNotificaciones implements Notificador {

    private static final Logger LOG = LoggerFactory.getLogger(ClienteNotificaciones.class);

    private final RestClient cliente;
    private final TokenDeServicio token;
    private final PlazaRepositorio plazas;

    ClienteNotificaciones(@Value("${sgpp.notificaciones-url}") String url, TokenDeServicio token, PlazaRepositorio plazas) {
        this.cliente = RestClient.create(url);
        this.token = token;
        this.plazas = plazas;
    }

    @Override
    public void notificar(String destinatario, String mensaje) {
        // Una entidad no tiene cuenta propia: el aviso va a cada representante vinculado a su RUC.
        List<String> destinatarios = destinatario.startsWith("ruc:")
                ? plazas.usuariosDeEntidad(destinatario.substring(4))
                : List.of(destinatario);
        if (destinatarios.isEmpty()) {
            return;
        }
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    enviar(destinatarios, mensaje);
                }
            });
        } else {
            enviar(destinatarios, mensaje);
        }
    }

    private void enviar(List<String> destinatarios, String mensaje) {
        try {
            cliente.post().uri("/api/notificaciones")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token.token())
                    .body(Map.of("destinatarios", destinatarios, "mensaje", mensaje))
                    .retrieve().toBodilessEntity();
        } catch (RuntimeException e) {
            LOG.warn("NOTIFICACION_NO_ENTREGADA destinatarios={} motivo={}", destinatarios, e.getMessage());
        }
    }
}
