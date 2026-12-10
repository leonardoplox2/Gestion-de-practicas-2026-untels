package pe.edu.untels.sgpp.practicas.infraestructura.persistencia;

import java.util.List;
import java.util.Optional;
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

    @Override
    public Optional<Docente> buscar(String usuario) {
        return jpa.findById(usuario).map(DocenteEntidad::aDominio);
    }

    @Override
    public void guardar(Docente docente) {
        DocenteEntidad e = new DocenteEntidad();
        e.usuario = docente.usuario();
        e.nombre = docente.nombre();
        jpa.save(e);
    }
}
