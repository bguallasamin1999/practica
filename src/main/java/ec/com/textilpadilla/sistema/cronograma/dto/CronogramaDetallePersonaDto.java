package ec.com.textilpadilla.sistema.cronograma.dto;

import java.util.List;

public record CronogramaDetallePersonaDto(
        Long trabajadorId,
        String trabajadorNombre,
        String cargo,
        String cuadrilla,
        Integer orden,
        String observaciones,
        List<CronogramaAsignacionDiaDto> dias
) {
}
