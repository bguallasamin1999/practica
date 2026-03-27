package ec.com.textilpadilla.sistema.cronograma.controller;

import ec.com.textilpadilla.sistema.cronograma.dto.*;
import ec.com.textilpadilla.sistema.cronograma.service.CronogramaService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/agricola")
@PreAuthorize("isAuthenticated()")
public class CronogramaController {
    private final CronogramaService cronogramaService;

    public CronogramaController(CronogramaService cronogramaService) {
        this.cronogramaService = cronogramaService;
    }

    @GetMapping("/cronogramas")
    public List<CronogramaSummaryDto> listarCronogramas(
            @RequestParam(required = false) Long periodoId,
            @RequestParam(required = false) Long haciendaId,
            @RequestParam(required = false) String responsable,
            @RequestParam(required = false) String estado
    ) {
        return cronogramaService.listar(periodoId, haciendaId, responsable, estado);
    }

    @GetMapping("/planner/stats")
    public PlannerStatsDto obtenerStats() {
        return cronogramaService.obtenerStats();
    }

    @GetMapping("/planner/anual")
    public CronogramaAnualResumenDto obtenerResumenAnual(
            @RequestParam Long haciendaId,
            @RequestParam Integer anio
    ) {
        return cronogramaService.obtenerResumenAnual(haciendaId, anio);
    }

    @GetMapping("/cronogramas/{id}")
    public CronogramaResponse obtenerCronograma(@PathVariable Long id) {
        return cronogramaService.obtener(id);
    }

    @PostMapping("/cronogramas")
    public CronogramaResponse crearCronograma(@Valid @RequestBody CronogramaRequest request, Authentication authentication) {
        return cronogramaService.crear(request, authentication.getName());
    }

    @PutMapping("/cronogramas/{id}")
    public CronogramaResponse actualizarCronograma(
            @PathVariable Long id,
            @Valid @RequestBody CronogramaRequest request,
            Authentication authentication
    ) {
        return cronogramaService.actualizar(id, request, authentication.getName());
    }

    @PostMapping("/cronogramas/{id}/estado")
    public CronogramaResponse cambiarEstado(
            @PathVariable Long id,
            @Valid @RequestBody CronogramaEstadoRequest request,
            Authentication authentication
    ) {
        return cronogramaService.cambiarEstado(id, request, authentication.getName());
    }

    @PostMapping("/cronogramas/{id}/clonar")
    public CronogramaResponse clonarCronograma(
            @PathVariable Long id,
            @Valid @RequestBody ClonarCronogramaRequest request,
            Authentication authentication
    ) {
        return cronogramaService.clonar(id, request, authentication.getName());
    }
}
