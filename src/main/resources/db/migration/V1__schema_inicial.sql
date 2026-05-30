CREATE TABLE IF NOT EXISTS tb_usuario (
    id BIGSERIAL PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    cpf VARCHAR(11) NOT NULL UNIQUE,
    email VARCHAR(150) NOT NULL UNIQUE,
    senha VARCHAR(64) NOT NULL,
    telefone VARCHAR(20),
    foto_perfil VARCHAR(255),
    cep VARCHAR(8),
    logradouro VARCHAR(150),
    numero VARCHAR(20),
    bairro VARCHAR(100),
    municipio VARCHAR(100),
    estado VARCHAR(2),
    complemento VARCHAR(150),
    data_cadastro DATE NOT NULL DEFAULT CURRENT_DATE,
    status VARCHAR(20) NOT NULL DEFAULT 'ATIVO'
);

CREATE TABLE IF NOT EXISTS tb_cidadao (
    id BIGINT PRIMARY KEY,
    CONSTRAINT fk_cidadao_usuario
        FOREIGN KEY (id) REFERENCES tb_usuario (id)
);

CREATE TABLE IF NOT EXISTS tb_administrador (
    id BIGINT PRIMARY KEY,
    matricula VARCHAR(50) NOT NULL UNIQUE,
    nivel_acesso VARCHAR(40),
    regional VARCHAR(80),
    CONSTRAINT fk_administrador_usuario
        FOREIGN KEY (id) REFERENCES tb_usuario (id)
);

CREATE TABLE IF NOT EXISTS tb_ordem_servico (
    id BIGSERIAL PRIMARY KEY,
    matricula_gestor VARCHAR(50) NOT NULL,
    equipe_responsavel VARCHAR(100) NOT NULL,
    prioridade VARCHAR(20) NOT NULL DEFAULT 'MEDIA',
    prazo_execucao DATE NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'ABERTA',
    data_abertura TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    data_fechamento TIMESTAMP,
    observacoes VARCHAR(500),
    motivo_cancelamento VARCHAR(500)
);

CREATE TABLE IF NOT EXISTS tb_relato (
    id BIGSERIAL PRIMARY KEY,
    cep VARCHAR(8),
    rua VARCHAR(150) NOT NULL,
    bairro VARCHAR(100) NOT NULL,
    ponto_referencia VARCHAR(150),
    tipo_problema VARCHAR(40) NOT NULL,
    descricao VARCHAR(500) NOT NULL,
    status VARCHAR(25) NOT NULL DEFAULT 'PENDENTE',
    data_registro TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    latitude VARCHAR(50) NOT NULL,
    longitude VARCHAR(50) NOT NULL,
    nome_foto VARCHAR(255) NOT NULL,
    cidadao_id BIGINT NOT NULL,
    ordem_servico_id BIGINT,
    motivo_fechamento VARCHAR(500),
    CONSTRAINT fk_relato_cidadao
        FOREIGN KEY (cidadao_id) REFERENCES tb_cidadao (id),
    CONSTRAINT fk_relato_ordem_servico
        FOREIGN KEY (ordem_servico_id) REFERENCES tb_ordem_servico (id)
);

CREATE TABLE IF NOT EXISTS tb_auditoria_log (
    id BIGSERIAL PRIMARY KEY,
    acao VARCHAR(80) NOT NULL,
    entidade VARCHAR(50) NOT NULL,
    entidade_id BIGINT NOT NULL,
    usuario_responsavel VARCHAR(80),
    matricula_responsavel VARCHAR(50),
    status_anterior VARCHAR(30),
    status_novo VARCHAR(30),
    descricao VARCHAR(600),
    data_hora TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
