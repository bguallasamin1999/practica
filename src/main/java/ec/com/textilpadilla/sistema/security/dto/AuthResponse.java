package ec.com.textilpadilla.sistema.security.dto;

public record AuthResponse(
        String accessToken,
        String refreshToken,
        String username,
        String rol,
        String estadoUsuario,
        long expiresIn,
        boolean passwordExpired
) {
}
