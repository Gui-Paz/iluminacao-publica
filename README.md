# Ilumina Maceio

Sistema web para mapeamento, acompanhamento e gestao de chamados de iluminacao publica.

## Tecnologias

- Java 17
- Spring Boot
- Thymeleaf
- Bootstrap
- PostgreSQL
- Spring Data JPA/Hibernate
- Flyway

## Como rodar

1. Configure um banco PostgreSQL chamado `iluminacao_publica`.
2. Confira usuario e senha em `src/main/resources/application.properties`.
3. No IntelliJ, selecione um JDK compativel e execute `IluminacaoPublicaApplication`.
4. Acesse `http://localhost:8080`.

Pelo terminal:

```powershell
.\mvnw.cmd spring-boot:run
```

## Banco de dados

As migrations ficam em:

```text
src/main/resources/db/migration
```

Arquivos principais:

- `V1__schema_inicial.sql`
- `V2__constraints.sql`
- `V3__views_triggers_indices.sql`
- `V4__aumenta_ponto_referencia_relato.sql`

## Funcionalidades

- Cadastro de usuarios cidadao/administrador
- Login e autenticacao por perfil
- Perfil do cidadao e edicao de dados
- Abertura de chamados com foto e GPS
- Acompanhamento e filtros de chamados
- Dashboard administrativo com grafico e tabela filtravel
- Gestao de ordens de servico
- Historico de operacoes/auditoria
- Relatorio gerencial
- Emissao de comprovantes imprimiveis

## Documentos de apoio

- `docs/MER.md`
- `docs/regras_postgresql.sql`
