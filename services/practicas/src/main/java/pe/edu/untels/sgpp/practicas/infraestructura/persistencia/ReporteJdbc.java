package pe.edu.untels.sgpp.practicas.infraestructura.persistencia;

import java.time.LocalDate;
import java.util.List;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import pe.edu.untels.sgpp.practicas.dominio.Reporte;
import pe.edu.untels.sgpp.practicas.dominio.Reporte.Conteo;
import pe.edu.untels.sgpp.practicas.dominio.ReporteRepositorio;

/**
 * CU-35: una práctica entra al periodo si su inicio (o, sin plaza aún, su solicitud) cae entre desde y hasta. Los
 * informes se cuentan por fecha de presentación, las solicitudes por fecha de solicitud y las incidencias por su fecha.
 */
@Repository
class ReporteJdbc implements ReporteRepositorio {

    private static final String EN_PERIODO = """
            WITH p AS (
              SELECT pr.* FROM practica pr LEFT JOIN solicitud s ON s.practica_id = pr.id
              WHERE COALESCE(pr.fecha_inicio, CAST(s.fecha_solicitud AS DATE)) BETWEEN :desde AND :hasta)
            """;

    private final JdbcClient jdbc;

    ReporteJdbc(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Reporte generar(LocalDate desde, LocalDate hasta) {
        long practicas = jdbc.sql(EN_PERIODO + "SELECT COUNT(*) FROM p").param("desde", desde).param("hasta", hasta)
                .query(Long.class).single();
        // Horas acumuladas de cada práctica (practica.horas): incluye las que se cargaron antes del registro diario.
        long horas = jdbc.sql(EN_PERIODO + "SELECT COALESCE(SUM(p.horas), 0) FROM p")
                .param("desde", desde).param("hasta", hasta).query(Long.class).single();
        List<Conteo> porEstado = conteos(EN_PERIODO + "SELECT estado, COUNT(*) FROM p GROUP BY estado ORDER BY 2 DESC", desde, hasta);
        List<Reporte.PorEntidad> porEntidad = jdbc.sql(EN_PERIODO + """
                SELECT pl.razon_social, COUNT(*) AS practicantes,
                       COALESCE(SUM(p.horas), 0) AS horas
                FROM p JOIN plaza pl ON pl.practica_id = p.id
                GROUP BY pl.razon_social ORDER BY practicantes DESC, pl.razon_social""")
                .param("desde", desde).param("hasta", hasta)
                .query((rs, n) -> new Reporte.PorEntidad(rs.getString(1), rs.getLong(2), rs.getLong(3))).list();
        List<Conteo> informes = conteos("""
                SELECT COALESCE(resultado, estado), COUNT(*) FROM expediente
                WHERE fecha_presentacion BETWEEN :desde AND :hasta GROUP BY 1 ORDER BY 2 DESC""", desde, hasta);
        List<Conteo> solicitudes = conteos("""
                SELECT CASE WHEN numero_carta IS NOT NULL THEN 'CARTA_EMITIDA'
                            WHEN observacion IS NOT NULL THEN 'OBSERVADA' ELSE 'PENDIENTE' END, COUNT(*)
                FROM solicitud WHERE CAST(fecha_solicitud AS DATE) BETWEEN :desde AND :hasta GROUP BY 1 ORDER BY 2 DESC""", desde, hasta);
        List<Conteo> incidencias = conteos("""
                SELECT tipo || ' ' || estado, COUNT(*) FROM incidencia
                WHERE fecha BETWEEN :desde AND :hasta GROUP BY 1 ORDER BY 2 DESC""", desde, hasta);
        return new Reporte(desde, hasta, practicas, horas, porEstado, porEntidad, informes, solicitudes, incidencias);
    }

    private List<Conteo> conteos(String sql, LocalDate desde, LocalDate hasta) {
        return jdbc.sql(sql).param("desde", desde).param("hasta", hasta)
                .query((rs, n) -> new Conteo(rs.getString(1), rs.getLong(2))).list();
    }
}
