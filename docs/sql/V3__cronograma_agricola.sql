IF OBJECT_ID('dbo.auditoria_cronograma', 'U') IS NOT NULL DROP TABLE dbo.auditoria_cronograma;
IF OBJECT_ID('dbo.cronograma_asignacion_dia', 'U') IS NOT NULL DROP TABLE dbo.cronograma_asignacion_dia;
IF OBJECT_ID('dbo.cronograma_detalle_persona', 'U') IS NOT NULL DROP TABLE dbo.cronograma_detalle_persona;
IF OBJECT_ID('dbo.cronograma_detalle_actividad', 'U') IS NOT NULL DROP TABLE dbo.cronograma_detalle_actividad;
IF OBJECT_ID('dbo.cronograma', 'U') IS NOT NULL DROP TABLE dbo.cronograma;
IF OBJECT_ID('dbo.trabajador', 'U') IS NOT NULL DROP TABLE dbo.trabajador;
IF OBJECT_ID('dbo.actividad', 'U') IS NOT NULL DROP TABLE dbo.actividad;
IF OBJECT_ID('dbo.periodo_planificacion', 'U') IS NOT NULL DROP TABLE dbo.periodo_planificacion;
IF OBJECT_ID('dbo.lote', 'U') IS NOT NULL DROP TABLE dbo.lote;
IF OBJECT_ID('dbo.hacienda', 'U') IS NOT NULL DROP TABLE dbo.hacienda;
IF OBJECT_ID('dbo.empresa', 'U') IS NOT NULL DROP TABLE dbo.empresa;
GO

CREATE TABLE dbo.empresa (
  id_empresa BIGINT IDENTITY(1,1) PRIMARY KEY,
  codigo VARCHAR(30) NOT NULL UNIQUE,
  nombre VARCHAR(160) NOT NULL,
  activo BIT NOT NULL CONSTRAINT DF_empresa_activo DEFAULT 1,
  created_at DATETIME2 NOT NULL CONSTRAINT DF_empresa_created DEFAULT SYSDATETIME(),
  updated_at DATETIME2 NOT NULL CONSTRAINT DF_empresa_updated DEFAULT SYSDATETIME()
);
GO

CREATE TABLE dbo.hacienda (
  id_hacienda BIGINT IDENTITY(1,1) PRIMARY KEY,
  id_empresa BIGINT NOT NULL,
  codigo VARCHAR(30) NOT NULL,
  nombre VARCHAR(160) NOT NULL,
  activo BIT NOT NULL CONSTRAINT DF_hacienda_activo DEFAULT 1,
  created_at DATETIME2 NOT NULL CONSTRAINT DF_hacienda_created DEFAULT SYSDATETIME(),
  updated_at DATETIME2 NOT NULL CONSTRAINT DF_hacienda_updated DEFAULT SYSDATETIME(),
  CONSTRAINT FK_hacienda_empresa FOREIGN KEY (id_empresa) REFERENCES dbo.empresa(id_empresa)
);
GO

CREATE INDEX IX_hacienda_empresa ON dbo.hacienda(id_empresa, activo);
GO

CREATE TABLE dbo.lote (
  id_lote BIGINT IDENTITY(1,1) PRIMARY KEY,
  id_hacienda BIGINT NOT NULL,
  codigo VARCHAR(30) NOT NULL,
  nombre VARCHAR(160) NOT NULL,
  hectareas DECIMAL(12,2) NOT NULL CONSTRAINT DF_lote_hectareas DEFAULT 0,
  plantas INT NOT NULL CONSTRAINT DF_lote_plantas DEFAULT 0,
  activo BIT NOT NULL CONSTRAINT DF_lote_activo DEFAULT 1,
  created_at DATETIME2 NOT NULL CONSTRAINT DF_lote_created DEFAULT SYSDATETIME(),
  updated_at DATETIME2 NOT NULL CONSTRAINT DF_lote_updated DEFAULT SYSDATETIME(),
  CONSTRAINT FK_lote_hacienda FOREIGN KEY (id_hacienda) REFERENCES dbo.hacienda(id_hacienda)
);
GO

CREATE INDEX IX_lote_hacienda ON dbo.lote(id_hacienda, activo);
GO

CREATE TABLE dbo.periodo_planificacion (
  id_periodo BIGINT IDENTITY(1,1) PRIMARY KEY,
  anio INT NOT NULL,
  mes INT NOT NULL,
  fecha_inicio DATE NOT NULL,
  fecha_fin DATE NOT NULL,
  activo BIT NOT NULL CONSTRAINT DF_periodo_activo DEFAULT 1,
  created_at DATETIME2 NOT NULL CONSTRAINT DF_periodo_created DEFAULT SYSDATETIME(),
  updated_at DATETIME2 NOT NULL CONSTRAINT DF_periodo_updated DEFAULT SYSDATETIME(),
  CONSTRAINT UK_periodo_planificacion_mes UNIQUE (anio, mes)
);
GO

CREATE TABLE dbo.actividad (
  id_actividad BIGINT IDENTITY(1,1) PRIMARY KEY,
  nombre VARCHAR(160) NOT NULL UNIQUE,
  color_hex VARCHAR(10) NOT NULL,
  orden INT NOT NULL CONSTRAINT DF_actividad_orden DEFAULT 0,
  critica BIT NOT NULL CONSTRAINT DF_actividad_critica DEFAULT 0,
  activo BIT NOT NULL CONSTRAINT DF_actividad_activo DEFAULT 1,
  created_at DATETIME2 NOT NULL CONSTRAINT DF_actividad_created DEFAULT SYSDATETIME(),
  updated_at DATETIME2 NOT NULL CONSTRAINT DF_actividad_updated DEFAULT SYSDATETIME()
);
GO

CREATE TABLE dbo.trabajador (
  id_trabajador BIGINT IDENTITY(1,1) PRIMARY KEY,
  identificacion VARCHAR(20) NULL UNIQUE,
  nombres VARCHAR(120) NOT NULL,
  apellidos VARCHAR(120) NOT NULL,
  cargo VARCHAR(100) NULL,
  cuadrilla VARCHAR(100) NULL,
  activo BIT NOT NULL CONSTRAINT DF_trabajador_activo DEFAULT 1,
  created_at DATETIME2 NOT NULL CONSTRAINT DF_trabajador_created DEFAULT SYSDATETIME(),
  updated_at DATETIME2 NOT NULL CONSTRAINT DF_trabajador_updated DEFAULT SYSDATETIME()
);
GO

CREATE TABLE dbo.cronograma (
  id_cronograma BIGINT IDENTITY(1,1) PRIMARY KEY,
  id_empresa BIGINT NOT NULL,
  id_hacienda BIGINT NOT NULL,
  id_periodo BIGINT NOT NULL,
  responsable VARCHAR(160) NOT NULL,
  estado VARCHAR(20) NOT NULL CONSTRAINT DF_cronograma_estado DEFAULT 'BORRADOR',
  observacion_general VARCHAR(1000) NULL,
  creado_por VARCHAR(120) NOT NULL,
  modificado_por VARCHAR(120) NOT NULL,
  created_at DATETIME2 NOT NULL CONSTRAINT DF_cronograma_created DEFAULT SYSDATETIME(),
  updated_at DATETIME2 NOT NULL CONSTRAINT DF_cronograma_updated DEFAULT SYSDATETIME(),
  approved_at DATETIME2 NULL,
  approved_by VARCHAR(120) NULL,
  CONSTRAINT FK_cronograma_empresa FOREIGN KEY (id_empresa) REFERENCES dbo.empresa(id_empresa),
  CONSTRAINT FK_cronograma_hacienda FOREIGN KEY (id_hacienda) REFERENCES dbo.hacienda(id_hacienda),
  CONSTRAINT FK_cronograma_periodo FOREIGN KEY (id_periodo) REFERENCES dbo.periodo_planificacion(id_periodo),
  CONSTRAINT UK_cronograma_hacienda_periodo UNIQUE (id_hacienda, id_periodo)
);
GO

CREATE INDEX IX_cronograma_hacienda_periodo_estado ON dbo.cronograma(id_hacienda, id_periodo, estado);
GO

CREATE TABLE dbo.cronograma_detalle_actividad (
  id_detalle_actividad BIGINT IDENTITY(1,1) PRIMARY KEY,
  id_cronograma BIGINT NOT NULL,
  id_lote BIGINT NOT NULL,
  id_actividad BIGINT NOT NULL,
  orden INT NOT NULL CONSTRAINT DF_det_actividad_orden DEFAULT 0,
  hectareas DECIMAL(12,2) NOT NULL CONSTRAINT DF_det_actividad_hectareas DEFAULT 0,
  plantas INT NOT NULL CONSTRAINT DF_det_actividad_plantas DEFAULT 0,
  color_hex VARCHAR(10) NOT NULL,
  observaciones VARCHAR(1000) NULL,
  CONSTRAINT FK_det_actividad_cronograma FOREIGN KEY (id_cronograma) REFERENCES dbo.cronograma(id_cronograma),
  CONSTRAINT FK_det_actividad_lote FOREIGN KEY (id_lote) REFERENCES dbo.lote(id_lote),
  CONSTRAINT FK_det_actividad_actividad FOREIGN KEY (id_actividad) REFERENCES dbo.actividad(id_actividad)
);
GO

CREATE TABLE dbo.cronograma_detalle_persona (
  id_detalle_persona BIGINT IDENTITY(1,1) PRIMARY KEY,
  id_detalle_actividad BIGINT NOT NULL,
  id_trabajador BIGINT NOT NULL,
  orden INT NOT NULL CONSTRAINT DF_det_persona_orden DEFAULT 0,
  observaciones VARCHAR(1000) NULL,
  CONSTRAINT FK_det_persona_det_actividad FOREIGN KEY (id_detalle_actividad) REFERENCES dbo.cronograma_detalle_actividad(id_detalle_actividad),
  CONSTRAINT FK_det_persona_trabajador FOREIGN KEY (id_trabajador) REFERENCES dbo.trabajador(id_trabajador)
);
GO

CREATE INDEX IX_det_persona_trabajador ON dbo.cronograma_detalle_persona(id_trabajador);
GO

CREATE TABLE dbo.cronograma_asignacion_dia (
  id_asignacion_dia BIGINT IDENTITY(1,1) PRIMARY KEY,
  id_detalle_persona BIGINT NOT NULL,
  fecha DATE NOT NULL,
  jornada VARCHAR(20) NOT NULL CONSTRAINT DF_asig_jornada DEFAULT 'COMPLETA',
  observaciones VARCHAR(500) NULL,
  CONSTRAINT FK_asig_det_persona FOREIGN KEY (id_detalle_persona) REFERENCES dbo.cronograma_detalle_persona(id_detalle_persona),
  CONSTRAINT UK_asignacion_persona_fecha_jornada UNIQUE (id_detalle_persona, fecha, jornada)
);
GO

CREATE INDEX IX_asignacion_fecha_jornada ON dbo.cronograma_asignacion_dia(fecha, jornada);
GO

CREATE TABLE dbo.auditoria_cronograma (
  id_auditoria BIGINT IDENTITY(1,1) PRIMARY KEY,
  id_cronograma BIGINT NOT NULL,
  accion VARCHAR(50) NOT NULL,
  usuario VARCHAR(120) NOT NULL,
  descripcion VARCHAR(1000) NOT NULL,
  payload VARCHAR(4000) NULL,
  created_at DATETIME2 NOT NULL CONSTRAINT DF_auditoria_created DEFAULT SYSDATETIME(),
  CONSTRAINT FK_auditoria_cronograma FOREIGN KEY (id_cronograma) REFERENCES dbo.cronograma(id_cronograma)
);
GO

INSERT INTO dbo.empresa(codigo, nombre) VALUES
('EMP-01', 'Textil Padilla');
GO

INSERT INTO dbo.hacienda(id_empresa, codigo, nombre) VALUES
(1, 'HDA-01', 'Hacienda La Esperanza'),
(1, 'HDA-02', 'Hacienda El Rosal');
GO

INSERT INTO dbo.lote(id_hacienda, codigo, nombre, hectareas, plantas) VALUES
(1, 'L-01', 'Lote Norte', 12.50, 4800),
(1, 'L-02', 'Lote Sur', 8.25, 3250),
(2, 'L-03', 'Lote Central', 10.00, 3900);
GO

INSERT INTO dbo.periodo_planificacion(anio, mes, fecha_inicio, fecha_fin) VALUES
(2026, 3, '2026-03-01', '2026-03-31'),
(2026, 4, '2026-04-01', '2026-04-30');
GO

INSERT INTO dbo.actividad(nombre, color_hex, orden, critica) VALUES
('Chapia con tractor', '#6B8E23', 1, 0),
('Corona química', '#C97A00', 2, 1),
('Jardín', '#00897B', 3, 0),
('Polinizar', '#AD1457', 4, 1),
('Cosecha', '#3949AB', 5, 1);
GO

INSERT INTO dbo.trabajador(identificacion, nombres, apellidos, cargo, cuadrilla) VALUES
('0910000001', 'Luis', 'Mendoza', 'Operador', 'Cuadrilla A'),
('0910000002', 'Marta', 'Vera', 'Jornalera', 'Cuadrilla A'),
('0910000003', 'Carlos', 'Paredes', 'Capataz', 'Cuadrilla B');
GO

/*
Opcional: menu dinamico

INSERT INTO sec.menu(parent_id, label, icon, route, orden, visible, estado)
VALUES (NULL, 'Agrícola', 'agriculture', NULL, 60, 1, 'A');

DECLARE @idAgricola BIGINT = SCOPE_IDENTITY();

INSERT INTO sec.menu(parent_id, label, icon, route, orden, visible, estado)
VALUES
(@idAgricola, 'Cronogramas', 'calendar_month', '/app/agricola/cronogramas', 1, 1, 'A'),
(@idAgricola, 'Actividades', 'palette', '/app/agricola/actividades', 2, 1, 'A'),
(@idAgricola, 'Trabajadores', 'groups', '/app/agricola/trabajadores', 3, 1, 'A');

INSERT INTO sec.rol_menu(id_rol, id_menu)
SELECT r.id_rol, m.id_menu
FROM sec.rol r
CROSS JOIN sec.menu m
WHERE r.codigo IN ('ADMIN', 'SEGURIDAD')
  AND m.route LIKE '/app/agricola%';
*/
