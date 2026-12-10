package pe.edu.untels.sgpp.practicas.dominio;

/** CU-44: un criterio del banco de observaciones, vigente o retirado. */
public record CriterioBanco(String codigo, String seccion, String criterio, String observacionTipo, int orden, boolean vigente) {

    public CriterioBanco {
        if (codigo == null || !codigo.matches("[A-Z]{2,4}-\\d{2,3}")) {
            throw new ReglaNegocioException("El código debe tener la forma OBS-01");
        }
        if (vacio(seccion) || vacio(criterio) || vacio(observacionTipo)) {
            throw new ReglaNegocioException("Completa la sección, el criterio y la observación tipo");
        }
        if (seccion.length() > 100 || criterio.length() > 300 || observacionTipo.length() > 300) {
            throw new ReglaNegocioException("La sección admite 100 caracteres; el criterio y la observación, 300");
        }
        if (orden <= 0) {
            throw new ReglaNegocioException("El orden debe ser mayor que cero");
        }
        seccion = seccion.strip();
        criterio = criterio.strip();
        observacionTipo = observacionTipo.strip();
    }

    private static boolean vacio(String s) {
        return s == null || s.isBlank();
    }
}
