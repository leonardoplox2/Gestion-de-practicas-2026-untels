package pe.edu.untels.sgpp.practicas.presentacion;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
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

/** CU-08 a CU-15 de punta a punta: de la carta emitida a la práctica en curso. */
@SpringBootTest(properties = "sgpp.ia.gemini-api-key=")
@AutoConfigureMockMvc
@Testcontainers
class FormalizacionControllerTest {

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
    void deLaCartaALaPracticaEnCurso() throws Exception {
        var fiorella = tokenDe("estudiante5.demo", "ESTUDIANTE");
        var comision = tokenDe("comision.demo", "COMISION");
        var entidad = tokenDe("entidad.demo", "ENTIDAD");
        var json = MediaType.APPLICATION_JSON;

        String r = mvc.perform(post("/api/practicas/yo/solicitud").with(fiorella).contentType(json).content("{}"))
                .andReturn().getResponse().getContentAsString();
        int id = JsonPath.read(r, "$.practica.id");
        mvc.perform(post("/api/practicas/solicitudes/" + id + "/aprobacion").with(tokenDe("director.demo", "DIRECTOR")))
                .andExpect(status().isOk());

        mvc.perform(post("/api/practicas/yo/plaza").with(fiorella).contentType(json).content("""
                {"ruc":"20601234567","razonSocial":"Tienda Ejemplo E.I.R.L.","area":"Sistemas","jefeInmediato":"Rosa Jefa",
                 "fechaInicio":"2027-01-04","fechaFin":"2027-04-30","trabajoActual":false}"""))
                .andExpect(jsonPath("$.practica.estado").value("EN_POSTULACION"));
        mvc.perform(post("/api/practicas/yo/plaza/compromiso").with(fiorella)).andExpect(status().isOk());
        mvc.perform(post("/api/practicas/formalizacion/" + id + "/verificacion").with(comision).contentType(json)
                .content("{\"apta\":true}")).andExpect(jsonPath("$.plaza.entidadApta").value(true));

        mvc.perform(get("/api/practicas/entidad/practicantes").with(entidad))
                .andExpect(jsonPath("$[?(@.practica.id == " + id + ")]").exists());
        mvc.perform(post("/api/practicas/entidad/practicantes/" + id + "/aceptacion").with(entidad).contentType(json)
                .content("{\"numero\":\"CA-77-2026\",\"fecha\":\"2026-12-10\"}"))
                .andExpect(jsonPath("$.practica.estado").value("FORMALIZADA"));

        mvc.perform(post("/api/practicas/formalizacion/" + id + "/ficha").with(comision)).andExpect(status().isOk());
        mvc.perform(post("/api/practicas/formalizacion/" + id + "/supervisor").with(comision).contentType(json)
                .content("{\"docenteUsuario\":\"docente.demo\"}"))
                .andExpect(jsonPath("$.practica.estado").value("EN_CURSO"))
                .andExpect(jsonPath("$.supervisorNombre").value("Diana Docente"));
    }

    @Test
    void laEntidadNoVePracticantesDeOtraEntidad() throws Exception {
        mvc.perform(post("/api/practicas/entidad/practicantes/1/aceptacion").with(tokenDe("entidad.demo", "ENTIDAD"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"numero\":\"X\",\"fecha\":\"2026-12-10\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void trabajoActualSinCartaVaDirectoAPostulacion() throws Exception {
        mvc.perform(post("/api/practicas/yo/plaza").with(tokenDe("nadie.demo", "ESTUDIANTE"))
                        .contentType(MediaType.APPLICATION_JSON).content("""
                        {"ruc":"20601234567","razonSocial":"X","area":"A","jefeInmediato":"J",
                         "fechaInicio":"2027-01-04","fechaFin":"2027-04-30","trabajoActual":true}"""))
                .andExpect(status().isConflict());
    }
}
