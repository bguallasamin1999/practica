-- SQL Server - Ampliacion de tabla usuario para ERP/CRM
-- Ejecutar antes de levantar Spring Boot (ddl-auto=validate)

IF COL_LENGTH('usuario', 'nombres') IS NULL
    ALTER TABLE usuario ADD nombres VARCHAR(120) NULL;

IF COL_LENGTH('usuario', 'apellidos') IS NULL
    ALTER TABLE usuario ADD apellidos VARCHAR(120) NULL;

IF COL_LENGTH('usuario', 'email') IS NULL
    ALTER TABLE usuario ADD email VARCHAR(160) NULL;

IF COL_LENGTH('usuario', 'telefono') IS NULL
    ALTER TABLE usuario ADD telefono VARCHAR(30) NULL;

IF COL_LENGTH('usuario', 'cargo') IS NULL
    ALTER TABLE usuario ADD cargo VARCHAR(100) NULL;

IF COL_LENGTH('usuario', 'ultimo_login_at') IS NULL
    ALTER TABLE usuario ADD ultimo_login_at DATETIME2 NULL;

IF NOT EXISTS (
    SELECT 1
    FROM sys.indexes
    WHERE name = 'UX_usuario_email'
      AND object_id = OBJECT_ID('usuario')
)
    CREATE UNIQUE INDEX UX_usuario_email
    ON usuario(email)
    WHERE email IS NOT NULL;
