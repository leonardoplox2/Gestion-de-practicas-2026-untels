package pe.edu.untels.sgpp.notificaciones.dominio;

import java.time.LocalDateTime;
import java.util.List;

/** CU-34: avisos guardados por destinatario y las lecturas de cada usuario. */
public interface BandejaNotificaciones {

    void guardar(Aviso aviso, LocalDateTime fecha);

    List<Notificacion> recientes(List<String> destinatarios, String usuario, int maximo);

    void marcarLeidas(List<String> destinatarios, String usuario);
}
