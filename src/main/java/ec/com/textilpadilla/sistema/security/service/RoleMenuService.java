package ec.com.textilpadilla.sistema.security.service;

import ec.com.textilpadilla.sistema.security.dto.MenuDto;
import ec.com.textilpadilla.sistema.security.entity.Menu;

import java.util.List;

public interface RoleMenuService {
    List<Menu> getMenusByRole(Long idRol);
    List<MenuDto> getMenuTreeByRole(Long idRol);
    List<Long> getMenuIds(Long idRol);
    void updateRoleMenus(Long idRol, List<Long> menuIds);
}
