package pe.edu.untels.sgpp.practicas.presentacion;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import pe.edu.untels.sgpp.practicas.dominio.EstadoObservacion;
import pe.edu.untels.sgpp.practicas.dominio.GeneradorMemorandum;
import pe.edu.untels.sgpp.practicas.dominio.Memorandum;
import pe.edu.untels.sgpp.practicas.dominio.Observacion;
import pe.edu.untels.sgpp.practicas.dominio.ObservacionRepositorio;
import pe.edu.untels.sgpp.practicas.dominio.OrigenObservacion;
import pe.edu.untels.sgpp.practicas.infraestructura.seguridad.RolesKeycloak;

/** CU-23 + CU-39: presentar el informe final y verlo en la bandeja del Presidente. */
@SpringBootTest(properties = "sgpp.ia.gemini-api-key=") // nunca llamar a Gemini en pruebas
@AutoConfigureMockMvc
@Testcontainers
class ExpedienteControllerTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18-alpine");

    @Autowired
    MockMvc mvc;

    @Autowired
    ObservacionRepositorio observaciones;

    @MockitoBean
    GeneradorMemorandum generador;

    @BeforeEach
    void pdfDePrueba() {
        when(generador.pdf(any())).thenReturn("%PDF-1.7 memorandum".getBytes(StandardCharsets.US_ASCII));
    }

    /** La preevaluación corre en segundo plano tras la asignación. */
    private List<Observacion> esperarBorrador(long expedienteId) throws InterruptedException {
        for (int i = 0; i < 50 && observaciones.listarPorExpediente(expedienteId).isEmpty(); i++) {
            Thread.sleep(100);
        }
        return observaciones.listarPorExpediente(expedienteId);
    }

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

        // CU-41: la IA (simulada en pruebas) deja un borrador con una fila por criterio del banco.
        var borrador = esperarBorrador(1L);
        assertThat(borrador).hasSize(12);
        assertThat(borrador).allMatch(o -> o.origen() == OrigenObservacion.IA && "simulado".equals(o.generadoPor()));
        assertThat(borrador).filteredOn(o -> o.estado() == EstadoObservacion.OBSERVADO)
                .extracting(Observacion::codigoCriterio).containsExactly("OBS-09", "OBS-11");

        // T9: el docente asignado ve su bandeja, el borrador y el informe; otro docente no.
        var docente = tokenDe("docente.demo", "DOCENTE");
        mvc.perform(get("/api/practicas/docente/expedientes").with(docente))
                .andExpect(jsonPath("$[0].id").value(1));
        mvc.perform(get("/api/practicas/expedientes/1/observaciones").with(docente))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(12))
                .andExpect(jsonPath("$[0].origen").value("IA"));
        mvc.perform(get("/api/practicas/expedientes/1/informe").with(docente))
                .andExpect(status().isOk());
        mvc.perform(get("/api/practicas/expedientes/1/observaciones").with(tokenDe("otro.docente", "DOCENTE")))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/practicas/expedientes/1/observaciones").with(tokenDe("estudiante.demo", "ESTUDIANTE")))
                .andExpect(status().isForbidden());

        // T10 (CU-42): el docente modifica, elimina, agrega y confirma el resto.
        long primera = borrador.getFirst().id();
        long segunda = borrador.get(1).id();
        mvc.perform(put("/api/practicas/expedientes/1/observaciones/" + primera).with(docente)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"OBSERVADO\",\"texto\":\"Falta la sección de alcance\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.decision").value("MODIFICADA"))
                .andExpect(jsonPath("$.estadoIa").value("CONFORME"));
        mvc.perform(delete("/api/practicas/expedientes/1/observaciones/" + segunda).with(docente))
                .andExpect(jsonPath("$.decision").value("ELIMINADA"));
        mvc.perform(post("/api/practicas/expedientes/1/observaciones").with(docente)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"seccion\":\"Bibliografía\",\"estado\":\"OBSERVADO\",\"texto\":\"Usar formato APA\"}"))
                .andExpect(jsonPath("$.numero").value(13))
                .andExpect(jsonPath("$.origen").value("DOCENTE"));
        mvc.perform(post("/api/practicas/expedientes/1/observaciones/confirmacion").with(docente))
                .andExpect(jsonPath("$[?(@.decision == 'PENDIENTE')]").isEmpty())
                .andExpect(jsonPath("$.length()").value(13));
        mvc.perform(post("/api/practicas/expedientes/1/observaciones/confirmacion").with(tokenDe("otro.docente", "DOCENTE")))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/practicas/expedientes/1/asignacion").with(presidente)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"docenteUsuario\":\"docente.demo\"}"))
                .andExpect(status().isConflict());

        // T11 (CU-13): vista previa del memorándum y envío al Presidente.
        mvc.perform(get("/api/practicas/expedientes/1/memorandum").with(docente))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF));
        var enviado = ArgumentCaptor.forClass(Memorandum.class);
        verify(generador).pdf(enviado.capture());
        Memorandum vistaPrevia = enviado.getValue();
        assertThat(vistaPrevia.borrador()).isTrue();
        assertThat(vistaPrevia.docente()).isEqualTo("Diana Docente");
        assertThat(vistaPrevia.presidente()).isEqualTo("Pedro Presidente");
        assertThat(vistaPrevia.filas()).hasSize(12).extracting(Memorandum.Fila::numero).startsWith(1, 2, 3);
        assertThat(vistaPrevia.resultado()).isEqualTo(EstadoObservacion.OBSERVADO);

        mvc.perform(post("/api/practicas/expedientes/1/envio").with(tokenDe("otro.docente", "DOCENTE")))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/practicas/expedientes/1/envio").with(docente))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("EN_APROBACION"));
        mvc.perform(post("/api/practicas/expedientes/1/observaciones/confirmacion").with(docente))
                .andExpect(status().isConflict());
        mvc.perform(get("/api/practicas/docente/expedientes").with(docente))
                .andExpect(jsonPath("$").isEmpty());

        // T12 (CU-43): el Presidente devuelve con motivo, el docente reenvía y el Presidente aprueba.
        mvc.perform(get("/api/practicas/expedientes").param("estado", "EN_APROBACION").with(presidente))
                .andExpect(jsonPath("$[0].resultado").value("OBSERVADO"));
        mvc.perform(post("/api/practicas/expedientes/1/devolucion").with(presidente)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"comentario\":\" \"}"))
                .andExpect(status().isConflict());
        mvc.perform(post("/api/practicas/expedientes/1/devolucion").with(presidente)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"comentario\":\"Precisa la observación de anexos\"}"))
                .andExpect(jsonPath("$.estado").value("EN_REVISION"))
                .andExpect(jsonPath("$.comentarioDevolucion").value("Precisa la observación de anexos"));
        mvc.perform(post("/api/practicas/expedientes/1/aprobacion").with(docente))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/practicas/expedientes/1/envio").with(docente))
                .andExpect(jsonPath("$.estado").value("EN_APROBACION"));
        mvc.perform(post("/api/practicas/expedientes/1/aprobacion").with(presidente))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("APROBADO"))
                .andExpect(jsonPath("$.resultado").value("OBSERVADO"));

        // T13 (CU-43): Secretaría entrega y el estudiante descarga el memorándum.
        var secretaria = tokenDe("secretaria.demo", "SECRETARIA");
        mvc.perform(get("/api/practicas/expedientes").param("estado", "POR_ASIGNAR").with(secretaria))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/practicas/expedientes").param("estado", "APROBADO").with(secretaria))
                .andExpect(jsonPath("$[0].id").value(1));
        mvc.perform(get("/api/practicas/expedientes/1/observaciones").with(secretaria))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/practicas/expedientes/1/memorandum").with(secretaria))
                .andExpect(status().isOk());
        mvc.perform(get("/api/practicas/yo/expediente/memorandum").with(estudiante))
                .andExpect(status().isConflict());
        mvc.perform(post("/api/practicas/expedientes/1/entrega").with(presidente))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/practicas/expedientes/1/entrega").with(secretaria))
                .andExpect(jsonPath("$.estado").value("ENTREGADO"));
        mvc.perform(get("/api/practicas/yo/expediente/memorandum").with(estudiante))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF));
        mvc.perform(get("/api/practicas/yo/expediente").with(estudiante))
                .andExpect(jsonPath("$.estado").value("ENTREGADO"))
                .andExpect(jsonPath("$.resultado").value("OBSERVADO"));

        // T14: con el memorándum OBSERVADO entregado, el estudiante presenta el informe corregido;
        // vuelve al mismo docente y a la IA en un expediente nuevo que conserva el anterior.
        mvc.perform(multipart("/api/practicas/yo/expediente")
                        .file(pdf("informe", "informe-corregido.pdf"))
                        .file(pdf("declaracionJurada", "dj.pdf"))
                        .with(estudiante))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.estado").value("EN_REVISION"))
                .andExpect(jsonPath("$.docenteRevisor").value("docente.demo"))
                .andExpect(jsonPath("$.expedienteAnteriorId").value(1));
        assertThat(esperarBorrador(2L)).hasSize(12);
        mvc.perform(get("/api/practicas/docente/expedientes").with(docente))
                .andExpect(jsonPath("$[0].id").value(2))
                .andExpect(jsonPath("$[0].expedienteAnteriorId").value(1));
        mvc.perform(get("/api/practicas/expedientes/1/memorandum").with(docente))
                .andExpect(status().isOk());

        // Mientras se revisa la corrección no se presenta otra vez.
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
