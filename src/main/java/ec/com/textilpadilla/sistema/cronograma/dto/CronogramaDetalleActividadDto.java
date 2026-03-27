package ec.com.textilpadilla.sistema.cronograma.dto;

import java.math.BigDecimal;
import java.util.List;

public record CronogramaDetalleActividadDto(
        Long actividadId,
        String actividadNombre,
        String colorHex,
        Integer orden,
        Long loteId,
        String loteNombre,
        BigDecimal hectareas,
        Integer plantas,
        String observaciones,
        List<CronogramaDetallePersonaDto> personas
) {
}
