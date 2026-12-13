ALTER TABLE audit_log
    ALTER COLUMN action TYPE VARCHAR(30);

CREATE INDEX IF NOT EXISTS ix_audit_log_created_at ON audit_log (created_at);
