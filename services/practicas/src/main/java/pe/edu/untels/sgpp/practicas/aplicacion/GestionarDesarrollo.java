package pe.edu.untels.sgpp.practicas.aplicacion;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.untels.sgpp.practicas.dominio.Certificado;
import pe.edu.untels.sgpp.practicas.dominio.DocenteRepositorio;
import pe.edu.untels.sgpp.practicas.dominio.EstadoPractica;
import pe.edu.untels.sgpp.practicas.dominio.Formato;
import pe.edu.untels.sgpp.practicas.dominio.Formato.Dato;
import pe.edu.untels.sgpp.practicas.dominio.GeneradorDocumentos;
import pe.edu.untels.sgpp.practicas.dominio.Incidencia;
import pe.edu.untels.sgpp.practicas.dominio.Monitoreo;
import pe.edu.untels.sgpp.practicas.dominio.NoAutorizadoException;
import pe.edu.untels.sgpp.practicas.dominio.Notificador;
import pe.edu.untels.sgpp.practicas.dominio.Plaza;
import pe.edu.untels.sgpp.practicas.dominio.PlazaRepositorio;
import pe.edu.untels.sgpp.practicas.dominio.Practica;
import pe.edu.untels.sgpp.practicas.dominio.PracticaNoEncontradaException;
import pe.edu.untels.sgpp.practicas.dominio.PracticaRepositorio;
import pe.edu.untels.sgpp.practicas.dominio.RegistroHoras;
import pe.edu.untels.sgpp.practicas.dominio.ReglaNegocioException;
import pe.edu.untels.sgpp.practicas.dominio.Reunion;
import pe.edu.untels.sgpp.practicas.dominio.SeguimientoRepositorio;

/** CU-16 a CU-22: desarrollo y supervisión de la práctica. */
@Service
public class GestionarDesarrollo {

    private static final DateTimeFormatter DMY = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final PracticaRepositorio practicas;
    private final PlazaRepositorio plazas;
    private final SeguimientoRepositorio seguimiento;
    private final DocenteRepositorio docentes;
    private final Reglamento reglamento;
    private final GestionarFormalizacion formalizacion;
    private final GeneradorDocumentos documentos;
    private final Notificador notificador;
    private final Clock reloj;

    public GestionarDesarrollo(PracticaRepositorio practicas, PlazaRepositorio plazas, SeguimientoRepositorio seguimiento,
            DocenteRepositorio docentes, Reglamento reglamento, GestionarFormalizacion formalizacion,
            GeneradorDocumentos documentos, Notificador notificador, Clock reloj) {
        this.practicas = practicas;
        this.plazas = plazas;
        this.seguimiento = seguimiento;
        this.docentes = docentes;
        this.reglamento = reglamento;
        this.formalizacion = formalizacion;
        this.documentos = documentos;
        this.notificador = notificador;
        this.reloj = reloj;
    }

    /** Avance de horas con los límites vigentes (CU-17). */
    public record Avance(Practica practica, List<RegistroHoras> registros, int total, int horasMinimas, int horasMaxDia,
            int horasMaxSemana, boolean certificada) {
    }

    /** Lo que ve el supervisor, la entidad o el Director de una práctica en desarrollo. */
    public record Seguimiento(Avance avance, Plaza plaza, String supervisorNombre, List<Monitoreo> monitoreos,
            List<Incidencia> incidencias) {
    }

    public record IncidenciaVista(Incidencia incidencia, Practica practica) {
    }

    // ---- CU-16 y CU-17: el estudiante registra sus horas ----

    public Avance miAvance(String usuario) {
        return avance(practicaDe(usuario));
    }

    @Transactional
    public Avance registrarHoras(String usuario, LocalDate fecha, int horas, String actividad) {
        var practica = practicaDe(usuario);
        var p = reglamento.vigentes();
        var registro = RegistroHoras.registrar(practica, seguimiento.horas(practica.id()), fecha, horas, actividad,
                LocalDate.now(reloj), p.horasMaxDia(), p.horasMaxSemana());
        seguimiento.guardar(registro);
        int total = practica.horas() + horas;
        practica = practicas.guardar(practica.conHoras(total));
        if (practica.horas() >= p.horasMinimas() && total - horas < p.horasMinimas()) {
            plazas.buscar(practica.id()).ifPresent(pl -> notificador.notificar("ruc:" + pl.ruc(),
                    "Tu practicante cumplió las horas mínimas: ya puedes emitir su certificado F-05"));
        }
        return avance(practica);
    }

    // ---- CU-18: monitoreo del docente supervisor ----

    public List<Seguimiento> supervisados(String docente) {
        return plazas.listar().stream()
                .filter(pl -> docente.equals(pl.docenteSupervisor()))
                .map(pl -> seguimiento(practica(pl.practicaId())))
                .filter(s -> s.avance().practica().estado() == EstadoPractica.EN_CURSO
                        || s.avance().practica().estado() == EstadoPractica.CONCLUIDA)
                .toList();
    }

    public Seguimiento detalleParaSupervisor(String docente, Long practicaId) {
        exigirSupervisor(docente, practicaId);
        return seguimiento(practica(practicaId));
    }

    @Transactional
    public Seguimiento registrarMonitoreo(String docente, Long practicaId, LocalDate fecha, String modalidad, String observacion) {
        exigirSupervisor(docente, practicaId);
        var practica = practica(practicaId);
        practica.exigir(EstadoPractica.EN_CURSO);
        seguimiento.guardar(new Monitoreo(null, practicaId, fecha, modalidad, observacion, docente));
        notificador.notificar(practica.estudianteUsuario(), "Tu supervisor registró un monitoreo del " + DMY.format(fecha));
        return seguimiento(practica);
    }

    // ---- CU-19: reunión de supervisores ----

    public List<Reunion> reuniones() {
        return seguimiento.reuniones();
    }

    @Transactional
    public Reunion convocar(String usuario, LocalDateTime fechaHora, String lugar, String agenda) {
        if (fechaHora != null && fechaHora.isBefore(LocalDateTime.now(reloj))) {
            throw new ReglaNegocioException("La reunión debe ser en una fecha futura");
        }
        var reunion = seguimiento.guardar(new Reunion(null, fechaHora, lugar, agenda, usuario));
        docentes.listar().forEach(d -> notificador.notificar(d.usuario(), "Reunión de supervisores el "
                + DMY.format(fechaHora) + " en " + reunion.lugar() + ": " + reunion.agenda()));
        return reunion;
    }

    // ---- CU-20 y CU-21: incidencias y sanciones ----

    @Transactional
    public Incidencia reportarComoSupervisor(String docente, Long practicaId, Incidencia.Tipo tipo, String descripcion) {
        exigirSupervisor(docente, practicaId);
        return reportar(docente, practicaId, tipo, descripcion);
    }

    @Transactional
    public Incidencia reportarComoEntidad(String usuarioEntidad, Long practicaId, Incidencia.Tipo tipo, String descripcion) {
        formalizacion.exigirEntidadDe(usuarioEntidad, practicaId);
        return reportar(usuarioEntidad, practicaId, tipo, descripcion);
    }

    public List<IncidenciaVista> incidencias() {
        return seguimiento.incidencias().stream()
                .map(i -> new IncidenciaVista(i, practica(i.practicaId())))
                .toList();
    }

    @Transactional
    public IncidenciaVista resolver(Long incidenciaId, boolean sancionar, String resolucion) {
        var incidencia = seguimiento.incidencia(incidenciaId)
                .orElseThrow(() -> new ReglaNegocioException("No existe la incidencia " + incidenciaId));
        var resuelta = seguimiento.guardar(incidencia.resolver(sancionar, resolucion));
        var practica = practica(incidencia.practicaId());
        if (sancionar) {
            practica = practicas.guardar(practica.anular());
            notificador.notificar(practica.estudianteUsuario(), "Tu práctica fue anulada por sanción: " + resuelta.resolucion());
        }
        return new IncidenciaVista(resuelta, practica);
    }

    // ---- CU-22: certificado F-05 de la entidad ----

    public Seguimiento detalleParaEntidad(String usuarioEntidad, Long practicaId) {
        formalizacion.exigirEntidadDe(usuarioEntidad, practicaId);
        return seguimiento(practica(practicaId));
    }

    @Transactional
    public Seguimiento emitirCertificado(String usuarioEntidad, Long practicaId, String desempeno) {
        formalizacion.exigirEntidadDe(usuarioEntidad, practicaId);
        var practica = practica(practicaId);
        var plaza = plazas.buscar(practicaId).orElseThrow();
        seguimiento.guardar(Certificado.emitir(practica, LocalDate.now(reloj), desempeno, plaza.jefeInmediato(),
                reglamento.vigentes().horasMinimas()));
        practica = practicas.guardar(practica.concluir());
        notificador.notificar(practica.estudianteUsuario(), "La entidad emitió tu certificado F-05. Ya puedes presentar tu informe final.");
        if (plaza.docenteSupervisor() != null) {
            notificador.notificar(plaza.docenteSupervisor(), practica.estudianteNombre() + " concluyó su práctica");
        }
        return seguimiento(practica);
    }

    public byte[] certificadoPdf(Long practicaId) {
        var certificado = seguimiento.certificado(practicaId)
                .orElseThrow(() -> new ReglaNegocioException("La entidad aún no emite el certificado"));
        var practica = practica(practicaId);
        var plaza = plazas.buscar(practicaId).orElseThrow();
        return documentos.pdf(new Formato("F-05", "CERTIFICADO DE PRÁCTICAS PREPROFESIONALES", null, certificado.fecha(), null,
                List.of(plaza.razonSocial() + ", con RUC " + plaza.ruc() + ", certifica que " + practica.estudianteNombre()
                                + ", estudiante de la Universidad Nacional Tecnológica de Lima Sur con código "
                                + practica.codigoEstudiante() + ", realizó sus prácticas preprofesionales en el área de "
                                + plaza.area() + " del " + DMY.format(plaza.fechaInicio()) + " al " + DMY.format(plaza.fechaFin())
                                + ", con un total de " + certificado.horas() + " horas.",
                        "Se expide el presente certificado a solicitud del interesado para los fines que estime conveniente."),
                List.of(new Dato("Horas acumuladas", certificado.horas() + " h"),
                        new Dato("Desempeño", certificado.desempeno())),
                certificado.firmante(), "Jefe inmediato · " + plaza.razonSocial()));
    }

    public byte[] miCertificadoPdf(String usuario) {
        return certificadoPdf(practicaDe(usuario).id());
    }

    // ---- apoyo ----

    private Incidencia reportar(String usuario, Long practicaId, Incidencia.Tipo tipo, String descripcion) {
        var practica = practica(practicaId);
        practica.exigir(EstadoPractica.FORMALIZADA, EstadoPractica.EN_CURSO);
        var incidencia = seguimiento.guardar(Incidencia.reportar(practicaId, tipo, descripcion, usuario, LocalDate.now(reloj)));
        notificador.notificar("rol:DIRECTOR", (tipo == Incidencia.Tipo.ABANDONO ? "Abandono" : "Incidencia")
                + " reportada en la práctica de " + practica.estudianteNombre());
        return incidencia;
    }

    private void exigirSupervisor(String docente, Long practicaId) {
        var plaza = plazas.buscar(practicaId).orElseThrow(() -> new PracticaNoEncontradaException(practicaId));
        if (!docente.equals(plaza.docenteSupervisor())) {
            throw new NoAutorizadoException("No eres el docente supervisor de esta práctica");
        }
    }

    private Seguimiento seguimiento(Practica practica) {
        var plaza = plazas.buscar(practica.id()).orElse(null);
        String supervisor = plaza == null || plaza.docenteSupervisor() == null ? null
                : docentes.buscar(plaza.docenteSupervisor()).map(d -> d.nombre()).orElse(null);
        var incidencias = seguimiento.incidencias().stream().filter(i -> i.practicaId().equals(practica.id())).toList();
        return new Seguimiento(avance(practica), plaza, supervisor, seguimiento.monitoreos(practica.id()), incidencias);
    }

    private Avance avance(Practica practica) {
        var p = reglamento.vigentes();
        var registros = seguimiento.horas(practica.id()).stream()
                .sorted(Comparator.comparing(RegistroHoras::fecha).reversed()).toList();
        return new Avance(practica, registros, practica.horas(), p.horasMinimas(), p.horasMaxDia(), p.horasMaxSemana(),
                seguimiento.certificado(practica.id()).isPresent());
    }

    private Practica practicaDe(String usuario) {
        return practicas.buscarPorEstudiante(usuario).orElseThrow(() -> new PracticaNoEncontradaException(usuario));
    }

    private Practica practica(Long id) {
        return practicas.buscarPorId(id).orElseThrow(() -> new PracticaNoEncontradaException(id));
    }
}
