package ec.com.textilpadilla.sistema.security.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateUserRequest(
        @NotBlank(message = "El usuario es obligatorio")
        @Size(max = 50, message = "El usuario no puede exceder 50 caracteres")
        String username,

        @NotBlank(message = "La contrasena es obligatoria")
        @Size(min = 6, max = 100, message = "La contrasena debe tener entre 6 y 100 caracteres")
        String password,

        @NotBlank(message = "El rol es obligatorio")
        String rol,

        @Size(max = 100, message = "Los nombres no pueden exceder 100 caracteres")
        String nombres,

        @Size(max = 100, message = "Los apellidos no pueden exceder 100 caracteres")
        String apellidos,

        @Email(message = "El email no tiene un formato valido")
        @Size(max = 150, message = "El email no puede exceder 150 caracteres")
        String email,

        @Size(max = 20, message = "El telefono no puede exceder 20 caracteres")
        String telefono,

        @Size(max = 100, message = "El cargo no puede exceder 100 caracteres")
        String cargo,

        Boolean activo
) {
}
