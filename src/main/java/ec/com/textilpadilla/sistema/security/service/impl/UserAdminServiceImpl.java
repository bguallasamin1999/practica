package ec.com.textilpadilla.sistema.security.service.impl;

import ec.com.textilpadilla.sistema.common.exception.ResourceNotFoundException;
import ec.com.textilpadilla.sistema.common.util.RoleNormalizer;
import ec.com.textilpadilla.sistema.security.dto.UserDto;
import ec.com.textilpadilla.sistema.security.entity.Usuario;
import ec.com.textilpadilla.sistema.security.mapper.UsuarioMapper;
import ec.com.textilpadilla.sistema.security.repository.UsuarioRepository;
import ec.com.textilpadilla.sistema.security.service.RoleResolverService;
import ec.com.textilpadilla.sistema.security.service.UserAdminService;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

@Service
public class UserAdminServiceImpl implements UserAdminService {
    private static final Logger log = LoggerFactory.getLogger(UserAdminServiceImpl.class);
    private final UsuarioRepository usuarioRepository;
    private final RoleResolverService roleResolverService;
    private final UsuarioMapper usuarioMapper;

    public UserAdminServiceImpl(UsuarioRepository usuarioRepository,
                                RoleResolverService roleResolverService,
                                UsuarioMapper usuarioMapper) {
        this.usuarioRepository = usuarioRepository;
        this.roleResolverService = roleResolverService;
        this.usuarioMapper = usuarioMapper;
    }

    @Override
    public List<UserDto> list() {
        return usuarioRepository.findAllWithRol().stream()
                .map(usuarioMapper::toUserDto)
                .toList();
    }

    @Override
    public Page<UserDto> listPage(String q, String rol, Boolean activo, int page, int size, String sort) {
        String sortField = parseSortField(sort);
        Sort.Direction direction = parseSortDirection(sort);
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortField));

        Specification<Usuario> spec = (root, cq, cb) -> cb.conjunction();

        if (q != null && !q.isBlank()) {
            String query = "%" + q.trim().toLowerCase(Locale.ROOT) + "%";
            spec = spec.and((root, cq, cb) -> cb.or(
                    cb.like(cb.lower(root.get("username")), query),
                    cb.like(cb.lower(cb.coalesce(root.get("nombres"), "")), query),
                    cb.like(cb.lower(cb.coalesce(root.get("apellidos"), "")), query),
                    cb.like(cb.lower(cb.coalesce(root.get("email"), "")), query),
                    cb.like(cb.lower(cb.coalesce(root.get("cargo"), "")), query)
            ));
        }

        if (rol != null && !rol.isBlank()) {
            String normalizedRole = RoleNormalizer.normalize(rol);
            String roleCode = normalizedRole == null ? null : normalizedRole.replaceFirst("^ROLE_", "");
            if (roleCode != null) {
                String expected = roleCode.toUpperCase(Locale.ROOT);
                spec = spec.and((root, cq, cb) -> cb.equal(
                        cb.upper(root.join("rol").get("codigo")),
                        expected
                ));
            }
        }

        if (activo != null) {
            spec = spec.and((root, cq, cb) -> cb.equal(root.get("activo"), activo));
        }

        return usuarioRepository.findAll(spec, pageable).map(usuarioMapper::toUserDto);
    }

    @Override
    @Transactional
    public UserDto setActive(int id, boolean value) {
        Usuario u = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", id));
        u.setActivo(value);
        return usuarioMapper.toUserDto(u);
    }

    @Override
    @Transactional
    public UserDto setRole(int id, String rol) {
        Usuario u = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", id));
        var resolvedRole = roleResolverService.resolve(rol);
        u.setRol(resolvedRole.rol());
        return usuarioMapper.toUserDto(u);
    }

    private String parseSortField(String sort) {
        if (sort == null || sort.isBlank()) return "username";
        String field = sort.split(",")[0].trim();
        return switch (field) {
            case "username", "nombres", "apellidos", "email", "cargo", "ultimoLoginAt", "activo", "id" -> field;
            default -> "username";
        };
    }

    private Sort.Direction parseSortDirection(String sort) {
        if (sort == null || sort.isBlank()) return Sort.Direction.ASC;
        String[] parts = sort.split(",");
        if (parts.length < 2) return Sort.Direction.ASC;
        return "desc".equalsIgnoreCase(parts[1].trim()) ? Sort.Direction.DESC : Sort.Direction.ASC;
    }
}
