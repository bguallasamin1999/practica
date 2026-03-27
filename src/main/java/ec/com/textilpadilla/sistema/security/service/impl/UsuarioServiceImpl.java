package ec.com.textilpadilla.sistema.security.service.impl;

import ec.com.textilpadilla.sistema.common.exception.BusinessException;
import ec.com.textilpadilla.sistema.common.exception.DuplicateResourceException;
import ec.com.textilpadilla.sistema.common.exception.ResourceNotFoundException;
import ec.com.textilpadilla.sistema.common.util.StringUtils;
import ec.com.textilpadilla.sistema.security.dto.CreateUserRequest;
import ec.com.textilpadilla.sistema.security.dto.RegisterRequest;
import ec.com.textilpadilla.sistema.security.dto.ResetPasswordRequest;
import ec.com.textilpadilla.sistema.security.dto.UpdateUserRequest;
import ec.com.textilpadilla.sistema.security.dto.UserResponse;
import ec.com.textilpadilla.sistema.security.entity.EstadoUsuario;
import ec.com.textilpadilla.sistema.security.entity.Usuario;
import ec.com.textilpadilla.sistema.security.mapper.UsuarioMapper;
import ec.com.textilpadilla.sistema.security.repository.UsuarioRepository;
import ec.com.textilpadilla.sistema.security.service.PasswordPolicyService;
import ec.com.textilpadilla.sistema.security.service.RoleResolverService;
import ec.com.textilpadilla.sistema.security.service.UsuarioService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class UsuarioServiceImpl implements UsuarioService {
    private static final Logger log = LoggerFactory.getLogger(UsuarioServiceImpl.class);
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final RoleResolverService roleResolverService;
    private final UsuarioMapper usuarioMapper;
    private final PasswordPolicyService passwordPolicyService;

    public UsuarioServiceImpl(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            RoleResolverService roleResolverService,
            UsuarioMapper usuarioMapper,
            PasswordPolicyService passwordPolicyService
    ) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.roleResolverService = roleResolverService;
        this.usuarioMapper = usuarioMapper;
        this.passwordPolicyService = passwordPolicyService;
    }

    @Override
    public List<UserResponse> listar() {
        return usuarioRepository.findAllWithRol().stream()
                .map(usuarioMapper::toUserResponse)
                .toList();
    }

    @Override
    public UserResponse crear(CreateUserRequest req) {
        if (usuarioRepository.existsByUsername(req.username())) {
            throw new DuplicateResourceException("Ya existe el usuario: " + req.username());
        }

        List<String> policyErrors = passwordPolicyService.validate(req.password());
        if (!policyErrors.isEmpty()) {
            throw new BusinessException("WEAK_PASSWORD", String.join(". ", policyErrors));
        }

        Usuario u = new Usuario();
        u.setUsername(req.username().trim());
        u.setPassword(passwordEncoder.encode(req.password()));
        u.setNombres(StringUtils.clean(req.nombres()));
        u.setApellidos(StringUtils.clean(req.apellidos()));
        u.setEmail(StringUtils.clean(req.email()));
        u.setTelefono(StringUtils.clean(req.telefono()));
        u.setCargo(StringUtils.clean(req.cargo()));
        var resolvedRole = roleResolverService.resolve(req.rol());
        u.setRol(resolvedRole.rol());
        u.setActivo(req.activo() != null ? req.activo() : true);
        u.setEstadoUsuario(EstadoUsuario.ACTIVE);
        u.setPasswordChangedAt(LocalDateTime.now());
        u.setPasswordExpiresAt(passwordPolicyService.calculateExpirationDate());

        Usuario saved = usuarioRepository.save(u);
        return usuarioMapper.toUserResponse(saved);
    }

    @Override
    public UserResponse actualizar(int id, UpdateUserRequest req) {
        Usuario u = usuarioRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Usuario", id));

        if (req.username() != null && !req.username().isBlank()) {
            String nextUsername = req.username().trim();
            if (!nextUsername.equalsIgnoreCase(u.getUsername()) && usuarioRepository.existsByUsername(nextUsername)) {
                throw new DuplicateResourceException("Ya existe el usuario: " + nextUsername);
            }
            u.setUsername(nextUsername);
        }
        if (req.rol() != null && !req.rol().isBlank()) {
            var resolvedRole = roleResolverService.resolve(req.rol());
            u.setRol(resolvedRole.rol());
        }
        if (req.nombres() != null) u.setNombres(StringUtils.clean(req.nombres()));
        if (req.apellidos() != null) u.setApellidos(StringUtils.clean(req.apellidos()));
        if (req.email() != null) u.setEmail(StringUtils.clean(req.email()));
        if (req.telefono() != null) u.setTelefono(StringUtils.clean(req.telefono()));
        if (req.cargo() != null) u.setCargo(StringUtils.clean(req.cargo()));
        if (req.activo() != null) u.setActivo(req.activo());

        Usuario saved = usuarioRepository.save(u);
        return usuarioMapper.toUserResponse(saved);
    }

    @Override
    public void resetPassword(int id, ResetPasswordRequest req) {
        Usuario u = usuarioRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Usuario", id));

        List<String> policyErrors = passwordPolicyService.validate(req.newPassword());
        if (!policyErrors.isEmpty()) {
            throw new BusinessException("WEAK_PASSWORD", String.join(". ", policyErrors));
        }

        u.setPassword(passwordEncoder.encode(req.newPassword()));
        u.setPasswordChangedAt(LocalDateTime.now());
        u.setPasswordExpiresAt(passwordPolicyService.calculateExpirationDate());
        usuarioRepository.save(u);
    }

    @Override
    public void eliminar(int id) {
        if (!usuarioRepository.existsById(id)) throw new ResourceNotFoundException("Usuario", id);
        usuarioRepository.deleteById(id);
    }

    @Override
    public boolean existsByUsername(String username) {
        return usuarioRepository.existsByUsername(username);
    }

    @Override
    public Usuario createUser(RegisterRequest req) {
        if (req == null || req.getUsername() == null || req.getUsername().isBlank()) {
            throw new BusinessException("VALIDATION_ERROR", "Username es obligatorio");
        }
        if (req.getPassword() == null || req.getPassword().isBlank()) {
            throw new BusinessException("VALIDATION_ERROR", "Password es obligatorio");
        }
        if (usuarioRepository.existsByUsername(req.getUsername().trim())) {
            throw new DuplicateResourceException("Ya existe el usuario: " + req.getUsername());
        }

        Usuario usuario = new Usuario();
        usuario.setUsername(req.getUsername().trim());
        usuario.setPassword(passwordEncoder.encode(req.getPassword()));
        usuario.setNombres(StringUtils.clean(req.getNombres()));
        usuario.setApellidos(StringUtils.clean(req.getApellidos()));
        usuario.setEmail(StringUtils.clean(req.getEmail()));
        usuario.setTelefono(StringUtils.clean(req.getTelefono()));
        usuario.setCargo(StringUtils.clean(req.getCargo()));
        String requestedRole = (req.getRol() == null || req.getRol().isBlank()) ? "ROLE_USER" : req.getRol();
        var resolvedRole = roleResolverService.resolve(requestedRole);
        usuario.setRol(resolvedRole.rol());
        usuario.setActivo(true);
        usuario.setEstadoUsuario(EstadoUsuario.ACTIVE);
        usuario.setPasswordChangedAt(LocalDateTime.now());
        usuario.setPasswordExpiresAt(passwordPolicyService.calculateExpirationDate());

        return usuarioRepository.save(usuario);
    }

    @Override
    public Optional<Usuario> findByUsername(String username) {
        return usuarioRepository.findByUsername(username);
    }

    @Override
    @Transactional
    public void markLastLogin(String username) {
        if (username == null || username.isBlank()) return;
        usuarioRepository.findByUsername(username).ifPresent(u -> u.setUltimoLoginAt(LocalDateTime.now()));
    }

    @Override
    @Transactional
    public Usuario saveDirectly(Usuario usuario) {
        return usuarioRepository.save(usuario);
    }

    @Override
    @Transactional
    public UserResponse changeStatus(int id, EstadoUsuario nuevoEstado, String motivo, String adminUsername) {
        Usuario u = usuarioRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Usuario", id));

        EstadoUsuario anterior = u.getEstadoUsuario();
        u.setEstadoUsuario(nuevoEstado);

        if (nuevoEstado == EstadoUsuario.ACTIVE) {
            u.setFailedLoginAttempts(0);
            u.setLockedUntil(null);
        }

        log.info("Estado de usuario id={} cambiado: {} -> {} por admin={}, motivo={}",
                id, anterior, nuevoEstado, adminUsername, motivo);

        Usuario saved = usuarioRepository.save(u);
        return usuarioMapper.toUserResponse(saved);
    }
}
