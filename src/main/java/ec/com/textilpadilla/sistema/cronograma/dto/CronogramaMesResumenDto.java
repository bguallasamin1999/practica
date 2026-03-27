package ec.com.textilpadilla.sistema.cronograma.dto;

public record CronogramaMesResumenDto(
        Integer mes,
        String mesNombre,
        Long cronogramaId,
        String estado,
        Integer totalActividades,
        Integer totalTrabajadores,
        Integer totalAsignaciones,
        Long periodoId,
        String responsable
) {
}
