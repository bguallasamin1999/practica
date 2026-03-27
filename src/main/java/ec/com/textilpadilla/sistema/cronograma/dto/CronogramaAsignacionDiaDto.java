package ec.com.textilpadilla.sistema.cronograma.dto;

import java.time.LocalDate;

public record CronogramaAsignacionDiaDto(
        LocalDate fecha,
        String jornada,
        String observaciones
) {
}
