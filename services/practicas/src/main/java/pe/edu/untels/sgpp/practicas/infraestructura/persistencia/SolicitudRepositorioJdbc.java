package pe.edu.untels.sgpp.practicas.infraestructura.persistencia;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import pe.edu.untels.sgpp.practicas.dominio.Solicitud;
import pe.edu.untels.sgpp.practicas.dominio.SolicitudRepositorio;

@Repository
class SolicitudRepositorioJdbc implements SolicitudRepositorio {

    private final JdbcClient jdbc;

    SolicitudRepositorioJdbc(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Solicitud guardar(Solicitud s) {
        jdbc.sql("""
                INSERT INTO solicitud (practica_id, ciclos_aprobados, creditos, fecha_solicitud, observacion,
                                       numero_carta, fecha_carta, alerta_enviada)
                VALUES (:id, :ciclos, :creditos, :fecha, :observacion, :numero, :fechaCarta, :alerta)
                ON CONFLICT (practica_id) DO UPDATE SET ciclos_aprobados = :ciclos, creditos = :creditos,
                    fecha_solicitud = :fecha, observacion = :observacion, numero_carta = :numero,
                    fecha_carta = :fechaCarta, alerta_enviada = :alerta
                """)
                .param("id", s.practicaId()).param("ciclos", s.ciclosAprobados()).param("creditos", s.creditos())
                .param("fecha", s.fechaSolicitud()).param("observacion", s.observacion())
                .param("numero", s.numeroCarta()).param("fechaCarta", s.fechaCarta())
                .param("alerta", s.alertaEnviada())
                .update();
        return s;
    }

    @Override
    public Optional<Solicitud> buscar(Long practicaId) {
        return jdbc.sql("SELECT * FROM solicitud WHERE practica_id = ?").param(practicaId)
                .query(SolicitudRepositorioJdbc::fila).optional();
    }

    @Override
    public List<Solicitud> listar() {
        return jdbc.sql("SELECT * FROM solicitud ORDER BY fecha_solicitud").query(SolicitudRepositorioJdbc::fila).list();
    }

    private static Solicitud fila(ResultSet rs, int n) throws SQLException {
        return new Solicitud(rs.getLong("practica_id"), rs.getInt("ciclos_aprobados"), rs.getInt("creditos"),
                rs.getTimestamp("fecha_solicitud").toLocalDateTime(), rs.getString("observacion"),
                rs.getString("numero_carta"), rs.getObject("fecha_carta", LocalDate.class),
                rs.getBoolean("alerta_enviada"));
    }
}
