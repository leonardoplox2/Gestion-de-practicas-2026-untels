package pe.edu.untels.sgpp.practicas.dominio;

import java.util.List;

/** CU-34: avisos dirigidos al usuario, a uno de sus roles ("rol:X") o a su entidad ("ruc:X"). */
public interface BandejaNotificaciones {

    List<Notificacion> recientes(List<String> destinatarios, String usuario, int maximo);

    void marcarLeidas(List<String> destinatarios, String usuario);
}
