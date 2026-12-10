package pe.edu.untels.sgpp.practicas.dominio;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Entidad receptora y plaza de la práctica, con los pasos de formalización (CU-08 a CU-15).
 * trabajoActual marca la ruta del Art. 28 (el estudiante ya trabaja en el área).
 */
public record Plaza(
        Long practicaId,
        String ruc,
        String razonSocial,
        String direccion,
        String area,
        String jefeInmediato,
        LocalDate fechaInicio,
        LocalDate fechaFin,
        boolean trabajoActual,
        LocalDate fechaCompromiso,
        Boolean entidadApta,
        String motivoRechazo,
        TipoFormalizacion tipoDocumento,
        String numeroDocumento,
        LocalDate fechaDocumento,
        LocalDate fechaFicha,
        String docenteSupervisor) {

    public enum TipoFormalizacion { CONVENIO, CARTA_ACEPTACION }

    /**
     * CU-08 / CU-10 «include» CU-17: el periodo debe permitir las horas mínimas sin pasar el máximo
     * semanal (Art. 21).
     */
    public static Plaza registrar(Long practicaId, String ruc, String razonSocial, String direccion, String area,
            String jefeInmediato, LocalDate inicio, LocalDate fin, boolean trabajoActual,
            int horasMinimas, int horasMaxSemana) {
        if (ruc == null || !ruc.matches("\\d{11}")) {
            throw new ReglaNegocioException("El RUC debe tener 11 dígitos");
        }
        if (vacio(razonSocial) || vacio(area) || vacio(jefeInmediato)) {
            throw new ReglaNegocioException("Completa la razón social, el área y el jefe inmediato");
        }
        if (inicio == null || fin == null || !fin.isAfter(inicio)) {
            throw new ReglaNegocioException("La fecha de fin debe ser posterior a la de inicio");
        }
        long semanas = ChronoUnit.DAYS.between(inicio, fin) / 7;
        if (semanas * horasMaxSemana < horasMinimas) {
            throw new ReglaNegocioException("Con " + horasMaxSemana + " h por semana no se alcanzan las "
                    + horasMinimas + " h del Art. 21 entre esas fechas; amplía el periodo");
        }
        return new Plaza(practicaId, ruc, razonSocial.strip(), texto(direccion), area.strip(), jefeInmediato.strip(),
                inicio, fin, trabajoActual, null, null, null, null, null, null, null, null);
    }

    /** CU-09: el estudiante acepta la carta de compromiso F-03. */
    public Plaza firmarCompromiso(LocalDate hoy) {
        if (fechaCompromiso != null) {
            throw new ReglaNegocioException("Ya firmaste la carta de compromiso");
        }
        return con(hoy, entidadApta, motivoRechazo, tipoDocumento, numeroDocumento, fechaDocumento, fechaFicha, docenteSupervisor);
    }

    /** CU-11 (S1): la Comisión verifica que la entidad cumpla el Art. 20. */
    public Plaza verificarEntidad(boolean apta, String motivo) {
        if (!apta && vacio(motivo)) {
            throw new ReglaNegocioException("Indica por qué la entidad no es apta");
        }
        return con(fechaCompromiso, apta, apta ? null : motivo.strip(), tipoDocumento, numeroDocumento, fechaDocumento,
                fechaFicha, docenteSupervisor);
    }

    /** CU-12: exige entidad apta y compromiso firmado. */
    public Plaza formalizar(TipoFormalizacion tipo, String numero, LocalDate fecha) {
        if (!Boolean.TRUE.equals(entidadApta)) {
            throw new ReglaNegocioException("La Comisión aún no verificó la entidad (Art. 20)");
        }
        if (fechaCompromiso == null) {
            throw new ReglaNegocioException("El estudiante aún no firma la carta de compromiso (F-03)");
        }
        if (tipo == null || vacio(numero) || fecha == null) {
            throw new ReglaNegocioException("Indica el tipo, el número y la fecha del documento");
        }
        return con(fechaCompromiso, entidadApta, motivoRechazo, tipo, numero.strip(), fecha, fechaFicha, docenteSupervisor);
    }

    /** CU-14: ficha de práctica F-04. */
    public Plaza registrarFicha(LocalDate hoy) {
        if (tipoDocumento == null) {
            throw new ReglaNegocioException("Primero registra el convenio o la carta de aceptación");
        }
        return con(fechaCompromiso, entidadApta, motivoRechazo, tipoDocumento, numeroDocumento, fechaDocumento, hoy, docenteSupervisor);
    }

    /** CU-15: el supervisor se asigna con la ficha registrada (S4). */
    public Plaza asignarSupervisor(String docente) {
        if (fechaFicha == null) {
            throw new ReglaNegocioException("Primero registra la ficha de práctica (F-04)");
        }
        return con(fechaCompromiso, entidadApta, motivoRechazo, tipoDocumento, numeroDocumento, fechaDocumento, fechaFicha, docente);
    }

    private Plaza con(LocalDate compromiso, Boolean apta, String motivo, TipoFormalizacion tipo, String numero,
            LocalDate fechaDoc, LocalDate ficha, String supervisor) {
        return new Plaza(practicaId, ruc, razonSocial, direccion, area, jefeInmediato, fechaInicio, fechaFin,
                trabajoActual, compromiso, apta, motivo, tipo, numero, fechaDoc, ficha, supervisor);
    }

    private static boolean vacio(String s) {
        return s == null || s.isBlank();
    }

    private static String texto(String s) {
        return vacio(s) ? null : s.strip();
    }
}
