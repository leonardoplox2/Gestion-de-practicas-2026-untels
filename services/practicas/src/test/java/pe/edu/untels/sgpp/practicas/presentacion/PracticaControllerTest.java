package pe.edu.untels.sgpp.practicas.presentacion;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import pe.edu.untels.sgpp.practicas.infraestructura.seguridad.RolesKeycloak;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

/** Prueba de integración: migraciones Flyway reales en PostgreSQL y roles de Keycloak en el JWT (CU-32). */
@SpringBootTest(properties = "sgpp.ia.gemini-api-key=") // nunca llamar a Gemini en pruebas
@AutoConfigureMockMvc
@Testcontainers
class PracticaControllerTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18-alpine");

    @Autowired
    MockMvc mvc;

    /** Token con la forma que emite Keycloak: los roles van en realm_access.roles. */
    private static JwtRequestPostProcessor tokenDe(String usuario, String rol) {
        return jwt().jwt(j -> j.claim("preferred_username", usuario)
                .claim("realm_access", Map.of("roles", List.of(rol))))
                .authorities(new RolesKeycloak());
    }

    @Test
    void estudianteVeSuPractica() throws Exception {
        mvc.perform(get("/api/practicas/yo").with(tokenDe("estudiante.demo", "ESTUDIANTE")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("CONCLUIDA"))
                .andExpect(jsonPath("$.entidad").isNotEmpty());
    }

    @Test
    void otroRolRecibe403() throws Exception {
        mvc.perform(get("/api/practicas/yo").with(tokenDe("docente.demo", "DOCENTE")))
                .andExpect(status().isForbidden());
    }

    @Test
    void sinTokenRecibe401() throws Exception {
        mvc.perform(get("/api/practicas/yo")).andExpect(status().isUnauthorized());
    }

    @Test
    void estudianteSinPracticaRecibe404() throws Exception {
        mvc.perform(get("/api/practicas/yo").with(tokenDe("nuevo.estudiante", "ESTUDIANTE")))
                .andExpect(status().isNotFound());
    }
}
