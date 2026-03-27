package ec.com.textilpadilla.sistema.security.service.impl;

import ec.com.textilpadilla.sistema.common.exception.BusinessException;
import ec.com.textilpadilla.sistema.common.exception.ResourceNotFoundException;
import ec.com.textilpadilla.sistema.common.util.RoleNormalizer;
import ec.com.textilpadilla.sistema.security.entity.Rol;
import ec.com.textilpadilla.sistema.security.repository.RolRepository;
import ec.com.textilpadilla.sistema.security.service.RoleResolverService;
import org.springframework.stereotype.Service;

@Service
public class RoleResolverServiceImpl implements RoleResolverService {

    private final RolRepository rolRepository;

    public RoleResolverServiceImpl(RolRepository rolRepository) {
        this.rolRepository = rolRepository;
    }

    @Override
    public ResolvedRole resolve(String roleInput) {
        String normalizedRole = RoleNormalizer.normalize(roleInput);
        if (normalizedRole == null) {
            throw new BusinessException("INVALID_ROLE", "Rol invalido");
        }

        String codeWithoutPrefix = normalizedRole.substring("ROLE_".length());

        Rol rol = rolRepository.findByCodigoIgnoreCaseAndEstado(codeWithoutPrefix, "A")
                .or(() -> rolRepository.findByCodigoIgnoreCaseAndEstado(normalizedRole, "A"))
                .orElseThrow(() -> new ResourceNotFoundException("Rol no existe o esta inactivo: " + roleInput));

        return new ResolvedRole(rol, normalizedRole);
    }

    @Override
    public String toAuthority(Rol rol) {
        if (rol == null || rol.getCodigo() == null) return "ROLE_USER";
        return RoleNormalizer.normalize(rol.getCodigo());
    }
}
