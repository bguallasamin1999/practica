package ec.com.textilpadilla.sistema.security.service.impl;

import ec.com.textilpadilla.sistema.security.entity.EstadoUsuario;
import ec.com.textilpadilla.sistema.security.entity.Usuario;
import ec.com.textilpadilla.sistema.security.repository.UsuarioRepository;
import ec.com.textilpadilla.sistema.security.service.AccountLockoutService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class AccountLockoutServiceImpl implements AccountLockoutService {

    private static final Logger log = LoggerFactory.getLogger(AccountLockoutServiceImpl.class);

    @Value("${security.lockout.max-attempts:5}")
    private int maxFailedAttempts;

    @Value("${security.lockout.duration-minutes:30}")
    private int lockoutDurationMinutes;

    private final UsuarioRepository usuarioRepository;

    public AccountLockoutServiceImpl(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    @Transactional
    public void registerFailedAttempt(Usuario usuario) {
        int current = usuario.getFailedLoginAttempts() != null ? usuario.getFailedLoginAttempts() : 0;
        int attempts = current + 1;
        usuario.setFailedLoginAttempts(attempts);

        if (attempts >= maxFailedAttempts) {
            usuario.setEstadoUsuario(EstadoUsuario.LOCKED);
            usuario.setLockedUntil(LocalDateTime.now().plusMinutes(lockoutDurationMinutes));
            log.warn("Cuenta bloqueada por {} intentos fallidos: username={}", attempts, usuario.getUsername());
        }

        usuarioRepository.save(usuario);
    }

    @Override
    @Transactional
    public void resetFailedAttempts(Usuario usuario) {
        if (usuario.getFailedLoginAttempts() != null && usuario.getFailedLoginAttempts() > 0) {
            usuario.setFailedLoginAttempts(0);
            usuarioRepository.save(usuario);
        }
    }

    @Override
    public boolean isAccountLocked(Usuario usuario) {
        return usuario.isLocked();
    }

    @Override
    @Transactional
    public void unlockIfExpired(Usuario usuario) {
        if (usuario.getEstadoUsuario() == EstadoUsuario.LOCKED
                && usuario.getLockedUntil() != null
                && LocalDateTime.now().isAfter(usuario.getLockedUntil())) {
            usuario.setEstadoUsuario(EstadoUsuario.ACTIVE);
            usuario.setFailedLoginAttempts(0);
            usuario.setLockedUntil(null);
            usuarioRepository.save(usuario);
            log.info("Cuenta desbloqueada automaticamente: username={}", usuario.getUsername());
        }
    }
}
