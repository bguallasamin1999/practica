package ec.com.textilpadilla.sistema.security.dto;

public record UpdateUserRequest(String username,
                                String rol,
                                String nombres,
                                String apellidos,
                                String email,
                                String telefono,
                                String cargo,
                                Boolean activo) {
}
