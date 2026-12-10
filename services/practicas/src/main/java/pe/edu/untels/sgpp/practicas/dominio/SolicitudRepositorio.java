package pe.edu.untels.sgpp.practicas.dominio;

import java.util.List;
import java.util.Optional;

public interface SolicitudRepositorio {

    Solicitud guardar(Solicitud solicitud);

    Optional<Solicitud> buscar(Long practicaId);

    List<Solicitud> listar();
}
