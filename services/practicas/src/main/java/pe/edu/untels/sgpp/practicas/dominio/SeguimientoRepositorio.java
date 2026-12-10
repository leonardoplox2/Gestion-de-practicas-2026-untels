package pe.edu.untels.sgpp.practicas.dominio;

import java.util.List;
import java.util.Optional;

/** Puerto de persistencia del desarrollo y la supervisión de la práctica (CU-16 a CU-22). */
public interface SeguimientoRepositorio {

    List<RegistroHoras> horas(Long practicaId);

    RegistroHoras guardar(RegistroHoras registro);

    List<Monitoreo> monitoreos(Long practicaId);

    Monitoreo guardar(Monitoreo monitoreo);

    List<Reunion> reuniones();

    Reunion guardar(Reunion reunion);

    List<Incidencia> incidencias();

    Optional<Incidencia> incidencia(Long id);

    Incidencia guardar(Incidencia incidencia);

    Optional<Certificado> certificado(Long practicaId);

    void guardar(Certificado certificado);
}
