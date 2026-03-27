package ec.com.textilpadilla.sistema.security.repository;

import ec.com.textilpadilla.sistema.security.entity.RolMenu;
import ec.com.textilpadilla.sistema.security.entity.RolMenuId;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface RolMenuRepository extends JpaRepository<RolMenu, RolMenuId> {
    @Query("select rm.id.idMenu from RolMenu rm where rm.id.idRol = :idRol")
    List<Long> findMenuIdsByRol(@Param("idRol") Long idRol);

    @Modifying
    @Transactional
    @Query("delete from RolMenu rm where rm.id.idRol = :idRol")
    void deleteByIdRol(@Param("idRol") Long idRol);
}
