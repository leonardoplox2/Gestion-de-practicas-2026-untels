package pe.edu.untels.sgpp.practicas.dominio;

import java.util.List;

public interface ObservacionRepositorio {

    void guardarTodas(List<Observacion> observaciones);

    List<Observacion> listarPorExpediente(Long expedienteId);
}
