package ec.com.textilpadilla.sistema.security.controller;

import ec.com.textilpadilla.sistema.common.exception.ResourceNotFoundException;
import ec.com.textilpadilla.sistema.security.entity.Menu;
import ec.com.textilpadilla.sistema.security.repository.MenuRepository;
import ec.com.textilpadilla.sistema.security.repository.RolRepository;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/app")
public class MenuAppController {
    private final MenuRepository menuRepo;
    private final RolRepository rolRepo;

    public MenuAppController(MenuRepository menuRepo, RolRepository rolRepo) {
        this.menuRepo = menuRepo;
        this.rolRepo = rolRepo;
    }

    @GetMapping("/menus")
    public List<Menu> myMenus(Authentication auth) {
        String roleCode = auth.getAuthorities().stream()
                .map(a -> a.getAuthority())
                .filter(a -> a != null && a.startsWith("ROLE_"))
                .map(a -> a.substring(5))
                .findFirst()
                .orElse("USER");

        Long idRol = rolRepo.findByCodigoIgnoreCaseAndEstado(roleCode, "A")
                .map(r -> r.getIdRol())
                .orElseThrow(() -> new ResourceNotFoundException("Rol no configurado: " + roleCode));

        List<Menu> menus = new ArrayList<>(menuRepo.findMenusByRol(idRol));
        if (!menus.isEmpty()) return menus;

        menuRepo.findFirstByRouteAndEstado("/app/home", "A").ifPresent(menus::add);
        return menus;
    }
}
