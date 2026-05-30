# MER - Plataforma de Mapeamento de Iluminacao Publica

Este arquivo reflete o banco final aplicado pelo Flyway em
`src/main/resources/db/migration`.

```mermaid
erDiagram
    TB_USUARIO ||--o| TB_CIDADAO : especializa
    TB_USUARIO ||--o| TB_ADMINISTRADOR : especializa
    TB_CIDADAO ||--o{ TB_RELATO : cria
    TB_ORDEM_SERVICO ||--o{ TB_RELATO : agrupa

    TB_USUARIO {
        bigint id PK
        varchar nome
        varchar cpf UK
        varchar email UK
        varchar senha
        varchar telefone
        varchar foto_perfil
        varchar cep
        varchar logradouro
        varchar numero
        varchar bairro
        varchar municipio
        varchar estado
        varchar complemento
        date data_cadastro
        varchar status
    }

    TB_CIDADAO {
        bigint id PK,FK
    }

    TB_ADMINISTRADOR {
        bigint id PK,FK
        varchar matricula UK
        varchar nivel_acesso
        varchar regional
    }

    TB_ORDEM_SERVICO {
        bigint id PK
        varchar matricula_gestor
        varchar equipe_responsavel
        varchar prioridade
        date prazo_execucao
        varchar status
        timestamp data_abertura
        timestamp data_fechamento
        varchar observacoes
        varchar motivo_cancelamento
    }

    TB_RELATO {
        bigint id PK
        varchar cep
        varchar rua
        varchar bairro
        varchar ponto_referencia
        varchar tipo_problema
        varchar descricao
        varchar status
        timestamp data_registro
        varchar latitude
        varchar longitude
        varchar nome_foto
        bigint cidadao_id FK
        bigint ordem_servico_id FK
        varchar motivo_fechamento
    }

    TB_AUDITORIA_LOG {
        bigint id PK
        varchar acao
        varchar entidade
        bigint entidade_id
        varchar usuario_responsavel
        varchar matricula_responsavel
        varchar status_anterior
        varchar status_novo
        varchar descricao
        timestamp data_hora
    }
```

## Tabelas e relacionamentos

- `tb_usuario` e a tabela base dos usuarios, usando heranca `JOINED`.
- `tb_cidadao.id` referencia `tb_usuario.id`.
- `tb_administrador.id` referencia `tb_usuario.id`.
- `tb_relato.cidadao_id` referencia `tb_cidadao.id`.
- `tb_relato.ordem_servico_id` referencia `tb_ordem_servico.id`.
- `tb_ordem_servico` nao possui mais a coluna antiga `relato_id`; a relacao final e de uma O.S. para varios relatos.
- `tb_auditoria_log` guarda historico operacional. O responsavel e registrado por texto/matricula, sem FK direta.

## Constraints principais

- `tb_usuario.cpf` e `tb_usuario.email` sao unicos.
- `tb_usuario.cpf` aceita somente 11 digitos numericos.
- `tb_usuario.email` precisa seguir formato basico de e-mail.
- `tb_usuario.senha` precisa ser hash SHA-256 hexadecimal com 64 caracteres.
- `tb_usuario.estado` aceita `NULL` ou UF com 2 letras maiusculas.
- `tb_usuario.status` aceita `ATIVO`, `SUSPENSO` ou `CANCELADO`.
- `tb_relato.status` aceita `PENDENTE`, `EM_ANALISE`, `OS_GERADA`, `CONCLUIDA`, `CANCELADO` ou `REJEITADO`.
- `tb_relato.tipo_problema` aceita `LAMPA_APAGADA`, `LAMPA_PISCANDO`, `POSTE_DANIFICADO`, `AREA_ESCURA` ou `OUTRO`.
- `tb_relato.cep` aceita `NULL` ou 8 digitos numericos.
- `tb_relato.latitude` e `tb_relato.longitude` validam formato numerico dentro da faixa geografica.
- `tb_ordem_servico.status` aceita `ABERTA`, `EM_ANDAMENTO`, `AGUARDANDO_MATERIAL`, `CONCLUIDA` ou `CANCELADA`.
- `tb_ordem_servico.prioridade` aceita `BAIXA`, `MEDIA`, `ALTA` ou `URGENTE`.

## Views, triggers e indices

- View `vw_relatos_ativos_por_bairro`: consolida relatos ativos por bairro para dashboard/grafico.
- Trigger `trg_relato_status_os`: quando um relato recebe `ordem_servico_id`, seu status passa automaticamente para `OS_GERADA`.
- Indices principais: `idx_relato_status_bairro`, `idx_relato_status`, `idx_relato_bairro`, `idx_relato_data`, `idx_os_status_prioridade`, `idx_os_status`, `idx_os_prioridade`, `idx_usuario_email`, `idx_auditoria_entidade` e `idx_auditoria_data`.

## Migrations Flyway

- `V1__schema_inicial.sql`: cria as tabelas finais.
- `V2__constraints.sql`: remove legado `tb_ordem_servico.relato_id`, corrige dados antigos e adiciona constraints.
- `V3__views_triggers_indices.sql`: aplica indices, view e trigger PostgreSQL.
- `V4__aumenta_ponto_referencia_relato.sql`: aumenta `tb_relato.ponto_referencia` para 300 caracteres, alinhando a O.S. ao uso do ponto de referencia como informacao critica.
