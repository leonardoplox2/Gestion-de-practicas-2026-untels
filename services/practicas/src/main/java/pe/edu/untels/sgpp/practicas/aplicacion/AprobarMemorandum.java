package pe.edu.untels.sgpp.practicas.aplicacion;

import java.util.function.UnaryOperator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.untels.sgpp.practicas.dominio.Expediente;
import pe.edu.untels.sgpp.practicas.dominio.ExpedienteNoEncontradoException;
import pe.edu.untels.sgpp.practicas.dominio.ExpedienteRepositorio;
import pe.edu.untels.sgpp.practicas.dominio.ResumenExpediente;

/** CU-43: el Presidente de la Comisión aprueba el memorándum o lo devuelve al docente revisor. */
@Service
@Transactional
public class AprobarMemorandum {

    private final ExpedienteRepositorio expedientes;

    public AprobarMemorandum(ExpedienteRepositorio expedientes) {
        this.expedientes = expedientes;
    }

    public ResumenExpediente aprobar(Long expedienteId) {
        return cambiar(expedienteId, Expediente::aprobar);
    }

    public ResumenExpediente devolver(Long expedienteId, String comentario) {
        return cambiar(expedienteId, e -> e.devolver(comentario));
    }

    private ResumenExpediente cambiar(Long expedienteId, UnaryOperator<Expediente> cambio) {
        Expediente expediente = expedientes.buscarPorId(expedienteId)
                .orElseThrow(() -> new ExpedienteNoEncontradoException(expedienteId));
        expedientes.actualizar(cambio.apply(expediente));
        return expedientes.resumen(expedienteId).orElseThrow();
    }
}
