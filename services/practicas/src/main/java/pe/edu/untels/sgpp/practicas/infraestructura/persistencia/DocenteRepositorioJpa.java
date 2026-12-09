package pe.edu.untels.sgpp.practicas.infraestructura.persistencia;

import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import pe.edu.untels.sgpp.practicas.dominio.Docente;
import pe.edu.untels.sgpp.practicas.dominio.DocenteRepositorio;

@Repository
class DocenteRepositorioJpa implements DocenteRepositorio {

    private final DocenteJpaRepository jpa;

    DocenteRepositorioJpa(DocenteJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public List<Docente> listar() {
        return jpa.findAll(Sort.by("nombre")).stream().map(DocenteEntidad::aDominio).toList();
    }

    @Override
    public boolean existe(String usuario) {
        return jpa.existsById(usuario);
    }
}
