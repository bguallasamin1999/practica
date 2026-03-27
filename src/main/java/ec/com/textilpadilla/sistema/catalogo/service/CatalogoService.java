package ec.com.textilpadilla.sistema.catalogo.service;

import ec.com.textilpadilla.sistema.catalogo.dto.*;
import ec.com.textilpadilla.sistema.common.dto.CatalogOptionDto;

import java.util.List;

public interface CatalogoService {
    List<CatalogOptionDto> listarEmpresas();
    List<CatalogOptionDto> listarHaciendas(Long empresaId);
    List<CatalogOptionDto> listarLotes(Long haciendaId);
    List<PeriodoPlanificacionDto> listarPeriodos();
    List<ActividadAgricolaDto> listarActividades();
    List<TrabajadorDto> listarTrabajadores();
    ActividadAgricolaDto crearActividad(ActividadAgricolaRequest request);
    ActividadAgricolaDto actualizarActividad(Long id, ActividadAgricolaRequest request);
    TrabajadorDto crearTrabajador(TrabajadorRequest request);
    TrabajadorDto actualizarTrabajador(Long id, TrabajadorRequest request);
}
