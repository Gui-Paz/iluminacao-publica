-- Regras adicionais do banco de dados.
-- Estas regras tambem sao aplicadas automaticamente pela migration:
-- src/main/resources/db/migration/V3__views_triggers_indices.sql
-- Execute manualmente apenas se for necessario reaplicar a view ou o trigger no PostgreSQL.

CREATE INDEX IF NOT EXISTS idx_relato_status_bairro
    ON tb_relato (status, bairro);

CREATE INDEX IF NOT EXISTS idx_relato_status
    ON tb_relato (status);

CREATE INDEX IF NOT EXISTS idx_relato_bairro
    ON tb_relato (bairro);

CREATE INDEX IF NOT EXISTS idx_relato_data
    ON tb_relato (data_registro);

CREATE INDEX IF NOT EXISTS idx_os_status_prioridade
    ON tb_ordem_servico (status, prioridade);

CREATE INDEX IF NOT EXISTS idx_os_status
    ON tb_ordem_servico (status);

CREATE INDEX IF NOT EXISTS idx_os_prioridade
    ON tb_ordem_servico (prioridade);

CREATE INDEX IF NOT EXISTS idx_usuario_email
    ON tb_usuario (email);

CREATE INDEX IF NOT EXISTS idx_auditoria_entidade
    ON tb_auditoria_log (entidade, entidade_id);

CREATE INDEX IF NOT EXISTS idx_auditoria_data
    ON tb_auditoria_log (data_hora);

CREATE OR REPLACE VIEW vw_relatos_ativos_por_bairro AS
SELECT
    bairro,
    COUNT(*) AS total_relatos_ativos
FROM tb_relato
WHERE status IN ('PENDENTE', 'EM_ANALISE', 'OS_GERADA')
GROUP BY bairro
ORDER BY total_relatos_ativos DESC;

CREATE OR REPLACE FUNCTION fn_relato_status_os()
RETURNS trigger AS $$
BEGIN
    IF NEW.ordem_servico_id IS NOT NULL
       AND OLD.ordem_servico_id IS DISTINCT FROM NEW.ordem_servico_id THEN
        NEW.status := 'OS_GERADA';
    END IF;

    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

DROP TRIGGER IF EXISTS trg_relato_status_os ON tb_relato;

CREATE TRIGGER trg_relato_status_os
BEFORE UPDATE OF ordem_servico_id ON tb_relato
FOR EACH ROW
EXECUTE FUNCTION fn_relato_status_os();
