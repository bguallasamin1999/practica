package ec.com.textilpadilla.sistema.cronograma.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "auditoria_cronograma")
@Getter
@Setter
public class AuditoriaCronograma {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_auditoria")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_cronograma", nullable = false)
    private Cronograma cronograma;

    @Column(nullable = false, length = 50)
    private String accion;

    @Column(nullable = false, length = 120)
    private String usuario;

    @Column(nullable = false, length = 1000)
    private String descripcion;

    @Column(length = 4000)
    private String payload;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
