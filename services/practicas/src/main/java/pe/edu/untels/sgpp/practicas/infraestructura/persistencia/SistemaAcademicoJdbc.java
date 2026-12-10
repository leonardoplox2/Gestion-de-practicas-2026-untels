package pe.edu.untels.sgpp.practicas.infraestructura.persistencia;

import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;
import pe.edu.untels.sgpp.practicas.dominio.DatosAcademicos;
import pe.edu.untels.sgpp.practicas.dominio.SistemaAcademico;

/**
 * Simula el sistema académico (supuesto A2) con la tabla estudiante_academico. Para conectarse al
 * sistema real basta otro adaptador de este puerto.
 */
@Component
class SistemaAcademicoJdbc implements SistemaAcademico {

    private final JdbcClient jdbc;

    SistemaAcademicoJdbc(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<DatosAcademicos> buscar(String usuario) {
        return jdbc.sql("SELECT usuario, nombre, codigo, ciclos_aprobados, creditos FROM estudiante_academico WHERE usuario = ?")
                .param(usuario)
                .query((rs, n) -> new DatosAcademicos(rs.getString(1), rs.getString(2), rs.getString(3), rs.getInt(4), rs.getInt(5)))
                .optional();
    }
}
