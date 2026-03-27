package ec.com.textilpadilla.sistema.security.service;

import ec.com.textilpadilla.sistema.security.dto.PasswordPolicyDto;

import java.time.LocalDateTime;
import java.util.List;

public interface PasswordPolicyService {
    List<String> validate(String password);
    PasswordPolicyDto getPolicy();
    LocalDateTime calculateExpirationDate();
}
