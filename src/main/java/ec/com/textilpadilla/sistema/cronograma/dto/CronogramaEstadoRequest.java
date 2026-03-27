package ec.com.textilpadilla.sistema.cronograma.dto;

import jakarta.validation.constraints.NotBlank;

public record CronogramaEstadoRequest(@NotBlank String estado) {
}
