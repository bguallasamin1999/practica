package ec.com.textilpadilla.sistema.catalogo.dto;

public record ActividadAgricolaDto(
        Long id,
        String nombre,
        String colorHex,
        Integer orden,
        Boolean critica,
        Boolean activo
) {
}
