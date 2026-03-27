package ec.com.textilpadilla.sistema.cronograma.repository;

import ec.com.textilpadilla.sistema.cronograma.entity.Cronograma;
import ec.com.textilpadilla.sistema.cronograma.entity.EstadoCronograma;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface CronogramaRepository extends JpaRepository<Cronograma, Long>, JpaSpecificationExecutor<Cronograma> {
    boolean existsByHaciendaIdAndPeriodoId(Long haciendaId, Long periodoId);

    boolean existsByHaciendaIdAndPeriodoIdAndIdNot(Long haciendaId, Long periodoId, Long id);

    @Override
    @EntityGraph(attributePaths = {
            "empresa",
            "hacienda",
            "periodo",
            "actividades",
            "actividades.actividad",
            "actividades.lote",
            "actividades.personas",
            "actividades.personas.trabajador",
            "actividades.personas.dias"
    })
    Optional<Cronograma> findById(Long id);

    long countByEstado(EstadoCronograma estado);
}
