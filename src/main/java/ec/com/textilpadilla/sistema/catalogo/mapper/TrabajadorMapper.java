package ec.com.textilpadilla.sistema.catalogo.mapper;

import ec.com.textilpadilla.sistema.catalogo.dto.TrabajadorDto;
import ec.com.textilpadilla.sistema.catalogo.dto.TrabajadorRequest;
import ec.com.textilpadilla.sistema.catalogo.entity.Trabajador;
import ec.com.textilpadilla.sistema.common.util.StringUtils;
import org.springframework.stereotype.Component;

@Component
public class TrabajadorMapper {

    public TrabajadorDto toDto(Trabajador x) {
        return new TrabajadorDto(
                x.getId(),
                x.getIdentificacion(),
                x.getNombres(),
                x.getApellidos(),
                x.getCargo(),
                x.getCuadrilla(),
                x.getActivo()
        );
    }

    public void applyRequest(Trabajador entity, TrabajadorRequest request) {
        entity.setIdentificacion(StringUtils.clean(request.identificacion()));
        entity.setNombres(request.nombres().trim());
        entity.setApellidos(request.apellidos().trim());
        entity.setCargo(StringUtils.clean(request.cargo()));
        entity.setCuadrilla(StringUtils.clean(request.cuadrilla()));
        entity.setActivo(request.activo() == null || request.activo());
    }
}
