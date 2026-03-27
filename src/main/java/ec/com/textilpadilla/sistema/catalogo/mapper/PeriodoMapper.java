package ec.com.textilpadilla.sistema.catalogo.mapper;

import ec.com.textilpadilla.sistema.catalogo.dto.PeriodoPlanificacionDto;
import ec.com.textilpadilla.sistema.catalogo.entity.PeriodoPlanificacion;
import ec.com.textilpadilla.sistema.common.util.StringUtils;
import org.springframework.stereotype.Component;

import java.time.format.TextStyle;
import java.util.Locale;

@Component
public class PeriodoMapper {

    private static final Locale LOCALE_ES = Locale.forLanguageTag("es-EC");

    public PeriodoPlanificacionDto toDto(PeriodoPlanificacion x) {
        String mesNombre = x.getFechaInicio().getMonth().getDisplayName(TextStyle.FULL, LOCALE_ES);
        String nombre = StringUtils.capitalize(mesNombre) + " " + x.getAnio();
        return new PeriodoPlanificacionDto(
                x.getId(),
                x.getAnio(),
                x.getMes(),
                x.getFechaInicio(),
                x.getFechaFin(),
                nombre
        );
    }
}
