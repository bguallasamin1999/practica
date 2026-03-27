package ec.com.textilpadilla.sistema.security.service.impl;

import ec.com.textilpadilla.sistema.common.exception.BusinessException;
import ec.com.textilpadilla.sistema.common.exception.ResourceNotFoundException;
import ec.com.textilpadilla.sistema.security.dto.MenuRequest;
import ec.com.textilpadilla.sistema.security.entity.Menu;
import ec.com.textilpadilla.sistema.security.repository.MenuRepository;
import ec.com.textilpadilla.sistema.security.service.MenuAdminService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MenuAdminServiceImpl implements MenuAdminService {
    private static final Logger log = LoggerFactory.getLogger(MenuAdminServiceImpl.class);
    private final MenuRepository menuRepository;

    public MenuAdminServiceImpl(MenuRepository menuRepository) {
        this.menuRepository = menuRepository;
    }

    @Override
    public List<Menu> listAll() {
        return menuRepository.findAll(Sort.by("orden", "label"));
    }

    @Override
    @Transactional
    public Menu create(MenuRequest request) {
        if (request.parentId() != null && !menuRepository.existsById(request.parentId())) {
            throw new ResourceNotFoundException("Menu padre", request.parentId());
        }

        Menu menu = new Menu();
        applyRequest(menu, request);
        menu.setEstado("A");

        Menu saved = menuRepository.save(menu);
        log.info("Menu creado: id={} label={}", saved.getIdMenu(), saved.getLabel());
        return saved;
    }

    @Override
    @Transactional
    public Menu update(Long id, MenuRequest request) {
        Menu menu = menuRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Menu", id));

        if (request.parentId() != null) {
            if (request.parentId().equals(id)) {
                throw new BusinessException("INVALID_PARENT", "Un menu no puede ser padre de si mismo");
            }
            if (!menuRepository.existsById(request.parentId())) {
                throw new ResourceNotFoundException("Menu padre", request.parentId());
            }
        }

        applyRequest(menu, request);

        Menu saved = menuRepository.save(menu);
        log.info("Menu actualizado: id={} label={}", id, saved.getLabel());
        return saved;
    }

    @Override
    @Transactional
    public Menu toggleEstado(Long id) {
        Menu menu = menuRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Menu", id));

        menu.setEstado("A".equals(menu.getEstado()) ? "I" : "A");
        log.info("Menu id={} estado cambiado a {}", id, menu.getEstado());
        return menuRepository.save(menu);
    }

    private void applyRequest(Menu menu, MenuRequest request) {
        menu.setParentId(request.parentId());
        menu.setLabel(request.label().trim());
        menu.setIcon(request.icon() != null ? request.icon().trim() : null);
        menu.setRoute(request.route() != null ? request.route().trim() : null);
        menu.setOrden(request.orden() != null ? request.orden() : 0);
        menu.setVisible(request.visible() != null ? request.visible() : true);
    }
}
