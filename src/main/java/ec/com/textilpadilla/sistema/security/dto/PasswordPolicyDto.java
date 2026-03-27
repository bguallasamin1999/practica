package ec.com.textilpadilla.sistema.security.dto;

public record PasswordPolicyDto(
        int minLength,
        boolean requireUppercase,
        boolean requireLowercase,
        boolean requireDigit,
        boolean requireSpecialChar,
        int expirationDays,
        int maxFailedAttempts,
        int lockoutMinutes
) {
}
