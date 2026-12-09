package pe.edu.untels.sgpp.practicas.infraestructura.persistencia;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.untels.sgpp.practicas.dominio.Criterio;
import pe.edu.untels.sgpp.practicas.dominio.CriterioRepositorio;

interface CriterioJpaRepository extends JpaRepository<CriterioEntidad, String> {

    List<CriterioEntidad> findByVigenteTrueOrderByOrden();
}

@Repository
class CriterioRepositorioJpa implements CriterioRepositorio {

    private final CriterioJpaRepository jpa;

    CriterioRepositorioJpa(CriterioJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public List<Criterio> listarVigentes() {
        return jpa.findByVigenteTrueOrderByOrden().stream().map(CriterioEntidad::aDominio).toList();
    }
}
