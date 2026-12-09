package pe.edu.untels.sgpp.practicas.aplicacion;

import java.time.Clock;
import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.untels.sgpp.practicas.dominio.ArchivoPdf;
import pe.edu.untels.sgpp.practicas.dominio.Expediente;
import pe.edu.untels.sgpp.practicas.dominio.ExpedienteRepositorio;
import pe.edu.untels.sgpp.practicas.dominio.Practica;
import pe.edu.untels.sgpp.practicas.dominio.PracticaNoEncontradaException;
import pe.edu.untels.sgpp.practicas.dominio.PracticaRepositorio;
import pe.edu.untels.sgpp.practicas.dominio.ReglaNegocioException;

/** CU-23 + CU-39: el estudiante presenta su informe final y se deriva al Presidente de la Comisión. */
@Service
public class PresentarInforme {

    private final PracticaRepositorio practicas;
    private final ExpedienteRepositorio expedientes;
    private final ParametrosReglamento parametros;
    private final Clock reloj;

    public PresentarInforme(PracticaRepositorio practicas, ExpedienteRepositorio expedientes,
            ParametrosReglamento parametros, Clock reloj) {
        this.practicas = practicas;
        this.expedientes = expedientes;
        this.parametros = parametros;
        this.reloj = reloj;
    }

    @Transactional
    public Expediente ejecutar(String estudianteUsuario, ArchivoPdf informe, ArchivoPdf declaracionJurada) {
        Practica practica = practicas.buscarPorEstudiante(estudianteUsuario)
                .orElseThrow(() -> new PracticaNoEncontradaException(estudianteUsuario));
        expedientes.buscarUltimoPorPractica(practica.id()).ifPresent(e -> {
            throw new ReglaNegocioException("Ya presentaste tu informe final; está en estado " + e.estado());
        });
        Expediente expediente = Expediente.presentar(practica, LocalDate.now(reloj), parametros.plazoInformeDias());
        return expedientes.guardar(expediente, informe, declaracionJurada);
    }
}
