package pe.edu.untels.sgpp.practicas.infraestructura.ia;

import com.google.genai.Client;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import pe.edu.untels.sgpp.practicas.dominio.EvaluadorInforme;
import tools.jackson.databind.json.JsonMapper;

/** Elige el evaluador: Gemini si hay GEMINI_API_KEY; si no, el simulado (ADR 0002). */
@Configuration
@EnableAsync
public class ConfiguracionIa {

    private static final Logger log = LoggerFactory.getLogger(ConfiguracionIa.class);

    @Bean
    EvaluadorInforme evaluadorInforme(@Value("${sgpp.ia.gemini-api-key:}") String clave,
            @Value("${sgpp.ia.modelo}") String modelo, JsonMapper json) {
        if (clave.isBlank()) {
            log.info("Sin GEMINI_API_KEY: la preevaluación usa el evaluador simulado");
            return new EvaluadorInformeSimulado();
        }
        log.info("Preevaluación con Gemini, modelo {}", modelo);
        return new EvaluadorInformeGemini(Client.builder().apiKey(clave).build(), modelo, json);
    }
}
