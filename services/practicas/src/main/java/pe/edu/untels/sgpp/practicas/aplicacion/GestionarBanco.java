package pe.edu.untels.sgpp.practicas.aplicacion;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.untels.sgpp.practicas.dominio.CriterioBanco;
import pe.edu.untels.sgpp.practicas.dominio.CriterioRepositorio;
import pe.edu.untels.sgpp.practicas.dominio.ReglaNegocioException;

/**
 * CU-44: el Presidente mantiene el banco de observaciones que usa la IA (CU-40). Un criterio no se borra: se retira
 * (vigente = false) para que las observaciones antiguas sigan apuntando a él.
 */
@Service
public class GestionarBanco {

    private final CriterioRepositorio criterios;

    public GestionarBanco(CriterioRepositorio criterios) {
        this.criterios = criterios;
    }

    public List<CriterioBanco> listar() {
        return criterios.listarBanco();
    }

    @Transactional
    public CriterioBanco agregar(CriterioBanco nuevo) {
        if (criterios.buscar(nuevo.codigo()).isPresent()) {
            throw new ReglaNegocioException("Ya existe el criterio " + nuevo.codigo());
        }
        criterios.guardar(nuevo);
        return nuevo;
    }

    @Transactional
    public CriterioBanco editar(String codigo, CriterioBanco cambios) {
        criterios.buscar(codigo).orElseThrow(() -> new ReglaNegocioException("No existe el criterio " + codigo));
        CriterioBanco editado = new CriterioBanco(codigo, cambios.seccion(), cambios.criterio(), cambios.observacionTipo(),
                cambios.orden(), cambios.vigente());
        criterios.guardar(editado);
        return editado;
    }
}
