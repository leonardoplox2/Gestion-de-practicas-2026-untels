package pe.edu.untels.sgpp.practicas.dominio;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Solicitud de carta de presentación (CU-01 a CU-07). Una por práctica. */
public record Solicitud(
        Long practicaId,
        int ciclosAprobados,
        int creditos,
        LocalDateTime fechaSolicitud,
        String observacion,
        String numeroCarta,
        LocalDate fechaCarta,
        boolean alertaEnviada) {

    public static Solicitud nueva(Long practicaId, DatosAcademicos alumno, LocalDateTime ahora) {
        return new Solicitud(practicaId, alumno.ciclosAprobados(), alumno.creditos(), ahora, null, null, null, false);
    }

    public Solicitud observar(String motivo) {
        if (motivo == null || motivo.isBlank()) {
            throw new ReglaNegocioException("Escribe el motivo de la observación");
        }
        return new Solicitud(practicaId, ciclosAprobados, creditos, fechaSolicitud, motivo.strip(), null, null, false);
    }

    /** CU-02: al subsanar, el plazo de 48 h vuelve a correr. */
    public Solicitud subsanar(LocalDateTime ahora) {
        return new Solicitud(practicaId, ciclosAprobados, creditos, ahora, observacion, null, null, false);
    }

    public Solicitud emitirCarta(String numero, LocalDate fecha) {
        return new Solicitud(practicaId, ciclosAprobados, creditos, fechaSolicitud, observacion, numero, fecha, alertaEnviada);
    }

    public Solicitud conAlerta() {
        return new Solicitud(practicaId, ciclosAprobados, creditos, fechaSolicitud, observacion, numeroCarta, fechaCarta, true);
    }

    /** Art. 18: la carta se emite dentro de las 48 h (plazo configurable). */
    public boolean vencida(LocalDateTime ahora, int plazoHoras) {
        return numeroCarta == null && Duration.between(fechaSolicitud, ahora).toHours() >= plazoHoras;
    }
}
