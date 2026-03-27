package ec.com.textilpadilla.sistema.cronograma.entity;

import ec.com.textilpadilla.sistema.catalogo.entity.ActividadAgricola;
import ec.com.textilpadilla.sistema.catalogo.entity.Lote;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "cronograma_detalle_actividad")
@Getter
@Setter
public class CronogramaDetalleActividad {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_detalle_actividad")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_cronograma", nullable = false)
    private Cronograma cronograma;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_lote", nullable = false)
    private Lote lote;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_actividad", nullable = false)
    private ActividadAgricola actividad;

    @Column(nullable = false)
    private Integer orden = 0;

    @Column(precision = 12, scale = 2, nullable = false)
    private BigDecimal hectareas = BigDecimal.ZERO;

    @Column(nullable = false)
    private Integer plantas = 0;

    @Column(name = "color_hex", nullable = false, length = 10)
    private String colorHex;

    @Column(length = 1000)
    private String observaciones;

    @OneToMany(mappedBy = "detalleActividad", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("orden asc, id asc")
    private List<CronogramaDetallePersona> personas = new ArrayList<>();
}
