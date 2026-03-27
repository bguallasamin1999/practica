package ec.com.textilpadilla.sistema.security.entity;

import jakarta.persistence.*;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class RolMenuId implements Serializable {

    @Column(name = "id_rol")
    private Long idRol;

    @Column(name = "id_menu")
    private Long idMenu;

    public RolMenuId() {
    }

    public RolMenuId(Long idRol, Long idMenu) {
        this.idRol = idRol;
        this.idMenu = idMenu;
    }

    public Long getIdRol() { return idRol; }
    public void setIdRol(Long idRol) { this.idRol = idRol; }
    public Long getIdMenu() { return idMenu; }
    public void setIdMenu(Long idMenu) { this.idMenu = idMenu; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof RolMenuId that)) return false;
        return Objects.equals(idRol, that.idRol) && Objects.equals(idMenu, that.idMenu);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idRol, idMenu);
    }
}
