package ec.com.textilpadilla.sistema.cronograma.service;

import ec.com.textilpadilla.sistema.cronograma.dto.*;

import java.util.List;

public interface CronogramaService {

    PlannerStatsDto obtenerStats();

    List<CronogramaSummaryDto> listar(Long periodoId, Long haciendaId, String responsable, String estado);

    CronogramaAnualResumenDto obtenerResumenAnual(Long haciendaId, Integer anio);

    CronogramaResponse obtener(Long id);

    CronogramaResponse crear(CronogramaRequest request, String username);

    CronogramaResponse actualizar(Long id, CronogramaRequest request, String username);

    CronogramaResponse cambiarEstado(Long id, CronogramaEstadoRequest request, String username);

    CronogramaResponse clonar(Long id, ClonarCronogramaRequest request, String username);
}
