package pe.edu.untels.sgpp.practicas.presentacion;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static pe.edu.untels.sgpp.practicas.presentacion.FormalizacionControllerTest.tokenDe;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import pe.edu.untels.sgpp.practicas.dominio.DirectorioUsuarios;
import pe.edu.untels.sgpp.practicas.dominio.DocenteRepositorio;

/** CU-35 a CU-38 y CU-44 con los datos de demostración; Keycloak se reemplaza por un doble. */
@SpringBootTest(properties = "sgpp.ia.gemini-api-key=")
@AutoConfigureMockMvc
@Testcontainers
class ComunesControllerTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18-alpine");

    @Autowired
    MockMvc mvc;

    @Autowired
    DocenteRepositorio docentes;

    @MockitoBean
    DirectorioUsuarios directorio;

    @Test
    void elDirectorGeneraElReporteDelPeriodo() throws Exception {
        mvc.perform(get("/api/practicas/reportes?desde=2026-01-01&hasta=2026-12-31").with(tokenDe("director.demo", "DIRECTOR")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.practicas").isNumber())
                .andExpect(jsonPath("$.porEntidad").isArray());
        mvc.perform(get("/api/practicas/reportes?desde=2026-12-31&hasta=2026-01-01").with(tokenDe("director.demo", "DIRECTOR")))
                .andExpect(status().isConflict());
        mvc.perform(get("/api/practicas/reportes?desde=2026-01-01&hasta=2026-12-31").with(tokenDe("estudiante.demo", "ESTUDIANTE")))
                .andExpect(status().isForbidden());
    }

    @Test
    void elDirectorRegistraUnCasoYElCoordinadorLoResuelve() throws Exception {
        mvc.perform(post("/api/practicas/casos").with(tokenDe("director.demo", "DIRECTOR")).contentType(MediaType.APPLICATION_JSON)
                .content("{\"practicaId\":2,\"descripcion\":\"La entidad cerró por fuerza mayor\"}"))
                .andExpect(jsonPath("$.caso.estado").value("PENDIENTE"))
                .andExpect(jsonPath("$.estudiante").isNotEmpty());
        var coordinador = tokenDe("coordinador.demo", "COORDINADOR");
        mvc.perform(post("/api/practicas/casos/1/resolucion").with(coordinador).contentType(MediaType.APPLICATION_JSON)
                .content("{\"resolucion\":\"Se reconocen las horas cumplidas\"}"))
                .andExpect(jsonPath("$.caso.estado").value("RESUELTO"))
                .andExpect(jsonPath("$.caso.resueltoPor").value("coordinador.demo"));
        mvc.perform(post("/api/practicas/casos/1/resolucion").with(coordinador).contentType(MediaType.APPLICATION_JSON)
                .content("{\"resolucion\":\"Otra vez\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void unEstudianteQuePideElDocumentoDeOtraPracticaEsDenegadoYQuedaRegistrado() throws Exception {
        mvc.perform(get("/api/practicas/cierres/2/constancia").with(tokenDe("estudiante.demo", "ESTUDIANTE")))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/practicas/admin/auditoria").with(tokenDe("admin.demo", "ADMIN")))
                .andExpect(jsonPath("$[0].usuario").value("estudiante.demo"))
                .andExpect(jsonPath("$[0].recurso").value("/api/practicas/cierres/2/constancia"))
                .andExpect(jsonPath("$[0].roles").value("ESTUDIANTE"));
    }

    @Test
    void elAdministradorCambiaUnParametroDelReglamento() throws Exception {
        var admin = tokenDe("admin.demo", "ADMIN");
        mvc.perform(put("/api/practicas/admin/parametros/ampliacion-dias").with(admin).contentType(MediaType.APPLICATION_JSON)
                .content("{\"valor\":0}")).andExpect(status().isConflict());
        mvc.perform(get("/api/practicas/admin/parametros").with(tokenDe("director.demo", "DIRECTOR")))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/practicas/admin/parametros").with(admin))
                .andExpect(jsonPath("$[0].clave").isNotEmpty());
    }

    @Test
    void elPresidenteAgregaYRetiraUnCriterioDelBanco() throws Exception {
        var presidente = tokenDe("presidente.demo", "PRESIDENTE_COMISION");
        String criterio = """
                {"codigo":"OBS-90","seccion":"Anexos","criterio":"Incluye fotos de las actividades",
                 "observacionTipo":"Faltan evidencias fotográficas","orden":90,"vigente":true}""";
        mvc.perform(post("/api/practicas/banco").with(presidente).contentType(MediaType.APPLICATION_JSON).content(criterio))
                .andExpect(jsonPath("$.codigo").value("OBS-90"));
        mvc.perform(post("/api/practicas/banco").with(presidente).contentType(MediaType.APPLICATION_JSON).content(criterio))
                .andExpect(status().isConflict());
        mvc.perform(put("/api/practicas/banco/OBS-90").with(presidente).contentType(MediaType.APPLICATION_JSON)
                .content(criterio.replace("\"vigente\":true", "\"vigente\":false")))
                .andExpect(jsonPath("$.vigente").value(false));
        mvc.perform(post("/api/practicas/banco").with(tokenDe("docente.demo", "DOCENTE")).contentType(MediaType.APPLICATION_JSON)
                .content(criterio)).andExpect(status().isForbidden());
    }

    @Test
    void alCrearUnDocenteSeRegistraParaAsignarloComoRevisor() throws Exception {
        var admin = tokenDe("admin.demo", "ADMIN");
        mvc.perform(post("/api/practicas/admin/usuarios").with(admin).contentType(MediaType.APPLICATION_JSON)
                .content("{\"usuario\":\"lucia.vega\",\"nombre\":\"Lucía\",\"apellido\":\"Vega\",\"correo\":\"lvega@untels.edu.pe\",\"rol\":\"DOCENTE\"}"))
                .andExpect(jsonPath("$.claveTemporal").isNotEmpty());
        verify(directorio).crear(eq("lucia.vega"), eq("Lucía"), eq("Vega"), eq("lvega@untels.edu.pe"), eq("DOCENTE"), anyString());
        org.assertj.core.api.Assertions.assertThat(docentes.existe("lucia.vega")).isTrue();

        mvc.perform(post("/api/practicas/admin/usuarios").with(admin).contentType(MediaType.APPLICATION_JSON)
                .content("{\"usuario\":\"Mal Usuario\",\"nombre\":\"X\",\"apellido\":\"Y\",\"rol\":\"DOCENTE\"}"))
                .andExpect(status().isConflict());
        mvc.perform(post("/api/practicas/admin/usuarios").with(admin).contentType(MediaType.APPLICATION_JSON)
                .content("{\"usuario\":\"empresa.x\",\"nombre\":\"X\",\"apellido\":\"Y\",\"rol\":\"ENTIDAD\"}"))
                .andExpect(status().isConflict());
        mvc.perform(put("/api/practicas/admin/usuarios/admin.demo/habilitado").with(admin).contentType(MediaType.APPLICATION_JSON)
                .content("{\"habilitado\":false}")).andExpect(status().isConflict());
        verify(directorio, never()).habilitar(anyString(), any(Boolean.class));
    }

    @Test
    void elAdministradorRestableceLaClaveOlvidadaConUnaTemporalNueva() throws Exception {
        var admin = tokenDe("admin.demo", "ADMIN");
        mvc.perform(post("/api/practicas/admin/usuarios/estudiante.demo/clave").with(admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.usuario").value("estudiante.demo"))
                .andExpect(jsonPath("$.claveTemporal").value(org.hamcrest.Matchers.matchesPattern("[A-Za-z0-9]{12}")));
        verify(directorio).restablecerClave(eq("estudiante.demo"), anyString());

        mvc.perform(post("/api/practicas/admin/usuarios/admin.demo/clave").with(admin)).andExpect(status().isConflict());
        mvc.perform(post("/api/practicas/admin/usuarios/estudiante.demo/clave").with(tokenDe("director.demo", "DIRECTOR")))
                .andExpect(status().isForbidden());
    }

    @Test
    void elDirectorEligeLaPracticaDelCasoDeUnaLista() throws Exception {
        mvc.perform(get("/api/practicas/casos/practicas").with(tokenDe("director.demo", "DIRECTOR")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].estudiante").isNotEmpty())
                .andExpect(jsonPath("$[0].codigo").isNotEmpty());
        mvc.perform(get("/api/practicas/casos/practicas").with(tokenDe("estudiante.demo", "ESTUDIANTE")))
                .andExpect(status().isForbidden());
    }
}
