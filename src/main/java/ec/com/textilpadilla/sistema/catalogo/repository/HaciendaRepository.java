package ec.com.textilpadilla.sistema.catalogo.repository;

import ec.com.textilpadilla.sistema.catalogo.entity.Hacienda;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HaciendaRepository extends JpaRepository<Hacienda, Long> {
    List<Hacienda> findByActivoTrueOrderByNombreAsc();
    List<Hacienda> findByEmpresaIdAndActivoTrueOrderByNombreAsc(Long empresaId);
}
