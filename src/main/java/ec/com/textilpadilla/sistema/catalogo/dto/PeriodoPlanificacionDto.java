package ec.com.textilpadilla.sistema.catalogo.dto;

import java.time.LocalDate;

public record PeriodoPlanificacionDto(
        Long id,
        Integer anio,
        Integer mes,
        LocalDate fechaInicio,
        LocalDate fechaFin,
        String nombre
) {
}
