package ec.com.textilpadilla.sistema.catalogo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ActividadAgricolaRequest(
        @NotBlank String nombre,
        @NotBlank String colorHex,
        @NotNull Integer orden,
        Boolean critica,
        Boolean activo
) {
}
