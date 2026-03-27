package ec.com.textilpadilla.sistema.security.dto;

import java.time.LocalDateTime;

public record AuditoriaSeguridadDto(
        Long id,
        String tipoEvento,
        String username,
        String descripcion,
        String ipAddress,
        String targetUser,
        String detalles,
        Boolean exitoso,
        LocalDateTime createdAt
) {
}
