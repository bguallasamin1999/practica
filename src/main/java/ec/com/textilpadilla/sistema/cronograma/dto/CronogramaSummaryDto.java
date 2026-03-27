package ec.com.textilpadilla.sistema.cronograma.dto;

import java.time.LocalDateTime;

public record CronogramaSummaryDto(
        Long id,
        String empresaNombre,
        String haciendaNombre,
        String periodoNombre,
        Integer anio,
        Integer mes,
        String responsable,
        String estado,
        Integer totalActividades,
        Integer totalTrabajadores,
        Integer totalAsignaciones,
        LocalDateTime updatedAt
) {
}
