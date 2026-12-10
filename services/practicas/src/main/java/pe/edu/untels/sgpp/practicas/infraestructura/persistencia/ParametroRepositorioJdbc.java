package pe.edu.untels.sgpp.practicas.infraestructura.persistencia;

import java.util.List;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import pe.edu.untels.sgpp.practicas.dominio.Parametro;
import pe.edu.untels.sgpp.practicas.dominio.ParametroRepositorio;

@Repository
class ParametroRepositorioJdbc implements ParametroRepositorio {

    private final JdbcClient jdbc;

    ParametroRepositorioJdbc(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<Parametro> listar() {
        return jdbc.sql("SELECT clave, valor, descripcion FROM parametro ORDER BY orden")
                .query((rs, n) -> new Parametro(rs.getString(1), rs.getInt(2), rs.getString(3))).list();
    }

    @Override
    public void actualizar(String clave, int valor) {
        jdbc.sql("UPDATE parametro SET valor = ? WHERE clave = ?").params(valor, clave).update();
    }
}
