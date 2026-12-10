package pe.edu.untels.sgpp.practicas.infraestructura.tareas;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import pe.edu.untels.sgpp.practicas.aplicacion.GestionarSolicitud;

/** Actor Temporizador del modelo de casos de uso. */
@Component
class TareasProgramadas {

    private final GestionarSolicitud solicitudes;

    TareasProgramadas(GestionarSolicitud solicitudes) {
        this.solicitudes = solicitudes;
    }

    /** CU-07: cada 15 minutos revisa las solicitudes que superaron las 48 h. */
    @Scheduled(initialDelayString = "PT1M", fixedDelayString = "${sgpp.temporizador.cada:PT15M}")
    void alertarCartasVencidas() {
        solicitudes.alertarVencidas();
    }
}
