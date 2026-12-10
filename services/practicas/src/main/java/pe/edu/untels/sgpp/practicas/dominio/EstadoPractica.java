package pe.edu.untels.sgpp.practicas.dominio;

/** Ciclo de vida de la práctica según el RCO 001-2020-UNTELS. */
public enum EstadoPractica {
    /** CU-01: el estudiante pidió la carta de presentación. */
    SOLICITADA,
    /** CU-05: el Director observó la solicitud (S2). */
    SOLICITUD_OBSERVADA,
    /** CU-06: carta F-01 emitida; el estudiante busca plaza. */
    CARTA_EMITIDA,
    /** CU-08: entidad y plaza registradas, pendientes de verificación. */
    EN_POSTULACION,
    /** CU-12: convenio o carta de aceptación registrados. */
    FORMALIZADA,
    /** CU-15: docente supervisor asignado; la práctica está en desarrollo. */
    EN_CURSO,
    /** CU-22: la entidad emitió el certificado (F-05). */
    CONCLUIDA,
    /** CU-30: constancia de PPP emitida. */
    CON_CONSTANCIA,
    /** CU-21: anulada por sanción. */
    ANULADA,
    /** CU-31: venció el plazo del informe final (Art. 30). */
    SIN_VALIDEZ
}
