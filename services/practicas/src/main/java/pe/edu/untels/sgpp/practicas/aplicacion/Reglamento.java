package pe.edu.untels.sgpp.practicas.aplicacion;

import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.untels.sgpp.practicas.dominio.Parametro;
import pe.edu.untels.sgpp.practicas.dominio.ParametroRepositorio;
import pe.edu.untels.sgpp.practicas.dominio.ReglaNegocioException;

/** CU-37: parámetros vigentes del reglamento; se leen en cada operación para que un cambio rija de inmediato. */
@Service
public class Reglamento {

    private final ParametroRepositorio parametros;

    public Reglamento(ParametroRepositorio parametros) {
        this.parametros = parametros;
    }

    public ParametrosReglamento vigentes() {
        return ParametrosReglamento.desde(parametros.listar().stream()
                .collect(Collectors.toMap(Parametro::clave, Parametro::valor)));
    }

    public List<Parametro> listar() {
        return parametros.listar();
    }

    @Transactional
    public void actualizar(String clave, int valor) {
        if (valor <= 0) {
            throw new ReglaNegocioException("El valor de " + clave + " debe ser mayor que cero");
        }
        if (parametros.listar().stream().noneMatch(p -> p.clave().equals(clave))) {
            throw new ReglaNegocioException("No existe el parámetro " + clave);
        }
        parametros.actualizar(clave, valor);
    }
}
