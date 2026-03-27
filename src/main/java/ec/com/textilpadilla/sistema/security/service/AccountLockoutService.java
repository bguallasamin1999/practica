package ec.com.textilpadilla.sistema.security.service;

import ec.com.textilpadilla.sistema.security.entity.Usuario;

public interface AccountLockoutService {
    void registerFailedAttempt(Usuario usuario);
    void resetFailedAttempts(Usuario usuario);
    boolean isAccountLocked(Usuario usuario);
    void unlockIfExpired(Usuario usuario);
}
