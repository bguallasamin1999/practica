package ec.com.textilpadilla.sistema.security.repository;

import ec.com.textilpadilla.sistema.security.entity.AuditoriaSeguridad;
import ec.com.textilpadilla.sistema.security.entity.TipoEventoSeguridad;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.LocalDateTime;
import java.util.List;

public interface AuditoriaSeguridadRepository extends JpaRepository<AuditoriaSeguridad, Long>,
        JpaSpecificationExecutor<AuditoriaSeguridad> {

    List<AuditoriaSeguridad> findByUsernameAndTipoEventoAndCreatedAtAfter(
            String username, TipoEventoSeguridad tipoEvento, LocalDateTime after);

    long countByUsernameAndTipoEventoAndExitosoFalseAndCreatedAtAfter(
            String username, TipoEventoSeguridad tipoEvento, LocalDateTime after);
}
