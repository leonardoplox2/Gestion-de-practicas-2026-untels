package pe.edu.untels.sgpp.practicas.infraestructura.config;

import java.time.Clock;
import java.time.ZoneId;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import pe.edu.untels.sgpp.practicas.aplicacion.DatosComision;

@Configuration
@EnableScheduling
public class ConfiguracionAplicacion {

    @Bean
    DatosComision datosComision(@Value("${sgpp.comision.presidente}") String presidente,
            @Value("${sgpp.escuela.director}") String director) {
        return new DatosComision(presidente, director);
    }

    @Bean
    Clock reloj() {
        return Clock.system(ZoneId.of("America/Lima"));
    }
}
