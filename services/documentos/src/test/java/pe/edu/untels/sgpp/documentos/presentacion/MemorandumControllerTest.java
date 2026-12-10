package pe.edu.untels.sgpp.documentos.presentacion;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class MemorandumControllerTest {

    private static final String MEMORANDUM = """
            {"numero":"001-2026-CPPP-FIG-UNTELS","fecha":"2026-12-10","presidente":"Pedro Presidente",
             "docente":"Diana Docente","expediente":1,"estudiante":"Ana Estudiante","codigoEstudiante":"2223110001",
             "entidad":"Empresa Demo S.A.C.","resultado":"CONFORME","borrador":false,
             "filas":[{"numero":1,"seccion":"Estructura","observacion":"Cumple","estado":"CONFORME"}]}
            """;

    @Autowired
    MockMvc mvc;

    @MockitoBean
    JwtDecoder jwtDecoder;

    @Test
    void sinTokenResponde401() throws Exception {
        mvc.perform(post("/api/documentos/memorandums").contentType(MediaType.APPLICATION_JSON).content(MEMORANDUM))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void conTokenDevuelveElPdf() throws Exception {
        mvc.perform(post("/api/documentos/memorandums").with(jwt())
                        .contentType(MediaType.APPLICATION_JSON).content(MEMORANDUM))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF));
    }

    @Test
    void sinObservacionesResponde400() throws Exception {
        mvc.perform(post("/api/documentos/memorandums").with(jwt()).contentType(MediaType.APPLICATION_JSON)
                        .content(MEMORANDUM.replaceAll("\"filas\":\\[.*]", "\"filas\":[]")))
                .andExpect(status().isBadRequest());
    }
}
