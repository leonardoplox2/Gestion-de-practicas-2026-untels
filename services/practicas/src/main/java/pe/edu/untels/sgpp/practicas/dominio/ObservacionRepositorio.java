package pe.edu.untels.sgpp.practicas.dominio;

import java.util.List;
import java.util.Optional;

public interface ObservacionRepositorio {

    void guardarTodas(List<Observacion> observaciones);

    List<Observacion> listarPorExpediente(Long expedienteId);

    Optional<Observacion> buscarPorId(Long id);

    Observacion guardar(Observacion observacion);
}
