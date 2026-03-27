/* Crear cronograma */
INSERT INTO dbo.cronograma(id_empresa, id_hacienda, id_periodo, responsable, estado, creado_por, modificado_por)
VALUES (1, 1, 1, 'Supervisor Campo', 'BORRADOR', 'admin', 'admin');

/* Insertar actividad dentro del cronograma */
INSERT INTO dbo.cronograma_detalle_actividad(id_cronograma, id_lote, id_actividad, orden, hectareas, plantas, color_hex)
VALUES (1, 1, 1, 1, 12.50, 4800, '#6B8E23');

/* Insertar trabajador en actividad */
INSERT INTO dbo.cronograma_detalle_persona(id_detalle_actividad, id_trabajador, orden)
VALUES (1, 1, 1);

/* Insertar asignacion diaria */
INSERT INTO dbo.cronograma_asignacion_dia(id_detalle_persona, fecha, jornada, observaciones)
VALUES (1, '2026-03-02', 'COMPLETA', 'Inicio de jornada');

/* Consultar cronograma completo */
SELECT
  c.id_cronograma,
  e.nombre AS empresa,
  h.nombre AS hacienda,
  p.anio,
  p.mes,
  c.responsable,
  c.estado,
  a.nombre AS actividad,
  l.nombre AS lote,
  da.hectareas,
  da.plantas,
  t.nombres + ' ' + t.apellidos AS trabajador,
  ad.fecha,
  ad.jornada
FROM dbo.cronograma c
JOIN dbo.empresa e ON e.id_empresa = c.id_empresa
JOIN dbo.hacienda h ON h.id_hacienda = c.id_hacienda
JOIN dbo.periodo_planificacion p ON p.id_periodo = c.id_periodo
JOIN dbo.cronograma_detalle_actividad da ON da.id_cronograma = c.id_cronograma
JOIN dbo.actividad a ON a.id_actividad = da.id_actividad
JOIN dbo.lote l ON l.id_lote = da.id_lote
JOIN dbo.cronograma_detalle_persona dp ON dp.id_detalle_actividad = da.id_detalle_actividad
JOIN dbo.trabajador t ON t.id_trabajador = dp.id_trabajador
LEFT JOIN dbo.cronograma_asignacion_dia ad ON ad.id_detalle_persona = dp.id_detalle_persona
WHERE c.id_cronograma = 1
ORDER BY da.orden, dp.orden, ad.fecha;

/* Validar duplicidad de trabajador por fecha y jornada */
SELECT COUNT(*) AS conflictos
FROM dbo.cronograma_asignacion_dia ad
JOIN dbo.cronograma_detalle_persona dp ON dp.id_detalle_persona = ad.id_detalle_persona
JOIN dbo.cronograma_detalle_actividad da ON da.id_detalle_actividad = dp.id_detalle_actividad
JOIN dbo.cronograma c ON c.id_cronograma = da.id_cronograma
WHERE dp.id_trabajador = 1
  AND ad.fecha = '2026-03-02'
  AND ad.jornada = 'COMPLETA'
  AND c.estado <> 'CERRADO';

/* Obtener cronogramas por periodo y hacienda */
SELECT c.*
FROM dbo.cronograma c
WHERE c.id_periodo = 1
  AND c.id_hacienda = 1;

/* Estructura pivote por dias del mes */
SELECT *
FROM (
  SELECT
    t.nombres + ' ' + t.apellidos AS trabajador,
    DAY(ad.fecha) AS dia_mes,
    'X' AS marca
  FROM dbo.cronograma_asignacion_dia ad
  JOIN dbo.cronograma_detalle_persona dp ON dp.id_detalle_persona = ad.id_detalle_persona
  JOIN dbo.trabajador t ON t.id_trabajador = dp.id_trabajador
  JOIN dbo.cronograma_detalle_actividad da ON da.id_detalle_actividad = dp.id_detalle_actividad
  WHERE da.id_cronograma = 1
) src
PIVOT (
  MAX(marca) FOR dia_mes IN ([1],[2],[3],[4],[5],[6],[7],[8],[9],[10],[11],[12],[13],[14],[15],[16],[17],[18],[19],[20],[21],[22],[23],[24],[25],[26],[27],[28],[29],[30],[31])
) p;

/* Carga de trabajo por trabajador */
SELECT
  t.id_trabajador,
  t.nombres + ' ' + t.apellidos AS trabajador,
  COUNT(ad.id_asignacion_dia) AS total_dias
FROM dbo.trabajador t
LEFT JOIN dbo.cronograma_detalle_persona dp ON dp.id_trabajador = t.id_trabajador
LEFT JOIN dbo.cronograma_asignacion_dia ad ON ad.id_detalle_persona = dp.id_detalle_persona
GROUP BY t.id_trabajador, t.nombres, t.apellidos
ORDER BY total_dias DESC;

/* Dias asignados por trabajador dentro de un cronograma */
SELECT
  t.nombres + ' ' + t.apellidos AS trabajador,
  COUNT(ad.id_asignacion_dia) AS dias_programados
FROM dbo.cronograma_asignacion_dia ad
JOIN dbo.cronograma_detalle_persona dp ON dp.id_detalle_persona = ad.id_detalle_persona
JOIN dbo.trabajador t ON t.id_trabajador = dp.id_trabajador
JOIN dbo.cronograma_detalle_actividad da ON da.id_detalle_actividad = dp.id_detalle_actividad
WHERE da.id_cronograma = 1
GROUP BY t.nombres, t.apellidos
ORDER BY trabajador;

/* Personas por actividad y dia */
SELECT
  a.nombre AS actividad,
  ad.fecha,
  COUNT(DISTINCT dp.id_trabajador) AS personas_asignadas
FROM dbo.cronograma_asignacion_dia ad
JOIN dbo.cronograma_detalle_persona dp ON dp.id_detalle_persona = ad.id_detalle_persona
JOIN dbo.cronograma_detalle_actividad da ON da.id_detalle_actividad = dp.id_detalle_actividad
JOIN dbo.actividad a ON a.id_actividad = da.id_actividad
WHERE da.id_cronograma = 1
GROUP BY a.nombre, ad.fecha
ORDER BY ad.fecha, a.nombre;
