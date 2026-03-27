package ec.com.textilpadilla.sistema.security.service;

import ec.com.textilpadilla.sistema.security.entity.EstadoUsuario;
import ec.com.textilpadilla.sistema.security.entity.Usuario;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomUserDetailsService implements UserDetailsService {
    private final UsuarioService usuarioService;
    private final RoleResolverService roleResolverService;
    private final AccountLockoutService accountLockoutService;

    public CustomUserDetailsService(UsuarioService usuarioService,
                                    RoleResolverService roleResolverService,
                                    AccountLockoutService accountLockoutService) {
        this.usuarioService = usuarioService;
        this.roleResolverService = roleResolverService;
        this.accountLockoutService = accountLockoutService;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Usuario usuario = usuarioService.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + username));

        accountLockoutService.unlockIfExpired(usuario);

        String normalizedRole = roleResolverService.toAuthority(usuario.getRol());
        if (normalizedRole == null) normalizedRole = "ROLE_USER";

        List<GrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority(normalizedRole)
        );

        boolean enabled = usuario.getActivo() && usuario.getEstadoUsuario() != EstadoUsuario.SUSPENDED;
        boolean accountNonLocked = usuario.isAccountNonLocked();

        return new User(
                usuario.getUsername(),
                usuario.getPassword(),
                enabled,
                true,
                true,
                accountNonLocked,
                authorities);
    }
}
