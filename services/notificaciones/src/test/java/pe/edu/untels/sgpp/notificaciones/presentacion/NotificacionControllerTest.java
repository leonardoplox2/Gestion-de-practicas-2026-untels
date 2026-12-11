package pe.edu.untels.sgpp.notificaciones.presentacion;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import pe.edu.untels.sgpp.notificaciones.infraestructura.seguridad.RolesKeycloak;

/** CU-34 con PostgreSQL real: practicas envía el aviso y cada usuario lo lee en su bandeja. */
@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class NotificacionControllerTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18-alpine");

    @Autowired
    MockMvc mvc;

    static JwtRequestPostProcessor tokenDe(String usuario, String rol) {
        return jwt().jwt(j -> j.claim("preferred_username", usuario)
                .claim("realm_access", Map.of("roles", List.of(rol))))
                .authorities(new RolesKeycloak());
    }

    @Test
    void elAvisoAUnRolLlegaACadaUsuarioYCadaUnoLoMarcaLeido() throws Exception {
        mvc.perform(post("/api/notificaciones").with(tokenDe("service-account-sgpp-backend", "SERVICIO"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"destinatarios\":[\"rol:DIRECTOR\"],\"mensaje\":\"Nueva solicitud de carta\"}"))
                .andExpect(status().isAccepted());

        var director = tokenDe("director.demo", "DIRECTOR");
        mvc.perform(get("/api/notificaciones").with(director))
                .andExpect(jsonPath("$.sinLeer").value(1))
                .andExpect(jsonPath("$.notificaciones[0].mensaje").value("Nueva solicitud de carta"));
        mvc.perform(post("/api/notificaciones/lectura").with(director))
                .andExpect(jsonPath("$.sinLeer").value(0));
        mvc.perform(get("/api/notificaciones").with(tokenDe("director2.demo", "DIRECTOR")))
                .andExpect(jsonPath("$.sinLeer").value(1));
    }

    @Test
    void unUsuarioNoPuedeEnviarAvisos() throws Exception {
        mvc.perform(post("/api/notificaciones").with(tokenDe("estudiante.demo", "ESTUDIANTE"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"destinatarios\":[\"rol:ADMIN\"],\"mensaje\":\"Falso\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void avisoSinDestinatarioEsInvalido() throws Exception {
        mvc.perform(post("/api/notificaciones").with(tokenDe("service-account-sgpp-backend", "SERVICIO"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"destinatarios\":[],\"mensaje\":\"Hola\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void sinTokenNoHayBandeja() throws Exception {
        mvc.perform(get("/api/notificaciones")).andExpect(status().isUnauthorized());
    }
}
