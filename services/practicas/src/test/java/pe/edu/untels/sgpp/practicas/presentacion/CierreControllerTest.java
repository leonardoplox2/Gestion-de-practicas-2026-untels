package pe.edu.untels.sgpp.practicas.presentacion;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static pe.edu.untels.sgpp.practicas.presentacion.FormalizacionControllerTest.tokenDe;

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
import pe.edu.untels.sgpp.practicas.aplicacion.GestionarCierre;

/** CU-25, CU-29 y CU-31 con los datos de demostración. */
@SpringBootTest(properties = "sgpp.ia.gemini-api-key=")
@AutoConfigureMockMvc
@Testcontainers
class CierreControllerTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18-alpine");

    @Autowired
    MockMvc mvc;

    @Autowired
    GestionarCierre cierre;

    @Test
    void elTemporizadorInvalidaLaPracticaVencidaYYaNoSeAmplia() throws Exception {
        var hugo = tokenDe("estudiante7.demo", "ESTUDIANTE");
        cierre.invalidarVencidas();
        mvc.perform(get("/api/practicas/yo/cierre").with(hugo))
                .andExpect(jsonPath("$.practica.estado").value("SIN_VALIDEZ"));
        mvc.perform(post("/api/practicas/yo/ampliacion").with(hugo).contentType(MediaType.APPLICATION_JSON)
                .content("{\"motivo\":\"Me olvidé\"}")).andExpect(status().isConflict());
    }

    @Test
    void sinInformeConformeNoHayDictamen() throws Exception {
        mvc.perform(post("/api/practicas/cierres/1/dictamen").with(tokenDe("presidente.demo", "PRESIDENTE_COMISION")))
                .andExpect(status().isConflict());
        mvc.perform(post("/api/practicas/cierres/1/constancia").with(tokenDe("director.demo", "DIRECTOR")))
                .andExpect(status().isConflict());
    }

    @Test
    void elEstudianteVeLaFechaLimiteDeSuInforme() throws Exception {
        mvc.perform(get("/api/practicas/yo/cierre").with(tokenDe("estudiante.demo", "ESTUDIANTE")))
                .andExpect(jsonPath("$.fechaLimite").isNotEmpty());
    }
}
