package pe.edu.untels.sgpp.practicas.dominio;

import java.time.LocalDate;
import java.util.List;

/**
 * Expediente del informe final. Se crea cuando el estudiante presenta el informe con su
 * declaración jurada y se deriva al Presidente de la Comisión (CU-23, CU-39).
 */
public record Expediente(
        Long id,
        Long practicaId,
        String estudianteUsuario,
        EstadoExpediente estado,
        LocalDate fechaPresentacion,
        boolean fueraDePlazo,
        String docenteRevisor,
        EstadoObservacion resultado,
        LocalDate fechaEnvio,
        String comentarioDevolucion,
        LocalDate fechaEntrega,
        Long expedienteAnteriorId) {

    /**
     * Art. 29: el informe se presenta dentro de los días posteriores al término de la práctica
     * (plazo configurable; S6: días calendario). Fuera de plazo se registra y lo decide la Comisión.
     */
    public static Expediente presentar(Practica practica, LocalDate hoy, int plazoDias) {
        if (practica.estado() != EstadoPractica.CONCLUIDA) {
            throw new ReglaNegocioException("Solo se presenta el informe final de una práctica concluida");
        }
        boolean fueraDePlazo = hoy.isAfter(practica.fechaFin().plusDays(plazoDias));
        return new Expediente(null, practica.id(), practica.estudianteUsuario(), EstadoExpediente.POR_ASIGNAR,
                hoy, fueraDePlazo, null, null, null, null, null, null);
    }

    /** CU-40: el Presidente de la Comisión asigna un docente revisor (supuesto A6). */
    public Expediente asignarRevisor(String docenteUsuario) {
        if (estado != EstadoExpediente.POR_ASIGNAR) {
            throw new ReglaNegocioException("El expediente " + id + " ya tiene docente revisor");
        }
        return new Expediente(id, practicaId, estudianteUsuario, EstadoExpediente.EN_REVISION,
                fechaPresentacion, fueraDePlazo, docenteUsuario, null, null, null, null, expedienteAnteriorId);
    }

    /**
     * CU-13: el docente envía el memorándum al Presidente cuando ya decidió cada propuesta de la IA.
     * El resultado es OBSERVADO si queda alguna observación vigente en ese estado.
     */
    public Expediente enviarAlPresidente(List<Observacion> observaciones, LocalDate hoy) {
        if (estado != EstadoExpediente.EN_REVISION) {
            throw new ReglaNegocioException("El expediente " + id + " ya no está en revisión");
        }
        long pendientes = observaciones.stream().filter(o -> o.decision() == DecisionDocente.PENDIENTE).count();
        if (pendientes > 0) {
            throw new ReglaNegocioException("Quedan " + pendientes + " observaciones por revisar");
        }
        if (observaciones.stream().noneMatch(Observacion::vigente)) {
            throw new ReglaNegocioException("El memorándum necesita al menos una observación");
        }
        return new Expediente(id, practicaId, estudianteUsuario, EstadoExpediente.EN_APROBACION,
                fechaPresentacion, fueraDePlazo, docenteRevisor, resultadoDe(observaciones), hoy, null, null, expedienteAnteriorId);
    }

    /** CU-43: el Presidente aprueba el memorándum y pasa a Secretaría para la entrega. */
    public Expediente aprobar() {
        enAprobacion();
        return new Expediente(id, practicaId, estudianteUsuario, EstadoExpediente.APROBADO,
                fechaPresentacion, fueraDePlazo, docenteRevisor, resultado, fechaEnvio, null, null, expedienteAnteriorId);
    }

    /** CU-43: el Presidente lo devuelve al docente, que vuelve a revisar con el comentario a la vista. */
    public Expediente devolver(String comentario) {
        enAprobacion();
        if (comentario == null || comentario.isBlank()) {
            throw new ReglaNegocioException("Escribe el motivo de la devolución para el docente");
        }
        return new Expediente(id, practicaId, estudianteUsuario, EstadoExpediente.EN_REVISION,
                fechaPresentacion, fueraDePlazo, docenteRevisor, null, null, comentario.strip(), null,
                expedienteAnteriorId);
    }

    /**
     * Reevaluación: con el memorándum OBSERVADO ya entregado, el estudiante presenta el informe corregido.
     * Es un expediente nuevo (el anterior queda como historial) que vuelve al mismo docente revisor
     * y pasa otra vez por la preevaluación con IA. Conserva la condición de plazo del primero.
     */
    public Expediente corregir(LocalDate hoy) {
        if (estado != EstadoExpediente.ENTREGADO || resultado != EstadoObservacion.OBSERVADO) {
            throw new ReglaNegocioException("Ya presentaste tu informe final; está en estado " + estado);
        }
        return new Expediente(null, practicaId, estudianteUsuario, EstadoExpediente.EN_REVISION,
                hoy, fueraDePlazo, docenteRevisor, null, null, null, null, id);
    }

    /** CU-43: Secretaría entrega al estudiante el memorándum aprobado; el resultado queda como estado final. */
    public Expediente entregar(LocalDate hoy) {
        if (estado != EstadoExpediente.APROBADO) {
            throw new ReglaNegocioException("El memorándum del expediente " + id + " aún no está aprobado");
        }
        return new Expediente(id, practicaId, estudianteUsuario, EstadoExpediente.ENTREGADO,
                fechaPresentacion, fueraDePlazo, docenteRevisor, resultado, fechaEnvio, null, hoy,
                expedienteAnteriorId);
    }

    private void enAprobacion() {
        if (estado != EstadoExpediente.EN_APROBACION) {
            throw new ReglaNegocioException("El expediente " + id + " no está pendiente de aprobación");
        }
    }

    public static EstadoObservacion resultadoDe(List<Observacion> observaciones) {
        return observaciones.stream().filter(Observacion::vigente)
                .anyMatch(o -> o.estado() == EstadoObservacion.OBSERVADO)
                ? EstadoObservacion.OBSERVADO : EstadoObservacion.CONFORME;
    }
}
