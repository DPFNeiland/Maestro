# SUI-329 — Validar Integridade do Cadastro Multiempresa

## Identificação

- Task: [SUI-329](https://icarodias1978-1786100621291.atlassian.net/browse/SUI-329)
- Sprint: Sprint 2
- Data da implementação: 14/09/2026
- Objetivo: comprovar a integridade referencial, as regras de unicidade e a rejeição segura de cadastros organizacionais inválidos.

## Resumo do que foi feito

Foi criada uma suíte de integração dedicada à SUI-329. Os testes iniciam a aplicação em
uma porta aleatória, executam as migrations Flyway em um banco H2 descartável no modo de
compatibilidade PostgreSQL, autenticam um administrador e exercitam os endpoints HTTP
reais de empresa, departamento, cargo e usuário.

A suíte valida tanto a resposta HTTP quanto o estado das tabelas. Dessa forma, uma
resposta de erro só é considerada correta quando também não deixa registros parciais ou
adicionais no banco.

Após a revisão, foi definida a regra de negócio de que os IDs permanecem globalmente
únicos e os nomes de departamento e cargo são únicos por empresa sem diferenciar letras
maiúsculas e minúsculas. Para garantir essa regra também sob concorrência, foram
adicionadas colunas normalizadas e constraints de banco por meio de uma nova migration.
Uma validação posterior adicionou constraints `CHECK` para impedir que inserções SQL
diretas usem valores normalizados diferentes dos nomes originais.
Uma conferência Unicode mostrou que o `LOWER` do PostgreSQL no locale padrão pode
diferir do `Locale.ROOT` usado pelo Java. A migration agora usa a collation ICU neutra
`und-x-icu` no PostgreSQL e a expressão sem collation no perfil H2.

## Arquivos impactados

### Criado

- `backend/src/test/java/espm/qsoftaigovernance/organizacao/CadastroOrganizacionalIntegridadeTests.java`
  - contém nove testes automatizados da SUI-329;
  - usa identificadores aleatórios para evitar colisões entre execuções;
  - remove os dados associados ao prefixo de cada cenário e os eventos/tokens
    gerados pelo administrador exclusivo dessa suíte.
- `backend/src/main/resources/db/migration/V11__enforce_case_insensitive_organizational_names.sql`
  - cria as colunas normalizadas de departamento e cargo;
  - preenche os dados existentes;
  - adiciona constraints de unicidade por empresa;
  - exige por `CHECK` que os valores normalizados correspondam à expressão de
    normalização da respectiva base, inclusive para inserções SQL diretas;
  - utiliza um placeholder Flyway para a collation ICU no PostgreSQL;
  - usa colunas normalizadas de até 600 caracteres para comportar expansão Unicode
    de nomes originais válidos de até 150 caracteres.

### Atualizado

- `backend/src/main/java/espm/qsoftaigovernance/organizacao/infrastructure/persistence/DepartamentoJpaEntity.java`
  - mantém `department_name_normalized` sincronizado no cadastro e na atualização.
- `backend/src/main/java/espm/qsoftaigovernance/organizacao/infrastructure/persistence/CargoJpaEntity.java`
  - mantém `job_role_name_normalized` sincronizado no cadastro e na atualização.
- `docs/api/cadastro-organizacional.md`
  - adiciona a matriz de unicidade e seu respectivo escopo;
  - documenta HTTP 404 para referências inexistentes;
  - documenta HTTP 409 para duplicidades;
  - explicita o rollback transacional do cadastro de usuário;
  - inclui o comando para executar a suíte da SUI-329.
- `backend/src/test/java/espm/qsoftaigovernance/database/PostgreSqlSchemaIT.java`
  - atualiza a verificação do histórico Flyway para a V11;
  - verifica as novas constraints e a rejeição de valores inconsistentes e nomes
    duplicados no PostgreSQL real;
  - testa que a normalização Java e ICU coincide para uma letra Unicode especial e
    para nomes no limite de 150 caracteres.
- `backend/src/main/resources/application.properties`
  - define o placeholder Flyway como `COLLATE "und-x-icu"` para PostgreSQL.
- `backend/src/test/resources/application-test.properties`
  - deixa o placeholder vazio para a migration rodar no H2 dos testes HTTP.
- `backend/pom.xml`
  - inclui `PostgreSqlSchemaIT` no perfil `postgres-integration` executado no CI.
- `.github/workflows/database-integration.yml`
  - define `SCHEMA_TEST_DB_URL` para a base efêmera do serviço PostgreSQL do PR;
  - executa no mesmo job os testes de esquema e as demais integrações PostgreSQL.

### Fixtures compatibilizados com o schema V11

Os seguintes testes e o fixture de backup realizavam inserções SQL diretas em
`departments`. Eles foram atualizados para informar também o nome normalizado:

- `backend/src/test/java/espm/qsoftaigovernance/database/PostgreSqlSchemaIT.java`;
- `backend/src/test/java/espm/qsoftaigovernance/gatewayia/MetadadoUsoIaPersistenceTests.java`;
- `backend/src/test/java/espm/qsoftaigovernance/governanca/ConsumoIaEndpointContract.java`;
- `backend/src/test/java/espm/qsoftaigovernance/governanca/ConsumoIaPersistenceTests.java`;
- `backend/src/test/java/espm/qsoftaigovernance/governanca/ConsumoIaPostgreSqlIT.java`;
- `backend/src/test/java/espm/qsoftaigovernance/identidade/AutenticacaoEndpointTests.java`;
- `backend/src/test/java/espm/qsoftaigovernance/ingestao/ImportacaoEndpointTests.java`;
- `scripts/backup/backup-fixture.sql`.

Essa atualização não altera o comportamento testado por essas classes; apenas mantém os
dados de preparação compatíveis com a nova coluna obrigatória.

### Relatório

- `Sprints/Sprint2/SUI-329/SUI-329-Relatorio-Implementacao.md`

## Cenários automatizados

### 1. Cadastro válido com vínculos persistidos

O teste cadastra empresa, departamento, cargo e usuário. Em seguida, confirma:

- HTTP 201;
- empresa, departamento, cargo e perfil presentes na resposta;
- relacionamento correto em `employees`;
- vínculo correspondente em `auth_users`.

### 2. Referências organizacionais inexistentes

São realizadas tentativas de cadastro com:

- empresa inexistente;
- departamento inexistente;
- cargo inexistente.
- departamento existente pertencente a outra empresa;
- cargo existente pertencente a outra empresa.

Todas devem retornar HTTP 404 e o código `REFERENCIA_NAO_ENCONTRADA`. Depois das
tentativas, os testes confirmam que nenhum colaborador ou usuário de autenticação foi
persistido.

### 3. E-mail duplicado

Um segundo usuário, com outro identificador, é enviado com o mesmo e-mail do primeiro.
A diferença entre maiúsculas e minúsculas também é eliminada pela normalização.

O resultado esperado e verificado é:

- HTTP 409;
- código `USUARIO_DUPLICADO`;
- somente um `auth_users` para o e-mail;
- rollback do segundo registro em `employees`.

### 4. Unicidade dentro da empresa

O teste confirma que nomes iguais de departamento e cargo, com IDs diferentes e
variações de maiúsculas e minúsculas, recebem HTTP 409 quando enviados para a mesma
empresa. Também confirma que os mesmos nomes são aceitos em outra empresa, comprovando
o escopo por organização.

### 5. Atualização rejeitada sem alteração

Dois departamentos e dois cargos são cadastrados na mesma empresa. Tentativas de
atualizar o segundo departamento/cargo para o nome do primeiro, com outra capitalização,
devem retornar HTTP 409. A suíte confirma que os nomes originais e o cargo textual
legado do usuário vinculado permanecem inalterados.

### 6. IDs globais entre empresas

Com duas empresas cadastradas, a suíte tenta reutilizar IDs de departamento, cargo e
usuário da primeira empresa na segunda. Todas as operações são rejeitadas por HTTP 409,
sem criar linhas adicionais ou trocar o vínculo dos registros originais.

### 7. Inserções SQL diretas

O banco rejeita valores normalizados incompatíveis com os nomes originais por `CHECK`.
Também rejeita um segundo departamento ou cargo com outra capitalização do mesmo nome
na mesma empresa. As contagens confirmam que só os registros originais permanecem.

### 8. Nome no limite com expansão Unicode

Um nome de 150 letras maiúsculas Unicode, válido para os campos de departamento e
cargo, expande para 300 caracteres após a conversão para minúsculas. A suíte confirma
HTTP 201 e o valor técnico persistido, sem rejeição indevida. O mesmo limite é
comprovado no teste PostgreSQL por meio do serviço Java e da collation ICU.

### 9. Constraints verificáveis

A suíte consulta `information_schema.table_constraints` e
`information_schema.key_column_usage`. Para cada constraint, confirma o nome, a tabela,
o tipo e a ordem exata das colunas:

- `uk_departments_tenant_id`;
- `uk_departments_company_name`;
- `uk_departments_company_name_normalized`;
- `uk_employees_tenant_id`;
- `uk_job_roles_tenant_id`;
- `uk_job_roles_company_name`;
- `uk_job_roles_company_name_normalized`;
- `uk_auth_users_email`.

Além dessas constraints `UNIQUE`, a suíte confirma a presença de
`ck_departments_name_normalized` e `ck_job_roles_name_normalized` como `CHECK`.
`PostgreSqlSchemaIT` verifica a V11 e as quatro novas constraints diretamente no
PostgreSQL, além de testar a rejeição de dados inconsistentes e duplicados e a
correspondência de normalização Unicode entre Java e ICU.

## Rastreabilidade dos critérios de aceite

| Critério de aceite | Evidência | Resultado |
| --- | --- | --- |
| Empresa ou departamento inexistente recebe HTTP 4xx e não altera o banco | Teste de referências inexistentes valida HTTP 404 e contagem zero em `employees` e `auth_users` | Atendido |
| Identificadores definidos como únicos por tenant possuem constraints verificáveis | Por decisão do projeto, a chave global garante a unicidade dentro de todos os tenants; a consulta ao catálogo confirma as constraints compostas e um teste rejeita reutilização de IDs entre empresas | Atendido com decisão documentada |
| Duplicidade no mesmo escopo é rejeitada sem registro adicional | Testes de POST, PUT e SQL direto validam capitalização, e-mail, HTTP 409, rollback e contagens no banco | Atendido |
| Testes cobrem cadastro válido, duplicidade e referência inválida | Nove testes de integração cobrem os três grupos de comportamento | Atendido |

## Resultado dos testes executados

### Suíte direcionada

```text
Tests run: 9, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

### Suíte completa do backend

```text
Tests run: 297, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

### Verificação no PostgreSQL real

Foi criada uma base separada `qsoft_sui329_final_20260915` no PostgreSQL local 18.6.
O comando `mvn -Ppostgresql-schema verify` aplicou as 11 migrations em uma base vazia,
executou os 297 testes do backend e depois os seis testes `PostgreSqlSchemaIT`:

```text
PostgreSqlSchemaIT: Tests run: 6, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

A validação confirmou as constraints físicas da V11, a rejeição de inserções SQL
inconsistentes e duplicadas e a compatibilidade de nomes Unicode entre Java e ICU.
A base principal da aplicação não foi utilizada.
As bases temporárias criadas durante a conferência (`qsoft_sui329_review_20260915`,
`qsoft_sui329_icu_20260915` e `qsoft_sui329_final_20260915`) foram removidas após os
testes, sem conexões ativas; somente elas foram apagadas. Seus dados eram descartáveis
e não podem ser recuperados após o `DROP DATABASE`.

Antes da implementação, a suíte principal possuía 288 testes. A SUI-329 adicionou nove
testes, totalizando 297, sem regressões. A suíte PostgreSQL ganhou três testes, passando
de três para seis.

Uma execução intermediária identificou que fixtures antigos inseriam departamentos
diretamente por SQL sem a nova coluna. Após a compatibilização listada neste relatório,
a suíte completa foi repetida e terminou com sucesso.

### Pré-verificação da base local antes da V11

A base PostgreSQL local configurada em `backend/.env` foi consultada somente em modo
leitura em 15/09/2026. Ela possui quatro departamentos e três cargos, e a V11 ainda
não consta como aplicada no `flyway_schema_history`. Usando a mesma expressão ICU da
migration, foram encontrados **zero grupos de nomes duplicados** por empresa em ambas
as tabelas. O maior nome normalizado calculado tinha 17 caracteres em departamentos
e 23 em cargos, abaixo do limite técnico de 600.

Nenhuma migration, correção de dados ou limpeza foi executada nessa base. O resultado
vale para o estado consultado; novos cadastros anteriores à aplicação da V11 devem
ser conferidos novamente.

### Reprodução da etapa PostgreSQL do PR

Em 15/09/2026, foi criada a base local descartável
`qsoft_sui329_ci_20260915` no PostgreSQL 18.6. Com `DB_NAME` e
`SCHEMA_TEST_DB_URL` apontando para ela, o comando
`mvn -Ppostgres-integration verify` reproduziu o perfil usado no PR:

```text
Testes gerais: 297, Failures: 0, Errors: 0, Skipped: 0
Testes PostgreSQL: 139, Failures: 0, Errors: 0, Skipped: 0
PostgreSqlSchemaIT: 6, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

A V11 foi aplicada nessa base vazia, e `PostgreSqlSchemaIT` foi executado
junto das demais integrações PostgreSQL. A base principal permaneceu
inalterada. Após os testes, a base descartável foi removida por
`DROP DATABASE`, sem conexões ativas; seus dados não são recuperáveis.
O CI do GitHub ainda deverá executar o mesmo perfil em
PostgreSQL 17 após o push.

## Como testar automaticamente

No PowerShell, acesse a pasta `backend` e execute somente a SUI-329:

```powershell
cd backend
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-25.0.2'
& 'C:\apache-maven-3.9.12\bin\mvn.cmd' -Dtest=CadastroOrganizacionalIntegridadeTests test
```

Resultado esperado:

```text
Tests run: 9, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Para verificar regressões em todo o backend:

```powershell
cd backend
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-25.0.2'
& 'C:\apache-maven-3.9.12\bin\mvn.cmd' test
```

Para validar também em uma base PostgreSQL descartável e separada da aplicação, crie
essa base, configure `DB_USERNAME` e `DB_PASSWORD` para um usuário com acesso a ela e
aponte `SCHEMA_TEST_DB_URL` para a nova base. Em seguida, no diretório `backend`:

```powershell
$env:SCHEMA_TEST_DB_URL = 'jdbc:postgresql://localhost:5432/sua_base_de_teste'
& 'C:\apache-maven-3.9.12\bin\mvn.cmd' -Ppostgresql-schema verify
```

O comando deve terminar com `BUILD SUCCESS`, 297 testes do backend e seis testes
`PostgreSqlSchemaIT`. Não aponte essa variável para a base principal da aplicação.

O workflow `.github/workflows/database-integration.yml` executa
`mvn -Ppostgres-integration verify` no PR. Nesse job, `DB_NAME` e
`SCHEMA_TEST_DB_URL` apontam para a mesma base PostgreSQL criada apenas para o job;
o perfil agora inclui também `PostgreSqlSchemaIT`. Para reproduzi-lo localmente,
configure **ambas** as variáveis para uma base de teste descartável antes do comando:

```powershell
$env:DB_NAME = 'sua_base_de_teste'
$env:SCHEMA_TEST_DB_URL = 'jdbc:postgresql://localhost:5432/sua_base_de_teste'
& 'C:\apache-maven-3.9.12\bin\mvn.cmd' -Ppostgres-integration verify
```

Use as credenciais `DB_USERNAME` e `DB_PASSWORD` apenas na sua configuração local ou
nas variáveis protegidas do CI; não as registre no repositório.

Em uma máquina na qual o Maven Wrapper esteja funcionando, os comandos equivalentes são:

```powershell
.\mvnw.cmd -Dtest=CadastroOrganizacionalIntegridadeTests test
.\mvnw.cmd test
```

## Como validar manualmente no Insomnia

Com a aplicação e o PostgreSQL em execução:

1. Autentique o administrador em `POST /api/login`.
2. Use `Bearer <accessToken>` nas requisições seguintes.
3. Cadastre uma empresa em `POST /api/v1/empresas` e espere HTTP 201.
4. Cadastre um departamento e um cargo nessa empresa e espere HTTP 201.
5. Cadastre um usuário referenciando os dois recursos e espere HTTP 201.
6. Envie outro departamento, com ID diferente e o mesmo nome em outra capitalização, para a mesma empresa; espere HTTP 409.
7. Repita a validação para cargo usando outra capitalização; espere HTTP 409.
8. Envie outro usuário, com ID diferente e o mesmo e-mail; espere HTTP 409.
9. Tente cadastrar usuários com empresa, departamento e cargo inexistentes; espere HTTP 404.
10. Crie outra empresa e tente usar seu departamento ou cargo no usuário da primeira empresa; espere HTTP 404.
11. Tente atualizar um segundo departamento/cargo para o nome do primeiro em outra
    capitalização; espere HTTP 409 e confirme que o nome antigo permanece.
12. Tente reutilizar IDs de departamento, cargo e usuário na segunda empresa; espere
    HTTP 409 e confirme que seus vínculos originais não mudaram.
13. Consulte o banco e confirme que os cadastros rejeitados não criaram linhas
    adicionais em `employees` ou `auth_users`.

## Pontos de atenção

- Os testes HTTP utilizam H2 no modo PostgreSQL. A migration e as constraints também
  foram validadas diretamente no PostgreSQL 18.6 pelo perfil `postgresql-schema`.
  O teste ponta a ponta completo com PostgreSQL permanece no escopo da SUI-350.
- Os IDs de empresa, departamento, cargo e usuário permanecem como chaves primárias
  globais por decisão de negócio. O mesmo ID não pode ser reutilizado em empresas
  diferentes. Nomes de departamento e cargo podem ser reutilizados entre empresas, mas
  não dentro da mesma empresa, ainda que a capitalização seja diferente.
- A migration V11 falhará de forma segura se uma base existente já possuir, dentro da
  mesma empresa, nomes que difiram somente pela capitalização. Esses dados precisam ser
  saneados antes de executar a migration; nenhum registro é removido automaticamente.
- Se uma versão preliminar da V11 tiver sido aplicada manualmente em uma base
  local, seu checksum Flyway poderá diferir da versão final. Diagnostique o
  histórico antes de qualquer `repair`; não aponte os testes para a base principal.
- Inserções SQL diretas devem preencher a coluna de nome normalizado com
  `LOWER(TRIM(nome_original) COLLATE "und-x-icu")` no PostgreSQL; um valor
  inconsistente é rejeitado por `CHECK`. O perfil H2 utiliza `LOWER(TRIM(nome_original))`.
- O PostgreSQL usado na aplicação precisa oferecer suporte à collation ICU
  `und-x-icu`. A imagem oficial `postgres:17-alpine` utilizada no CI oferece suporte
  a ICU; instalações PostgreSQL customizadas sem ICU precisarão ser adaptadas.
- O teste PostgreSQL local utilizou a versão 18.6. O pipeline do GitHub utiliza
  PostgreSQL 17 e ainda precisa validar o commit proposto no PR.
- As mensagens `WARN` de violação de constraint durante os testes negativos são
  esperadas; os testes devem terminar com `BUILD SUCCESS`.

## Conclusão

Os critérios de aceite da SUI-329 foram cobertos por testes automatizados, constraints de
banco e documentação. As rejeições retornam códigos HTTP coerentes, preservam a
integridade do banco e aplicam a unicidade de nomes sem diferença de capitalização dentro
de cada empresa.
