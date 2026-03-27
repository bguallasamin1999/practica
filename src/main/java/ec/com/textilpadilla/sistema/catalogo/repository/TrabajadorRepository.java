package ec.com.textilpadilla.sistema.catalogo.repository;

import ec.com.textilpadilla.sistema.catalogo.entity.Trabajador;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TrabajadorRepository extends JpaRepository<Trabajador, Long> {
    List<Trabajador> findByActivoTrueOrderByApellidosAscNombresAsc();
}
