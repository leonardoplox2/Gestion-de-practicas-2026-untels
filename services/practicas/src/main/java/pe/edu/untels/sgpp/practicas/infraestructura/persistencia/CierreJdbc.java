package pe.edu.untels.sgpp.practicas.infraestructura.persistencia;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import pe.edu.untels.sgpp.practicas.dominio.Ampliacion;
import pe.edu.untels.sgpp.practicas.dominio.Cierre;
import pe.edu.untels.sgpp.practicas.dominio.CierreRepositorio;

@Repository
class CierreJdbc implements CierreRepositorio {

    private static final RowMapper<Ampliacion> AMPLIACION = (rs, n) -> new Ampliacion(rs.getLong("practica_id"),
            rs.getString("motivo"), rs.getObject("fecha_solicitud", LocalDate.class),
            Ampliacion.Estado.valueOf(rs.getString("estado")), rs.getString("resolucion"),
            rs.getObject("fecha_resolucion", LocalDate.class));
    private static final RowMapper<Cierre> CIERRE = (rs, n) -> new Cierre(rs.getLong("practica_id"), rs.getLong("expediente_id"),
            rs.getString("numero_dictamen"), rs.getObject("fecha_dictamen", LocalDate.class),
            rs.getString("numero_constancia"), rs.getObject("fecha_constancia", LocalDate.class));

    private final JdbcClient jdbc;

    CierreJdbc(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<Ampliacion> ampliacion(Long practicaId) {
        return jdbc.sql("SELECT * FROM ampliacion WHERE practica_id = ?").param(practicaId).query(AMPLIACION).optional();
    }

    @Override
    public List<Ampliacion> ampliaciones() {
        return jdbc.sql("SELECT * FROM ampliacion ORDER BY fecha_solicitud DESC").query(AMPLIACION).list();
    }

    @Override
    public void guardar(Ampliacion a) {
        jdbc.sql("""
                INSERT INTO ampliacion (practica_id, motivo, fecha_solicitud, estado, resolucion, fecha_resolucion)
                VALUES (:id, :motivo, :fecha, :estado, :resolucion, :fechaRes)
                ON CONFLICT (practica_id) DO UPDATE SET estado = :estado, resolucion = :resolucion, fecha_resolucion = :fechaRes
                """)
                .param("id", a.practicaId()).param("motivo", a.motivo()).param("fecha", a.fechaSolicitud())
                .param("estado", a.estado().name()).param("resolucion", a.resolucion()).param("fechaRes", a.fechaResolucion())
                .update();
    }

    @Override
    public Optional<Cierre> cierre(Long practicaId) {
        return jdbc.sql("SELECT * FROM cierre WHERE practica_id = ?").param(practicaId).query(CIERRE).optional();
    }

    @Override
    public List<Cierre> cierres() {
        return jdbc.sql("SELECT * FROM cierre ORDER BY fecha_dictamen DESC").query(CIERRE).list();
    }

    @Override
    public void guardar(Cierre c) {
        jdbc.sql("""
                INSERT INTO cierre (practica_id, expediente_id, numero_dictamen, fecha_dictamen, numero_constancia, fecha_constancia)
                VALUES (:id, :exp, :nd, :fd, :nc, :fc)
                ON CONFLICT (practica_id) DO UPDATE SET numero_constancia = :nc, fecha_constancia = :fc
                """)
                .param("id", c.practicaId()).param("exp", c.expedienteId()).param("nd", c.numeroDictamen())
                .param("fd", c.fechaDictamen()).param("nc", c.numeroConstancia()).param("fc", c.fechaConstancia())
                .update();
    }
}
