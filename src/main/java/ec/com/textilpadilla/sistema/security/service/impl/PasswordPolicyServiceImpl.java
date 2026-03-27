package ec.com.textilpadilla.sistema.security.service.impl;

import ec.com.textilpadilla.sistema.security.dto.PasswordPolicyDto;
import ec.com.textilpadilla.sistema.security.service.PasswordPolicyService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class PasswordPolicyServiceImpl implements PasswordPolicyService {

    @Value("${security.password.min-length:8}")
    private int minLength;

    @Value("${security.password.require-uppercase:true}")
    private boolean requireUppercase;

    @Value("${security.password.require-lowercase:true}")
    private boolean requireLowercase;

    @Value("${security.password.require-digit:true}")
    private boolean requireDigit;

    @Value("${security.password.require-special:true}")
    private boolean requireSpecialChar;

    @Value("${security.password.expiration-days:90}")
    private int expirationDays;

    @Value("${security.lockout.max-attempts:5}")
    private int maxFailedAttempts;

    @Value("${security.lockout.duration-minutes:30}")
    private int lockoutMinutes;

    @Override
    public List<String> validate(String password) {
        List<String> errors = new ArrayList<>();

        if (password == null || password.length() < minLength) {
            errors.add("La contrasena debe tener al menos " + minLength + " caracteres");
        }
        if (password == null) return errors;

        if (requireUppercase && !password.matches(".*[A-Z].*")) {
            errors.add("Debe contener al menos una letra mayuscula");
        }
        if (requireLowercase && !password.matches(".*[a-z].*")) {
            errors.add("Debe contener al menos una letra minuscula");
        }
        if (requireDigit && !password.matches(".*\\d.*")) {
            errors.add("Debe contener al menos un numero");
        }
        if (requireSpecialChar && !password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?].*")) {
            errors.add("Debe contener al menos un caracter especial (!@#$%^&*...)");
        }

        return errors;
    }

    @Override
    public PasswordPolicyDto getPolicy() {
        return new PasswordPolicyDto(
                minLength, requireUppercase, requireLowercase,
                requireDigit, requireSpecialChar, expirationDays,
                maxFailedAttempts, lockoutMinutes
        );
    }

    @Override
    public LocalDateTime calculateExpirationDate() {
        return expirationDays > 0 ? LocalDateTime.now().plusDays(expirationDays) : null;
    }
}
