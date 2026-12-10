package pe.edu.untels.sgpp.practicas.dominio;

import java.time.LocalDate;

/** CU-25 y CU-28: única ampliación del plazo del informe final (Art. 30). */
public record Ampliacion(Long practicaId, String motivo, LocalDate fechaSolicitud, Estado estado, String resolucion,
        LocalDate fechaResolucion) {

    public enum Estado { PENDIENTE, APROBADA, RECHAZADA }

    /** Se pide dentro del plazo ordinario, antes de presentar el informe y una sola vez. */
    public static Ampliacion solicitar(Practica practica, boolean yaPresento, boolean yaSolicito, LocalDate limiteOrdinario,
            LocalDate hoy, String motivo) {
        practica.exigir(EstadoPractica.CONCLUIDA);
        if (yaPresento) {
            throw new ReglaNegocioException("Ya presentaste tu informe final");
        }
        if (yaSolicito) {
            throw new ReglaNegocioException("El Art. 30 permite una sola ampliación");
        }
        if (hoy.isAfter(limiteOrdinario)) {
            throw new ReglaNegocioException("El plazo para presentar el informe venció el " + limiteOrdinario);
        }
        if (motivo == null || motivo.isBlank()) {
            throw new ReglaNegocioException("Explica el motivo de la ampliación");
        }
        return new Ampliacion(practica.id(), motivo.strip(), hoy, Estado.PENDIENTE, null, null);
    }

    public Ampliacion resolver(boolean aprobar, String texto, LocalDate hoy) {
        if (estado != Estado.PENDIENTE) {
            throw new ReglaNegocioException("La ampliación ya fue resuelta");
        }
        if (!aprobar && (texto == null || texto.isBlank())) {
            throw new ReglaNegocioException("Indica por qué se rechaza");
        }
        return new Ampliacion(practicaId, motivo, fechaSolicitud, aprobar ? Estado.APROBADA : Estado.RECHAZADA,
                texto == null || texto.isBlank() ? null : texto.strip(), hoy);
    }

    public boolean aprobada() {
        return estado == Estado.APROBADA;
    }
}
