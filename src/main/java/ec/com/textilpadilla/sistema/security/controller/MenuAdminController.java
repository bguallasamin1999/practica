package ec.com.textilpadilla.sistema.security.controller;

import ec.com.textilpadilla.sistema.security.dto.MenuDto;
import ec.com.textilpadilla.sistema.security.dto.MenuRequest;
import ec.com.textilpadilla.sistema.security.entity.Menu;
import ec.com.textilpadilla.sistema.security.service.MenuAdminService;
import ec.com.textilpadilla.sistema.security.service.RoleMenuService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasAnyRole('ADMIN','SEGURIDAD')")
public class MenuAdminController {
    private final MenuAdminService menuAdminService;
    private final RoleMenuService roleMenuService;

    public MenuAdminController(MenuAdminService menuAdminService, RoleMenuService roleMenuService) {
        this.menuAdminService = menuAdminService;
        this.roleMenuService = roleMenuService;
    }

    @GetMapping("/menus")
    public List<Menu> getAllMenus() {
        return menuAdminService.listAll();
    }

    @PostMapping("/menus")
    public ResponseEntity<Menu> createMenu(@Valid @RequestBody MenuRequest request) {
        return ResponseEntity.ok(menuAdminService.create(request));
    }

    @PutMapping("/menus/{id}")
    public ResponseEntity<Menu> updateMenu(@PathVariable Long id, @Valid @RequestBody MenuRequest request) {
        return ResponseEntity.ok(menuAdminService.update(id, request));
    }

    @PutMapping("/menus/{id}/toggle")
    public ResponseEntity<Menu> toggleMenuEstado(@PathVariable Long id) {
        return ResponseEntity.ok(menuAdminService.toggleEstado(id));
    }

    @GetMapping("/modules/security/menus")
    public List<Menu> getSecurityModuleMenus() {
        return menuAdminService.listAll();
    }

    @GetMapping("/roles/{idRol}/menu-ids")
    public List<Long> getMenuIds(@PathVariable Long idRol) {
        return roleMenuService.getMenuIds(idRol);
    }

    @GetMapping("/roles/{idRol}/menus/ids")
    public List<Long> getMenuIdsCompat(@PathVariable Long idRol) {
        return roleMenuService.getMenuIds(idRol);
    }

    @GetMapping("/roles/{idRol}/menus")
    public List<Menu> getMenusByRole(@PathVariable Long idRol) {
        return roleMenuService.getMenusByRole(idRol);
    }

    @GetMapping("/roles/{idRol}/menus/tree")
    public List<MenuDto> getMenuTreeByRole(@PathVariable Long idRol) {
        return roleMenuService.getMenuTreeByRole(idRol);
    }

    @PutMapping("/roles/{idRol}/menus")
    public ResponseEntity<Void> updateRoleMenus(@PathVariable Long idRol, @RequestBody List<Long> menuIds) {
        roleMenuService.updateRoleMenus(idRol, menuIds);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/roles/{idRol}/menus")
    public ResponseEntity<Void> saveRoleMenus(@PathVariable Long idRol, @RequestBody List<Long> menuIds) {
        roleMenuService.updateRoleMenus(idRol, menuIds);
        return ResponseEntity.ok().build();
    }
}
