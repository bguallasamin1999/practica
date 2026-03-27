package ec.com.textilpadilla.sistema.security.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "menu", schema = "sec")
@Getter
@Setter
public class Menu {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_menu")
    private Long idMenu;

    @Column(name = "parent_id")
    private Long parentId;

    @Column(name = "label")
    private String label;

    @Column(name = "icon")
    private String icon;

    @Column(name = "route")
    private String route;

    @Column(name = "orden")
    private Integer orden;

    @Column(name = "visible")
    private Boolean visible;

    @Column(name = "estado", columnDefinition = "char(1)", nullable = false)
    private String estado;
}
