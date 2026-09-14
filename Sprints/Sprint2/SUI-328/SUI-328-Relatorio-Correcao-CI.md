# SUI-328 — Relatório de correção do GitHub Actions

**Task:** SUI-328 — Implementar Cadastro de Empresas e Estrutura Organizacional

**Data da correção:** 14/09/2026

**Branch:** `SUI328`

**Commit original da entrega:** `74f3885`

**Base integrada:** `origin/main` em `4c7ff8a`
**Resultado:** falha de CI reproduzida por análise do merge e corrigida localmente

## Falha observada

O GitHub Actions encerrou a suíte com o seguinte resumo:

```text
Tests run: 288, Failures: 0, Errors: 164, Skipped: 0
BUILD FAILURE
```

A mesma branch, quando executada isoladamente antes da atualização da `main`, concluía
281 testes com sucesso. A diferença de sete testes correspondia aos testes de importação
adicionados posteriormente à branch principal.

## Causa raiz

A SUI-328 havia criado a migration:

```text
V8__create_job_roles.sql
```

Enquanto a branch estava em desenvolvimento, a `main` recebeu outras duas migrations:

```text
V8__create_import_batches.sql
V9__preserve_import_batch_timestamps_timezone.sql
```

O merge do Git não produzia conflito de nomes porque os dois arquivos V8 possuíam nomes
diferentes. Entretanto, o Flyway exige uma única migration para cada versão. Durante a
inicialização dos testes, ele encontrava duas migrations de versão 8 e impedia a criação
dos contextos Spring. A mesma falha de inicialização era então contabilizada em diversos
testes, produzindo os 164 erros do relatório do CI.

## Alterações realizadas

1. A referência local atualizada de `origin/main` foi incorporada à branch `SUI328` por
   merge, preservando o commit original da entrega.
2. O conflito de `backend/.env.example` foi resolvido mantendo a configuração padronizada
   da `main`, com o usuário `qsoft_app` e valores conhecidos apenas para desenvolvimento
   local.
3. `V8__create_job_roles.sql` foi renomeada para `V10__create_job_roles.sql`.
4. A ordem final das migrations passou a ser:

   ```text
   V8  — lotes de importação
   V9  — timestamps com fuso dos lotes
   V10 — cargos e relacionamento dos colaboradores
   ```

5. `PostgreSqlSchemaIT` foi atualizado para esperar:

   - 10 migrations aplicadas;
   - 25 tabelas de aplicação, desconsiderando `flyway_schema_history`;
   - 23 entidades JPA, pois as tabelas de importação usam persistência JDBC;
   - a coluna opcional `employees.job_role_id`.

6. A matriz de módulos manteve simultaneamente:

   - `identidade -> organizacao::api`, exigida pela SUI-328;
   - as novas dependências públicas do módulo `ingestao`, provenientes da `main`.

7. A documentação da API e o relatório original foram atualizados para referenciar a
   migration V10 e o total combinado de testes.

## Validação automatizada

Ambiente utilizado:

- Java 25.0.2;
- Maven 3.9.12;
- Spring Boot 4.1.1;
- H2 2.4 em modo de compatibilidade PostgreSQL.

Comando executado no diretório `backend`:

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-25.0.2'
& 'C:\apache-maven-3.9.12\bin\mvn.cmd' --batch-mode --no-transfer-progress clean test
```

Resultado:

```text
Successfully validated 10 migrations
Successfully applied 10 migrations, now at version v10
Tests run: 288, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

O teste específico `CadastroOrganizacionalEndpointTests` também foi executado dentro da
suíte combinada:

```text
Tests run: 2, Failures: 0, Errors: 0, Skipped: 0
```

## Validação PostgreSQL

O Docker não estava em execução nesta máquina durante a correção, portanto o perfil de
integração PostgreSQL não foi executado localmente. O workflow `Database integration` do
GitHub cria automaticamente uma instância PostgreSQL 17 descartável e será a validação
final depois que o merge for commitado e enviado.

Como a base PostgreSQL local que recebeu a antiga V8 foi declarada descartável, ela deve
ser substituída por uma base vazia. Nessa base, o Flyway aplicará naturalmente as
migrations V1 até V10. Não é necessário editar manualmente `flyway_schema_history`.

## Conclusão

A causa dos 164 erros não era a lógica dos endpoints da SUI-328, mas a colisão de versão
entre migrations criadas em branches paralelas. A migration de cargos foi posicionada
após as migrations já presentes na `main`, e a suíte combinada de 288 testes passou sem
falhas. Após o push, os workflows do Pull Request devem ser executados novamente para
confirmar o resultado no ambiente Linux e no PostgreSQL efêmero do GitHub Actions.
