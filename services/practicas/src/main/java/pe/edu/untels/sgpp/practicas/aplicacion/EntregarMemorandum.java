package pe.edu.untels.sgpp.practicas.aplicacion;

import java.time.Clock;
import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.untels.sgpp.practicas.dominio.Expediente;
import pe.edu.untels.sgpp.practicas.dominio.ExpedienteNoEncontradoException;
import pe.edu.untels.sgpp.practicas.dominio.ExpedienteRepositorio;
import pe.edu.untels.sgpp.practicas.dominio.ResumenExpediente;

/** CU-43: Secretaría entrega al estudiante el memorándum que aprobó el Presidente. */
@Service
@Transactional
public class EntregarMemorandum {

    private final ExpedienteRepositorio expedientes;
    private final Clock reloj;

    public EntregarMemorandum(ExpedienteRepositorio expedientes, Clock reloj) {
        this.expedientes = expedientes;
        this.reloj = reloj;
    }

    public ResumenExpediente entregar(Long expedienteId) {
        Expediente expediente = expedientes.buscarPorId(expedienteId)
                .orElseThrow(() -> new ExpedienteNoEncontradoException(expedienteId));
        expedientes.actualizar(expediente.entregar(LocalDate.now(reloj)));
        return expedientes.resumen(expedienteId).orElseThrow();
    }
}
