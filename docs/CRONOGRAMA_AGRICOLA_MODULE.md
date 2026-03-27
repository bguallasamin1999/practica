# Modulo De Planificacion Agricola

## 1. Analisis funcional del proceso

### Flujo operativo
1. El usuario ingresa al listado de cronogramas y filtra por periodo, hacienda, responsable y estado.
2. Crea un nuevo cronograma mensual seleccionando empresa, hacienda y periodo.
3. Registra datos generales: responsable y observacion general.
4. Agrega actividades/fases. Cada actividad queda vinculada a un lote y conserva hectareas, plantas, color y observaciones.
5. Debajo de cada actividad asigna trabajadores.
6. En la matriz mensual marca dias laborables de lunes a viernes por trabajador. Cada click crea o elimina una asignacion diaria.
7. Revisa conflictos antes de guardar:
   - trabajador repetido en una misma actividad
   - trabajador duplicado el mismo dia y jornada
   - fecha fuera del periodo
   - fecha no laborable
8. Guarda en estado `BORRADOR`.
9. Cuando la planificacion esta validada, cambia a `APROBADO`.
10. El supervisor puede pasar a `EJECUTADO` y luego a `CERRADO`.
11. El cronograma puede imprimirse en horizontal con firmas o exportarse a PDF/Excel desde el reporte.

### Pantallas necesarias
- Listado de cronogramas
- Editor de cronograma con cabecera + matriz
- Mantenimiento de actividades
- Mantenimiento de trabajadores
- Reporte imprimible / exportable

## 2. Modelo de datos propuesto

### Tablas principales
- `empresa`
- `hacienda`
- `lote`
- `periodo_planificacion`
- `actividad`
- `trabajador`
- `cronograma`
- `cronograma_detalle_actividad`
- `cronograma_detalle_persona`
- `cronograma_asignacion_dia`
- `auditoria_cronograma`

### Relaciones
- `empresa 1 - n hacienda`
- `hacienda 1 - n lote`
- `periodo_planificacion 1 - n cronograma`
- `cronograma 1 - n cronograma_detalle_actividad`
- `cronograma_detalle_actividad 1 - n cronograma_detalle_persona`
- `cronograma_detalle_persona 1 - n cronograma_asignacion_dia`
- `actividad 1 - n cronograma_detalle_actividad`
- `trabajador 1 - n cronograma_detalle_persona`

### Campos de auditoria
- Catalogos: `created_at`, `updated_at`
- Cronograma: `creado_por`, `modificado_por`, `created_at`, `updated_at`, `approved_at`, `approved_by`
- Auditoria: `accion`, `usuario`, `descripcion`, `payload`, `created_at`

### Reglas de unicidad e indices
- `uk_periodo_planificacion_mes (anio, mes)`
- `uk_cronograma_hacienda_periodo (id_hacienda, id_periodo)`
- `uk_asignacion_persona_fecha_jornada (id_detalle_persona, fecha, jornada)`
- Indices recomendados:
  - `cronograma(id_hacienda, id_periodo, estado)`
  - `cronograma_detalle_persona(id_trabajador)`
  - `cronograma_asignacion_dia(fecha, jornada)`
  - `lote(id_hacienda)`
  - `hacienda(id_empresa)`

## 3. Reglas de negocio

- No permitir cronogramas duplicados para la misma hacienda y periodo.
- No permitir editar cronogramas fuera de `BORRADOR`.
- No permitir asignar un trabajador dos veces el mismo dia y misma jornada.
- No permitir sabados ni domingos en la matriz operativa.
- La fecha de cada celda debe pertenecer al periodo seleccionado.
- Una actividad puede tener multiples trabajadores.
- Un cronograma puede tener multiples actividades.
- Se registran observaciones generales, por actividad y por trabajador.
- Cada actividad conserva su color para UI y reporte.
- Toda creacion, actualizacion y cambio de estado debe auditarse.
- Secuencia de estados:
  - `BORRADOR -> APROBADO`
  - `APROBADO -> EJECUTADO`
  - `EJECUTADO -> CERRADO`
- Actividades criticas sin personal deben bloquear aprobacion.

## 4. Diseno de pantallas

### Pantalla 1: Listado
- Filtros por periodo, hacienda, responsable, estado
- Tarjetas con:
  - empresa
  - hacienda
  - periodo
  - responsable
  - total actividades
  - total trabajadores
  - total asignaciones
- Acciones:
  - nuevo
  - editar
  - aprobar
  - copiar

### Pantalla 2 y 3: Editor + matriz
- Cabecera:
  - empresa
  - hacienda
  - periodo
  - responsable
  - observacion general
- Constructor:
  - actividad
  - lote
  - hectareas
  - plantas
  - observaciones
  - trabajadores
- Matriz:
  - encabezado por semanas ISO
  - columnas lunes a viernes
  - filas por actividad y trabajadores anidados
  - click para marcar `X`
  - impresion horizontal

### Pantalla 4 y 5
- CRUD basico de actividades
- CRUD basico de trabajadores

## 5. Logica de programacion

### Backend
- El frontend envia el cronograma completo.
- El servicio valida cabecera y consistencia de referencias.
- Si es actualizacion, limpia hijos y reconstruye el detalle.
- Valida conflictos en memoria y contra base.
- Registra auditoria al crear, editar, clonar o cambiar estado.

### Frontend
- Carga catalogos en paralelo.
- Genera columnas dinamicas segun `periodo_planificacion`.
- Calcula semanas ISO.
- Cada celda guarda `{fecha, jornada, observaciones}`.
- `toggleDay()` crea o elimina la asignacion diaria.

## 6. Consultas SQL necesarias

Ver archivo: `docs/sql/cronograma_agricola_queries.sql`

## 7. Reporte

### Formato recomendado
- Orientacion horizontal
- Cabecera:
  - empresa
  - periodo
  - responsable
  - estado
- Bloque de detalle por actividad/lote:
  - lote
  - hectareas
  - plantas
- Matriz de dias con color por actividad
- Firmas:
  - elaborado
  - revisado
  - aprobado

### Exportacion
- PDF:
  - Spring Boot: JasperReports o iText/OpenPDF
  - Scriptcase: Blank + HTML + `sc_pdf_print`
- Excel:
  - Spring Boot: Apache POI
  - Scriptcase: exportacion grid/blank con CSS plano

## 8. Mejoras sugeridas

- Clonar cronograma del mes anterior
- Plantillas por tipo de hacienda
- Drag and drop de trabajadores
- Vista semanal
- Avance real vs plan
- Registro de ejecucion diaria
- Alertas por sobrecarga de personal
- Dashboard de productividad por hacienda, lote y cuadrilla

## 9. Arquitectura tecnica

### Escenario A: Scriptcase + PHP + SQL Server
- Aplicacion `grid_cronogramas`
- Aplicacion `form_cronograma_master`
- Aplicacion `form_cronograma_actividad`
- Aplicacion `blank_cronograma_matriz` para render HTML interactivo
- Uso de macros:
  - `sc_lookup` para validar duplicados
  - `sc_exec_sql` para guardar detalle
  - `sc_ajax_javascript` para refrescar la matriz
- JavaScript:
  - click en celda
  - color por actividad
  - copiado de semana

### Escenario B: Spring Boot + SQL Server + frontend web
- Entidades:
  - `Empresa`
  - `Hacienda`
  - `Lote`
  - `PeriodoPlanificacion`
  - `ActividadAgricola`
  - `Trabajador`
  - `Cronograma`
  - `CronogramaDetalleActividad`
  - `CronogramaDetallePersona`
  - `CronogramaAsignacionDia`
  - `AuditoriaCronograma`
- Repositorios JPA por entidad
- Servicios:
  - `AgricolaCatalogService`
  - `CronogramaAgricolaService`
- Controlador:
  - `AgricolaController`
- Frontend sugerido:
  - Angular standalone
  - tabla HTML scrollable para matriz
  - lazy routes por modulo

## 10. Entregables implementados en esta iteracion

- Modelo de datos JPA para el modulo
- CRUD inicial de actividades y trabajadores
- CRUD inicial de cronogramas
- Validaciones principales de negocio
- Clonado de cronograma a otro periodo
- Cambio de estados
- UI Angular con:
  - listado
  - editor
  - matriz editable
  - mantenimientos basicos
- Script SQL inicial
- Archivo de consultas SQL de referencia

## Alcance pendiente recomendado

- Exportacion real PDF/Excel
- Dashboard
- Ejecucion real vs plan
- Menu dinamico en `sec.menu` y `sec.rol_menu`
- Tests unitarios e integracion del backend
