package ec.com.textilpadilla.sistema.catalogo.config;

import ec.com.textilpadilla.sistema.catalogo.entity.*;
import ec.com.textilpadilla.sistema.catalogo.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

@Configuration
@Profile("dev")
public class AgricolaDataInitializer {

    private static final Logger log = LoggerFactory.getLogger(AgricolaDataInitializer.class);

    @Bean
    CommandLineRunner initAgricolaData(
            EmpresaRepository empresaRepo,
            HaciendaRepository haciendaRepo,
            LoteRepository loteRepo,
            PeriodoPlanificacionRepository periodoRepo,
            ActividadAgricolaRepository actividadRepo,
            TrabajadorRepository trabajadorRepo
    ) {
        return args -> {
            boolean seeded = false;

            if (empresaRepo.count() == 0) {
                log.info("Creando empresas, haciendas y lotes...");
                Empresa empresa = new Empresa();
                empresa.setCodigo("EMP-01");
                empresa.setNombre("Textil Padilla");
                empresa = empresaRepo.save(empresa);

                Hacienda h1 = haciendaRepo.save(newHacienda(empresa, "HDA-01", "Hacienda La Esperanza"));
                Hacienda h2 = haciendaRepo.save(newHacienda(empresa, "HDA-02", "Hacienda El Rosal"));

                loteRepo.save(newLote(h1, "L-01", "Lote Norte", new BigDecimal("12.50"), 4800));
                loteRepo.save(newLote(h1, "L-02", "Lote Sur", new BigDecimal("8.25"), 3250));
                loteRepo.save(newLote(h2, "L-03", "Lote Central", new BigDecimal("10.00"), 3900));
                seeded = true;
            }

            LocalDate today = LocalDate.now();
            seeded |= crearPeriodoSiNoExiste(periodoRepo, today.getYear(), today.getMonthValue());
            LocalDate nextMonth = today.plusMonths(1);
            seeded |= crearPeriodoSiNoExiste(periodoRepo, nextMonth.getYear(), nextMonth.getMonthValue());

            if (actividadRepo.count() == 0) {
                log.info("Creando actividades agricolas...");
                actividadRepo.save(newActividad("Chapia con tractor", "#6B8E23", 1, false));
                actividadRepo.save(newActividad("Corona quimica", "#C97A00", 2, true));
                actividadRepo.save(newActividad("Jardin", "#00897B", 3, false));
                actividadRepo.save(newActividad("Polinizar", "#AD1457", 4, true));
                actividadRepo.save(newActividad("Cosecha", "#3949AB", 5, true));
                seeded = true;
            }

            if (trabajadorRepo.count() == 0) {
                log.info("Creando trabajadores...");
                trabajadorRepo.save(newTrabajador("0910000001", "Luis", "Mendoza", "Operador", "Cuadrilla A"));
                trabajadorRepo.save(newTrabajador("0910000002", "Marta", "Vera", "Jornalera", "Cuadrilla A"));
                trabajadorRepo.save(newTrabajador("0910000003", "Carlos", "Paredes", "Capataz", "Cuadrilla B"));
                seeded = true;
            }

            if (seeded) {
                log.info("Datos semilla del modulo agricola creados correctamente.");
            } else {
                log.info("Datos agricolas ya existen, omitiendo inicializacion.");
            }
        };
    }

    private boolean crearPeriodoSiNoExiste(PeriodoPlanificacionRepository repo, int anio, int mes) {
        if (repo.findByAnioAndMes(anio, mes).isEmpty()) {
            log.info("Creando periodo {}-{}...", anio, mes);
            PeriodoPlanificacion p = new PeriodoPlanificacion();
            p.setAnio(anio);
            p.setMes(mes);
            YearMonth ym = YearMonth.of(anio, mes);
            p.setFechaInicio(ym.atDay(1));
            p.setFechaFin(ym.atEndOfMonth());
            repo.save(p);
            return true;
        }
        return false;
    }

    private Hacienda newHacienda(Empresa empresa, String codigo, String nombre) {
        Hacienda h = new Hacienda();
        h.setEmpresa(empresa);
        h.setCodigo(codigo);
        h.setNombre(nombre);
        return h;
    }

    private Lote newLote(Hacienda hacienda, String codigo, String nombre, BigDecimal hectareas, int plantas) {
        Lote l = new Lote();
        l.setHacienda(hacienda);
        l.setCodigo(codigo);
        l.setNombre(nombre);
        l.setHectareas(hectareas);
        l.setPlantas(plantas);
        return l;
    }

    private ActividadAgricola newActividad(String nombre, String color, int orden, boolean critica) {
        ActividadAgricola a = new ActividadAgricola();
        a.setNombre(nombre);
        a.setColorHex(color);
        a.setOrden(orden);
        a.setCritica(critica);
        return a;
    }

    private Trabajador newTrabajador(String id, String nombres, String apellidos, String cargo, String cuadrilla) {
        Trabajador t = new Trabajador();
        t.setIdentificacion(id);
        t.setNombres(nombres);
        t.setApellidos(apellidos);
        t.setCargo(cargo);
        t.setCuadrilla(cuadrilla);
        return t;
    }
}
