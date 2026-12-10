package pe.edu.untels.sgpp.practicas.aplicacion;

import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.untels.sgpp.practicas.dominio.Ampliacion;
import pe.edu.untels.sgpp.practicas.dominio.Cierre;
import pe.edu.untels.sgpp.practicas.dominio.CierreRepositorio;
import pe.edu.untels.sgpp.practicas.dominio.EstadoExpediente;
import pe.edu.untels.sgpp.practicas.dominio.EstadoObservacion;
import pe.edu.untels.sgpp.practicas.dominio.EstadoPractica;
import pe.edu.untels.sgpp.practicas.dominio.Expediente;
import pe.edu.untels.sgpp.practicas.dominio.ExpedienteRepositorio;
import pe.edu.untels.sgpp.practicas.dominio.Formato;
import pe.edu.untels.sgpp.practicas.dominio.Formato.Dato;
import pe.edu.untels.sgpp.practicas.dominio.GeneradorDocumentos;
import pe.edu.untels.sgpp.practicas.dominio.Notificador;
import pe.edu.untels.sgpp.practicas.dominio.Practica;
import pe.edu.untels.sgpp.practicas.dominio.PracticaNoEncontradaException;
import pe.edu.untels.sgpp.practicas.dominio.PracticaRepositorio;
import pe.edu.untels.sgpp.practicas.dominio.ReglaNegocioException;

/** CU-25, CU-28 a CU-31: plazo del informe, ampliación, dictamen, constancia y vencimiento. */
@Service
public class GestionarCierre {

    private static final Logger LOG = LoggerFactory.getLogger(GestionarCierre.class);
    private static final DateTimeFormatter DMY = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final PracticaRepositorio practicas;
    private final ExpedienteRepositorio expedientes;
    private final CierreRepositorio cierres;
    private final Reglamento reglamento;
    private final GeneradorDocumentos documentos;
    private final Notificador notificador;
    private final DatosComision autoridades;
    private final Clock reloj;

    public GestionarCierre(PracticaRepositorio practicas, ExpedienteRepositorio expedientes, CierreRepositorio cierres,
            Reglamento reglamento, GeneradorDocumentos documentos, Notificador notificador, DatosComision autoridades,
            Clock reloj) {
        this.practicas = practicas;
        this.expedientes = expedientes;
        this.cierres = cierres;
        this.reglamento = reglamento;
        this.documentos = documentos;
        this.notificador = notificador;
        this.autoridades = autoridades;
        this.reloj = reloj;
    }

    /** Lo que ve el estudiante de su cierre. */
    public record VistaCierre(Practica practica, LocalDate fechaLimite, Ampliacion ampliacion, boolean presentoInforme,
            Long expedienteId, EstadoExpediente estadoExpediente, EstadoObservacion resultado, Cierre cierre) {
    }

    public record VistaAmpliacion(Practica practica, Ampliacion ampliacion, LocalDate limiteOrdinario) {
    }

    // ---- plazo del informe (Art. 29 y 30) ----

    /** Fecha límite del informe: fin + plazo; con la ampliación aprobada, más los días de ampliación. */
    public LocalDate fechaLimite(Practica practica) {
        var p = reglamento.vigentes();
        var limite = practica.fechaFin().plusDays(p.plazoInformeDias());
        return cierres.ampliacion(practica.id()).filter(Ampliacion::aprobada).isPresent()
                ? limite.plusDays(p.ampliacionDias()) : limite;
    }

    /** Días de plazo vigentes para CU-23 (con la ampliación si fue aprobada). */
    public int plazoDias(Practica practica) {
        var p = reglamento.vigentes();
        return p.plazoInformeDias()
                + (cierres.ampliacion(practica.id()).filter(Ampliacion::aprobada).isPresent() ? p.ampliacionDias() : 0);
    }

    public VistaCierre miCierre(String usuario) {
        return vista(practicaDe(usuario));
    }

    // ---- CU-25 y CU-28 ----

    @Transactional
    public VistaCierre solicitarAmpliacion(String usuario, String motivo) {
        var practica = practicaDe(usuario);
        var hoy = LocalDate.now(reloj);
        var ordinario = practica.fechaFin().plusDays(reglamento.vigentes().plazoInformeDias());
        cierres.guardar(Ampliacion.solicitar(practica, expedientes.buscarUltimoPorPractica(practica.id()).isPresent(),
                cierres.ampliacion(practica.id()).isPresent(), ordinario, hoy, motivo));
        notificador.notificar("rol:DIRECTOR", practica.estudianteNombre() + " solicitó ampliación del plazo del informe final");
        return vista(practica);
    }

    public List<VistaAmpliacion> ampliaciones() {
        int plazo = reglamento.vigentes().plazoInformeDias();
        return cierres.ampliaciones().stream()
                .map(a -> {
                    var practica = practica(a.practicaId());
                    return new VistaAmpliacion(practica, a, practica.fechaFin().plusDays(plazo));
                })
                .toList();
    }

    @Transactional
    public VistaAmpliacion resolverAmpliacion(Long practicaId, boolean aprobar, String resolucion) {
        var practica = practica(practicaId);
        var ampliacion = cierres.ampliacion(practicaId)
                .orElseThrow(() -> new ReglaNegocioException("La práctica no tiene ampliación solicitada"))
                .resolver(aprobar, resolucion, LocalDate.now(reloj));
        cierres.guardar(ampliacion);
        notificador.notificar(practica.estudianteUsuario(), aprobar
                ? "Se aprobó tu ampliación: el nuevo plazo del informe vence el " + DMY.format(fechaLimite(practica))
                : "Se rechazó tu ampliación: " + ampliacion.resolucion());
        return new VistaAmpliacion(practica, ampliacion, practica.fechaFin().plusDays(reglamento.vigentes().plazoInformeDias()));
    }

    // ---- CU-29 y CU-30 ----

    /** Prácticas con informe conforme y entregado, con o sin dictamen y constancia. */
    public List<VistaCierre> porCerrar() {
        return practicas.listarPorEstados(List.of(EstadoPractica.CONCLUIDA, EstadoPractica.CON_CONSTANCIA)).stream()
                .map(this::vista)
                .filter(v -> v.estadoExpediente() == EstadoExpediente.ENTREGADO && v.resultado() == EstadoObservacion.CONFORME)
                .toList();
    }

    @Transactional
    public VistaCierre emitirDictamen(Long practicaId) {
        var practica = practica(practicaId);
        if (cierres.cierre(practicaId).isPresent()) {
            throw new ReglaNegocioException("El dictamen ya fue emitido");
        }
        var cierre = Cierre.dictaminar(expedientes.buscarUltimoPorPractica(practicaId).orElse(null), LocalDate.now(reloj));
        cierres.guardar(cierre);
        notificador.notificar("rol:DIRECTOR", "Dictamen conforme de " + practica.estudianteNombre() + ": emitir la constancia de PPP");
        return vista(practica);
    }

    @Transactional
    public VistaCierre emitirConstancia(Long practicaId) {
        var practica = practica(practicaId);
        var cierre = cierres.cierre(practicaId)
                .orElseThrow(() -> new ReglaNegocioException("Primero el Presidente de la Comisión emite el dictamen"));
        cierres.guardar(cierre.emitirConstancia(LocalDate.now(reloj)));
        practica = practicas.guardar(practica.emitirConstancia());
        notificador.notificar(practica.estudianteUsuario(), "Tu constancia de prácticas preprofesionales está lista");
        return vista(practica);
    }

    public byte[] dictamenPdf(Long practicaId) {
        var practica = practica(practicaId);
        var cierre = cierres.cierre(practicaId).orElseThrow(() -> new ReglaNegocioException("No hay dictamen emitido"));
        return documentos.pdf(new Formato("Art. 10", "DICTAMEN DEL INFORME FINAL DE PRÁCTICAS", cierre.numeroDictamen(),
                cierre.fechaDictamen(), "Señor Director de la Escuela Profesional de Ingeniería de Sistemas",
                List.of("La Comisión de Prácticas Preprofesionales, luego de la revisión del informe final presentado por el "
                                + "estudiante " + practica.estudianteNombre() + " (código " + practica.codigoEstudiante()
                                + "), dictamina que el informe es CONFORME.",
                        "Se eleva el presente dictamen para la emisión de la constancia de prácticas preprofesionales."),
                List.of(new Dato("Entidad", practica.entidad()),
                        new Dato("Periodo", DMY.format(practica.fechaInicio()) + " al " + DMY.format(practica.fechaFin())),
                        new Dato("Horas", practica.horas() + " h"),
                        new Dato("Expediente", "N.° " + cierre.expedienteId())),
                autoridades.presidente(), "Presidente de la Comisión de Prácticas Preprofesionales"));
    }

    public byte[] constanciaPdf(Long practicaId) {
        var practica = practica(practicaId);
        var cierre = cierres.cierre(practicaId).filter(c -> c.numeroConstancia() != null)
                .orElseThrow(() -> new ReglaNegocioException("La constancia aún no ha sido emitida"));
        return documentos.pdf(new Formato("Art. 32", "CONSTANCIA DE PRÁCTICAS PREPROFESIONALES", cierre.numeroConstancia(),
                cierre.fechaConstancia(), null,
                List.of("El Director de la Escuela Profesional de Ingeniería de Sistemas de la Universidad Nacional "
                                + "Tecnológica de Lima Sur hace constar que " + practica.estudianteNombre() + ", con código "
                                + practica.codigoEstudiante() + ", ha cumplido satisfactoriamente sus prácticas "
                                + "preprofesionales, requisito para optar el grado académico de Bachiller.",
                        "Se expide la presente constancia de acuerdo con el dictamen N.° " + cierre.numeroDictamen()
                                + " de la Comisión de Prácticas Preprofesionales."),
                List.of(new Dato("Entidad", practica.entidad()),
                        new Dato("Periodo", DMY.format(practica.fechaInicio()) + " al " + DMY.format(practica.fechaFin())),
                        new Dato("Horas", practica.horas() + " h")),
                autoridades.director(), "Director de la Escuela Profesional de Ingeniería de Sistemas"));
    }

    public byte[] miConstanciaPdf(String usuario) {
        return constanciaPdf(practicaDe(usuario).id());
    }

    // ---- CU-31 ----

    /** El temporizador marca sin validez las prácticas concluidas cuyo plazo venció sin informe. */
    @Transactional
    public int invalidarVencidas() {
        var hoy = LocalDate.now(reloj);
        int invalidadas = 0;
        for (var practica : practicas.listarPorEstados(List.of(EstadoPractica.CONCLUIDA))) {
            if (practica.fechaFin() == null || expedientes.buscarUltimoPorPractica(practica.id()).isPresent()) {
                continue;
            }
            if (cierres.ampliacion(practica.id()).filter(a -> a.estado() == Ampliacion.Estado.PENDIENTE).isPresent()) {
                continue;
            }
            if (hoy.isAfter(fechaLimite(practica))) {
                practicas.guardar(practica.invalidar());
                notificador.notificar(practica.estudianteUsuario(), "Tu práctica quedó sin validez: venció el plazo del informe final (Art. 30)");
                notificador.notificar("rol:DIRECTOR", "Práctica de " + practica.estudianteNombre() + " sin validez por vencimiento");
                invalidadas++;
            }
        }
        if (invalidadas > 0) {
            LOG.info("CU-31: {} prácticas quedaron sin validez", invalidadas);
        }
        return invalidadas;
    }

    private VistaCierre vista(Practica practica) {
        Expediente ultimo = expedientes.buscarUltimoPorPractica(practica.id()).orElse(null);
        return new VistaCierre(practica, practica.fechaFin() == null ? null : fechaLimite(practica),
                cierres.ampliacion(practica.id()).orElse(null), ultimo != null,
                ultimo == null ? null : ultimo.id(), ultimo == null ? null : ultimo.estado(),
                ultimo == null ? null : ultimo.resultado(), cierres.cierre(practica.id()).orElse(null));
    }

    private Practica practicaDe(String usuario) {
        return practicas.buscarPorEstudiante(usuario).orElseThrow(() -> new PracticaNoEncontradaException(usuario));
    }

    private Practica practica(Long id) {
        return practicas.buscarPorId(id).orElseThrow(() -> new PracticaNoEncontradaException(id));
    }
}
