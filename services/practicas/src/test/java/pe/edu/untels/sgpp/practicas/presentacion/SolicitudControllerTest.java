package pe.edu.untels.sgpp.practicas.presentacion;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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
import pe.edu.untels.sgpp.practicas.infraestructura.seguridad.RolesKeycloak;

/** CU-01 a CU-06 de punta a punta con PostgreSQL real. */
@SpringBootTest(properties = "sgpp.ia.gemini-api-key=")
@AutoConfigureMockMvc
@Testcontainers
class SolicitudControllerTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18-alpine");

    @Autowired
    MockMvc mvc;

    private static JwtRequestPostProcessor tokenDe(String usuario, String rol) {
        return jwt().jwt(j -> j.claim("preferred_username", usuario)
                .claim("realm_access", Map.of("roles", List.of(rol))))
                .authorities(new RolesKeycloak());
    }

    @Test
    void solicitudObservadaSubsanadaYAprobada() throws Exception {
        var fiorella = tokenDe("estudiante5.demo", "ESTUDIANTE");
        var director = tokenDe("director.demo", "DIRECTOR");

        mvc.perform(get("/api/practicas/yo/requisitos").with(fiorella))
                .andExpect(status().isOk()).andExpect(jsonPath("$.cumple").value(true));
        var id = com.jayway.jsonpath.JsonPath.<Integer>read(
                mvc.perform(post("/api/practicas/yo/solicitud").with(fiorella)
                                .contentType(MediaType.APPLICATION_JSON).content("{\"entidadPropuesta\":\"Empresa X\"}"))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$.practica.estado").value("SOLICITADA"))
                        .andReturn().getResponse().getContentAsString(), "$.practica.id");

        mvc.perform(get("/api/practicas/solicitudes").with(director))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].practica.estudianteNombre").value("Fiorella Torres"));
        mvc.perform(post("/api/practicas/solicitudes/" + id + "/observacion").with(director)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"motivo\":\"Indica la entidad completa\"}"))
                .andExpect(jsonPath("$.practica.estado").value("SOLICITUD_OBSERVADA"));
        mvc.perform(put("/api/practicas/yo/solicitud").with(fiorella)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"entidadPropuesta\":\"Empresa X S.A.C.\"}"))
                .andExpect(jsonPath("$.practica.estado").value("SOLICITADA"));
        mvc.perform(post("/api/practicas/solicitudes/" + id + "/aprobacion").with(director))
                .andExpect(jsonPath("$.practica.estado").value("CARTA_EMITIDA"))
                .andExpect(jsonPath("$.solicitud.numeroCarta").isNotEmpty());

        mvc.perform(post("/api/practicas/yo/solicitud").with(fiorella)
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isConflict());
    }

    @Test
    void sinCiclosNiCreditosNoPuedeSolicitar() throws Exception {
        mvc.perform(post("/api/practicas/yo/solicitud").with(tokenDe("estudiante6.demo", "ESTUDIANTE"))
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(org.hamcrest.Matchers.containsString("Art. 18 b")));
    }

    @Test
    void elEstudianteNoVeLaBandejaDelDirector() throws Exception {
        mvc.perform(get("/api/practicas/solicitudes").with(tokenDe("estudiante5.demo", "ESTUDIANTE")))
                .andExpect(status().isForbidden());
    }
}
