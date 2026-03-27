package ec.com.textilpadilla.sistema.security.repository;

import ec.com.textilpadilla.sistema.security.entity.Rol;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface RolRepository extends JpaRepository<Rol, Long> {
    @Query("SELECT r FROM Rol r WHERE r.estado='A' ORDER BY r.nombre")
    List<Rol> findAllActive();

    Optional<Rol> findByCodigoIgnoreCaseAndEstado(String codigo, String estado);

    boolean existsByCodigoIgnoreCase(String codigo);

    @Query("SELECT r FROM Rol r ORDER BY r.nombre")
    List<Rol> findAllOrdered();
}
