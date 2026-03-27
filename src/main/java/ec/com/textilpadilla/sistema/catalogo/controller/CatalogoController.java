package ec.com.textilpadilla.sistema.catalogo.controller;

import ec.com.textilpadilla.sistema.catalogo.dto.*;
import ec.com.textilpadilla.sistema.catalogo.service.CatalogoService;
import ec.com.textilpadilla.sistema.common.dto.CatalogOptionDto;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/agricola")
@PreAuthorize("isAuthenticated()")
public class CatalogoController {
    private final CatalogoService catalogoService;

    public CatalogoController(CatalogoService catalogoService) {
        this.catalogoService = catalogoService;
    }

    @GetMapping("/catalogos/empresas")
    public List<CatalogOptionDto> listarEmpresas() {
        return catalogoService.listarEmpresas();
    }

    @GetMapping("/catalogos/haciendas")
    public List<CatalogOptionDto> listarHaciendas(@RequestParam(required = false) Long empresaId) {
        return catalogoService.listarHaciendas(empresaId);
    }

    @GetMapping("/catalogos/lotes")
    public List<CatalogOptionDto> listarLotes(@RequestParam Long haciendaId) {
        return catalogoService.listarLotes(haciendaId);
    }

    @GetMapping("/catalogos/periodos")
    public List<PeriodoPlanificacionDto> listarPeriodos() {
        return catalogoService.listarPeriodos();
    }

    @GetMapping("/actividades")
    public List<ActividadAgricolaDto> listarActividades() {
        return catalogoService.listarActividades();
    }

    @PostMapping("/actividades")
    @PreAuthorize("hasAnyRole('ADMIN','SEGURIDAD')")
    public ActividadAgricolaDto crearActividad(@Valid @RequestBody ActividadAgricolaRequest request) {
        return catalogoService.crearActividad(request);
    }

    @PutMapping("/actividades/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','SEGURIDAD')")
    public ActividadAgricolaDto actualizarActividad(@PathVariable Long id, @Valid @RequestBody ActividadAgricolaRequest request) {
        return catalogoService.actualizarActividad(id, request);
    }

    @GetMapping("/trabajadores")
    public List<TrabajadorDto> listarTrabajadores() {
        return catalogoService.listarTrabajadores();
    }

    @PostMapping("/trabajadores")
    @PreAuthorize("hasAnyRole('ADMIN','SEGURIDAD')")
    public TrabajadorDto crearTrabajador(@Valid @RequestBody TrabajadorRequest request) {
        return catalogoService.crearTrabajador(request);
    }

    @PutMapping("/trabajadores/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','SEGURIDAD')")
    public TrabajadorDto actualizarTrabajador(@PathVariable Long id, @Valid @RequestBody TrabajadorRequest request) {
        return catalogoService.actualizarTrabajador(id, request);
    }
}
