package ec.com.textilpadilla.sistema.security.controller;

import ec.com.textilpadilla.sistema.common.exception.BusinessException;
import ec.com.textilpadilla.sistema.common.exception.ResourceNotFoundException;
import ec.com.textilpadilla.sistema.security.dto.*;
import ec.com.textilpadilla.sistema.security.entity.EstadoUsuario;
import ec.com.textilpadilla.sistema.security.entity.RefreshToken;
import ec.com.textilpadilla.sistema.security.entity.TipoEventoSeguridad;
import ec.com.textilpadilla.sistema.security.entity.Usuario;
import ec.com.textilpadilla.sistema.security.service.*;
import ec.com.textilpadilla.sistema.security.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final UsuarioService usuarioService;
    private final RoleResolverService roleResolverService;
    private final RefreshTokenService refreshTokenService;
    private final AuditoriaSeguridadService auditoriaService;
    private final AccountLockoutService accountLockoutService;
    private final PasswordPolicyService passwordPolicyService;
    private final PasswordEncoder passwordEncoder;

    public AuthController(AuthenticationManager authenticationManager,
                          JwtUtil jwtUtil,
                          UsuarioService usuarioService,
                          RoleResolverService roleResolverService,
                          RefreshTokenService refreshTokenService,
                          AuditoriaSeguridadService auditoriaService,
                          AccountLockoutService accountLockoutService,
                          PasswordPolicyService passwordPolicyService,
                          PasswordEncoder passwordEncoder) {
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
        this.usuarioService = usuarioService;
        this.roleResolverService = roleResolverService;
        this.refreshTokenService = refreshTokenService;
        this.auditoriaService = auditoriaService;
        this.accountLockoutService = accountLockoutService;
        this.passwordPolicyService = passwordPolicyService;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request, HttpServletRequest httpRequest) {
        String ip = extractIp(httpRequest);
        String ua = httpRequest.getHeader("User-Agent");

        try {
            var usuarioOpt = usuarioService.findByUsername(request.getUsername());
            if (usuarioOpt.isPresent()) {
                Usuario usuario = usuarioOpt.get();
                accountLockoutService.unlockIfExpired(usuario);

                if (accountLockoutService.isAccountLocked(usuario)) {
                    auditoriaService.registrarFallido(TipoEventoSeguridad.LOGIN_FAILED,
                            request.getUsername(), "Cuenta bloqueada", ip, ua);
                    return ResponseEntity.status(HttpStatus.FORBIDDEN)
                            .body(Map.of("code", "ACCOUNT_LOCKED",
                                    "message", "Cuenta bloqueada por multiples intentos fallidos. Intente mas tarde."));
                }

                if (usuario.getEstadoUsuario() == EstadoUsuario.SUSPENDED) {
                    auditoriaService.registrarFallido(TipoEventoSeguridad.LOGIN_FAILED,
                            request.getUsername(), "Cuenta suspendida", ip, ua);
                    return ResponseEntity.status(HttpStatus.FORBIDDEN)
                            .body(Map.of("code", "ACCOUNT_SUSPENDED", "message", "Cuenta suspendida. Contacte al administrador."));
                }
            }

            Authentication auth = new UsernamePasswordAuthenticationToken(
                    request.getUsername(), request.getPassword());
            authenticationManager.authenticate(auth);

            Usuario usuario = usuarioOpt
                    .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));

            accountLockoutService.resetFailedAttempts(usuario);

            String rol = roleResolverService.toAuthority(usuario.getRol());
            if (rol == null) rol = "ROLE_USER";

            usuarioService.markLastLogin(usuario.getUsername());
            String accessToken = jwtUtil.generateAccessToken(usuario.getUsername(), rol);
            RefreshToken refreshToken = refreshTokenService.createRefreshToken(usuario, ip, ua);

            auditoriaService.registrarExitoso(TipoEventoSeguridad.LOGIN_SUCCESS,
                    usuario.getUsername(), "Login exitoso", ip, ua);

            log.info("Login exitoso para usuario={}", usuario.getUsername());

            return ResponseEntity.ok(new AuthResponse(
                    accessToken,
                    refreshToken.getToken(),
                    usuario.getUsername(),
                    rol,
                    usuario.getEstadoUsuario().name(),
                    jwtUtil.getAccessTokenExpirationMs() / 1000,
                    usuario.isPasswordExpired()
            ));

        } catch (LockedException e) {
            auditoriaService.registrarFallido(TipoEventoSeguridad.LOGIN_FAILED,
                    request.getUsername(), "Cuenta bloqueada por Spring Security", ip, ua);
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("code", "ACCOUNT_LOCKED", "message", "Cuenta bloqueada"));

        } catch (BadCredentialsException e) {
            usuarioService.findByUsername(request.getUsername())
                    .ifPresent(u -> {
                        accountLockoutService.registerFailedAttempt(u);
                        if (u.isLocked()) {
                            auditoriaService.registrar(TipoEventoSeguridad.ACCOUNT_LOCKOUT,
                                    u.getUsername(), "Cuenta bloqueada por intentos fallidos",
                                    ip, ua, null, null, false);
                        }
                    });

            auditoriaService.registrarFallido(TipoEventoSeguridad.LOGIN_FAILED,
                    request.getUsername(), "Credenciales invalidas", ip, ua);

            log.warn("Login fallido para usuario={}", request.getUsername());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("code", "INVALID_CREDENTIALS", "message", "Credenciales invalidas"));
        }
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(@Valid @RequestBody RefreshTokenRequest request, HttpServletRequest httpRequest) {
        String ip = extractIp(httpRequest);
        String ua = httpRequest.getHeader("User-Agent");

        RefreshToken refreshToken = refreshTokenService.validateAndGet(request.refreshToken());
        Usuario usuario = refreshToken.getUsuario();

        String rol = roleResolverService.toAuthority(usuario.getRol());
        if (rol == null) rol = "ROLE_USER";

        String newAccessToken = jwtUtil.generateAccessToken(usuario.getUsername(), rol);

        auditoriaService.registrarExitoso(TipoEventoSeguridad.TOKEN_REFRESH,
                usuario.getUsername(), "Token renovado", ip, ua);

        return ResponseEntity.ok(new AuthResponse(
                newAccessToken,
                refreshToken.getToken(),
                usuario.getUsername(),
                rol,
                usuario.getEstadoUsuario().name(),
                jwtUtil.getAccessTokenExpirationMs() / 1000,
                usuario.isPasswordExpired()
        ));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(@Valid @RequestBody RefreshTokenRequest request, HttpServletRequest httpRequest) {
        String ip = extractIp(httpRequest);
        String ua = httpRequest.getHeader("User-Agent");

        refreshTokenService.revokeToken(request.refreshToken());

        String username = "unknown";
        Authentication auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated()) {
            username = auth.getName();
        }

        auditoriaService.registrarExitoso(TipoEventoSeguridad.LOGOUT, username, "Logout exitoso", ip, ua);

        return ResponseEntity.ok(Map.of("message", "Sesion cerrada correctamente"));
    }

    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(@Valid @RequestBody ChangePasswordRequest request,
                                            Authentication authentication, HttpServletRequest httpRequest) {
        String username = authentication.getName();
        String ip = extractIp(httpRequest);
        String ua = httpRequest.getHeader("User-Agent");

        Usuario usuario = usuarioService.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));

        if (!passwordEncoder.matches(request.currentPassword(), usuario.getPassword())) {
            auditoriaService.registrarFallido(TipoEventoSeguridad.PASSWORD_CHANGED,
                    username, "Contrasena actual incorrecta", ip, ua);
            throw new BusinessException("INVALID_PASSWORD", "La contrasena actual es incorrecta");
        }

        List<String> policyErrors = passwordPolicyService.validate(request.newPassword());
        if (!policyErrors.isEmpty()) {
            throw new BusinessException("WEAK_PASSWORD", String.join(". ", policyErrors));
        }

        usuario.setPassword(passwordEncoder.encode(request.newPassword()));
        usuario.setPasswordChangedAt(java.time.LocalDateTime.now());
        usuario.setPasswordExpiresAt(passwordPolicyService.calculateExpirationDate());
        usuarioService.saveDirectly(usuario);

        refreshTokenService.revokeAllUserTokens(usuario.getId());

        auditoriaService.registrarExitoso(TipoEventoSeguridad.PASSWORD_CHANGED,
                username, "Contrasena cambiada exitosamente", ip, ua);

        return ResponseEntity.ok(Map.of("message", "Contrasena actualizada correctamente"));
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest req, HttpServletRequest httpRequest) {
        String ip = extractIp(httpRequest);
        String ua = httpRequest.getHeader("User-Agent");

        List<String> policyErrors = passwordPolicyService.validate(req.getPassword());
        if (!policyErrors.isEmpty()) {
            throw new BusinessException("WEAK_PASSWORD", String.join(". ", policyErrors));
        }

        usuarioService.createUser(req);

        auditoriaService.registrarExitoso(TipoEventoSeguridad.USER_CREATED,
                req.getUsername(), "Usuario registrado", ip, ua);

        log.info("Usuario registrado: {}", req.getUsername());
        return ResponseEntity.ok(Map.of("message", "Usuario creado correctamente"));
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(Authentication authentication) {
        String username = authentication.getName();

        Usuario usuario = usuarioService.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));

        String rol = roleResolverService.toAuthority(usuario.getRol());
        if (rol == null) rol = "ROLE_USER";

        return ResponseEntity.ok(new MeResponse(usuario.getUsername(), rol));
    }

    @GetMapping("/password-policy")
    public ResponseEntity<PasswordPolicyDto> getPasswordPolicy() {
        return ResponseEntity.ok(passwordPolicyService.getPolicy());
    }

    private String extractIp(HttpServletRequest request) {
        String xff = request.getHeader("X-Forwarded-For");
        if (xff != null && !xff.isBlank()) {
            return xff.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
