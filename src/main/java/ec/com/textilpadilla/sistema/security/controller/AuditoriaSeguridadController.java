package ec.com.textilpadilla.sistema.security.controller;

import ec.com.textilpadilla.sistema.security.dto.AuditoriaSeguridadDto;
import ec.com.textilpadilla.sistema.security.service.AuditoriaSeguridadService;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/auditoria")
@PreAuthorize("hasAnyRole('ADMIN','SEGURIDAD')")
public class AuditoriaSeguridadController {

    private final AuditoriaSeguridadService auditoriaService;

    public AuditoriaSeguridadController(AuditoriaSeguridadService auditoriaService) {
        this.auditoriaService = auditoriaService;
    }

    @GetMapping
    public Page<AuditoriaSeguridadDto> listar(
            @RequestParam(required = false) String tipoEvento,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String desde,
            @RequestParam(required = false) String hasta,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt,desc") String sort
    ) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 100);
        return auditoriaService.listar(tipoEvento, username, desde, hasta, safePage, safeSize, sort);
    }
}
