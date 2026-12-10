package pe.edu.untels.sgpp.notificaciones.aplicacion;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.untels.sgpp.notificaciones.dominio.Aviso;
import pe.edu.untels.sgpp.notificaciones.dominio.BandejaNotificaciones;
import pe.edu.untels.sgpp.notificaciones.dominio.Notificacion;

/** CU-34: recibe avisos de los otros servicios y arma la bandeja del usuario (los suyos y los de sus roles). */
@Service
public class GestionarNotificaciones {

    private static final int MAXIMO = 30;

    private final BandejaNotificaciones bandeja;
    private final Clock reloj;

    public GestionarNotificaciones(BandejaNotificaciones bandeja, Clock reloj) {
        this.bandeja = bandeja;
        this.reloj = reloj;
    }

    public record Bandeja(long sinLeer, List<Notificacion> notificaciones) {
    }

    @Transactional
    public void enviar(Aviso aviso) {
        bandeja.guardar(aviso, LocalDateTime.now(reloj));
    }

    @Transactional(readOnly = true)
    public Bandeja mias(String usuario, List<String> roles) {
        List<Notificacion> lista = bandeja.recientes(destinatarios(usuario, roles), usuario, MAXIMO);
        return new Bandeja(lista.stream().filter(n -> !n.leida()).count(), lista);
    }

    @Transactional
    public Bandeja marcarLeidas(String usuario, List<String> roles) {
        bandeja.marcarLeidas(destinatarios(usuario, roles), usuario);
        return mias(usuario, roles);
    }

    private static List<String> destinatarios(String usuario, List<String> roles) {
        List<String> d = new ArrayList<>();
        d.add(usuario);
        roles.forEach(r -> d.add("rol:" + r));
        return d;
    }
}
