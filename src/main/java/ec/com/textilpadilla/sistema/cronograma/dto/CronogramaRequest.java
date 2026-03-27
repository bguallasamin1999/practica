package ec.com.textilpadilla.sistema.cronograma.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record CronogramaRequest(
        @NotNull Long empresaId,
        @NotNull Long haciendaId,
        @NotNull Long periodoId,
        @NotBlank String responsable,
        String observacionGeneral,
        @Valid @NotEmpty List<ActividadRequest> actividades
) {
    public record ActividadRequest(
            @NotNull Long actividadId,
            @NotNull Long loteId,
            BigDecimal hectareas,
            Integer plantas,
            Integer orden,
            String observaciones,
            @Valid @NotEmpty List<PersonaRequest> personas
    ) {
    }

    public record PersonaRequest(
            @NotNull Long trabajadorId,
            Integer orden,
            String observaciones,
            @Valid List<DiaRequest> dias
    ) {
    }

    public record DiaRequest(
            @NotNull LocalDate fecha,
            String jornada,
            String observaciones
    ) {
    }
}
