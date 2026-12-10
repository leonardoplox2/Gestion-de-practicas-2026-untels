package pe.edu.untels.sgpp.practicas.dominio;

import java.time.LocalDate;
import java.util.Set;

/**
 * Práctica preprofesional de un estudiante. El usuario es el de Keycloak (preferred_username).
 * Entidad y fechas quedan vacías hasta que el estudiante registra su plaza (CU-08).
 */
public record Practica(
        Long id,
        String estudianteUsuario,
        String estudianteNombre,
        String codigoEstudiante,
        String entidad,
        LocalDate fechaInicio,
        LocalDate fechaFin,
        int horas,
        EstadoPractica estado) {

    /** CU-01: nueva práctica a partir de la solicitud de carta de presentación. */
    public static Practica solicitar(DatosAcademicos alumno, String entidadPropuesta) {
        return new Practica(null, alumno.usuario(), alumno.nombre(), alumno.codigo(), entidadPropuesta,
                null, null, 0, EstadoPractica.SOLICITADA);
    }

    /** CU-05: el Director observa la solicitud. */
    public Practica observarSolicitud() {
        exigir(EstadoPractica.SOLICITADA);
        return conEstado(EstadoPractica.SOLICITUD_OBSERVADA);
    }

    /** CU-02: el estudiante corrige lo observado y la solicitud vuelve al Director. */
    public Practica subsanarSolicitud(String entidadPropuesta) {
        exigir(EstadoPractica.SOLICITUD_OBSERVADA);
        return new Practica(id, estudianteUsuario, estudianteNombre, codigoEstudiante, entidadPropuesta,
                fechaInicio, fechaFin, horas, EstadoPractica.SOLICITADA);
    }

    /** CU-06: el Director aprueba y se emite la carta F-01. */
    public Practica emitirCarta() {
        exigir(EstadoPractica.SOLICITADA);
        return conEstado(EstadoPractica.CARTA_EMITIDA);
    }

    /** CU-08 / CU-10: con la plaza registrada la práctica pasa a postulación. */
    public Practica registrarPlaza(String nuevaEntidad, LocalDate inicio, LocalDate fin) {
        exigir(EstadoPractica.CARTA_EMITIDA);
        return conPlaza(nuevaEntidad, inicio, fin).conEstado(EstadoPractica.EN_POSTULACION);
    }

    /** CU-11: la Comisión rechaza la entidad y el estudiante debe buscar otra. */
    public Practica rechazarEntidad() {
        exigir(EstadoPractica.EN_POSTULACION);
        return conEstado(EstadoPractica.CARTA_EMITIDA);
    }

    /** CU-12: convenio o carta de aceptación registrados. */
    public Practica formalizar() {
        exigir(EstadoPractica.EN_POSTULACION);
        return conEstado(EstadoPractica.FORMALIZADA);
    }

    /** CU-15: con docente supervisor asignado empieza la práctica. */
    public Practica iniciar() {
        exigir(EstadoPractica.FORMALIZADA);
        return conEstado(EstadoPractica.EN_CURSO);
    }

    /** CU-22: con el certificado F-05 la práctica concluye. */
    public Practica concluir() {
        exigir(EstadoPractica.EN_CURSO);
        return conEstado(EstadoPractica.CONCLUIDA);
    }

    /** CU-21: la sanción anula la práctica (2.ª DCF). */
    public Practica anular() {
        exigir(EstadoPractica.EN_POSTULACION, EstadoPractica.FORMALIZADA, EstadoPractica.EN_CURSO, EstadoPractica.CONCLUIDA);
        return conEstado(EstadoPractica.ANULADA);
    }

    /** CU-30: constancia de PPP emitida. */
    public Practica emitirConstancia() {
        exigir(EstadoPractica.CONCLUIDA);
        return conEstado(EstadoPractica.CON_CONSTANCIA);
    }

    /** CU-31: venció el plazo del informe final sin presentarlo (Art. 30). */
    public Practica invalidar() {
        exigir(EstadoPractica.CONCLUIDA);
        return conEstado(EstadoPractica.SIN_VALIDEZ);
    }

    public Practica conEstado(EstadoPractica nuevo) {
        return new Practica(id, estudianteUsuario, estudianteNombre, codigoEstudiante, entidad,
                fechaInicio, fechaFin, horas, nuevo);
    }

    public Practica conPlaza(String nuevaEntidad, LocalDate inicio, LocalDate fin) {
        return new Practica(id, estudianteUsuario, estudianteNombre, codigoEstudiante, nuevaEntidad,
                inicio, fin, horas, estado);
    }

    public Practica conHoras(int nuevasHoras) {
        return new Practica(id, estudianteUsuario, estudianteNombre, codigoEstudiante, entidad,
                fechaInicio, fechaFin, nuevasHoras, estado);
    }

    public void exigir(EstadoPractica... permitidos) {
        if (!Set.of(permitidos).contains(estado)) {
            throw new ReglaNegocioException("La práctica está en estado " + estado
                    + " y no admite esta operación");
        }
    }
}
