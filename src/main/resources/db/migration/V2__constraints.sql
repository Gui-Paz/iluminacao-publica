ALTER TABLE IF EXISTS tb_relato
    ADD COLUMN IF NOT EXISTS ordem_servico_id BIGINT;

ALTER TABLE IF EXISTS tb_ordem_servico
    ADD COLUMN IF NOT EXISTS matricula_gestor VARCHAR(50),
    ADD COLUMN IF NOT EXISTS prazo_execucao DATE,
    ADD COLUMN IF NOT EXISTS prioridade VARCHAR(20) DEFAULT 'MEDIA';

DO $$
BEGIN
    IF EXISTS (
        SELECT 1
        FROM information_schema.columns
        WHERE table_schema = 'public'
          AND table_name = 'tb_ordem_servico'
          AND column_name = 'relato_id'
    ) THEN
        UPDATE tb_relato r
        SET ordem_servico_id = os.id
        FROM tb_ordem_servico os
        WHERE os.relato_id = r.id
          AND r.ordem_servico_id IS NULL;
    END IF;
END $$;

ALTER TABLE IF EXISTS tb_ordem_servico
    DROP COLUMN IF EXISTS relato_id CASCADE;

UPDATE tb_usuario
SET status = 'ATIVO'
WHERE status IS NULL OR TRIM(status) = '';

UPDATE tb_usuario
SET data_cadastro = CURRENT_DATE
WHERE data_cadastro IS NULL;

UPDATE tb_usuario
SET estado = NULL
WHERE estado IS NOT NULL AND TRIM(estado) = '';

UPDATE tb_relato
SET status = 'PENDENTE'
WHERE status IS NULL OR TRIM(status) = '';

UPDATE tb_relato
SET rua = 'Rua nao informada'
WHERE rua IS NULL OR TRIM(rua) = '';

UPDATE tb_relato
SET bairro = 'Bairro nao informado'
WHERE bairro IS NULL OR TRIM(bairro) = '';

UPDATE tb_relato
SET tipo_problema = 'OUTRO'
WHERE tipo_problema IS NULL OR TRIM(tipo_problema) = '';

UPDATE tb_relato
SET descricao = 'Descricao nao informada no registro legado.'
WHERE descricao IS NULL OR TRIM(descricao) = '';

UPDATE tb_relato
SET latitude = '0'
WHERE latitude IS NULL OR TRIM(latitude) = '';

UPDATE tb_relato
SET longitude = '0'
WHERE longitude IS NULL OR TRIM(longitude) = '';

UPDATE tb_relato
SET nome_foto = 'legado/sem-foto.jpg'
WHERE nome_foto IS NULL OR TRIM(nome_foto) = '';

UPDATE tb_relato
SET data_registro = CURRENT_TIMESTAMP
WHERE data_registro IS NULL;

UPDATE tb_relato
SET cep = NULL
WHERE cep IS NOT NULL AND TRIM(cep) = '';

UPDATE tb_ordem_servico
SET status = 'ABERTA'
WHERE status IS NULL OR TRIM(status) = '';

UPDATE tb_ordem_servico
SET prioridade = 'MEDIA'
WHERE prioridade IS NULL OR TRIM(prioridade) = '';

UPDATE tb_ordem_servico
SET equipe_responsavel = 'NAO_INFORMADA'
WHERE equipe_responsavel IS NULL OR TRIM(equipe_responsavel) = '';

UPDATE tb_ordem_servico
SET matricula_gestor = 'NAO_INFORMADA'
WHERE matricula_gestor IS NULL OR TRIM(matricula_gestor) = '';

UPDATE tb_ordem_servico
SET prazo_execucao = CURRENT_DATE
WHERE prazo_execucao IS NULL;

UPDATE tb_ordem_servico
SET data_abertura = CURRENT_TIMESTAMP
WHERE data_abertura IS NULL;

ALTER TABLE tb_usuario
    ALTER COLUMN nome SET NOT NULL,
    ALTER COLUMN cpf SET NOT NULL,
    ALTER COLUMN email SET NOT NULL,
    ALTER COLUMN senha SET NOT NULL,
    ALTER COLUMN status SET NOT NULL,
    ALTER COLUMN data_cadastro SET NOT NULL;

ALTER TABLE tb_relato
    ALTER COLUMN rua SET NOT NULL,
    ALTER COLUMN bairro SET NOT NULL,
    ALTER COLUMN tipo_problema SET NOT NULL,
    ALTER COLUMN descricao SET NOT NULL,
    ALTER COLUMN status SET NOT NULL,
    ALTER COLUMN data_registro SET NOT NULL,
    ALTER COLUMN latitude SET NOT NULL,
    ALTER COLUMN longitude SET NOT NULL,
    ALTER COLUMN nome_foto SET NOT NULL,
    ALTER COLUMN cidadao_id SET NOT NULL;

ALTER TABLE tb_ordem_servico
    ALTER COLUMN matricula_gestor SET NOT NULL,
    ALTER COLUMN equipe_responsavel SET NOT NULL,
    ALTER COLUMN prazo_execucao SET NOT NULL,
    ALTER COLUMN prioridade SET NOT NULL,
    ALTER COLUMN status SET NOT NULL,
    ALTER COLUMN data_abertura SET NOT NULL;

DO $$
DECLARE
    nome_constraint TEXT;
BEGIN
    FOR nome_constraint IN
        SELECT c.conname
        FROM pg_constraint c
        JOIN pg_attribute a
          ON a.attrelid = c.conrelid
         AND a.attnum = ANY (c.conkey)
        WHERE c.conrelid = 'tb_relato'::regclass
          AND c.contype = 'f'
          AND a.attname = 'ordem_servico_id'
    LOOP
        EXECUTE format('ALTER TABLE tb_relato DROP CONSTRAINT %I', nome_constraint);
    END LOOP;
END $$;

ALTER TABLE tb_relato
    ADD CONSTRAINT fk_relato_ordem_servico
    FOREIGN KEY (ordem_servico_id) REFERENCES tb_ordem_servico (id);

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM pg_constraint
        WHERE conname = 'uk_administrador_matricula'
          AND conrelid = 'tb_administrador'::regclass
    ) THEN
        ALTER TABLE tb_administrador
            ADD CONSTRAINT uk_administrador_matricula UNIQUE (matricula);
    END IF;
END $$;

ALTER TABLE tb_usuario DROP CONSTRAINT IF EXISTS chk_usuario_status;
ALTER TABLE tb_usuario DROP CONSTRAINT IF EXISTS chk_usuario_cpf_formato;
ALTER TABLE tb_usuario DROP CONSTRAINT IF EXISTS chk_usuario_email_formato;
ALTER TABLE tb_usuario DROP CONSTRAINT IF EXISTS chk_usuario_senha_hash;
ALTER TABLE tb_usuario DROP CONSTRAINT IF EXISTS chk_usuario_uf;

ALTER TABLE tb_usuario
    ADD CONSTRAINT chk_usuario_status
        CHECK (status IN ('ATIVO', 'SUSPENSO', 'CANCELADO')),
    ADD CONSTRAINT chk_usuario_cpf_formato
        CHECK (cpf ~ '^[0-9]{11}$'),
    ADD CONSTRAINT chk_usuario_email_formato
        CHECK (email ~* '^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+[.][A-Za-z]{2,}$'),
    ADD CONSTRAINT chk_usuario_senha_hash
        CHECK (senha ~ '^[0-9a-f]{64}$'),
    ADD CONSTRAINT chk_usuario_uf
        CHECK (estado IS NULL OR estado ~ '^[A-Z]{2}$');

ALTER TABLE tb_relato DROP CONSTRAINT IF EXISTS chk_relato_status;
ALTER TABLE tb_relato DROP CONSTRAINT IF EXISTS chk_relato_tipo_problema;
ALTER TABLE tb_relato DROP CONSTRAINT IF EXISTS chk_relato_cep;
ALTER TABLE tb_relato DROP CONSTRAINT IF EXISTS chk_relato_latitude;
ALTER TABLE tb_relato DROP CONSTRAINT IF EXISTS chk_relato_longitude;

ALTER TABLE tb_relato
    ADD CONSTRAINT chk_relato_status
        CHECK (status IN ('PENDENTE', 'EM_ANALISE', 'OS_GERADA', 'CONCLUIDA', 'CANCELADO', 'REJEITADO')),
    ADD CONSTRAINT chk_relato_tipo_problema
        CHECK (tipo_problema IN ('LAMPA_APAGADA', 'LAMPA_PISCANDO', 'POSTE_DANIFICADO', 'AREA_ESCURA', 'OUTRO')),
    ADD CONSTRAINT chk_relato_cep
        CHECK (cep IS NULL OR cep ~ '^[0-9]{8}$'),
    ADD CONSTRAINT chk_relato_latitude
        CHECK (latitude ~ '^-?([0-8]?[0-9]([.][0-9]+)?|90([.]0+)?)$'),
    ADD CONSTRAINT chk_relato_longitude
        CHECK (longitude ~ '^-?((1[0-7][0-9]|[0-9]?[0-9])([.][0-9]+)?|180([.]0+)?)$');

ALTER TABLE tb_ordem_servico DROP CONSTRAINT IF EXISTS chk_os_status;
ALTER TABLE tb_ordem_servico DROP CONSTRAINT IF EXISTS chk_os_prioridade;

ALTER TABLE tb_ordem_servico
    ADD CONSTRAINT chk_os_status
        CHECK (status IN ('ABERTA', 'EM_ANDAMENTO', 'AGUARDANDO_MATERIAL', 'CONCLUIDA', 'CANCELADA')),
    ADD CONSTRAINT chk_os_prioridade
        CHECK (prioridade IN ('BAIXA', 'MEDIA', 'ALTA', 'URGENTE'));

ALTER TABLE tb_administrador DROP CONSTRAINT IF EXISTS chk_administrador_matricula;

ALTER TABLE tb_administrador
    ADD CONSTRAINT chk_administrador_matricula
        CHECK (TRIM(matricula) <> '');
