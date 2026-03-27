package ec.com.textilpadilla.sistema.security.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "usuario")
@Getter
@Setter
public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column(name = "nombres", length = 120)
    private String nombres;

    @Column(name = "apellidos", length = 120)
    private String apellidos;

    @Column(name = "email", length = 160)
    private String email;

    @Column(name = "telefono", length = 30)
    private String telefono;

    @Column(name = "cargo", length = 100)
    private String cargo;

    @Column(name = "ultimo_login_at")
    private LocalDateTime ultimoLoginAt;

    @Column(nullable = false)
    private Boolean activo = true;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_usuario", length = 20, columnDefinition = "varchar(20) default 'ACTIVE'")
    @Getter(lombok.AccessLevel.NONE)
    private EstadoUsuario estadoUsuario = EstadoUsuario.ACTIVE;

    @Column(name = "failed_login_attempts", columnDefinition = "int default 0")
    @Getter(lombok.AccessLevel.NONE)
    private Integer failedLoginAttempts = 0;

    @Column(name = "locked_until")
    private LocalDateTime lockedUntil;

    @Column(name = "password_changed_at")
    private LocalDateTime passwordChangedAt;

    @Column(name = "password_expires_at")
    private LocalDateTime passwordExpiresAt;

    @Column(name = "created_at", updatable = false, columnDefinition = "datetime2 default GETDATE()")
    private LocalDateTime createdAt;

    @Column(name = "updated_at", columnDefinition = "datetime2 default GETDATE()")
    private LocalDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_rol", nullable = false)
    private Rol rol;

    public Integer getFailedLoginAttempts() {
        return failedLoginAttempts != null ? failedLoginAttempts : 0;
    }

    public EstadoUsuario getEstadoUsuario() {
        return estadoUsuario != null ? estadoUsuario : EstadoUsuario.ACTIVE;
    }

    @PrePersist
    void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
        if (passwordChangedAt == null) passwordChangedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public boolean isLocked() {
        if (estadoUsuario == EstadoUsuario.LOCKED) {
            if (lockedUntil != null && LocalDateTime.now().isAfter(lockedUntil)) {
                return false;
            }
            return true;
        }
        return false;
    }

    public boolean isAccountNonLocked() {
        return !isLocked();
    }

    public boolean isPasswordExpired() {
        return passwordExpiresAt != null && LocalDateTime.now().isAfter(passwordExpiresAt);
    }
}
