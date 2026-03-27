package ec.com.textilpadilla.sistema.security.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record MenuRequest(
        Long parentId,

        @NotBlank(message = "El label es obligatorio")
        @Size(max = 100, message = "El label no puede exceder 100 caracteres")
        String label,

        @Size(max = 50, message = "El icono no puede exceder 50 caracteres")
        String icon,

        @Size(max = 200, message = "La ruta no puede exceder 200 caracteres")
        String route,

        Integer orden,

        Boolean visible
) {
}
