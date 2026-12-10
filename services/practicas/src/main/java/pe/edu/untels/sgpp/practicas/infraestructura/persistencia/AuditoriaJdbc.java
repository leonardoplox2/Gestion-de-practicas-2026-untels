package pe.edu.untels.sgpp.practicas.infraestructura.persistencia;

import java.time.LocalDateTime;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import pe.edu.untels.sgpp.practicas.dominio.AccesoDenegado;
import pe.edu.untels.sgpp.practicas.dominio.Auditoria;

/** Guarda el acceso denegado en la tabla auditoria_acceso y lo deja en el log como WARN. */
@Repository
class AuditoriaJdbc implements Auditoria {

    private static final Logger LOG = LoggerFactory.getLogger("sgpp.auditoria");

    private final JdbcClient jdbc;

    AuditoriaJdbc(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void registrar(AccesoDenegado a) {
        LOG.warn("ACCESO_DENEGADO usuario={} roles={} {} {} motivo={}", a.usuario(), a.roles(), a.metodo(), a.recurso(), a.motivo());
        jdbc.sql("INSERT INTO auditoria_acceso (fecha, usuario, roles, metodo, recurso, motivo) VALUES (?, ?, ?, ?, ?, ?)")
                .params(a.fecha(), corto(a.usuario(), 100), corto(a.roles(), 200), corto(a.metodo(), 10),
                        corto(a.recurso(), 300), corto(a.motivo(), 500))
                .update();
    }

    @Override
    public List<AccesoDenegado> recientes(int maximo) {
        return jdbc.sql("SELECT fecha, usuario, roles, metodo, recurso, motivo FROM auditoria_acceso ORDER BY fecha DESC, id DESC LIMIT ?")
                .param(maximo)
                .query((rs, n) -> new AccesoDenegado(rs.getObject(1, LocalDateTime.class), rs.getString(2), rs.getString(3),
                        rs.getString(4), rs.getString(5), rs.getString(6)))
                .list();
    }

    private static String corto(String s, int max) {
        return s == null ? "" : s.length() > max ? s.substring(0, max) : s;
    }
}
