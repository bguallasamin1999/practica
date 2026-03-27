package ec.com.textilpadilla.sistema.cronograma.entity;

import ec.com.textilpadilla.sistema.catalogo.entity.Trabajador;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "cronograma_detalle_persona")
@Getter
@Setter
public class CronogramaDetallePersona {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_detalle_persona")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_detalle_actividad", nullable = false)
    private CronogramaDetalleActividad detalleActividad;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_trabajador", nullable = false)
    private Trabajador trabajador;

    @Column(nullable = false)
    private Integer orden = 0;

    @Column(length = 1000)
    private String observaciones;

    @OneToMany(mappedBy = "detallePersona", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("fecha asc")
    private List<CronogramaAsignacionDia> dias = new ArrayList<>();
}
