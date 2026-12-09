package pe.edu.untels.sgpp.practicas.presentacion;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import pe.edu.untels.sgpp.practicas.infraestructura.seguridad.RolesKeycloak;

/** CU-23 + CU-39: presentar el informe final y verlo en la bandeja del Presidente. */
@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class ExpedienteControllerTest {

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

    private static MockMultipartFile pdf(String campo, String nombre) {
        return new MockMultipartFile(campo, nombre, "application/pdf", "%PDF-1.7 prueba".getBytes(StandardCharsets.US_ASCII));
    }

    @Test
    void presentarInformeLoDerivaALaBandejaDelPresidente() throws Exception {
        var estudiante = tokenDe("estudiante.demo", "ESTUDIANTE");

        mvc.perform(multipart("/api/practicas/yo/expediente")
                        .file(pdf("informe", "informe-final.pdf"))
                        .file(pdf("declaracionJurada", "dj.pdf"))
                        .with(estudiante))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("POR_ASIGNAR"));

        mvc.perform(get("/api/practicas/yo/expediente").with(estudiante))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("POR_ASIGNAR"));

        mvc.perform(get("/api/practicas/expedientes").param("estado", "POR_ASIGNAR")
                        .with(tokenDe("presidente.demo", "PRESIDENTE_COMISION")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].estudianteNombre").value("Ana Estudiante"))
                .andExpect(jsonPath("$[0].entidad").value("Empresa Demo S.A.C."));

        // CU-40: el Presidente asigna un docente revisor.
        var presidente = tokenDe("presidente.demo", "PRESIDENTE_COMISION");
        mvc.perform(get("/api/practicas/docentes").with(presidente))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.usuario == 'docente.demo')]").exists());
        mvc.perform(post("/api/practicas/expedientes/1/asignacion").with(presidente)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"docenteUsuario\":\"docente.demo\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("EN_REVISION"))
                .andExpect(jsonPath("$.docenteRevisor").value("docente.demo"));
        mvc.perform(get("/api/practicas/expedientes").param("estado", "POR_ASIGNAR").with(presidente))
                .andExpect(jsonPath("$").isEmpty());
        mvc.perform(post("/api/practicas/expedientes/1/asignacion").with(presidente)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"docenteUsuario\":\"docente.demo\"}"))
                .andExpect(status().isConflict());

        // No se presenta dos veces.
        mvc.perform(multipart("/api/practicas/yo/expediente")
                        .file(pdf("informe", "otra.pdf"))
                        .file(pdf("declaracionJurada", "dj.pdf"))
                        .with(estudiante))
                .andExpect(status().isConflict());
    }

    @Test
    void rechazaArchivosQueNoSonPdf() throws Exception {
        var noPdf = new MockMultipartFile("informe", "informe.docx", "application/octet-stream", "PK..".getBytes());
        mvc.perform(multipart("/api/practicas/yo/expediente")
                        .file(noPdf)
                        .file(pdf("declaracionJurada", "dj.pdf"))
                        .with(tokenDe("estudiante.demo", "ESTUDIANTE")))
                .andExpect(status().isConflict());
    }

    @Test
    void laBandejaEsSoloDelPresidente() throws Exception {
        mvc.perform(get("/api/practicas/expedientes").param("estado", "POR_ASIGNAR")
                        .with(tokenDe("estudiante.demo", "ESTUDIANTE")))
                .andExpect(status().isForbidden());
    }
}
