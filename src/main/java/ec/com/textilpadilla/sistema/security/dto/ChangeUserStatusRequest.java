package ec.com.textilpadilla.sistema.security.dto;

import jakarta.validation.constraints.NotBlank;

public record ChangeUserStatusRequest(
        @NotBlank(message = "El estado es obligatorio")
        String estado,

        String motivo
) {
}
