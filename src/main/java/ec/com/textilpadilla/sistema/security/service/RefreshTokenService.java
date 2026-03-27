package ec.com.textilpadilla.sistema.security.service;

import ec.com.textilpadilla.sistema.security.entity.RefreshToken;
import ec.com.textilpadilla.sistema.security.entity.Usuario;

public interface RefreshTokenService {
    RefreshToken createRefreshToken(Usuario usuario, String ipAddress, String userAgent);
    RefreshToken validateAndGet(String token);
    void revokeToken(String token);
    void revokeAllUserTokens(int userId);
    void cleanupExpired();
}
