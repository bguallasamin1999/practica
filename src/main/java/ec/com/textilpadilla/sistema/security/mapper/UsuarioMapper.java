package ec.com.textilpadilla.sistema.security.mapper;

import ec.com.textilpadilla.sistema.security.dto.UserDto;
import ec.com.textilpadilla.sistema.security.dto.UserResponse;
import ec.com.textilpadilla.sistema.security.entity.Usuario;
import ec.com.textilpadilla.sistema.security.service.RoleResolverService;
import org.springframework.stereotype.Component;

@Component
public class UsuarioMapper {

    private final RoleResolverService roleResolverService;

    public UsuarioMapper(RoleResolverService roleResolverService) {
        this.roleResolverService = roleResolverService;
    }

    public UserResponse toUserResponse(Usuario u) {
        return new UserResponse(
                u.getId(),
                u.getUsername(),
                u.getNombres(),
                u.getApellidos(),
                u.getEmail(),
                u.getTelefono(),
                u.getCargo(),
                u.getUltimoLoginAt(),
                u.getRol().getIdRol(),
                roleResolverService.toAuthority(u.getRol()),
                u.getRol().getNombre(),
                u.getActivo()
        );
    }

    public UserDto toUserDto(Usuario u) {
        return new UserDto(
                u.getId(),
                u.getUsername(),
                u.getNombres(),
                u.getApellidos(),
                u.getEmail(),
                u.getTelefono(),
                u.getCargo(),
                u.getUltimoLoginAt(),
                u.getRol().getIdRol(),
                roleResolverService.toAuthority(u.getRol()),
                u.getRol().getNombre(),
                u.getActivo()
        );
    }
}
