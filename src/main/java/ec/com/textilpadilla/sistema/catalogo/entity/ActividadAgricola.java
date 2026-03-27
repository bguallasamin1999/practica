package ec.com.textilpadilla.sistema.catalogo.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "actividad")
@Getter
@Setter
public class ActividadAgricola {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_actividad")
    private Long id;

    @Column(nullable = false, length = 160, unique = true)
    private String nombre;

    @Column(name = "color_hex", nullable = false, length = 10)
    private String colorHex = "#2E7D32";

    @Column(nullable = false)
    private Integer orden = 0;

    @Column(nullable = false)
    private Boolean critica = false;

    @Column(nullable = false)
    private Boolean activo = true;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
