package ec.com.textilpadilla.sistema.security.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "rol", schema = "sec")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Rol {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_rol")
    private Long idRol;

    @Column(name = "codigo")
    private String codigo;

    @Column(name = "nombre")
    private String nombre;

    @Column(name = "estado", length = 1, nullable = false)
    private String estado;
}
