package ec.com.textilpadilla.sistema.security.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "rol_menu", schema = "sec")
public class RolMenu {

    @EmbeddedId
    private RolMenuId id;

    public RolMenu() {
    }

    public RolMenu(Long idRol, Long idMenu) {
        this.id = new RolMenuId(idRol, idMenu);
    }

    public RolMenuId getId() {
        return id;
    }

    public void setId(RolMenuId id) {
        this.id = id;
    }
}
