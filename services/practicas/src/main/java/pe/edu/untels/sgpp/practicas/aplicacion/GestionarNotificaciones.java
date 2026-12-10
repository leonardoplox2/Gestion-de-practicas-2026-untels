package pe.edu.untels.sgpp.practicas.aplicacion;

import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.untels.sgpp.practicas.dominio.BandejaNotificaciones;
import pe.edu.untels.sgpp.practicas.dominio.Notificacion;
import pe.edu.untels.sgpp.practicas.dominio.PlazaRepositorio;

/** CU-34: bandeja de avisos del usuario: los suyos, los de sus roles y, si representa a una entidad, los de su RUC. */
@Service
public class GestionarNotificaciones {

    private static final int MAXIMO = 30;

    private final BandejaNotificaciones bandeja;
    private final PlazaRepositorio plazas;

    public GestionarNotificaciones(BandejaNotificaciones bandeja, PlazaRepositorio plazas) {
        this.bandeja = bandeja;
        this.plazas = plazas;
    }

    public record Bandeja(long sinLeer, List<Notificacion> notificaciones) {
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

    private List<String> destinatarios(String usuario, List<String> roles) {
        List<String> d = new ArrayList<>();
        d.add(usuario);
        roles.forEach(r -> d.add("rol:" + r));
        if (roles.contains("ENTIDAD")) {
            plazas.rucDelUsuario(usuario).ifPresent(ruc -> d.add("ruc:" + ruc));
        }
        return d;
    }
}
