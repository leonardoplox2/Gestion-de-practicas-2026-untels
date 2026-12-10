package pe.edu.untels.sgpp.documentos.infraestructura.pdf;

import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;
import pe.edu.untels.sgpp.documentos.dominio.Formato;
import pe.edu.untels.sgpp.documentos.dominio.GeneradorPdf;
import pe.edu.untels.sgpp.documentos.dominio.Memorandum;

/** Rellena las plantillas XHTML (memorándum y formatos) y las convierte en PDF con OpenHTMLtoPDF. */
@Component
class GeneradorPdfOpenHtml implements GeneradorPdf {

    private static final DateTimeFormatter FECHA =
            DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy", Locale.forLanguageTag("es-PE"));

    private final String plantilla = leer("plantillas/memorandum.html");
    private final String plantillaFormato = leer("plantillas/formato.html");
    private final String logo = "data:image/png;base64,"
            + Base64.getEncoder().encodeToString(leerBytes("plantillas/escudo-untels.png"));

    @Override
    public byte[] memorandum(Memorandum m) {
        String filas = m.filas().stream()
                .map(f -> "<tr><td class=\"n\">%d</td><td class=\"seccion\">%s</td><td>%s</td><td class=\"estado %s\">%s</td></tr>"
                        .formatted(f.numero(), x(f.seccion()), x(f.observacion()), x(f.estado()), legible(f.estado())))
                .collect(Collectors.joining("\n"));
        Map<String, String> valores = Map.ofEntries(
                Map.entry("numero", x(m.numero())),
                Map.entry("fecha", FECHA.format(m.fecha())),
                Map.entry("presidente", x(m.presidente())),
                Map.entry("docente", x(m.docente())),
                Map.entry("expediente", String.valueOf(m.expediente())),
                Map.entry("estudiante", x(m.estudiante())),
                Map.entry("codigo", x(m.codigoEstudiante())),
                Map.entry("entidad", x(m.entidad())),
                Map.entry("resultado", x(m.resultado())),
                Map.entry("marca_borrador", m.borrador() ? "<span class=\"borrador\">VISTA PREVIA · BORRADOR</span>" : ""),
                Map.entry("logo", logo),
                Map.entry("filas", filas));
        return aPdf(rellenar(plantilla, valores));
    }

    @Override
    public byte[] formato(Formato f) {
        String parrafos = f.parrafos().stream().map(p -> "<p>" + x(p) + "</p>").collect(Collectors.joining("\n"));
        String datos = f.datos().isEmpty() ? "" : f.datos().stream()
                .map(d -> "<tr><td class=\"etiqueta\">" + x(d.etiqueta()) + "</td><td>" + x(d.valor()) + "</td></tr>")
                .collect(Collectors.joining("\n", "<table class=\"datos\">", "</table>"));
        Map<String, String> valores = Map.of(
                "codigo", x(f.codigo()),
                "titulo", x(f.titulo()),
                "numero", f.numero() == null ? "" : "N.° " + x(f.numero()),
                "fecha", FECHA.format(f.fecha()),
                "destinatario", f.destinatario() == null ? "" : "<div class=\"destinatario\">" + x(f.destinatario()) + "</div>",
                "parrafos", parrafos,
                "datos", datos,
                "firmante", x(f.firmante()),
                "cargo", x(f.cargo()),
                "logo", logo);
        return aPdf(rellenar(plantillaFormato, valores));
    }

    private static String rellenar(String plantilla, Map<String, String> valores) {
        String html = plantilla;
        for (var valor : valores.entrySet()) {
            html = html.replace("{{" + valor.getKey() + "}}", valor.getValue());
        }
        return html;
    }

    private static byte[] aPdf(String html) {
        try (var salida = new ByteArrayOutputStream()) {
            new PdfRendererBuilder().useFastMode().withHtmlContent(html, null).toStream(salida).run();
            return salida.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo generar el PDF", e);
        }
    }

    private static String legible(String estado) {
        return "CONFORME".equals(estado) ? "Conforme" : "Observado";
    }

    /** Escapa el texto para XHTML: las observaciones las escribe el docente o la IA. */
    private static String x(String texto) {
        return texto == null ? "" : texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }

    private static String leer(String recurso) {
        return new String(leerBytes(recurso), StandardCharsets.UTF_8);
    }

    private static byte[] leerBytes(String recurso) {
        try (InputStream in = GeneradorPdfOpenHtml.class.getClassLoader().getResourceAsStream(recurso)) {
            if (in == null) {
                throw new IllegalStateException("Falta el recurso " + recurso);
            }
            return in.readAllBytes();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
