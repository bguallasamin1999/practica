package ec.com.textilpadilla.sistema.security.service.impl;

import ec.com.textilpadilla.sistema.security.dto.AuditoriaSeguridadDto;
import ec.com.textilpadilla.sistema.security.entity.AuditoriaSeguridad;
import ec.com.textilpadilla.sistema.security.entity.TipoEventoSeguridad;
import ec.com.textilpadilla.sistema.security.repository.AuditoriaSeguridadRepository;
import ec.com.textilpadilla.sistema.security.service.AuditoriaSeguridadService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
public class AuditoriaSeguridadServiceImpl implements AuditoriaSeguridadService {

    private final AuditoriaSeguridadRepository repository;

    public AuditoriaSeguridadServiceImpl(AuditoriaSeguridadRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void registrar(TipoEventoSeguridad tipo, String username, String descripcion,
                          String ipAddress, String userAgent, String targetUser,
                          String detalles, boolean exitoso) {
        AuditoriaSeguridad audit = new AuditoriaSeguridad();
        audit.setTipoEvento(tipo);
        audit.setUsername(username != null ? username : "SYSTEM");
        audit.setDescripcion(truncate(descripcion, 500));
        audit.setIpAddress(ipAddress);
        audit.setUserAgent(truncate(userAgent, 500));
        audit.setTargetUser(targetUser);
        audit.setDetalles(truncate(detalles, 2000));
        audit.setExitoso(exitoso);
        repository.save(audit);
    }

    @Override
    public void registrarExitoso(TipoEventoSeguridad tipo, String username, String descripcion,
                                 String ipAddress, String userAgent) {
        registrar(tipo, username, descripcion, ipAddress, userAgent, null, null, true);
    }

    @Override
    public void registrarFallido(TipoEventoSeguridad tipo, String username, String descripcion,
                                 String ipAddress, String userAgent) {
        registrar(tipo, username, descripcion, ipAddress, userAgent, null, null, false);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AuditoriaSeguridadDto> listar(String tipoEvento, String username,
                                              String desde, String hasta,
                                              int page, int size, String sort) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));

        Specification<AuditoriaSeguridad> spec = (root, query, cb) -> cb.conjunction();

        if (tipoEvento != null && !tipoEvento.isBlank()) {
            TipoEventoSeguridad tipo = TipoEventoSeguridad.valueOf(tipoEvento.trim().toUpperCase());
            spec = spec.and((root, q, cb) -> cb.equal(root.get("tipoEvento"), tipo));
        }
        if (username != null && !username.isBlank()) {
            String like = "%" + username.trim().toLowerCase() + "%";
            spec = spec.and((root, q, cb) -> cb.like(cb.lower(root.get("username")), like));
        }
        if (desde != null && !desde.isBlank()) {
            LocalDateTime desdeDate = LocalDate.parse(desde).atStartOfDay();
            spec = spec.and((root, q, cb) -> cb.greaterThanOrEqualTo(root.get("createdAt"), desdeDate));
        }
        if (hasta != null && !hasta.isBlank()) {
            LocalDateTime hastaDate = LocalDate.parse(hasta).plusDays(1).atStartOfDay();
            spec = spec.and((root, q, cb) -> cb.lessThan(root.get("createdAt"), hastaDate));
        }

        return repository.findAll(spec, pageable).map(this::toDto);
    }

    private AuditoriaSeguridadDto toDto(AuditoriaSeguridad a) {
        return new AuditoriaSeguridadDto(
                a.getId(), a.getTipoEvento().name(), a.getUsername(),
                a.getDescripcion(), a.getIpAddress(), a.getTargetUser(),
                a.getDetalles(), a.getExitoso(), a.getCreatedAt()
        );
    }

    private String truncate(String value, int max) {
        if (value == null) return null;
        return value.length() > max ? value.substring(0, max) : value;
    }
}
