package ec.com.textilpadilla.sistema.security.dto;

import java.time.LocalDateTime;

public record UserResponse(int id,
                           String username,
                           String nombres,
                           String apellidos,
                           String email,
                           String telefono,
                           String cargo,
                           LocalDateTime ultimoLoginAt,
                           Long idRol,
                           String rol,
                           String rolNombre,
                           Boolean activo) {
}
