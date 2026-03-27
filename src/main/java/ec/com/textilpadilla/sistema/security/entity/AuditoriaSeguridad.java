package ec.com.textilpadilla.sistema.security.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "auditoria_seguridad", schema = "sec", indexes = {
        @Index(name = "idx_audit_seg_tipo", columnList = "tipo_evento"),
        @Index(name = "idx_audit_seg_usuario", columnList = "username"),
        @Index(name = "idx_audit_seg_fecha", columnList = "created_at")
})
@Getter
@Setter
public class AuditoriaSeguridad {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_auditoria")
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_evento", nullable = false, length = 30)
    private TipoEventoSeguridad tipoEvento;

    @Column(nullable = false, length = 100)
    private String username;

    @Column(length = 500)
    private String descripcion;

    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    @Column(name = "user_agent", length = 500)
    private String userAgent;

    @Column(name = "target_user", length = 100)
    private String targetUser;

    @Column(name = "detalles", length = 2000)
    private String detalles;

    @Column(nullable = false)
    private Boolean exitoso = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
