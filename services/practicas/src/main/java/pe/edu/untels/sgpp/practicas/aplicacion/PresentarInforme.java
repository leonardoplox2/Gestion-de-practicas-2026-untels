package pe.edu.untels.sgpp.practicas.aplicacion;

import java.time.Clock;
import java.time.LocalDate;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.untels.sgpp.practicas.dominio.ArchivoPdf;
import pe.edu.untels.sgpp.practicas.dominio.Expediente;
import pe.edu.untels.sgpp.practicas.dominio.ExpedienteRepositorio;
import pe.edu.untels.sgpp.practicas.dominio.Practica;
import pe.edu.untels.sgpp.practicas.dominio.PracticaNoEncontradaException;
import pe.edu.untels.sgpp.practicas.dominio.PracticaRepositorio;

/** CU-23 + CU-39: el estudiante presenta su informe final y se deriva al Presidente de la Comisión. */
@Service
public class PresentarInforme {

    private final PracticaRepositorio practicas;
    private final ExpedienteRepositorio expedientes;
    private final ParametrosReglamento parametros;
    private final Clock reloj;
    private final ApplicationEventPublisher eventos;

    public PresentarInforme(PracticaRepositorio practicas, ExpedienteRepositorio expedientes,
            ParametrosReglamento parametros, Clock reloj, ApplicationEventPublisher eventos) {
        this.eventos = eventos;
        this.practicas = practicas;
        this.expedientes = expedientes;
        this.parametros = parametros;
        this.reloj = reloj;
    }

    @Transactional
    public Expediente ejecutar(String estudianteUsuario, ArchivoPdf informe, ArchivoPdf declaracionJurada) {
        Practica practica = practicas.buscarPorEstudiante(estudianteUsuario)
                .orElseThrow(() -> new PracticaNoEncontradaException(estudianteUsuario));
        LocalDate hoy = LocalDate.now(reloj);
        // Primera vez: va al Presidente. Corrección de un informe observado: vuelve al mismo docente y a la IA.
        Expediente expediente = expedientes.buscarUltimoPorPractica(practica.id())
                .map(anterior -> anterior.corregir(hoy))
                .orElseGet(() -> Expediente.presentar(practica, hoy, parametros.plazoInformeDias()));
        Expediente guardado = expedientes.guardar(expediente, informe, declaracionJurada);
        if (guardado.expedienteAnteriorId() != null) {
            eventos.publishEvent(new RevisorAsignado(guardado.id()));
        }
        return guardado;
    }
}
