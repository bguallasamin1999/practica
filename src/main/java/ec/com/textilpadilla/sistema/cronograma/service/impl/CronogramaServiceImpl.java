package ec.com.textilpadilla.sistema.cronograma.service.impl;

import ec.com.textilpadilla.sistema.catalogo.entity.ActividadAgricola;
import ec.com.textilpadilla.sistema.catalogo.entity.Empresa;
import ec.com.textilpadilla.sistema.catalogo.entity.Hacienda;
import ec.com.textilpadilla.sistema.catalogo.entity.Lote;
import ec.com.textilpadilla.sistema.catalogo.entity.PeriodoPlanificacion;
import ec.com.textilpadilla.sistema.catalogo.entity.Trabajador;
import ec.com.textilpadilla.sistema.catalogo.repository.ActividadAgricolaRepository;
import ec.com.textilpadilla.sistema.catalogo.repository.EmpresaRepository;
import ec.com.textilpadilla.sistema.catalogo.repository.HaciendaRepository;
import ec.com.textilpadilla.sistema.catalogo.repository.LoteRepository;
import ec.com.textilpadilla.sistema.catalogo.repository.PeriodoPlanificacionRepository;
import ec.com.textilpadilla.sistema.catalogo.repository.TrabajadorRepository;
import ec.com.textilpadilla.sistema.common.exception.BusinessException;
import ec.com.textilpadilla.sistema.common.exception.DuplicateResourceException;
import ec.com.textilpadilla.sistema.common.exception.InvalidStateTransitionException;
import ec.com.textilpadilla.sistema.common.exception.ResourceNotFoundException;
import ec.com.textilpadilla.sistema.cronograma.dto.*;
import ec.com.textilpadilla.sistema.cronograma.entity.AuditoriaCronograma;
import ec.com.textilpadilla.sistema.cronograma.entity.Cronograma;
import ec.com.textilpadilla.sistema.cronograma.entity.CronogramaAsignacionDia;
import ec.com.textilpadilla.sistema.cronograma.entity.CronogramaDetalleActividad;
import ec.com.textilpadilla.sistema.cronograma.entity.CronogramaDetallePersona;
import ec.com.textilpadilla.sistema.cronograma.entity.EstadoCronograma;
import ec.com.textilpadilla.sistema.cronograma.entity.JornadaPlanificacion;
import ec.com.textilpadilla.sistema.cronograma.repository.AuditoriaCronogramaRepository;
import ec.com.textilpadilla.sistema.cronograma.repository.CronogramaAsignacionDiaRepository;
import ec.com.textilpadilla.sistema.cronograma.repository.CronogramaRepository;
import ec.com.textilpadilla.sistema.cronograma.service.CronogramaService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.*;

import static ec.com.textilpadilla.sistema.common.util.StringUtils.capitalize;
import static ec.com.textilpadilla.sistema.common.util.StringUtils.clean;

@Service
public class CronogramaServiceImpl implements CronogramaService {
    private static final Logger log = LoggerFactory.getLogger(CronogramaServiceImpl.class);
    private static final Locale LOCALE_ES = Locale.forLanguageTag("es-EC");

    private final CronogramaRepository cronogramaRepository;
    private final CronogramaAsignacionDiaRepository asignacionDiaRepository;
    private final AuditoriaCronogramaRepository auditoriaRepository;
    private final EmpresaRepository empresaRepository;
    private final HaciendaRepository haciendaRepository;
    private final PeriodoPlanificacionRepository periodoRepository;
    private final ActividadAgricolaRepository actividadRepository;
    private final LoteRepository loteRepository;
    private final TrabajadorRepository trabajadorRepository;

    public CronogramaServiceImpl(
            CronogramaRepository cronogramaRepository,
            CronogramaAsignacionDiaRepository asignacionDiaRepository,
            AuditoriaCronogramaRepository auditoriaRepository,
            EmpresaRepository empresaRepository,
            HaciendaRepository haciendaRepository,
            PeriodoPlanificacionRepository periodoRepository,
            ActividadAgricolaRepository actividadRepository,
            LoteRepository loteRepository,
            TrabajadorRepository trabajadorRepository
    ) {
        this.cronogramaRepository = cronogramaRepository;
        this.asignacionDiaRepository = asignacionDiaRepository;
        this.auditoriaRepository = auditoriaRepository;
        this.empresaRepository = empresaRepository;
        this.haciendaRepository = haciendaRepository;
        this.periodoRepository = periodoRepository;
        this.actividadRepository = actividadRepository;
        this.loteRepository = loteRepository;
        this.trabajadorRepository = trabajadorRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public PlannerStatsDto obtenerStats() {
        long total = cronogramaRepository.count();
        long borradores = cronogramaRepository.countByEstado(EstadoCronograma.BORRADOR);
        long revisados = cronogramaRepository.countByEstado(EstadoCronograma.REVISADO);
        long aprobados = cronogramaRepository.countByEstado(EstadoCronograma.APROBADO);
        long ejecutados = cronogramaRepository.countByEstado(EstadoCronograma.EJECUTADO);
        long cerrados = cronogramaRepository.countByEstado(EstadoCronograma.CERRADO);
        long anulados = cronogramaRepository.countByEstado(EstadoCronograma.ANULADO);
        double completitud = total > 0 ? ((double) (aprobados + ejecutados + cerrados) / total) * 100 : 0;
        return new PlannerStatsDto(total, borradores, revisados, aprobados, ejecutados, cerrados, anulados,
                Math.round(completitud * 10.0) / 10.0);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CronogramaSummaryDto> listar(Long periodoId, Long haciendaId, String responsable, String estado) {
        log.debug("Listando cronogramas - periodoId={}, haciendaId={}, responsable={}, estado={}", periodoId, haciendaId, responsable, estado);
        Specification<Cronograma> spec = (root, query, cb) -> cb.conjunction();
        if (periodoId != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.join("periodo").get("id"), periodoId));
        }
        if (haciendaId != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.join("hacienda").get("id"), haciendaId));
        }
        if (responsable != null && !responsable.isBlank()) {
            String like = "%" + responsable.trim().toLowerCase(LOCALE_ES) + "%";
            spec = spec.and((root, query, cb) -> cb.like(cb.lower(root.get("responsable")), like));
        }
        if (estado != null && !estado.isBlank()) {
            EstadoCronograma parsed = EstadoCronograma.valueOf(estado.trim().toUpperCase(Locale.ROOT));
            spec = spec.and((root, query, cb) -> cb.equal(root.get("estado"), parsed));
        }
        return cronogramaRepository.findAll(spec).stream()
                .sorted(Comparator.comparing(Cronograma::getUpdatedAt).reversed())
                .map(this::toSummary)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CronogramaAnualResumenDto obtenerResumenAnual(Long haciendaId, Integer anio) {
        Hacienda hacienda = haciendaRepository.findById(haciendaId)
                .orElseThrow(() -> new ResourceNotFoundException("Hacienda", haciendaId));

        Specification<Cronograma> spec = (root, query, cb) -> cb.conjunction();
        spec = spec.and((root, query, cb) -> cb.equal(root.join("hacienda").get("id"), haciendaId));
        spec = spec.and((root, query, cb) -> cb.equal(root.join("periodo").get("anio"), anio));

        List<Cronograma> cronogramas = cronogramaRepository.findAll(spec).stream()
                .sorted(Comparator.comparing((Cronograma c) -> c.getPeriodo().getMes()))
                .toList();

        List<CronogramaMesResumenDto> meses = new ArrayList<>();
        int totalActividades = 0;
        int totalTrabajadores = 0;
        int totalAsignaciones = 0;

        Map<Integer, Cronograma> byMonth = new HashMap<>();
        for (Cronograma cronograma : cronogramas) {
            byMonth.put(cronograma.getPeriodo().getMes(), cronograma);
        }

        for (int mes = 1; mes <= 12; mes++) {
            Cronograma cronograma = byMonth.get(mes);
            if (cronograma == null) {
                Long periodoIdForMonth = periodoRepository.findByAnioAndMes(anio, mes)
                        .map(PeriodoPlanificacion::getId).orElse(null);
                meses.add(new CronogramaMesResumenDto(
                        mes, monthName(mes), null, "SIN_PLAN", 0, 0, 0,
                        periodoIdForMonth, null
                ));
                continue;
            }

            int actividades = cronograma.getActividades().size();
            int trabajadores = cronograma.getActividades().stream().mapToInt(x -> x.getPersonas().size()).sum();
            int asignaciones = cronograma.getActividades().stream()
                    .flatMap(x -> x.getPersonas().stream())
                    .mapToInt(x -> x.getDias().size())
                    .sum();

            totalActividades += actividades;
            totalTrabajadores += trabajadores;
            totalAsignaciones += asignaciones;

            meses.add(new CronogramaMesResumenDto(
                    mes, monthName(mes), cronograma.getId(),
                    cronograma.getEstado().name(), actividades, trabajadores, asignaciones,
                    cronograma.getPeriodo().getId(), cronograma.getResponsable()
            ));
        }

        return new CronogramaAnualResumenDto(
                hacienda.getId(), hacienda.getNombre(), anio,
                cronogramas.size(), totalActividades, totalTrabajadores, totalAsignaciones, meses
        );
    }

    @Override
    @Transactional(readOnly = true)
    public CronogramaResponse obtener(Long id) {
        Cronograma cronograma = cronogramaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cronograma", id));
        return toResponse(cronograma);
    }

    @Override
    @Transactional
    public CronogramaResponse crear(CronogramaRequest request, String username) {
        log.info("Creando cronograma por usuario={}", username);
        validateUniqueHeader(null, request.haciendaId(), request.periodoId());
        Cronograma cronograma = new Cronograma();
        cronograma.setCreadoPor(username);
        cronograma.setModificadoPor(username);
        applyRequest(cronograma, request, username, true);
        Cronograma saved = cronogramaRepository.save(cronograma);
        audit(saved, "CREADO", "Cronograma creado", "estado=BORRADOR");
        log.info("Cronograma creado id={}", saved.getId());
        return toResponse(saved);
    }

    @Override
    @Transactional
    public CronogramaResponse actualizar(Long id, CronogramaRequest request, String username) {
        Cronograma cronograma = cronogramaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cronograma", id));
        if (cronograma.getEstado() != EstadoCronograma.BORRADOR) {
            throw new BusinessException("INVALID_STATE", "Solo se puede editar un cronograma en estado BORRADOR");
        }
        validateUniqueHeader(id, request.haciendaId(), request.periodoId());
        cronograma.setModificadoPor(username);
        applyRequest(cronograma, request, username, false);
        audit(cronograma, "ACTUALIZADO", "Cronograma actualizado", "estado=" + cronograma.getEstado());
        log.info("Cronograma actualizado id={} por usuario={}", id, username);
        return toResponse(cronograma);
    }

    @Override
    @Transactional
    public CronogramaResponse cambiarEstado(Long id, CronogramaEstadoRequest request, String username) {
        Cronograma cronograma = cronogramaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cronograma", id));
        EstadoCronograma nuevoEstado = EstadoCronograma.valueOf(request.estado().trim().toUpperCase(Locale.ROOT));
        validarTransicion(cronograma.getEstado(), nuevoEstado);
        if (nuevoEstado == EstadoCronograma.APROBADO) {
            validarCriticas(cronograma);
            cronograma.setApprovedAt(java.time.LocalDateTime.now());
            cronograma.setApprovedBy(username);
        }
        cronograma.setEstado(nuevoEstado);
        cronograma.setModificadoPor(username);
        audit(cronograma, "ESTADO", "Cambio de estado a " + nuevoEstado, null);
        log.info("Cronograma id={} cambio estado a {} por usuario={}", id, nuevoEstado, username);
        return toResponse(cronograma);
    }

    @Override
    @Transactional
    public CronogramaResponse clonar(Long id, ClonarCronogramaRequest request, String username) {
        log.info("Clonando cronograma id={} por usuario={}", id, username);
        Cronograma origen = cronogramaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cronograma origen", id));
        validateUniqueHeader(null, origen.getHacienda().getId(), request.periodoDestinoId());

        CronogramaRequest clone = new CronogramaRequest(
                origen.getEmpresa().getId(),
                origen.getHacienda().getId(),
                request.periodoDestinoId(),
                request.responsable() == null || request.responsable().isBlank() ? origen.getResponsable() : request.responsable(),
                origen.getObservacionGeneral(),
                origen.getActividades().stream().map(act -> new CronogramaRequest.ActividadRequest(
                        act.getActividad().getId(),
                        act.getLote().getId(),
                        act.getHectareas(),
                        act.getPlantas(),
                        act.getOrden(),
                        act.getObservaciones(),
                        act.getPersonas().stream().map(per -> new CronogramaRequest.PersonaRequest(
                                per.getTrabajador().getId(),
                                per.getOrden(),
                                per.getObservaciones(),
                                List.of()
                        )).toList()
                )).toList()
        );

        Cronograma nuevo = new Cronograma();
        nuevo.setCreadoPor(username);
        nuevo.setModificadoPor(username);
        applyRequest(nuevo, clone, username, true);
        Cronograma saved = cronogramaRepository.save(nuevo);
        audit(saved, "CLONADO", "Cronograma clonado desde " + origen.getId(), "origen=" + origen.getId());
        log.info("Cronograma clonado: nuevo id={} desde origen id={}", saved.getId(), id);
        return toResponse(saved);
    }

    private void applyRequest(Cronograma cronograma, CronogramaRequest request, String username, boolean creating) {
        Empresa empresa = empresaRepository.findById(request.empresaId())
                .orElseThrow(() -> new ResourceNotFoundException("Empresa", request.empresaId()));
        Hacienda hacienda = haciendaRepository.findById(request.haciendaId())
                .orElseThrow(() -> new ResourceNotFoundException("Hacienda", request.haciendaId()));
        if (!Objects.equals(hacienda.getEmpresa().getId(), empresa.getId())) {
            throw new BusinessException("INVALID_RELATION", "La hacienda no pertenece a la empresa seleccionada");
        }
        PeriodoPlanificacion periodo = periodoRepository.findById(request.periodoId())
                .orElseThrow(() -> new ResourceNotFoundException("Periodo", request.periodoId()));

        cronograma.setEmpresa(empresa);
        cronograma.setHacienda(hacienda);
        cronograma.setPeriodo(periodo);
        cronograma.setResponsable(request.responsable().trim());
        cronograma.setObservacionGeneral(clean(request.observacionGeneral()));
        if (creating) {
            cronograma.setEstado(EstadoCronograma.BORRADOR);
        }

        validateRequestGraph(cronograma.getId(), request, hacienda, periodo);

        cronograma.getActividades().clear();
        for (CronogramaRequest.ActividadRequest actividadRequest : request.actividades()) {
            ActividadAgricola actividad = actividadRepository.findById(actividadRequest.actividadId())
                    .orElseThrow(() -> new ResourceNotFoundException("Actividad", actividadRequest.actividadId()));
            Lote lote = loteRepository.findById(actividadRequest.loteId())
                    .orElseThrow(() -> new ResourceNotFoundException("Lote", actividadRequest.loteId()));
            if (!Objects.equals(lote.getHacienda().getId(), hacienda.getId())) {
                throw new BusinessException("INVALID_RELATION", "El lote " + lote.getNombre() + " no pertenece a la hacienda seleccionada");
            }

            CronogramaDetalleActividad detalleActividad = new CronogramaDetalleActividad();
            detalleActividad.setCronograma(cronograma);
            detalleActividad.setActividad(actividad);
            detalleActividad.setLote(lote);
            detalleActividad.setOrden(defaultInt(actividadRequest.orden(), actividad.getOrden()));
            detalleActividad.setHectareas(defaultBigDecimal(actividadRequest.hectareas(), lote.getHectareas()));
            detalleActividad.setPlantas(defaultInt(actividadRequest.plantas(), lote.getPlantas()));
            detalleActividad.setColorHex(actividad.getColorHex());
            detalleActividad.setObservaciones(clean(actividadRequest.observaciones()));

            for (CronogramaRequest.PersonaRequest personaRequest : actividadRequest.personas()) {
                Trabajador trabajador = trabajadorRepository.findById(personaRequest.trabajadorId())
                        .orElseThrow(() -> new ResourceNotFoundException("Trabajador", personaRequest.trabajadorId()));
                CronogramaDetallePersona detallePersona = new CronogramaDetallePersona();
                detallePersona.setDetalleActividad(detalleActividad);
                detallePersona.setTrabajador(trabajador);
                detallePersona.setOrden(defaultInt(personaRequest.orden(), detalleActividad.getPersonas().size() + 1));
                detallePersona.setObservaciones(clean(personaRequest.observaciones()));

                List<CronogramaRequest.DiaRequest> dias = personaRequest.dias() == null ? List.of() : personaRequest.dias();
                for (CronogramaRequest.DiaRequest diaRequest : dias) {
                    CronogramaAsignacionDia dia = new CronogramaAsignacionDia();
                    dia.setDetallePersona(detallePersona);
                    dia.setFecha(diaRequest.fecha());
                    dia.setJornada(parseJornada(diaRequest.jornada()));
                    dia.setObservaciones(clean(diaRequest.observaciones()));
                    detallePersona.getDias().add(dia);
                }
                detalleActividad.getPersonas().add(detallePersona);
            }
            cronograma.getActividades().add(detalleActividad);
        }
        cronograma.setModificadoPor(username);
    }

    private void validateRequestGraph(Long cronogramaId, CronogramaRequest request, Hacienda hacienda, PeriodoPlanificacion periodo) {
        Set<String> requestAssignments = new HashSet<>();

        for (CronogramaRequest.ActividadRequest actividadRequest : request.actividades()) {
            Set<Long> trabajadoresActividad = new HashSet<>();
            for (CronogramaRequest.PersonaRequest personaRequest : actividadRequest.personas()) {
                if (!trabajadoresActividad.add(personaRequest.trabajadorId())) {
                    throw new BusinessException("DUPLICATE_WORKER", "Trabajador repetido en la misma actividad");
                }
                List<CronogramaRequest.DiaRequest> dias = personaRequest.dias() == null ? List.of() : personaRequest.dias();
                for (CronogramaRequest.DiaRequest diaRequest : dias) {
                    LocalDate fecha = diaRequest.fecha();
                    validateFecha(fecha, periodo);
                    JornadaPlanificacion jornada = parseJornada(diaRequest.jornada());
                    String inMemoryKey = personaRequest.trabajadorId() + "|" + fecha + "|" + jornada;
                    if (!requestAssignments.add(inMemoryKey)) {
                        throw new BusinessException("DUPLICATE_ASSIGNMENT", "No se puede duplicar un trabajador en la misma fecha y jornada");
                    }
                    boolean conflict = asignacionDiaRepository.existsConflict(
                            personaRequest.trabajadorId(),
                            fecha,
                            jornada,
                            cronogramaId,
                            EstadoCronograma.CERRADO
                    );
                    if (conflict) {
                        throw new BusinessException("SCHEDULE_CONFLICT",
                                "Conflicto detectado para trabajador " + personaRequest.trabajadorId()
                                        + " en " + fecha + " jornada " + jornada);
                    }
                }
            }
        }
        if (!Objects.equals(hacienda.getEmpresa().getId(), request.empresaId())) {
            throw new BusinessException("INVALID_RELATION", "Empresa y hacienda no son consistentes");
        }
    }

    private void validateFecha(LocalDate fecha, PeriodoPlanificacion periodo) {
        if (fecha.isBefore(periodo.getFechaInicio()) || fecha.isAfter(periodo.getFechaFin())) {
            throw new BusinessException("INVALID_DATE", "La fecha " + fecha + " no pertenece al periodo seleccionado");
        }
        if (fecha.getDayOfWeek() == DayOfWeek.SATURDAY || fecha.getDayOfWeek() == DayOfWeek.SUNDAY) {
            throw new BusinessException("INVALID_DATE", "Solo se permiten fechas laborables de lunes a viernes");
        }
    }

    private void validateUniqueHeader(Long cronogramaId, Long haciendaId, Long periodoId) {
        boolean exists = cronogramaId == null
                ? cronogramaRepository.existsByHaciendaIdAndPeriodoId(haciendaId, periodoId)
                : cronogramaRepository.existsByHaciendaIdAndPeriodoIdAndIdNot(haciendaId, periodoId, cronogramaId);
        if (exists) {
            throw new DuplicateResourceException("Ya existe un cronograma para la hacienda y periodo seleccionados");
        }
    }

    private void validarCriticas(Cronograma cronograma) {
        for (CronogramaDetalleActividad actividad : cronograma.getActividades()) {
            if (Boolean.TRUE.equals(actividad.getActividad().getCritica()) && actividad.getPersonas().isEmpty()) {
                throw new BusinessException("MISSING_WORKERS",
                        "La actividad critica " + actividad.getActividad().getNombre() + " no tiene trabajadores");
            }
        }
    }

    private void validarTransicion(EstadoCronograma actual, EstadoCronograma nuevo) {
        if (actual == nuevo) {
            return;
        }
        boolean valida = switch (actual) {
            case BORRADOR -> nuevo == EstadoCronograma.REVISADO || nuevo == EstadoCronograma.ANULADO;
            case REVISADO -> nuevo == EstadoCronograma.APROBADO || nuevo == EstadoCronograma.BORRADOR || nuevo == EstadoCronograma.ANULADO;
            case APROBADO -> nuevo == EstadoCronograma.EJECUTADO || nuevo == EstadoCronograma.CERRADO;
            case EJECUTADO -> nuevo == EstadoCronograma.CERRADO;
            case CERRADO, ANULADO -> false;
        };
        if (!valida) {
            throw new InvalidStateTransitionException(actual.name(), nuevo.name());
        }
    }

    private JornadaPlanificacion parseJornada(String value) {
        if (value == null || value.isBlank()) {
            return JornadaPlanificacion.COMPLETA;
        }
        return JornadaPlanificacion.valueOf(value.trim().toUpperCase(Locale.ROOT));
    }

    private Integer defaultInt(Integer value, Integer fallback) {
        return value != null ? value : (fallback != null ? fallback : 0);
    }

    private BigDecimal defaultBigDecimal(BigDecimal value, BigDecimal fallback) {
        return value != null ? value : (fallback != null ? fallback : BigDecimal.ZERO);
    }

    private CronogramaSummaryDto toSummary(Cronograma cronograma) {
        int totalTrabajadores = cronograma.getActividades().stream().mapToInt(x -> x.getPersonas().size()).sum();
        int totalAsignaciones = cronograma.getActividades().stream()
                .flatMap(x -> x.getPersonas().stream())
                .mapToInt(x -> x.getDias().size())
                .sum();

        return new CronogramaSummaryDto(
                cronograma.getId(),
                cronograma.getEmpresa().getNombre(),
                cronograma.getHacienda().getNombre(),
                buildPeriodoNombre(cronograma.getPeriodo()),
                cronograma.getPeriodo().getAnio(),
                cronograma.getPeriodo().getMes(),
                cronograma.getResponsable(),
                cronograma.getEstado().name(),
                cronograma.getActividades().size(),
                totalTrabajadores,
                totalAsignaciones,
                cronograma.getUpdatedAt()
        );
    }

    private CronogramaResponse toResponse(Cronograma cronograma) {
        return new CronogramaResponse(
                cronograma.getId(),
                cronograma.getEmpresa().getId(),
                cronograma.getEmpresa().getNombre(),
                cronograma.getHacienda().getId(),
                cronograma.getHacienda().getNombre(),
                cronograma.getPeriodo().getId(),
                buildPeriodoNombre(cronograma.getPeriodo()),
                cronograma.getPeriodo().getAnio(),
                cronograma.getPeriodo().getMes(),
                cronograma.getResponsable(),
                cronograma.getEstado().name(),
                cronograma.getObservacionGeneral(),
                cronograma.getCreadoPor(),
                cronograma.getModificadoPor(),
                cronograma.getCreatedAt(),
                cronograma.getUpdatedAt(),
                cronograma.getApprovedAt(),
                cronograma.getApprovedBy(),
                cronograma.getActividades().stream().map(this::toActividadDto).toList()
        );
    }

    private CronogramaDetalleActividadDto toActividadDto(CronogramaDetalleActividad actividad) {
        return new CronogramaDetalleActividadDto(
                actividad.getActividad().getId(),
                actividad.getActividad().getNombre(),
                actividad.getColorHex(),
                actividad.getOrden(),
                actividad.getLote().getId(),
                actividad.getLote().getNombre(),
                actividad.getHectareas(),
                actividad.getPlantas(),
                actividad.getObservaciones(),
                actividad.getPersonas().stream().map(this::toPersonaDto).toList()
        );
    }

    private CronogramaDetallePersonaDto toPersonaDto(CronogramaDetallePersona persona) {
        String fullName = (persona.getTrabajador().getNombres() + " " + persona.getTrabajador().getApellidos()).trim();
        return new CronogramaDetallePersonaDto(
                persona.getTrabajador().getId(),
                fullName,
                persona.getTrabajador().getCargo(),
                persona.getTrabajador().getCuadrilla(),
                persona.getOrden(),
                persona.getObservaciones(),
                persona.getDias().stream()
                        .map(dia -> new CronogramaAsignacionDiaDto(dia.getFecha(), dia.getJornada().name(), dia.getObservaciones()))
                        .toList()
        );
    }

    private String buildPeriodoNombre(PeriodoPlanificacion periodo) {
        String mes = periodo.getFechaInicio().getMonth().getDisplayName(TextStyle.FULL, LOCALE_ES);
        return capitalize(mes) + " " + periodo.getAnio();
    }

    private String monthName(int month) {
        return capitalize(java.time.Month.of(month).getDisplayName(TextStyle.FULL, LOCALE_ES));
    }

    private void audit(Cronograma cronograma, String accion, String descripcion, String payload) {
        AuditoriaCronograma auditoria = new AuditoriaCronograma();
        auditoria.setCronograma(cronograma);
        auditoria.setAccion(accion);
        auditoria.setUsuario(cronograma.getModificadoPor());
        auditoria.setDescripcion(descripcion);
        auditoria.setPayload(payload);
        auditoriaRepository.save(auditoria);
    }
}
