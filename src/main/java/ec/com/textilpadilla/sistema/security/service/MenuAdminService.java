package ec.com.textilpadilla.sistema.security.service;

import ec.com.textilpadilla.sistema.security.dto.MenuRequest;
import ec.com.textilpadilla.sistema.security.entity.Menu;

import java.util.List;

public interface MenuAdminService {
    List<Menu> listAll();
    Menu create(MenuRequest request);
    Menu update(Long id, MenuRequest request);
    Menu toggleEstado(Long id);
}
