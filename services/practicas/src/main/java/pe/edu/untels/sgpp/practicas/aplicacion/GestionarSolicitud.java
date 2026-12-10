package pe.edu.untels.sgpp.practicas.aplicacion;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.untels.sgpp.practicas.dominio.DatosAcademicos;
import pe.edu.untels.sgpp.practicas.dominio.EstadoPractica;
import pe.edu.untels.sgpp.practicas.dominio.Formato;
import pe.edu.untels.sgpp.practicas.dominio.GeneradorDocumentos;
import pe.edu.untels.sgpp.practicas.dominio.Notificador;
import pe.edu.untels.sgpp.practicas.dominio.Practica;
import pe.edu.untels.sgpp.practicas.dominio.PracticaNoEncontradaException;
import pe.edu.untels.sgpp.practicas.dominio.PracticaRepositorio;
import pe.edu.untels.sgpp.practicas.dominio.ReglaNegocioException;
import pe.edu.untels.sgpp.practicas.dominio.SistemaAcademico;
import pe.edu.untels.sgpp.practicas.dominio.Solicitud;
import pe.edu.untels.sgpp.practicas.dominio.SolicitudRepositorio;

/** CU-01 a CU-07: solicitud y carta de presentación. */
@Service
public class GestionarSolicitud {

    private static final Logger LOG = LoggerFactory.getLogger(GestionarSolicitud.class);

    private final PracticaRepositorio practicas;
    private final SolicitudRepositorio solicitudes;
    private final SistemaAcademico sistemaAcademico;
    private final Reglamento reglamento;
    private final GeneradorDocumentos documentos;
    private final Notificador notificador;
    private final DatosComision autoridades;
    private final Clock reloj;

    public GestionarSolicitud(PracticaRepositorio practicas, SolicitudRepositorio solicitudes,
            SistemaAcademico sistemaAcademico, Reglamento reglamento, GeneradorDocumentos documentos,
            Notificador notificador, DatosComision autoridades, Clock reloj) {
        this.practicas = practicas;
        this.solicitudes = solicitudes;
        this.sistemaAcademico = sistemaAcademico;
        this.reglamento = reglamento;
        this.documentos = documentos;
        this.notificador = notificador;
        this.autoridades = autoridades;
        this.reloj = reloj;
    }

    /** Lo que ve el estudiante y el Director de una solicitud. */
    public record VistaSolicitud(Practica practica, Solicitud solicitud, boolean vencida) {
    }

    /** CU-03: requisitos que el estudiante ve antes de solicitar. */
    public record Requisitos(DatosAcademicos datos, int ciclosMinimos, int creditosMinimos, boolean cumple) {
    }

    public Requisitos requisitos(String usuario) {
        var p = reglamento.vigentes();
        var datos = datosAcademicos(usuario);
        return new Requisitos(datos, p.ciclosMinimos(), p.creditosMinimos(),
                datos.cumpleRequisitos(p.ciclosMinimos(), p.creditosMinimos()));
    }

    /** CU-01 «include» CU-03. */
    @Transactional
    public VistaSolicitud solicitar(String usuario, String entidadPropuesta) {
        if (practicas.buscarPorEstudiante(usuario).isPresent()) {
            throw new ReglaNegocioException("Ya tienes una práctica registrada");
        }
        var datos = verificarRequisitos(usuario);
        var practica = practicas.guardar(Practica.solicitar(datos, texto(entidadPropuesta)));
        var solicitud = solicitudes.guardar(Solicitud.nueva(practica.id(), datos, ahora()));
        notificador.notificar("rol:DIRECTOR", "Nueva solicitud de carta de presentación de " + datos.nombre());
        return vista(practica, solicitud);
    }

    public VistaSolicitud miSolicitud(String usuario) {
        var practica = practicas.buscarPorEstudiante(usuario)
                .orElseThrow(() -> new PracticaNoEncontradaException(usuario));
        return vista(practica, solicitudDe(practica.id()));
    }

    /** CU-02. */
    @Transactional
    public VistaSolicitud subsanar(String usuario, String entidadPropuesta) {
        var practica = practicas.buscarPorEstudiante(usuario)
                .orElseThrow(() -> new PracticaNoEncontradaException(usuario));
        var guardada = practicas.guardar(practica.subsanarSolicitud(texto(entidadPropuesta)));
        var solicitud = solicitudes.guardar(solicitudDe(practica.id()).subsanar(ahora()));
        notificador.notificar("rol:DIRECTOR", practica.estudianteNombre() + " subsanó su solicitud de carta");
        return vista(guardada, solicitud);
    }

    /** CU-04: bandeja del Director: primero las pendientes de carta, de la más antigua a la más reciente. */
    public List<VistaSolicitud> bandeja() {
        Map<Long, Solicitud> porPractica = solicitudes.listar().stream()
                .collect(Collectors.toMap(Solicitud::practicaId, Function.identity()));
        return practicas.listar().stream()
                .filter(p -> porPractica.containsKey(p.id()))
                .map(p -> vista(p, porPractica.get(p.id())))
                .sorted(Comparator.comparing((VistaSolicitud v) -> v.solicitud().numeroCarta() != null)
                        .thenComparing(v -> v.solicitud().fechaSolicitud()))
                .toList();
    }

    /** CU-05 (extiende CU-04). */
    @Transactional
    public VistaSolicitud observar(Long practicaId, String motivo) {
        var practica = practica(practicaId);
        var solicitud = solicitudes.guardar(solicitudDe(practicaId).observar(motivo));
        var guardada = practicas.guardar(practica.observarSolicitud());
        notificador.notificar(practica.estudianteUsuario(), "Tu solicitud de carta fue observada: " + solicitud.observacion());
        return vista(guardada, solicitud);
    }

    /** CU-04 aprueba «include» CU-03 y CU-06 emite la carta F-01. */
    @Transactional
    public VistaSolicitud aprobar(Long practicaId) {
        var practica = practica(practicaId);
        verificarRequisitos(practica.estudianteUsuario());
        var hoy = LocalDate.now(reloj);
        var numero = "%03d-%d-EPIS-FIG-UNTELS".formatted(practicaId, hoy.getYear());
        var guardada = practicas.guardar(practica.emitirCarta());
        var solicitud = solicitudes.guardar(solicitudDe(practicaId).emitirCarta(numero, hoy));
        notificador.notificar(practica.estudianteUsuario(), "Tu carta de presentación N.° " + numero + " está lista");
        return vista(guardada, solicitud);
    }

    /** CU-06 «include» CU-13: PDF de la carta F-01. */
    public byte[] cartaPdf(String usuario) {
        var practica = practicas.buscarPorEstudiante(usuario)
                .orElseThrow(() -> new PracticaNoEncontradaException(usuario));
        var solicitud = solicitudDe(practica.id());
        if (solicitud.numeroCarta() == null) {
            throw new ReglaNegocioException("La carta de presentación aún no ha sido emitida");
        }
        var entidad = practica.entidad() == null ? "Señores de la entidad" : "Señores de " + practica.entidad();
        return documentos.pdf(new Formato("F-01", "CARTA DE PRESENTACIÓN", solicitud.numeroCarta(),
                solicitud.fechaCarta(), entidad,
                List.of("Tengo el agrado de dirigirme a ustedes para presentar al estudiante "
                                + practica.estudianteNombre() + ", con código " + practica.codigoEstudiante()
                                + ", de la Escuela Profesional de Ingeniería de Sistemas, quien desea realizar sus "
                                + "prácticas preprofesionales en su prestigiosa institución.",
                        "El estudiante cumple los requisitos del Art. 18 del Reglamento de Prácticas "
                                + "Preprofesionales (RCO N.° 001-2020-UNTELS). Agradeceré se sirvan brindarle las "
                                + "facilidades del caso.",
                        "Sin otro particular, me despido de ustedes."),
                List.of(new Formato.Dato("Ciclos aprobados", String.valueOf(solicitud.ciclosAprobados())),
                        new Formato.Dato("Créditos aprobados", String.valueOf(solicitud.creditos()))),
                autoridades.director(), "Director de la Escuela Profesional de Ingeniería de Sistemas"));
    }

    /** CU-07: el temporizador avisa al Director de las solicitudes con más de 48 h sin carta. */
    @Transactional
    public int alertarVencidas() {
        int plazo = reglamento.vigentes().plazoCartaHoras();
        var ahora = ahora();
        int avisadas = 0;
        for (var v : bandeja()) {
            var s = v.solicitud();
            if (v.practica().estado() == EstadoPractica.SOLICITADA && !s.alertaEnviada() && s.vencida(ahora, plazo)) {
                solicitudes.guardar(s.conAlerta());
                notificador.notificar("rol:DIRECTOR", "Vence el plazo de " + plazo + " h para la carta de "
                        + v.practica().estudianteNombre());
                avisadas++;
            }
        }
        if (avisadas > 0) {
            LOG.info("CU-07: {} solicitudes superaron el plazo de {} h", avisadas, plazo);
        }
        return avisadas;
    }

    private DatosAcademicos verificarRequisitos(String usuario) {
        var p = reglamento.vigentes();
        var datos = datosAcademicos(usuario);
        if (!datos.cumpleRequisitos(p.ciclosMinimos(), p.creditosMinimos())) {
            throw new ReglaNegocioException("No cumples el Art. 18 b: se pide " + p.ciclosMinimos()
                    + " ciclos aprobados o " + p.creditosMinimos() + " créditos, y tienes "
                    + datos.ciclosAprobados() + " ciclos y " + datos.creditos() + " créditos");
        }
        return datos;
    }

    private DatosAcademicos datosAcademicos(String usuario) {
        return sistemaAcademico.buscar(usuario)
                .orElseThrow(() -> new ReglaNegocioException("No figuras en el sistema académico"));
    }

    private VistaSolicitud vista(Practica practica, Solicitud solicitud) {
        boolean vencida = practica.estado() == EstadoPractica.SOLICITADA
                && solicitud.vencida(ahora(), reglamento.vigentes().plazoCartaHoras());
        return new VistaSolicitud(practica, solicitud, vencida);
    }

    private Practica practica(Long id) {
        return practicas.buscarPorId(id).orElseThrow(() -> new PracticaNoEncontradaException(id));
    }

    private Solicitud solicitudDe(Long practicaId) {
        return solicitudes.buscar(practicaId)
                .orElseThrow(() -> new ReglaNegocioException("La práctica no tiene solicitud de carta"));
    }

    private LocalDateTime ahora() {
        return LocalDateTime.now(reloj);
    }

    private static String texto(String entidad) {
        return entidad == null || entidad.isBlank() ? null : entidad.strip();
    }
}
