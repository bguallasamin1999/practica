package ec.com.textilpadilla.sistema.cronograma.repository;

import ec.com.textilpadilla.sistema.cronograma.entity.CronogramaAsignacionDia;
import ec.com.textilpadilla.sistema.cronograma.entity.EstadoCronograma;
import ec.com.textilpadilla.sistema.cronograma.entity.JornadaPlanificacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;

public interface CronogramaAsignacionDiaRepository extends JpaRepository<CronogramaAsignacionDia, Long> {
    @Query("""
            select count(a) > 0
            from CronogramaAsignacionDia a
            join a.detallePersona p
            join p.detalleActividad da
            join da.cronograma c
            where p.trabajador.id = :trabajadorId
              and a.fecha = :fecha
              and a.jornada = :jornada
              and c.estado <> :estadoCerrado
              and (:cronogramaId is null or c.id <> :cronogramaId)
            """)
    boolean existsConflict(
            @Param("trabajadorId") Long trabajadorId,
            @Param("fecha") LocalDate fecha,
            @Param("jornada") JornadaPlanificacion jornada,
            @Param("cronogramaId") Long cronogramaId,
            @Param("estadoCerrado") EstadoCronograma estadoCerrado
    );
}
