package pe.edu.untels.sgpp.practicas.aplicacion;

import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.untels.sgpp.practicas.dominio.DocenteRepositorio;
import pe.edu.untels.sgpp.practicas.dominio.EstadoPractica;
import pe.edu.untels.sgpp.practicas.dominio.Formato;
import pe.edu.untels.sgpp.practicas.dominio.Formato.Dato;
import pe.edu.untels.sgpp.practicas.dominio.GeneradorDocumentos;
import pe.edu.untels.sgpp.practicas.dominio.NoAutorizadoException;
import pe.edu.untels.sgpp.practicas.dominio.Notificador;
import pe.edu.untels.sgpp.practicas.dominio.Plaza;
import pe.edu.untels.sgpp.practicas.dominio.Plaza.TipoFormalizacion;
import pe.edu.untels.sgpp.practicas.dominio.PlazaRepositorio;
import pe.edu.untels.sgpp.practicas.dominio.Practica;
import pe.edu.untels.sgpp.practicas.dominio.PracticaNoEncontradaException;
import pe.edu.untels.sgpp.practicas.dominio.PracticaRepositorio;
import pe.edu.untels.sgpp.practicas.dominio.ReglaNegocioException;
import pe.edu.untels.sgpp.practicas.dominio.SistemaAcademico;

/** CU-08 a CU-12, CU-14 y CU-15: plaza, verificación de la entidad y formalización. */
@Service
public class GestionarFormalizacion {

    private static final DateTimeFormatter DMY = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final PracticaRepositorio practicas;
    private final PlazaRepositorio plazas;
    private final SistemaAcademico sistemaAcademico;
    private final DocenteRepositorio docentes;
    private final Reglamento reglamento;
    private final GeneradorDocumentos documentos;
    private final Notificador notificador;
    private final DatosComision autoridades;
    private final Clock reloj;

    public GestionarFormalizacion(PracticaRepositorio practicas, PlazaRepositorio plazas,
            SistemaAcademico sistemaAcademico, DocenteRepositorio docentes, Reglamento reglamento,
            GeneradorDocumentos documentos, Notificador notificador, DatosComision autoridades, Clock reloj) {
        this.practicas = practicas;
        this.plazas = plazas;
        this.sistemaAcademico = sistemaAcademico;
        this.docentes = docentes;
        this.reglamento = reglamento;
        this.documentos = documentos;
        this.notificador = notificador;
        this.autoridades = autoridades;
        this.reloj = reloj;
    }

    public record VistaPlaza(Practica practica, Plaza plaza, String supervisorNombre) {
    }

    public record DatosPlaza(String ruc, String razonSocial, String direccion, String area, String jefeInmediato,
            LocalDate fechaInicio, LocalDate fechaFin, boolean trabajoActual) {
    }

    /**
     * CU-08 con carta emitida; CU-10 (Art. 28) también sin carta, porque el estudiante ya trabaja:
     * se verifica el Art. 18 b y la práctica nace en postulación.
     */
    @Transactional
    public VistaPlaza registrarPlaza(String usuario, DatosPlaza d) {
        var p = reglamento.vigentes();
        var practica = practicas.buscarPorEstudiante(usuario).orElseGet(() -> {
            if (!d.trabajoActual()) {
                throw new ReglaNegocioException("Primero solicita tu carta de presentación");
            }
            var alumno = sistemaAcademico.buscar(usuario)
                    .orElseThrow(() -> new ReglaNegocioException("No figuras en el sistema académico"));
            if (!alumno.cumpleRequisitos(p.ciclosMinimos(), p.creditosMinimos())) {
                throw new ReglaNegocioException("No cumples el Art. 18 b para validar tu trabajo como práctica");
            }
            return practicas.guardar(Practica.solicitar(alumno, d.razonSocial())
                    .conEstado(EstadoPractica.CARTA_EMITIDA));
        });
        var plaza = plazas.guardar(Plaza.registrar(practica.id(), d.ruc(), d.razonSocial(), d.direccion(), d.area(),
                d.jefeInmediato(), d.fechaInicio(), d.fechaFin(), d.trabajoActual(), p.horasMinimas(), p.horasMaxSemana()));
        var guardada = practicas.guardar(practica.registrarPlaza(plaza.razonSocial(), plaza.fechaInicio(), plaza.fechaFin()));
        notificador.notificar("rol:COMISION", (d.trabajoActual() ? "Validación de trabajo actual (Art. 28) de "
                : "Nueva plaza registrada por ") + practica.estudianteNombre() + ": verificar la entidad " + plaza.razonSocial());
        return vista(guardada, plaza);
    }

    public VistaPlaza miPlaza(String usuario) {
        var practica = practicas.buscarPorEstudiante(usuario).orElseThrow(() -> new PracticaNoEncontradaException(usuario));
        return vista(practica, plazas.buscar(practica.id()).orElse(null));
    }

    /** CU-09 «include» CU-13. */
    @Transactional
    public VistaPlaza firmarCompromiso(String usuario) {
        var practica = practicas.buscarPorEstudiante(usuario).orElseThrow(() -> new PracticaNoEncontradaException(usuario));
        practica.exigir(EstadoPractica.EN_POSTULACION);
        return vista(practica, plazas.guardar(plaza(practica.id()).firmarCompromiso(hoy())));
    }

    public byte[] compromisoPdf(String usuario) {
        var practica = practicas.buscarPorEstudiante(usuario).orElseThrow(() -> new PracticaNoEncontradaException(usuario));
        var plaza = plaza(practica.id());
        if (plaza.fechaCompromiso() == null) {
            throw new ReglaNegocioException("Aún no firmas la carta de compromiso");
        }
        return documentos.pdf(new Formato("F-03", "CARTA DE COMPROMISO", null, plaza.fechaCompromiso(),
                "Señor Director de la Escuela Profesional de Ingeniería de Sistemas",
                List.of("Yo, " + practica.estudianteNombre() + ", con código " + practica.codigoEstudiante()
                                + ", me comprometo a realizar mis prácticas preprofesionales en " + plaza.razonSocial()
                                + " cumpliendo el Reglamento de Prácticas Preprofesionales (RCO N.° 001-2020-UNTELS), "
                                + "las normas internas de la entidad y las indicaciones de mi docente supervisor.",
                        "Asimismo, me comprometo a registrar mis horas y actividades y a presentar el informe final "
                                + "dentro del plazo establecido."),
                List.of(new Dato("Entidad", plaza.razonSocial() + " (RUC " + plaza.ruc() + ")"),
                        new Dato("Área", plaza.area()),
                        new Dato("Periodo", DMY.format(plaza.fechaInicio()) + " al " + DMY.format(plaza.fechaFin()))),
                practica.estudianteNombre(), "Estudiante · código " + practica.codigoEstudiante()));
    }

    /** Bandeja de la Comisión: prácticas en formalización. */
    public List<VistaPlaza> bandeja() {
        Map<Long, Plaza> porPractica = plazas.listar().stream()
                .collect(Collectors.toMap(Plaza::practicaId, Function.identity()));
        return practicas.listar().stream()
                .filter(p -> porPractica.containsKey(p.id()))
                .map(p -> vista(p, porPractica.get(p.id())))
                .toList();
    }

    /** CU-11. */
    @Transactional
    public VistaPlaza verificarEntidad(Long practicaId, boolean apta, String motivo) {
        var practica = practica(practicaId);
        practica.exigir(EstadoPractica.EN_POSTULACION);
        var plaza = plazas.guardar(plaza(practicaId).verificarEntidad(apta, motivo));
        if (!apta) {
            practica = practicas.guardar(practica.rechazarEntidad());
            notificador.notificar(practica.estudianteUsuario(), "La entidad " + plaza.razonSocial()
                    + " no cumple el Art. 20: " + plaza.motivoRechazo() + ". Registra otra plaza.");
        } else {
            notificador.notificar(practica.estudianteUsuario(), "La Comisión verificó la entidad " + plaza.razonSocial());
        }
        return vista(practica, plaza);
    }

    /** CU-12 por la Comisión (convenio o carta). */
    @Transactional
    public VistaPlaza formalizar(Long practicaId, TipoFormalizacion tipo, String numero, LocalDate fecha) {
        var practica = practica(practicaId);
        var plaza = plazas.guardar(plaza(practicaId).formalizar(tipo, numero, fecha));
        practica = practicas.guardar(practica.formalizar());
        notificador.notificar(practica.estudianteUsuario(), "Tu práctica quedó formalizada con "
                + (tipo == TipoFormalizacion.CONVENIO ? "convenio" : "carta de aceptación") + " N.° " + plaza.numeroDocumento());
        notificador.notificar("rol:COMISION", "Registrar la ficha F-04 de " + practica.estudianteNombre());
        return vista(practica, plaza);
    }

    /** CU-12 por la entidad receptora: solo carta de aceptación de sus propios practicantes. */
    @Transactional
    public VistaPlaza aceptarPorEntidad(String usuarioEntidad, Long practicaId, String numero, LocalDate fecha) {
        exigirEntidadDe(usuarioEntidad, practicaId);
        return formalizar(practicaId, TipoFormalizacion.CARTA_ACEPTACION, numero, fecha);
    }

    public List<VistaPlaza> practicantesDeEntidad(String usuarioEntidad) {
        var ruc = plazas.rucDelUsuario(usuarioEntidad)
                .orElseThrow(() -> new NoAutorizadoException("Tu usuario no está vinculado a una entidad"));
        return bandeja().stream().filter(v -> ruc.equals(v.plaza().ruc())).toList();
    }

    /** CU-14 «include» CU-13. */
    @Transactional
    public VistaPlaza registrarFicha(Long practicaId) {
        var practica = practica(practicaId);
        practica.exigir(EstadoPractica.FORMALIZADA);
        return vista(practica, plazas.guardar(plaza(practicaId).registrarFicha(hoy())));
    }

    public byte[] fichaPdf(Long practicaId) {
        var v = vista(practica(practicaId), plaza(practicaId));
        var plaza = v.plaza();
        if (plaza.fechaFicha() == null) {
            throw new ReglaNegocioException("La ficha de práctica aún no se registra");
        }
        var practica = v.practica();
        return documentos.pdf(new Formato("F-04", "FICHA DE REGISTRO DE PRÁCTICA PREPROFESIONAL", "%03d".formatted(practicaId),
                plaza.fechaFicha(), null,
                List.of("Datos de la práctica preprofesional registrada por la Comisión de Prácticas."),
                List.of(new Dato("Estudiante", practica.estudianteNombre()),
                        new Dato("Código", practica.codigoEstudiante()),
                        new Dato("Entidad", plaza.razonSocial() + " (RUC " + plaza.ruc() + ")"),
                        new Dato("Dirección", plaza.direccion() == null ? "—" : plaza.direccion()),
                        new Dato("Área", plaza.area()),
                        new Dato("Jefe inmediato", plaza.jefeInmediato()),
                        new Dato("Periodo", DMY.format(plaza.fechaInicio()) + " al " + DMY.format(plaza.fechaFin())),
                        new Dato("Modalidad", plaza.trabajoActual() ? "Validación de trabajo actual (Art. 28)" : "Regular"),
                        new Dato(plaza.tipoDocumento() == TipoFormalizacion.CONVENIO ? "Convenio" : "Carta de aceptación",
                                "N.° " + plaza.numeroDocumento() + " del " + DMY.format(plaza.fechaDocumento())),
                        new Dato("Docente supervisor", v.supervisorNombre() == null ? "Por asignar" : v.supervisorNombre())),
                autoridades.presidente(), "Presidente de la Comisión de Prácticas Preprofesionales"));
    }

    /** CU-15. */
    @Transactional
    public VistaPlaza asignarSupervisor(Long practicaId, String docenteUsuario) {
        if (docenteUsuario == null || !docentes.existe(docenteUsuario)) {
            throw new ReglaNegocioException("Elige un docente supervisor válido");
        }
        var practica = practica(practicaId);
        var plaza = plazas.guardar(plaza(practicaId).asignarSupervisor(docenteUsuario));
        practica = practicas.guardar(practica.iniciar());
        notificador.notificar(practica.estudianteUsuario(), "Tu práctica está en curso. Registra tus horas cada semana.");
        notificador.notificar(docenteUsuario, "Te asignaron como supervisor de " + practica.estudianteNombre());
        return vista(practica, plaza);
    }

    void exigirEntidadDe(String usuarioEntidad, Long practicaId) {
        var ruc = plazas.rucDelUsuario(usuarioEntidad)
                .orElseThrow(() -> new NoAutorizadoException("Tu usuario no está vinculado a una entidad"));
        if (!ruc.equals(plaza(practicaId).ruc())) {
            throw new NoAutorizadoException("El practicante no pertenece a tu entidad");
        }
    }

    private VistaPlaza vista(Practica practica, Plaza plaza) {
        String supervisor = plaza == null || plaza.docenteSupervisor() == null ? null
                : docentes.buscar(plaza.docenteSupervisor()).map(d -> d.nombre()).orElse(plaza.docenteSupervisor());
        return new VistaPlaza(practica, plaza, supervisor);
    }

    private Practica practica(Long id) {
        return practicas.buscarPorId(id).orElseThrow(() -> new PracticaNoEncontradaException(id));
    }

    private Plaza plaza(Long practicaId) {
        return plazas.buscar(practicaId).orElseThrow(() -> new ReglaNegocioException("La práctica no tiene plaza registrada"));
    }

    private LocalDate hoy() {
        return LocalDate.now(reloj);
    }
}
