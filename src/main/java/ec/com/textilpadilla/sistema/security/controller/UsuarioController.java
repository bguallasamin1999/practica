package ec.com.textilpadilla.sistema.security.controller;

import ec.com.textilpadilla.sistema.security.dto.*;
import ec.com.textilpadilla.sistema.security.entity.EstadoUsuario;
import ec.com.textilpadilla.sistema.security.entity.TipoEventoSeguridad;
import ec.com.textilpadilla.sistema.security.service.AuditoriaSeguridadService;
import ec.com.textilpadilla.sistema.security.service.UserAdminService;
import ec.com.textilpadilla.sistema.security.service.UsuarioService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final UserAdminService userAdminService;
    private final AuditoriaSeguridadService auditoriaService;

    public UsuarioController(UsuarioService usuarioService,
                             UserAdminService userAdminService,
                             AuditoriaSeguridadService auditoriaService) {
        this.usuarioService = usuarioService;
        this.userAdminService = userAdminService;
        this.auditoriaService = auditoriaService;
    }

    @GetMapping("/api/admin/users")
    @PreAuthorize("hasAnyRole('ADMIN','SEGURIDAD')")
    public List<UserDto> listAdmin() {
        return userAdminService.list();
    }

    @GetMapping("/api/admin/users/page")
    @PreAuthorize("hasAnyRole('ADMIN','SEGURIDAD')")
    public Page<UserDto> listAdminPage(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String rol,
            @RequestParam(required = false) Boolean activo,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "username,asc") String sort
    ) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 100);
        return userAdminService.listPage(q, rol, activo, safePage, safeSize, sort);
    }

    @PutMapping("/api/admin/users/{id}/active")
    @PreAuthorize("hasAnyRole('ADMIN','SEGURIDAD')")
    public ResponseEntity<UserDto> setActive(@PathVariable int id, @RequestParam boolean value) {
        return ResponseEntity.ok(userAdminService.setActive(id, value));
    }

    @PutMapping("/api/admin/users/{id}/role")
    @PreAuthorize("hasAnyRole('ADMIN','SEGURIDAD')")
    public ResponseEntity<UserDto> setRole(@PathVariable int id, @RequestParam String rol) {
        return ResponseEntity.ok(userAdminService.setRole(id, rol));
    }

    @PutMapping("/api/admin/users/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN','SEGURIDAD')")
    public ResponseEntity<UserResponse> changeStatus(
            @PathVariable int id,
            @Valid @RequestBody ChangeUserStatusRequest request,
            Authentication authentication,
            HttpServletRequest httpRequest
    ) {
        EstadoUsuario nuevoEstado = EstadoUsuario.valueOf(request.estado().trim().toUpperCase());
        UserResponse response = usuarioService.changeStatus(id, nuevoEstado, request.motivo(), authentication.getName());

        TipoEventoSeguridad tipo = switch (nuevoEstado) {
            case ACTIVE -> TipoEventoSeguridad.USER_ACTIVATED;
            case LOCKED -> TipoEventoSeguridad.USER_LOCKED;
            case SUSPENDED -> TipoEventoSeguridad.USER_SUSPENDED;
            case PENDING -> TipoEventoSeguridad.USER_UPDATED;
        };

        String ip = extractIp(httpRequest);
        auditoriaService.registrar(tipo, authentication.getName(),
                "Estado cambiado a " + nuevoEstado + (request.motivo() != null ? ": " + request.motivo() : ""),
                ip, httpRequest.getHeader("User-Agent"),
                response.username(), null, true);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/api/users")
    @PreAuthorize("hasAnyRole('ADMIN','SEGURIDAD')")
    public ResponseEntity<List<UserResponse>> listar() {
        return ResponseEntity.ok(usuarioService.listar());
    }

    @PostMapping("/api/users")
    @PreAuthorize("hasAnyRole('ADMIN','SEGURIDAD')")
    public ResponseEntity<UserResponse> crear(@Valid @RequestBody CreateUserRequest req) {
        return ResponseEntity.ok(usuarioService.crear(req));
    }

    @PutMapping("/api/users/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','SEGURIDAD')")
    public ResponseEntity<UserResponse> actualizar(@PathVariable int id, @RequestBody UpdateUserRequest req) {
        return ResponseEntity.ok(usuarioService.actualizar(id, req));
    }

    @PutMapping("/api/users/{id}/password")
    @PreAuthorize("hasAnyRole('ADMIN','SEGURIDAD')")
    public ResponseEntity<Void> resetPassword(@PathVariable int id, @Valid @RequestBody ResetPasswordRequest req) {
        usuarioService.resetPassword(id, req);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/api/users/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','SEGURIDAD')")
    public ResponseEntity<Void> eliminar(@PathVariable int id) {
        usuarioService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    private String extractIp(HttpServletRequest request) {
        String xff = request.getHeader("X-Forwarded-For");
        if (xff != null && !xff.isBlank()) return xff.split(",")[0].trim();
        return request.getRemoteAddr();
    }
}
