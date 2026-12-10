package pe.edu.untels.sgpp.practicas.infraestructura.persistencia;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.untels.sgpp.practicas.dominio.Observacion;
import pe.edu.untels.sgpp.practicas.dominio.ObservacionRepositorio;

interface ObservacionJpaRepository extends JpaRepository<ObservacionEntidad, Long> {

    List<ObservacionEntidad> findByExpedienteIdOrderByNumero(Long expedienteId);
}

@Repository
class ObservacionRepositorioJpa implements ObservacionRepositorio {

    private final ObservacionJpaRepository jpa;

    ObservacionRepositorioJpa(ObservacionJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public void guardarTodas(List<Observacion> observaciones) {
        jpa.saveAll(observaciones.stream().map(ObservacionEntidad::de).toList());
    }

    @Override
    public Optional<Observacion> buscarPorId(Long id) {
        return jpa.findById(id).map(ObservacionEntidad::aDominio);
    }

    @Override
    public Observacion guardar(Observacion observacion) {
        return jpa.save(ObservacionEntidad.de(observacion)).aDominio();
    }

    @Override
    public List<Observacion> listarPorExpediente(Long expedienteId) {
        return jpa.findByExpedienteIdOrderByNumero(expedienteId).stream().map(ObservacionEntidad::aDominio).toList();
    }
}
