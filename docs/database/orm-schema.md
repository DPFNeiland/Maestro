# Modelo ORM e esquema físico do MVP

## Objetivo

Esta documentação descreve a modelagem inicial da task T2.1. O modelo transforma as 17 bases CSV fornecidas ao projeto em entidades JPA/Hibernate e em um esquema relacional versionado para PostgreSQL.

O PostgreSQL é o SGBD oficial, conforme o ADR-003. O H2 permanece apenas como validação rápida do build e não substitui o teste de integração no PostgreSQL.

## Decisões de modelagem

- As entidades JPA ficam em `infrastructure.persistence`, preservando o domínio sem dependências de Jakarta ou Hibernate.
- O banco é compartilhado fisicamente, mas cada tabela possui um módulo proprietário.
- Relacionamentos internos ao mesmo módulo utilizam associações JPA `@ManyToOne`.
- Relacionamentos entre módulos são representados por identificadores na entidade JPA e por chaves estrangeiras compostas no banco. Assim, a integridade é preservada sem criar dependências Java proibidas entre módulos.
- Todas as tabelas corporativas possuem vínculo direto ou indireto com `companies`.
- Os IDs dos CSVs são preservados como `VARCHAR(64)` para suportar valores como `C01`, `C01-E0001` e `BLD-C01-P01-000001`.
- Campos monetários e métricas decimais utilizam `NUMERIC`, nunca ponto flutuante binário.
- Campos opcionais identificados nas bases, como modelo de faturamento, centro de custo,
  preço, latência, quantidade de revisões, expiração e conclusão, aceitam `NULL`.
- Sentinelas introduzidos pela exportação tratada são normalizados na fronteira de
  ingestão e nunca são persistidos como valores de domínio.

## Propriedade das tabelas

| Módulo | Entidades/tabelas | Bases de origem |
| --- | --- | --- |
| Organização | `companies`, `departments`, `employees`, `projects` | `companies.csv`, `departments.csv`, `employees.csv`, `projects.csv` |
| Governança e FinOps | `ai_tools`, `ai_models`, `approved_ai_tools`, `approved_ai_tool_departments`, `ai_licenses`, `ai_budgets`, `ai_billing`, `ai_usage_logs`, `security_events` | Bases de tecnologia, aprovação, licenças, orçamento, faturamento, uso e segurança |
| Métricas e Maturidade | `builds`, `deployments`, `issues`, `pull_requests`, `training_records` | Bases de produtividade e capacitação |

Existem 18 tabelas porque `approved_ai_tools.csv` contém vários departamentos em uma única coluna. Essa informação foi normalizada em `approved_ai_tool_departments`.

## Relacionamentos principais

```mermaid
erDiagram
    companies ||--o{ departments : possui
    companies ||--o{ employees : emprega
    departments ||--o{ employees : agrupa
    companies ||--o{ projects : executa

    ai_tools ||--o{ ai_models : oferece
    companies ||--o{ approved_ai_tools : aprova
    ai_tools ||--o{ approved_ai_tools : recebe_aprovacao
    approved_ai_tools ||--o{ approved_ai_tool_departments : permite
    departments ||--o{ approved_ai_tool_departments : autorizado
    employees ||--o{ ai_licenses : recebe
    ai_tools ||--o{ ai_licenses : licencia

    companies ||--o{ ai_budgets : orca
    companies ||--o{ ai_billing : paga
    ai_models o|--o{ ai_billing : fatura
    employees ||--o{ ai_usage_logs : utiliza
    departments ||--o{ ai_usage_logs : contextualiza
    ai_models ||--o{ ai_usage_logs : processa
    projects o|--o{ ai_usage_logs : contextualiza

    employees ||--o{ security_events : gera
    ai_tools ||--o{ security_events : envolve
    projects ||--o{ builds : produz
    projects ||--o{ deployments : publica
    projects ||--o{ issues : possui
    projects ||--o{ pull_requests : possui
    employees ||--o{ issues : atua
    employees ||--o{ pull_requests : cria
    employees ||--o{ training_records : realiza
```

## Restrições físicas

A migration define:

- chaves primárias em todas as tabelas;
- chaves estrangeiras simples e compostas;
- isolamento de relacionamentos por `company_id`;
- unicidade de orçamento por empresa, centro de custo e competência;
- unicidade de licenças e aprovações conforme suas chaves de negócio;
- valores monetários, contadores, tokens, duração e latência não negativos;
- mês entre 1 e 12 e notas entre 0 e 100;
- datas de término, expiração e integração posteriores às datas de início;
- quantidade de testes com falha não superior à quantidade executada;
- índices para consultas por empresa, período, colaborador e projeto.

## Migration

As fontes versionadas do esquema são:

[`V1__create_mvp_schema.sql`](../../backend/src/main/resources/db/migration/V1__create_mvp_schema.sql)

[`V2__align_definitive_dataset_nullability.sql`](../../backend/src/main/resources/db/migration/V2__align_definitive_dataset_nullability.sql)

O mapeamento entre a exportação tratada, o significado oficial dos campos e o banco
está documentado em [Contrato da base definitiva](definitive-dataset-contract.md).

Depois que uma migration for aplicada em ambiente compartilhado, ela não deve ser editada. Evoluções devem criar `V2`, `V3` e assim por diante.

## Validação rápida

No diretório `backend`:

```powershell
.\mvnw.cmd clean verify
```

Esse comando aplica a migration no H2 em memória, inicia o contexto e faz o Hibernate validar a correspondência entre as entidades e o DDL.

## Validação oficial no PostgreSQL

Crie um banco isolado para o teste de esquema, sem reutilizar bancos com migrations de outras branches:

```sql
CREATE DATABASE qsoft_ai_governance_t21;
```

Disponibilize `DB_USERNAME` e `DB_PASSWORD` por variáveis de ambiente ou por um `backend/.env` local ignorado pelo Git. A URL pode ser substituída com `SCHEMA_TEST_DB_URL`.

Execute:

```powershell
.\mvnw.cmd -Ppostgresql-schema verify
```

O teste `PostgreSqlSchemaIT` comprova que:

1. o SGBD conectado é PostgreSQL;
2. as migrations V1 e V2 foram aplicadas com sucesso;
3. as 18 tabelas do MVP existem;
4. as chaves estrangeiras foram criadas;
5. o Hibernate reconhece as 18 entidades e valida o esquema físico.

## Limites desta task

- A carga dos CSVs não faz parte da T2.1.
- Repositórios Spring Data e casos de uso de persistência serão adicionados nas tasks funcionais.
- Configuração completa da conexão de desenvolvimento e smoke test de escrita/leitura pertencem à T2.2.
- Usuários, credenciais e RBAC serão detalhados na implementação do módulo de Identidade e Acesso; senhas nunca deverão ser armazenadas em texto puro.
