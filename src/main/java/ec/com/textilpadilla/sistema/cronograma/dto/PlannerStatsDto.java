package ec.com.textilpadilla.sistema.cronograma.dto;

public record PlannerStatsDto(
        long totalCronogramas,
        long borradores,
        long revisados,
        long aprobados,
        long ejecutados,
        long cerrados,
        long anulados,
        double porcentajeCompletitud
) {
}
