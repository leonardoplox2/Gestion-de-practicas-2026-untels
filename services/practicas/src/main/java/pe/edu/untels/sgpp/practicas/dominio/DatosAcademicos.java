package pe.edu.untels.sgpp.practicas.dominio;

/** Lo que informa el sistema académico de un estudiante (CU-03, supuesto A2). */
public record DatosAcademicos(String usuario, String nombre, String codigo, int ciclosAprobados, int creditos) {

    /** Art. 18 b: sexto ciclo aprobado o al menos 141 créditos (umbrales configurables). */
    public boolean cumpleRequisitos(int ciclosMinimos, int creditosMinimos) {
        return ciclosAprobados >= ciclosMinimos || creditos >= creditosMinimos;
    }
}
