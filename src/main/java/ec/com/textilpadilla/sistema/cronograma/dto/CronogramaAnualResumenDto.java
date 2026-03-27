package ec.com.textilpadilla.sistema.cronograma.dto;

import java.util.List;

public record CronogramaAnualResumenDto(
        Long haciendaId,
        String haciendaNombre,
        Integer anio,
        Integer totalCronogramas,
        Integer totalActividades,
        Integer totalTrabajadores,
        Integer totalAsignaciones,
        List<CronogramaMesResumenDto> meses
) {
}
