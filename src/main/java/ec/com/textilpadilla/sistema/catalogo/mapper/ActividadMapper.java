package ec.com.textilpadilla.sistema.catalogo.mapper;

import ec.com.textilpadilla.sistema.catalogo.dto.ActividadAgricolaDto;
import ec.com.textilpadilla.sistema.catalogo.dto.ActividadAgricolaRequest;
import ec.com.textilpadilla.sistema.catalogo.entity.ActividadAgricola;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
public class ActividadMapper {

    public ActividadAgricolaDto toDto(ActividadAgricola x) {
        return new ActividadAgricolaDto(
                x.getId(),
                x.getNombre(),
                x.getColorHex(),
                x.getOrden(),
                x.getCritica(),
                x.getActivo()
        );
    }

    public void applyRequest(ActividadAgricola entity, ActividadAgricolaRequest request) {
        entity.setNombre(request.nombre().trim());
        entity.setColorHex(request.colorHex().trim().toUpperCase(Locale.ROOT));
        entity.setOrden(request.orden());
        entity.setCritica(Boolean.TRUE.equals(request.critica()));
        entity.setActivo(request.activo() == null || request.activo());
    }
}
