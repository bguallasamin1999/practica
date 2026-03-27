package ec.com.textilpadilla.sistema.security.service;

import ec.com.textilpadilla.sistema.security.entity.Rol;

public interface RoleResolverService {
    ResolvedRole resolve(String roleInput);
    String toAuthority(Rol rol);

    record ResolvedRole(Rol rol, String normalizedRole) {
    }
}
