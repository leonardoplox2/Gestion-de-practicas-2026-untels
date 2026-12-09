package pe.edu.untels.sgpp.practicas.infraestructura.documentos;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import pe.edu.untels.sgpp.practicas.dominio.GeneradorMemorandum;
import pe.edu.untels.sgpp.practicas.dominio.Memorandum;

/** Llama al servicio documentos (REST síncrono) con el mismo token del usuario que hizo la petición. */
@Component
class ClienteDocumentos implements GeneradorMemorandum {

    private final RestClient cliente;

    ClienteDocumentos(@Value("${sgpp.documentos-url}") String url) {
        this.cliente = RestClient.create(url);
    }

    @Override
    public byte[] pdf(Memorandum memorandum) {
        return cliente.post().uri("/api/documentos/memorandums")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenActual())
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_PDF)
                .body(memorandum)
                .retrieve()
                .body(byte[].class);
    }

    private static String tokenActual() {
        if (SecurityContextHolder.getContext().getAuthentication() instanceof JwtAuthenticationToken token) {
            return token.getToken().getTokenValue();
        }
        throw new IllegalStateException("No hay un usuario autenticado para llamar a documentos");
    }
}
