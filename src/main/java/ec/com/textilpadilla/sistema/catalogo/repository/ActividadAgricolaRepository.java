package ec.com.textilpadilla.sistema.catalogo.repository;

import ec.com.textilpadilla.sistema.catalogo.entity.ActividadAgricola;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ActividadAgricolaRepository extends JpaRepository<ActividadAgricola, Long> {
    List<ActividadAgricola> findByActivoTrueOrderByOrdenAscNombreAsc();
}
