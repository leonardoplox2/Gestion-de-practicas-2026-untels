package pe.edu.untels.sgpp.practicas.infraestructura.config;

import java.time.Clock;
import java.time.ZoneId;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import pe.edu.untels.sgpp.practicas.aplicacion.DatosComision;
import pe.edu.untels.sgpp.practicas.aplicacion.ParametrosReglamento;

@Configuration
public class ConfiguracionAplicacion {

    @Bean
    ParametrosReglamento parametrosReglamento(@Value("${sgpp.reglamento.plazo-informe-dias}") int plazoInformeDias) {
        return new ParametrosReglamento(plazoInformeDias);
    }

    @Bean
    DatosComision datosComision(@Value("${sgpp.comision.presidente}") String presidente) {
        return new DatosComision(presidente);
    }

    @Bean
    Clock reloj() {
        return Clock.system(ZoneId.of("America/Lima"));
    }
}
