package ec.com.textilpadilla.sistema.security.service.impl;

import ec.com.textilpadilla.sistema.security.dto.MenuDto;
import ec.com.textilpadilla.sistema.security.entity.Menu;
import ec.com.textilpadilla.sistema.security.entity.RolMenu;
import ec.com.textilpadilla.sistema.security.mapper.MenuMapper;
import ec.com.textilpadilla.sistema.security.repository.MenuRepository;
import ec.com.textilpadilla.sistema.security.repository.RolMenuRepository;
import ec.com.textilpadilla.sistema.security.service.RoleMenuService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RoleMenuServiceImpl implements RoleMenuService {
    private final RolMenuRepository rolMenuRepo;
    private final MenuRepository menuRepo;
    private final MenuMapper menuMapper;

    public RoleMenuServiceImpl(RolMenuRepository rolMenuRepo, MenuRepository menuRepo, MenuMapper menuMapper) {
        this.rolMenuRepo = rolMenuRepo;
        this.menuRepo = menuRepo;
        this.menuMapper = menuMapper;
    }

    @Override
    public List<Menu> getMenusByRole(Long idRol) {
        return menuRepo.findMenusByRol(idRol);
    }

    @Override
    public List<MenuDto> getMenuTreeByRole(Long idRol) {
        return menuMapper.buildTree(menuRepo.findMenusByRol(idRol));
    }

    @Override
    public List<Long> getMenuIds(Long idRol) {
        return rolMenuRepo.findMenuIdsByRol(idRol);
    }

    @Override
    @Transactional
    public void updateRoleMenus(Long idRol, List<Long> menuIds) {
        rolMenuRepo.deleteByIdRol(idRol);

        if (menuIds == null || menuIds.isEmpty()) return;

        for (Long idMenu : menuIds) {
            rolMenuRepo.save(new RolMenu(idRol, idMenu));
        }
    }
}
