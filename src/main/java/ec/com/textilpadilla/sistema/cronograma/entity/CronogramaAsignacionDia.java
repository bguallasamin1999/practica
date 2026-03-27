package ec.com.textilpadilla.sistema.cronograma.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "cronograma_asignacion_dia", uniqueConstraints = {
        @UniqueConstraint(name = "uk_asignacion_persona_fecha_jornada", columnNames = {"id_detalle_persona", "fecha", "jornada"})
})
@Getter
@Setter
public class CronogramaAsignacionDia {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_asignacion_dia")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_detalle_persona", nullable = false)
    private CronogramaDetallePersona detallePersona;

    @Column(nullable = false)
    private LocalDate fecha;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private JornadaPlanificacion jornada = JornadaPlanificacion.COMPLETA;

    @Column(length = 500)
    private String observaciones;
}
