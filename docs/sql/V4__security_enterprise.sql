-- =====================================================
-- V4: Security Enterprise - Refresh Tokens, Auditoría,
--     Account Lockout, Password Policy, User States
-- =====================================================

-- 1. Expandir tabla usuario con campos enterprise
ALTER TABLE usuario ADD estado_usuario VARCHAR(20) NOT NULL DEFAULT 'ACTIVE';
ALTER TABLE usuario ADD failed_login_attempts INT NOT NULL DEFAULT 0;
ALTER TABLE usuario ADD locked_until DATETIME2 NULL;
ALTER TABLE usuario ADD password_changed_at DATETIME2 NULL;
ALTER TABLE usuario ADD password_expires_at DATETIME2 NULL;
ALTER TABLE usuario ADD created_at DATETIME2 NOT NULL DEFAULT GETDATE();
ALTER TABLE usuario ADD updated_at DATETIME2 NOT NULL DEFAULT GETDATE();

-- Inicializar password_changed_at para usuarios existentes
UPDATE usuario SET password_changed_at = GETDATE() WHERE password_changed_at IS NULL;

-- 2. Tabla de Refresh Tokens
CREATE TABLE sec.refresh_token (
    id_refresh_token BIGINT IDENTITY(1,1) PRIMARY KEY,
    token            VARCHAR(512)  NOT NULL,
    id_usuario       INT           NOT NULL,
    expires_at       DATETIME2     NOT NULL,
    revoked          BIT           NOT NULL DEFAULT 0,
    revoked_at       DATETIME2     NULL,
    ip_address       VARCHAR(45)   NULL,
    user_agent       VARCHAR(500)  NULL,
    created_at       DATETIME2     NOT NULL DEFAULT GETDATE(),

    CONSTRAINT fk_refresh_token_usuario FOREIGN KEY (id_usuario) REFERENCES usuario(id),
    CONSTRAINT uk_refresh_token_token UNIQUE (token)
);

CREATE INDEX idx_refresh_token_usuario ON sec.refresh_token(id_usuario);
CREATE INDEX idx_refresh_token_expires ON sec.refresh_token(expires_at);

-- 3. Tabla de Auditoría de Seguridad
CREATE TABLE sec.auditoria_seguridad (
    id_auditoria  BIGINT IDENTITY(1,1) PRIMARY KEY,
    tipo_evento   VARCHAR(30)   NOT NULL,
    username      VARCHAR(100)  NOT NULL,
    descripcion   VARCHAR(500)  NULL,
    ip_address    VARCHAR(45)   NULL,
    user_agent    VARCHAR(500)  NULL,
    target_user   VARCHAR(100)  NULL,
    detalles      VARCHAR(2000) NULL,
    exitoso       BIT           NOT NULL DEFAULT 1,
    created_at    DATETIME2     NOT NULL DEFAULT GETDATE()
);

CREATE INDEX idx_audit_seg_tipo    ON sec.auditoria_seguridad(tipo_evento);
CREATE INDEX idx_audit_seg_usuario ON sec.auditoria_seguridad(username);
CREATE INDEX idx_audit_seg_fecha   ON sec.auditoria_seguridad(created_at);

-- 4. Limpiar refresh tokens expirados (ejecutar periódicamente)
-- DELETE FROM sec.refresh_token WHERE expires_at < DATEADD(DAY, -30, GETDATE());
