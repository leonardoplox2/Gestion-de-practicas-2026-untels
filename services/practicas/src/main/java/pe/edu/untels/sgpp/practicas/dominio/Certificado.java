package pe.edu.untels.sgpp.practicas.dominio;

import java.time.LocalDate;

/** CU-22: certificado de prácticas F-05 emitido por la entidad receptora (Art. 22). */
public record Certificado(Long practicaId, LocalDate fecha, int horas, String desempeno, String firmante) {

    public static Certificado emitir(Practica practica, LocalDate hoy, String desempeno, String firmante, int horasMinimas) {
        practica.exigir(EstadoPractica.EN_CURSO);
        if (practica.horas() < horasMinimas) {
            throw new ReglaNegocioException("El practicante tiene " + practica.horas() + " h registradas; el Art. 21 exige "
                    + horasMinimas + " h para certificar");
        }
        if (desempeno == null || desempeno.isBlank()) {
            throw new ReglaNegocioException("Indica el desempeño del practicante");
        }
        return new Certificado(practica.id(), hoy, practica.horas(), desempeno.strip(), firmante);
    }
}
