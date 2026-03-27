package ec.com.textilpadilla.sistema.security.service.impl;

import ec.com.textilpadilla.sistema.common.exception.BusinessException;
import ec.com.textilpadilla.sistema.security.entity.RefreshToken;
import ec.com.textilpadilla.sistema.security.entity.Usuario;
import ec.com.textilpadilla.sistema.security.repository.RefreshTokenRepository;
import ec.com.textilpadilla.sistema.security.service.RefreshTokenService;
import ec.com.textilpadilla.sistema.security.util.JwtUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class RefreshTokenServiceImpl implements RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtUtil jwtUtil;

    public RefreshTokenServiceImpl(RefreshTokenRepository refreshTokenRepository, JwtUtil jwtUtil) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.jwtUtil = jwtUtil;
    }

    @Override
    @Transactional
    public RefreshToken createRefreshToken(Usuario usuario, String ipAddress, String userAgent) {
        RefreshToken token = new RefreshToken();
        token.setUsuario(usuario);
        token.setToken(UUID.randomUUID().toString());
        token.setExpiresAt(LocalDateTime.now().plusSeconds(jwtUtil.getRefreshTokenExpirationMs() / 1000));
        token.setIpAddress(ipAddress);
        token.setUserAgent(truncate(userAgent, 500));
        return refreshTokenRepository.save(token);
    }

    @Override
    @Transactional(readOnly = true)
    public RefreshToken validateAndGet(String token) {
        RefreshToken refreshToken = refreshTokenRepository.findByTokenAndRevokedFalse(token)
                .orElseThrow(() -> new BusinessException("INVALID_REFRESH_TOKEN", "Refresh token invalido o revocado"));

        if (refreshToken.isExpired()) {
            throw new BusinessException("EXPIRED_REFRESH_TOKEN", "Refresh token expirado");
        }

        return refreshToken;
    }

    @Override
    @Transactional
    public void revokeToken(String token) {
        refreshTokenRepository.findByTokenAndRevokedFalse(token).ifPresent(rt -> {
            rt.setRevoked(true);
            rt.setRevokedAt(LocalDateTime.now());
            refreshTokenRepository.save(rt);
        });
    }

    @Override
    @Transactional
    public void revokeAllUserTokens(int userId) {
        refreshTokenRepository.revokeAllByUsuarioId(userId, LocalDateTime.now());
    }

    @Override
    @Transactional
    public void cleanupExpired() {
        refreshTokenRepository.deleteExpiredBefore(LocalDateTime.now().minusDays(30));
    }

    private String truncate(String value, int maxLength) {
        if (value == null) return null;
        return value.length() > maxLength ? value.substring(0, maxLength) : value;
    }
}
