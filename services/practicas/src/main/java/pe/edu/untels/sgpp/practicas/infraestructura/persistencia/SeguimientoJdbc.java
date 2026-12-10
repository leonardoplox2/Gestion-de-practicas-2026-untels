package pe.edu.untels.sgpp.practicas.infraestructura.persistencia;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import pe.edu.untels.sgpp.practicas.dominio.Certificado;
import pe.edu.untels.sgpp.practicas.dominio.Incidencia;
import pe.edu.untels.sgpp.practicas.dominio.Monitoreo;
import pe.edu.untels.sgpp.practicas.dominio.RegistroHoras;
import pe.edu.untels.sgpp.practicas.dominio.Reunion;
import pe.edu.untels.sgpp.practicas.dominio.SeguimientoRepositorio;

@Repository
class SeguimientoJdbc implements SeguimientoRepositorio {

    private static final RowMapper<RegistroHoras> HORAS = (rs, n) -> new RegistroHoras(rs.getLong("id"),
            rs.getLong("practica_id"), rs.getObject("fecha", LocalDate.class), rs.getInt("horas"), rs.getString("actividad"));
    private static final RowMapper<Monitoreo> MONITOREO = (rs, n) -> new Monitoreo(rs.getLong("id"), rs.getLong("practica_id"),
            rs.getObject("fecha", LocalDate.class), rs.getString("modalidad"), rs.getString("observacion"), rs.getString("docente"));
    private static final RowMapper<Reunion> REUNION = (rs, n) -> new Reunion(rs.getLong("id"),
            rs.getObject("fecha_hora", LocalDateTime.class), rs.getString("lugar"), rs.getString("agenda"), rs.getString("convocado_por"));
    private static final RowMapper<Incidencia> INCIDENCIA = (rs, n) -> new Incidencia(rs.getLong("id"), rs.getLong("practica_id"),
            Incidencia.Tipo.valueOf(rs.getString("tipo")), rs.getString("descripcion"), rs.getString("reportado_por"),
            rs.getObject("fecha", LocalDate.class), Incidencia.Estado.valueOf(rs.getString("estado")), rs.getString("resolucion"));
    private static final RowMapper<Certificado> CERTIFICADO = (rs, n) -> new Certificado(rs.getLong("practica_id"),
            rs.getObject("fecha", LocalDate.class), rs.getInt("horas"), rs.getString("desempeno"), rs.getString("firmante"));

    private final JdbcClient jdbc;

    SeguimientoJdbc(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<RegistroHoras> horas(Long practicaId) {
        return jdbc.sql("SELECT * FROM registro_horas WHERE practica_id = ? ORDER BY fecha").param(practicaId).query(HORAS).list();
    }

    @Override
    public RegistroHoras guardar(RegistroHoras r) {
        Long id = jdbc.sql("INSERT INTO registro_horas (practica_id, fecha, horas, actividad) VALUES (?, ?, ?, ?) RETURNING id")
                .params(r.practicaId(), r.fecha(), r.horas(), r.actividad()).query(Long.class).single();
        return new RegistroHoras(id, r.practicaId(), r.fecha(), r.horas(), r.actividad());
    }

    @Override
    public List<Monitoreo> monitoreos(Long practicaId) {
        return jdbc.sql("SELECT * FROM monitoreo WHERE practica_id = ? ORDER BY fecha DESC").param(practicaId).query(MONITOREO).list();
    }

    @Override
    public Monitoreo guardar(Monitoreo m) {
        Long id = jdbc.sql("INSERT INTO monitoreo (practica_id, fecha, modalidad, observacion, docente) VALUES (?, ?, ?, ?, ?) RETURNING id")
                .params(m.practicaId(), m.fecha(), m.modalidad(), m.observacion(), m.docente()).query(Long.class).single();
        return new Monitoreo(id, m.practicaId(), m.fecha(), m.modalidad(), m.observacion(), m.docente());
    }

    @Override
    public List<Reunion> reuniones() {
        return jdbc.sql("SELECT * FROM reunion ORDER BY fecha_hora DESC").query(REUNION).list();
    }

    @Override
    public Reunion guardar(Reunion r) {
        Long id = jdbc.sql("INSERT INTO reunion (fecha_hora, lugar, agenda, convocado_por) VALUES (?, ?, ?, ?) RETURNING id")
                .params(r.fechaHora(), r.lugar(), r.agenda(), r.convocadoPor()).query(Long.class).single();
        return new Reunion(id, r.fechaHora(), r.lugar(), r.agenda(), r.convocadoPor());
    }

    @Override
    public List<Incidencia> incidencias() {
        return jdbc.sql("SELECT * FROM incidencia ORDER BY fecha DESC, id DESC").query(INCIDENCIA).list();
    }

    @Override
    public Optional<Incidencia> incidencia(Long id) {
        return jdbc.sql("SELECT * FROM incidencia WHERE id = ?").param(id).query(INCIDENCIA).optional();
    }

    @Override
    public Incidencia guardar(Incidencia i) {
        if (i.id() != null) {
            jdbc.sql("UPDATE incidencia SET estado = ?, resolucion = ? WHERE id = ?")
                    .params(i.estado().name(), i.resolucion(), i.id()).update();
            return i;
        }
        Long id = jdbc.sql("""
                INSERT INTO incidencia (practica_id, tipo, descripcion, reportado_por, fecha, estado)
                VALUES (?, ?, ?, ?, ?, ?) RETURNING id""")
                .params(i.practicaId(), i.tipo().name(), i.descripcion(), i.reportadoPor(), i.fecha(), i.estado().name())
                .query(Long.class).single();
        return new Incidencia(id, i.practicaId(), i.tipo(), i.descripcion(), i.reportadoPor(), i.fecha(), i.estado(), null);
    }

    @Override
    public Optional<Certificado> certificado(Long practicaId) {
        return jdbc.sql("SELECT * FROM certificado WHERE practica_id = ?").param(practicaId).query(CERTIFICADO).optional();
    }

    @Override
    public void guardar(Certificado c) {
        jdbc.sql("INSERT INTO certificado (practica_id, fecha, horas, desempeno, firmante) VALUES (?, ?, ?, ?, ?)")
                .params(c.practicaId(), c.fecha(), c.horas(), c.desempeno(), c.firmante()).update();
    }
}
