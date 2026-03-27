package ec.com.textilpadilla.sistema.catalogo.dto;

import jakarta.validation.constraints.NotBlank;

public record TrabajadorRequest(
        String identificacion,
        @NotBlank String nombres,
        @NotBlank String apellidos,
        String cargo,
        String cuadrilla,
        Boolean activo
) {
}
