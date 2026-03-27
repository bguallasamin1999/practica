package ec.com.textilpadilla.sistema.cronograma.dto;

import jakarta.validation.constraints.NotNull;

public record ClonarCronogramaRequest(@NotNull Long periodoDestinoId, String responsable) {
}
