package pe.edu.untels.sgpp.practicas.presentacion;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static pe.edu.untels.sgpp.practicas.presentacion.FormalizacionControllerTest.tokenDe;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

/** CU-16 a CU-22 con la práctica de demostración de Diego (288 h registradas). */
@SpringBootTest(properties = "sgpp.ia.gemini-api-key=")
@AutoConfigureMockMvc
@Testcontainers
class DesarrolloControllerTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18-alpine");

    @Autowired
    MockMvc mvc;

    private static final MediaType JSON = MediaType.APPLICATION_JSON;

    @Test
    void incidenciaArchivadaHorasCompletasYCertificado() throws Exception {
        var diego = tokenDe("estudiante4.demo", "ESTUDIANTE");
        var entidad = tokenDe("entidad.demo", "ENTIDAD");

        mvc.perform(get("/api/practicas/yo/horas").with(diego)).andExpect(jsonPath("$.total").value(288));

        String r = mvc.perform(post("/api/practicas/supervision/4/incidencias").with(tokenDe("docente.demo", "DOCENTE"))
                        .contentType(JSON).content("{\"tipo\":\"INCIDENCIA\",\"descripcion\":\"Faltó dos días sin aviso\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        int id = JsonPath.read(r, "$.id");
        mvc.perform(post("/api/practicas/incidencias/" + id + "/resolucion").with(tokenDe("director.demo", "DIRECTOR"))
                        .contentType(JSON).content("{\"sancionar\":false,\"resolucion\":\"Amonestación verbal, se archiva\"}"))
                .andExpect(jsonPath("$.incidencia.estado").value("ARCHIVADA"));
        mvc.perform(post("/api/practicas/entidad/practicantes/4/certificado").with(entidad).contentType(JSON)
                .content("{\"desempeno\":\"Muy bueno\"}")).andExpect(status().isConflict());

        mvc.perform(post("/api/practicas/yo/horas").with(diego).contentType(JSON)
                .content("{\"fecha\":\"2026-12-08\",\"horas\":6,\"actividad\":\"Pruebas\"}")).andExpect(status().isOk());
        mvc.perform(post("/api/practicas/yo/horas").with(diego).contentType(JSON)
                .content("{\"fecha\":\"2026-12-08\",\"horas\":1,\"actividad\":\"Extra\"}")).andExpect(status().isConflict());
        mvc.perform(post("/api/practicas/yo/horas").with(diego).contentType(JSON)
                .content("{\"fecha\":\"2026-12-09\",\"horas\":6,\"actividad\":\"Despliegue\"}"))
                .andExpect(jsonPath("$.total").value(300));

        mvc.perform(post("/api/practicas/entidad/practicantes/4/certificado").with(entidad).contentType(JSON)
                .content("{\"desempeno\":\"Muy bueno\"}")).andExpect(jsonPath("$.avance.practica.estado").value("CONCLUIDA"));
    }

    @Test
    void soloElSupervisorRegistraMonitoreos() throws Exception {
        var cuerpo = "{\"fecha\":\"2026-11-20\",\"modalidad\":\"Visita\",\"observacion\":\"Buen avance\"}";
        mvc.perform(post("/api/practicas/supervision/4/monitoreos").with(tokenDe("docente2.demo", "DOCENTE"))
                .contentType(JSON).content(cuerpo)).andExpect(status().isForbidden());
        mvc.perform(get("/api/practicas/supervision").with(tokenDe("docente.demo", "DOCENTE")))
                .andExpect(jsonPath("$[?(@.avance.practica.id == 4)]").exists());
        mvc.perform(post("/api/practicas/reuniones").with(tokenDe("comision.demo", "COMISION")).contentType(JSON)
                        .content("{\"fechaHora\":\"2099-01-10T10:00:00\",\"lugar\":\"Sala 2\",\"agenda\":\"Avance de supervisión\"}"))
                .andExpect(jsonPath("$.id").isNumber());
    }
}
