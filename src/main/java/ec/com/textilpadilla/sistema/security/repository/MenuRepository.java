package ec.com.textilpadilla.sistema.security.repository;

import ec.com.textilpadilla.sistema.security.entity.Menu;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface MenuRepository extends JpaRepository<Menu, Long> {
    @Query("""
                select m
                from Menu m
                where m.estado = 'A'
                  and m.visible = true
                  and m.idMenu in (
                      select rm.id.idMenu
                      from RolMenu rm
                      where rm.id.idRol = :idRol
                  )
                order by m.orden asc
            """)
    List<Menu> findMenusByRol(@Param("idRol") Long idRol);

    @Query("""
                select m
                from Menu m
                where m.estado = 'A'
                  and (
                        m.route like '/app/security%'
                        or m.route like '/security%'
                        or lower(m.label) like '%seguridad%'
                  )
                order by m.orden asc
            """)
    List<Menu> findSecurityModuleMenus();

    Optional<Menu> findFirstByRouteAndEstado(String route, String estado);
}
