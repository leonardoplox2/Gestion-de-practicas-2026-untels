package pe.edu.untels.sgpp.practicas.aplicacion;

import org.springframework.stereotype.Service;
import pe.edu.untels.sgpp.practicas.dominio.Practica;
import pe.edu.untels.sgpp.practicas.dominio.PracticaNoEncontradaException;
import pe.edu.untels.sgpp.practicas.dominio.PracticaRepositorio;

/** El estudiante consulta su propia práctica. */
@Service
public class ConsultarMiPractica {

    private final PracticaRepositorio practicas;

    public ConsultarMiPractica(PracticaRepositorio practicas) {
        this.practicas = practicas;
    }

    public Practica ejecutar(String estudianteUsuario) {
        return practicas.buscarPorEstudiante(estudianteUsuario)
                .orElseThrow(() -> new PracticaNoEncontradaException(estudianteUsuario));
    }
}
