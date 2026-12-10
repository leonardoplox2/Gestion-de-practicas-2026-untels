package pe.edu.untels.sgpp.practicas.aplicacion;

import java.util.Map;

/**
 * Parámetros del reglamento RCO 001-2020-UNTELS (CU-37). Viven en la tabla parametro y el
 * Administrador los cambia sin tocar el código.
 */
public record ParametrosReglamento(
        int plazoInformeDias,
        int ciclosMinimos,
        int creditosMinimos,
        int plazoCartaHoras,
        int horasMinimas,
        int horasMaxDia,
        int horasMaxSemana,
        int plazoEvaluacionDias,
        int ampliacionDias) {

    public static ParametrosReglamento desde(Map<String, Integer> valores) {
        return new ParametrosReglamento(
                valor(valores, "plazo-informe-dias"),
                valor(valores, "ciclos-minimos"),
                valor(valores, "creditos-minimos"),
                valor(valores, "plazo-carta-horas"),
                valor(valores, "horas-minimas"),
                valor(valores, "horas-max-dia"),
                valor(valores, "horas-max-semana"),
                valor(valores, "plazo-evaluacion-dias"),
                valor(valores, "ampliacion-dias"));
    }

    private static int valor(Map<String, Integer> valores, String clave) {
        Integer v = valores.get(clave);
        if (v == null) {
            throw new IllegalStateException("Falta el parámetro del reglamento " + clave);
        }
        return v;
    }
}
