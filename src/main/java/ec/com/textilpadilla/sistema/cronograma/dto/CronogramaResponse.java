package ec.com.textilpadilla.sistema.cronograma.dto;

import java.time.LocalDateTime;
import java.util.List;

public record CronogramaResponse(
        Long id,
        Long empresaId,
        String empresaNombre,
        Long haciendaId,
        String haciendaNombre,
        Long periodoId,
        String periodoNombre,
        Integer anio,
        Integer mes,
        String responsable,
        String estado,
        String observacionGeneral,
        String creadoPor,
        String modificadoPor,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        LocalDateTime approvedAt,
        String approvedBy,
        List<CronogramaDetalleActividadDto> actividades
) {
}
