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
