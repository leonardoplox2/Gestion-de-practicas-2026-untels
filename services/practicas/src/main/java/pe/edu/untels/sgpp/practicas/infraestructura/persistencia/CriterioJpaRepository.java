package pe.edu.untels.sgpp.practicas.infraestructura.persistencia;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.untels.sgpp.practicas.dominio.Criterio;
import pe.edu.untels.sgpp.practicas.dominio.CriterioBanco;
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

    @Override
    public List<CriterioBanco> listarBanco() {
        return jpa.findAll(Sort.by("orden", "codigo")).stream().map(CriterioRepositorioJpa::aBanco).toList();
    }

    @Override
    public Optional<CriterioBanco> buscar(String codigo) {
        return jpa.findById(codigo).map(CriterioRepositorioJpa::aBanco);
    }

    @Override
    public void guardar(CriterioBanco c) {
        CriterioEntidad e = jpa.findById(c.codigo()).orElseGet(CriterioEntidad::new);
        e.codigo = c.codigo();
        e.seccion = c.seccion();
        e.criterio = c.criterio();
        e.observacionTipo = c.observacionTipo();
        e.orden = c.orden();
        e.vigente = c.vigente();
        jpa.save(e);
    }

    private static CriterioBanco aBanco(CriterioEntidad e) {
        return new CriterioBanco(e.codigo, e.seccion, e.criterio, e.observacionTipo, e.orden, e.vigente);
    }
}
