package ec.com.textilpadilla.sistema.catalogo.repository;

import ec.com.textilpadilla.sistema.catalogo.entity.PeriodoPlanificacion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PeriodoPlanificacionRepository extends JpaRepository<PeriodoPlanificacion, Long> {
    List<PeriodoPlanificacion> findByActivoTrueOrderByAnioDescMesDesc();
    Optional<PeriodoPlanificacion> findByAnioAndMes(Integer anio, Integer mes);
}
