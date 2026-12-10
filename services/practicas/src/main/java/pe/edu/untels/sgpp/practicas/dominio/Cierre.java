package pe.edu.untels.sgpp.practicas.dominio;

import java.time.LocalDate;

/** CU-29 dictamen del Presidente y CU-30 constancia del Director (Art. 10, 32). */
public record Cierre(Long practicaId, Long expedienteId, String numeroDictamen, LocalDate fechaDictamen,
        String numeroConstancia, LocalDate fechaConstancia) {

    /** El dictamen solo procede con el informe final conforme y entregado al estudiante. */
    public static Cierre dictaminar(Expediente ultimo, LocalDate hoy) {
        if (ultimo == null || ultimo.estado() != EstadoExpediente.ENTREGADO || ultimo.resultado() != EstadoObservacion.CONFORME) {
            throw new ReglaNegocioException("El dictamen requiere el informe final conforme y entregado");
        }
        String numero = "%03d-%d-CPPP-FIG-UNTELS".formatted(ultimo.practicaId(), hoy.getYear());
        return new Cierre(ultimo.practicaId(), ultimo.id(), numero, hoy, null, null);
    }

    public Cierre emitirConstancia(LocalDate hoy) {
        if (numeroConstancia != null) {
            throw new ReglaNegocioException("La constancia ya fue emitida");
        }
        String numero = "%03d-%d-EPIS-FIG-UNTELS".formatted(practicaId, hoy.getYear());
        return new Cierre(practicaId, expedienteId, numeroDictamen, fechaDictamen, numero, hoy);
    }
}
