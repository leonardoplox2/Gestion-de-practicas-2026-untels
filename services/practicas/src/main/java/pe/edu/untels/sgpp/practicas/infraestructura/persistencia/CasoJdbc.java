package pe.edu.untels.sgpp.practicas.infraestructura.persistencia;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import pe.edu.untels.sgpp.practicas.dominio.CasoNoContemplado;
import pe.edu.untels.sgpp.practicas.dominio.CasoRepositorio;

@Repository
class CasoJdbc implements CasoRepositorio {

    private static final RowMapper<CasoNoContemplado> FILA = (rs, n) -> new CasoNoContemplado(rs.getLong("id"),
            (Long) rs.getObject("practica_id"), rs.getString("descripcion"), rs.getString("registrado_por"),
            rs.getObject("fecha", LocalDate.class), CasoNoContemplado.Estado.valueOf(rs.getString("estado")),
            rs.getString("resolucion"), rs.getString("resuelto_por"), rs.getObject("fecha_resolucion", LocalDate.class));

    private final JdbcClient jdbc;

    CasoJdbc(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public CasoNoContemplado guardar(CasoNoContemplado c) {
        if (c.id() == null) {
            Long id = jdbc.sql("""
                    INSERT INTO caso (practica_id, descripcion, registrado_por, fecha, estado)
                    VALUES (?, ?, ?, ?, ?) RETURNING id""")
                    .params(c.practicaId(), c.descripcion(), c.registradoPor(), c.fecha(), c.estado().name())
                    .query(Long.class).single();
            return buscar(id).orElseThrow();
        }
        jdbc.sql("UPDATE caso SET estado = ?, resolucion = ?, resuelto_por = ?, fecha_resolucion = ? WHERE id = ?")
                .params(c.estado().name(), c.resolucion(), c.resueltoPor(), c.fechaResolucion(), c.id()).update();
        return c;
    }

    @Override
    public Optional<CasoNoContemplado> buscar(Long id) {
        return jdbc.sql("SELECT * FROM caso WHERE id = ?").param(id).query(FILA).optional();
    }

    @Override
    public List<CasoNoContemplado> listar() {
        return jdbc.sql("SELECT * FROM caso ORDER BY estado DESC, fecha DESC, id DESC").query(FILA).list();
    }
}
