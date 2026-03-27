package ec.com.textilpadilla.sistema.security.service.impl;

import ec.com.textilpadilla.sistema.common.exception.DuplicateResourceException;
import ec.com.textilpadilla.sistema.common.exception.ResourceNotFoundException;
import ec.com.textilpadilla.sistema.security.dto.RolRequest;
import ec.com.textilpadilla.sistema.security.entity.Rol;
import ec.com.textilpadilla.sistema.security.repository.RolRepository;
import ec.com.textilpadilla.sistema.security.service.RolAdminService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class RolAdminServiceImpl implements RolAdminService {
    private static final Logger log = LoggerFactory.getLogger(RolAdminServiceImpl.class);
    private final RolRepository rolRepository;

    public RolAdminServiceImpl(RolRepository rolRepository) {
        this.rolRepository = rolRepository;
    }

    @Override
    public List<Rol> listAll() {
        return rolRepository.findAllOrdered();
    }

    @Override
    public List<Rol> listActive() {
        return rolRepository.findAllActive();
    }

    @Override
    @Transactional
    public Rol create(RolRequest request) {
        String codigo = request.codigo().trim().toUpperCase(Locale.ROOT);
        if (rolRepository.existsByCodigoIgnoreCase(codigo)) {
            throw new DuplicateResourceException("Ya existe un rol con el codigo: " + codigo);
        }

        Rol rol = new Rol();
        rol.setCodigo(codigo);
        rol.setNombre(request.nombre().trim());
        rol.setEstado("A");

        log.info("Rol creado: {}", codigo);
        return rolRepository.save(rol);
    }

    @Override
    @Transactional
    public Rol update(Long id, RolRequest request) {
        Rol rol = rolRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rol", id));

        String codigo = request.codigo().trim().toUpperCase(Locale.ROOT);
        if (!codigo.equalsIgnoreCase(rol.getCodigo()) && rolRepository.existsByCodigoIgnoreCase(codigo)) {
            throw new DuplicateResourceException("Ya existe un rol con el codigo: " + codigo);
        }

        rol.setCodigo(codigo);
        rol.setNombre(request.nombre().trim());

        log.info("Rol actualizado: id={} codigo={}", id, codigo);
        return rolRepository.save(rol);
    }

    @Override
    @Transactional
    public Rol toggleEstado(Long id) {
        Rol rol = rolRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rol", id));

        rol.setEstado("A".equals(rol.getEstado()) ? "I" : "A");
        log.info("Rol id={} estado cambiado a {}", id, rol.getEstado());
        return rolRepository.save(rol);
    }
}
