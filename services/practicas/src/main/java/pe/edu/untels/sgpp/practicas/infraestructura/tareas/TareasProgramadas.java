package pe.edu.untels.sgpp.practicas.infraestructura.tareas;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import pe.edu.untels.sgpp.practicas.aplicacion.GestionarCierre;
import pe.edu.untels.sgpp.practicas.aplicacion.GestionarSolicitud;

/** Actor Temporizador del modelo de casos de uso. */
@Component
class TareasProgramadas {

    private final GestionarSolicitud solicitudes;
    private final GestionarCierre cierre;

    TareasProgramadas(GestionarSolicitud solicitudes, GestionarCierre cierre) {
        this.solicitudes = solicitudes;
        this.cierre = cierre;
    }

    /** CU-07: cada 15 minutos revisa las solicitudes que superaron las 48 h. */
    @Scheduled(initialDelayString = "PT1M", fixedDelayString = "${sgpp.temporizador.cada:PT15M}")
    void alertarCartasVencidas() {
        solicitudes.alertarVencidas();
    }

    /** CU-31: invalida las prácticas cuyo plazo del informe final venció (Art. 30). */
    @Scheduled(initialDelayString = "PT1M", fixedDelayString = "${sgpp.temporizador.cada:PT15M}")
    void invalidarPracticasVencidas() {
        cierre.invalidarVencidas();
    }
}
