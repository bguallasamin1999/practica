package ec.com.textilpadilla.sistema.catalogo.repository;

import ec.com.textilpadilla.sistema.catalogo.entity.Lote;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LoteRepository extends JpaRepository<Lote, Long> {
    List<Lote> findByHaciendaIdAndActivoTrueOrderByNombreAsc(Long haciendaId);
}
