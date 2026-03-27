package ec.com.textilpadilla.sistema.cronograma.entity;

import ec.com.textilpadilla.sistema.catalogo.entity.Empresa;
import ec.com.textilpadilla.sistema.catalogo.entity.Hacienda;
import ec.com.textilpadilla.sistema.catalogo.entity.PeriodoPlanificacion;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "cronograma", uniqueConstraints = {
        @UniqueConstraint(name = "uk_cronograma_hacienda_periodo", columnNames = {"id_hacienda", "id_periodo"})
})
@Getter
@Setter
public class Cronograma {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_cronograma")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_empresa", nullable = false)
    private Empresa empresa;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_hacienda", nullable = false)
    private Hacienda hacienda;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_periodo", nullable = false)
    private PeriodoPlanificacion periodo;

    @Column(nullable = false, length = 160)
    private String responsable;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoCronograma estado = EstadoCronograma.BORRADOR;

    @Column(name = "observacion_general", length = 1000)
    private String observacionGeneral;

    @Column(name = "creado_por", nullable = false, length = 120)
    private String creadoPor;

    @Column(name = "modificado_por", nullable = false, length = 120)
    private String modificadoPor;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "approved_at")
    private LocalDateTime approvedAt;

    @Column(name = "approved_by", length = 120)
    private String approvedBy;

    @OneToMany(mappedBy = "cronograma", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("orden asc, id asc")
    private List<CronogramaDetalleActividad> actividades = new ArrayList<>();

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
