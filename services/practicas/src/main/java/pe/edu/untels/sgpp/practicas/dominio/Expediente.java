package pe.edu.untels.sgpp.practicas.dominio;

import java.time.LocalDate;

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
        String docenteRevisor) {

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
                hoy, fueraDePlazo, null);
    }

    /** CU-40: el Presidente de la Comisión asigna un docente revisor (supuesto A6). */
    public Expediente asignarRevisor(String docenteUsuario) {
        if (estado != EstadoExpediente.POR_ASIGNAR) {
            throw new ReglaNegocioException("El expediente " + id + " ya tiene docente revisor");
        }
        return new Expediente(id, practicaId, estudianteUsuario, EstadoExpediente.EN_REVISION,
                fechaPresentacion, fueraDePlazo, docenteUsuario);
    }
}
