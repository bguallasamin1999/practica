package ec.com.textilpadilla.sistema.catalogo.dto;

public record TrabajadorDto(
        Long id,
        String identificacion,
        String nombres,
        String apellidos,
        String cargo,
        String cuadrilla,
        Boolean activo
) {
}
