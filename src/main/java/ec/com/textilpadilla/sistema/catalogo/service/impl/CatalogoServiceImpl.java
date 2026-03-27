package ec.com.textilpadilla.sistema.catalogo.service.impl;

import ec.com.textilpadilla.sistema.catalogo.dto.*;
import ec.com.textilpadilla.sistema.catalogo.entity.ActividadAgricola;
import ec.com.textilpadilla.sistema.catalogo.entity.Trabajador;
import ec.com.textilpadilla.sistema.catalogo.mapper.ActividadMapper;
import ec.com.textilpadilla.sistema.catalogo.mapper.PeriodoMapper;
import ec.com.textilpadilla.sistema.catalogo.mapper.TrabajadorMapper;
import ec.com.textilpadilla.sistema.catalogo.repository.*;
import ec.com.textilpadilla.sistema.catalogo.service.CatalogoService;
import ec.com.textilpadilla.sistema.common.dto.CatalogOptionDto;
import ec.com.textilpadilla.sistema.common.exception.ResourceNotFoundException;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CatalogoServiceImpl implements CatalogoService {
    private static final Logger log = LoggerFactory.getLogger(CatalogoServiceImpl.class);

    private final EmpresaRepository empresaRepository;
    private final HaciendaRepository haciendaRepository;
    private final LoteRepository loteRepository;
    private final PeriodoPlanificacionRepository periodoRepository;
    private final ActividadAgricolaRepository actividadRepository;
    private final TrabajadorRepository trabajadorRepository;
    private final ActividadMapper actividadMapper;
    private final TrabajadorMapper trabajadorMapper;
    private final PeriodoMapper periodoMapper;

    public CatalogoServiceImpl(
            EmpresaRepository empresaRepository,
            HaciendaRepository haciendaRepository,
            LoteRepository loteRepository,
            PeriodoPlanificacionRepository periodoRepository,
            ActividadAgricolaRepository actividadRepository,
            TrabajadorRepository trabajadorRepository,
            ActividadMapper actividadMapper,
            TrabajadorMapper trabajadorMapper,
            PeriodoMapper periodoMapper
    ) {
        this.empresaRepository = empresaRepository;
        this.haciendaRepository = haciendaRepository;
        this.loteRepository = loteRepository;
        this.periodoRepository = periodoRepository;
        this.actividadRepository = actividadRepository;
        this.trabajadorRepository = trabajadorRepository;
        this.actividadMapper = actividadMapper;
        this.trabajadorMapper = trabajadorMapper;
        this.periodoMapper = periodoMapper;
    }

    @Override
    public List<CatalogOptionDto> listarEmpresas() {
        return empresaRepository.findByActivoTrueOrderByNombreAsc().stream()
                .map(x -> new CatalogOptionDto(x.getId(), x.getCodigo(), x.getNombre()))
                .toList();
    }

    @Override
    public List<CatalogOptionDto> listarHaciendas(Long empresaId) {
        var data = empresaId == null
                ? haciendaRepository.findByActivoTrueOrderByNombreAsc()
                : haciendaRepository.findByEmpresaIdAndActivoTrueOrderByNombreAsc(empresaId);
        return data.stream()
                .map(x -> new CatalogOptionDto(x.getId(), x.getCodigo(), x.getNombre()))
                .toList();
    }

    @Override
    public List<CatalogOptionDto> listarLotes(Long haciendaId) {
        return loteRepository.findByHaciendaIdAndActivoTrueOrderByNombreAsc(haciendaId).stream()
                .map(x -> new CatalogOptionDto(x.getId(), x.getCodigo(), x.getNombre()))
                .toList();
    }

    @Override
    public List<PeriodoPlanificacionDto> listarPeriodos() {
        return periodoRepository.findByActivoTrueOrderByAnioDescMesDesc().stream()
                .map(periodoMapper::toDto)
                .toList();
    }

    @Override
    public List<ActividadAgricolaDto> listarActividades() {
        return actividadRepository.findByActivoTrueOrderByOrdenAscNombreAsc().stream()
                .map(actividadMapper::toDto)
                .toList();
    }

    @Override
    public List<TrabajadorDto> listarTrabajadores() {
        return trabajadorRepository.findByActivoTrueOrderByApellidosAscNombresAsc().stream()
                .map(trabajadorMapper::toDto)
                .toList();
    }

    @Override
    @Transactional
    public ActividadAgricolaDto crearActividad(ActividadAgricolaRequest request) {
        ActividadAgricola entity = new ActividadAgricola();
        actividadMapper.applyRequest(entity, request);
        return actividadMapper.toDto(actividadRepository.save(entity));
    }

    @Override
    @Transactional
    public ActividadAgricolaDto actualizarActividad(Long id, ActividadAgricolaRequest request) {
        ActividadAgricola entity = actividadRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Actividad", id));
        actividadMapper.applyRequest(entity, request);
        return actividadMapper.toDto(entity);
    }

    @Override
    @Transactional
    public TrabajadorDto crearTrabajador(TrabajadorRequest request) {
        Trabajador entity = new Trabajador();
        trabajadorMapper.applyRequest(entity, request);
        return trabajadorMapper.toDto(trabajadorRepository.save(entity));
    }

    @Override
    @Transactional
    public TrabajadorDto actualizarTrabajador(Long id, TrabajadorRequest request) {
        Trabajador entity = trabajadorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Trabajador", id));
        trabajadorMapper.applyRequest(entity, request);
        return trabajadorMapper.toDto(entity);
    }
}
