package ec.com.textilpadilla.sistema.security.controller;

import ec.com.textilpadilla.sistema.security.dto.RolRequest;
import ec.com.textilpadilla.sistema.security.entity.Rol;
import ec.com.textilpadilla.sistema.security.service.RolAdminService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/roles")
@PreAuthorize("hasAnyRole('ADMIN','SEGURIDAD')")
public class RolAdminController {
    private final RolAdminService rolAdminService;

    public RolAdminController(RolAdminService rolAdminService) {
        this.rolAdminService = rolAdminService;
    }

    @GetMapping
    public List<Rol> getAllRoles() {
        return rolAdminService.listAll();
    }

    @GetMapping("/active")
    public List<Rol> getActiveRoles() {
        return rolAdminService.listActive();
    }

    @PostMapping
    public ResponseEntity<Rol> createRole(@Valid @RequestBody RolRequest request) {
        return ResponseEntity.ok(rolAdminService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Rol> updateRole(@PathVariable Long id, @Valid @RequestBody RolRequest request) {
        return ResponseEntity.ok(rolAdminService.update(id, request));
    }

    @PutMapping("/{id}/toggle")
    public ResponseEntity<Rol> toggleEstado(@PathVariable Long id) {
        return ResponseEntity.ok(rolAdminService.toggleEstado(id));
    }
}
