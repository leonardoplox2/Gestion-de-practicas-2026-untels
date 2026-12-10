package pe.edu.untels.sgpp.practicas.infraestructura.persistencia;

import java.time.Clock;
import java.time.LocalDateTime;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;
import pe.edu.untels.sgpp.practicas.dominio.Notificador;

/** CU-34: guarda el aviso en la bandeja de notificaciones del usuario o del rol. */
@Component
class NotificadorJdbc implements Notificador {

    private final JdbcClient jdbc;
    private final Clock reloj;

    NotificadorJdbc(JdbcClient jdbc, Clock reloj) {
        this.jdbc = jdbc;
        this.reloj = reloj;
    }

    @Override
    public void notificar(String destinatario, String mensaje) {
        jdbc.sql("INSERT INTO notificacion (destinatario, mensaje, fecha) VALUES (?, ?, ?)")
                .params(destinatario, mensaje.length() > 500 ? mensaje.substring(0, 500) : mensaje, LocalDateTime.now(reloj))
                .update();
    }
}
