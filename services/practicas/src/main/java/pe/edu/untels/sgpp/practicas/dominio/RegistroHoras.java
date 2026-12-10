package pe.edu.untels.sgpp.practicas.dominio;

import java.time.LocalDate;
import java.time.temporal.IsoFields;
import java.util.List;

/** CU-16: horas y actividades de un día de práctica. */
public record RegistroHoras(Long id, Long practicaId, LocalDate fecha, int horas, String actividad) {

    /**
     * CU-17 (Art. 21): no más de las horas por día ni por semana, solo dentro del periodo y nunca a futuro.
     */
    public static RegistroHoras registrar(Practica practica, List<RegistroHoras> existentes, LocalDate fecha, int horas,
            String actividad, LocalDate hoy, int maxDia, int maxSemana) {
        practica.exigir(EstadoPractica.EN_CURSO);
        if (fecha == null || fecha.isAfter(hoy)) {
            throw new ReglaNegocioException("No se registran horas de días futuros");
        }
        if (practica.fechaInicio() != null && (fecha.isBefore(practica.fechaInicio()) || fecha.isAfter(practica.fechaFin()))) {
            throw new ReglaNegocioException("La fecha está fuera del periodo de la práctica");
        }
        if (horas <= 0) {
            throw new ReglaNegocioException("Indica las horas trabajadas");
        }
        if (actividad == null || actividad.isBlank()) {
            throw new ReglaNegocioException("Describe las actividades del día");
        }
        int delDia = existentes.stream().filter(r -> r.fecha().equals(fecha)).mapToInt(RegistroHoras::horas).sum();
        if (delDia + horas > maxDia) {
            throw new ReglaNegocioException("Art. 21: máximo " + maxDia + " h por día (ese día ya tienes " + delDia + " h)");
        }
        int deLaSemana = existentes.stream().filter(r -> mismaSemana(r.fecha(), fecha)).mapToInt(RegistroHoras::horas).sum();
        if (deLaSemana + horas > maxSemana) {
            throw new ReglaNegocioException("Art. 21: máximo " + maxSemana + " h por semana (esa semana ya tienes "
                    + deLaSemana + " h)");
        }
        return new RegistroHoras(null, practica.id(), fecha, horas, actividad.strip());
    }

    private static boolean mismaSemana(LocalDate a, LocalDate b) {
        return a.get(IsoFields.WEEK_BASED_YEAR) == b.get(IsoFields.WEEK_BASED_YEAR)
                && a.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR) == b.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR);
    }
}
