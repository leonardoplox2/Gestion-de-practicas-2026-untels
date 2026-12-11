package pe.edu.untels.sgpp.notificaciones.infraestructura.persistencia;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import pe.edu.untels.sgpp.notificaciones.dominio.Aviso;
import pe.edu.untels.sgpp.notificaciones.dominio.BandejaNotificaciones;
import pe.edu.untels.sgpp.notificaciones.dominio.Notificacion;

@Repository
class BandejaJdbc implements BandejaNotificaciones {

    private final JdbcClient jdbc;

    BandejaJdbc(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void guardar(Aviso aviso, LocalDateTime fecha) {
        for (String destinatario : aviso.destinatarios()) {
            jdbc.sql("INSERT INTO notificacion (destinatario, mensaje, fecha) VALUES (?, ?, ?)")
                    .params(destinatario, aviso.mensaje(), fecha).update();
        }
    }

    @Override
    public List<Notificacion> recientes(List<String> destinatarios, String usuario, int maximo) {
        return jdbc.sql("""
                SELECT n.id, n.mensaje, n.fecha, (l.usuario IS NOT NULL) AS leida
                FROM notificacion n
                LEFT JOIN notificacion_lectura l ON l.notificacion_id = n.id AND l.usuario = :usuario
                WHERE n.destinatario IN (:destinatarios)
                ORDER BY n.fecha DESC, n.id DESC LIMIT :maximo""")
                .param("usuario", usuario).param("destinatarios", destinatarios).param("maximo", maximo)
                .query((rs, n) -> new Notificacion(rs.getLong("id"), rs.getString("mensaje"),
                        rs.getObject("fecha", LocalDateTime.class), rs.getBoolean("leida")))
                .list();
    }

    @Override
    public void marcarLeidas(List<String> destinatarios, String usuario) {
        jdbc.sql("""
                INSERT INTO notificacion_lectura (notificacion_id, usuario)
                SELECT id, :usuario FROM notificacion WHERE destinatario IN (:destinatarios)
                ON CONFLICT DO NOTHING""")
                .param("usuario", usuario).param("destinatarios", destinatarios).update();
    }
}
