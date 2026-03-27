package ec.com.textilpadilla.sistema.security.service;

import ec.com.textilpadilla.sistema.security.dto.AuditoriaSeguridadDto;
import ec.com.textilpadilla.sistema.security.entity.TipoEventoSeguridad;
import org.springframework.data.domain.Page;

public interface AuditoriaSeguridadService {
    void registrar(TipoEventoSeguridad tipo, String username, String descripcion,
                   String ipAddress, String userAgent, String targetUser,
                   String detalles, boolean exitoso);

    void registrarExitoso(TipoEventoSeguridad tipo, String username, String descripcion,
                          String ipAddress, String userAgent);

    void registrarFallido(TipoEventoSeguridad tipo, String username, String descripcion,
                          String ipAddress, String userAgent);

    Page<AuditoriaSeguridadDto> listar(String tipoEvento, String username,
                                       String desde, String hasta,
                                       int page, int size, String sort);
}
