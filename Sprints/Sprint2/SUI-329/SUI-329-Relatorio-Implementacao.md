# SUI-329 — Validar Integridade do Cadastro Multiempresa

## Identificação

- Task: [SUI-329](https://icarodias1978-1786100621291.atlassian.net/browse/SUI-329)
- Sprint: Sprint 2
- Data da implementação: 14/09/2026
- Revisão de integridade: 15/09/2026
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
Na revisão final, `TRIM` foi substituído por `BTRIM` com uma lista controlada de
espaços Unicode nas bordas. A aplicação e a V11 passam a utilizar a mesma regra,
inclusive ao preencher registros existentes. A V11 não foi aplicada em nenhuma
base que será preservada; por isso sua versão ainda pôde ser corrigida nesta branch.

## Arquivos impactados

### Criado

- `backend/src/test/java/espm/qsoftaigovernance/organizacao/CadastroOrganizacionalIntegridadeTests.java`
  - contém dez testes automatizados da SUI-329;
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
  - usa `BTRIM` com a mesma lista de espaços de borda da aplicação, evitando
    duplicidades legadas causadas por espaços Unicode.
- `backend/src/main/java/espm/qsoftaigovernance/organizacao/domain/NormalizacaoNomeOrganizacional.java`
  - centraliza o recorte das bordas e a conversão de capitalização de nomes;
  - mantém uma lista Unicode estável, equivalente ao `strip()` do Java 25 atual.
- `backend/src/test/java/espm/qsoftaigovernance/organizacao/NormalizacaoNomeOrganizacionalTests.java`
  - compara a lista controlada com `strip()` para todos os caracteres BMP;
  - confirma espaços Unicode nas bordas e preservação de espaços internos.
- `backend/src/test/java/espm/qsoftaigovernance/organizacao/CadastroOrganizacionalPostgreSqlIT.java`
  - repete os dez cenários HTTP e de persistência da SUI-329 no PostgreSQL real.

### Atualizado

- `backend/src/main/java/espm/qsoftaigovernance/organizacao/infrastructure/persistence/DepartamentoJpaEntity.java`
  - mantém `department_name_normalized` sincronizado no cadastro e na atualização.
- `backend/src/main/java/espm/qsoftaigovernance/organizacao/infrastructure/persistence/CargoJpaEntity.java`
  - mantém `job_role_name_normalized` sincronizado no cadastro e na atualização.
- `backend/src/main/java/espm/qsoftaigovernance/organizacao/application/internal/EstruturaOrganizacionalService.java`
  - usa a mesma lista de espaços de borda para nomes de departamento e cargo,
    sem alterar as regras dos demais campos textuais.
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
    para nomes no limite de 150 caracteres;
  - aplica a V11 após popular um schema temporário com dados V10 e testa o rollback
    seguro quando dados legados possuem nomes equivalentes;
  - verifica objetos essenciais por nome, sem contagens totais frágeis.
- `backend/src/main/resources/application.properties`
  - define o placeholder Flyway como `COLLATE "und-x-icu"` para PostgreSQL.
- `backend/src/test/resources/application-test.properties`
  - deixa o placeholder vazio para a migration rodar no H2 dos testes HTTP.
- `backend/pom.xml`
  - inclui `PostgreSqlSchemaIT` e `CadastroOrganizacionalPostgreSqlIT` no perfil
    `postgres-integration` executado no CI.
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

### 10. Espaços Unicode nas bordas

A suíte cadastra nomes com U+2002 antes e depois do texto. A API persiste o nome sem
esses espaços, e tanto um segundo POST quanto uma inserção SQL direta equivalente
são rejeitados sem linha adicional. O cenário é repetido no H2 e no PostgreSQL.

### Migration V11 sobre dados V10

`PostgreSqlSchemaIT` cria schemas temporários separados dentro da base descartável.
Aplica as migrations até a V10, insere departamentos e cargos legados com espaços
Unicode, aplica a V11 e confirma o preenchimento normalizado e a unicidade. Em outro
schema, insere dois nomes legados equivalentes e confirma que a V11 falha com rollback:
as duas linhas originais permanecem e a coluna nova não fica parcialmente criada.
Os schemas temporários são removidos ao fim de cada cenário.

## Rastreabilidade dos critérios de aceite

| Critério de aceite | Evidência | Resultado |
| --- | --- | --- |
| Empresa ou departamento inexistente recebe HTTP 4xx e não altera o banco | Teste de referências inexistentes valida HTTP 404 e contagem zero em `employees` e `auth_users` | Atendido |
| Identificadores definidos como únicos por tenant possuem constraints verificáveis | Por decisão do projeto, a chave global garante a unicidade dentro de todos os tenants; a consulta ao catálogo confirma as constraints compostas e um teste rejeita reutilização de IDs entre empresas | Atendido com decisão documentada |
| Duplicidade no mesmo escopo é rejeitada sem registro adicional | Testes de POST, PUT e SQL direto validam capitalização, e-mail, HTTP 409, rollback e contagens no banco | Atendido |
| Testes cobrem cadastro válido, duplicidade e referência inválida | Dez testes HTTP são repetidos em H2 e PostgreSQL; dois testes adicionais cobrem a V11 com dados legados | Atendido |

## Resultado dos testes executados

### Suíte direcionada

```text
CadastroOrganizacionalIntegridadeTests: 10 testes, sem falhas ou erros
NormalizacaoNomeOrganizacionalTests: 2 testes, sem falhas ou erros
BUILD SUCCESS
```

### Suíte completa do backend

```text
Tests run: 300, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

### Verificação no PostgreSQL real

Na verificação inicial, foi criada uma base separada `qsoft_sui329_final_20260915`
no PostgreSQL local 18.6. O comando `mvn -Ppostgresql-schema verify` aplicou as
11 migrations em uma base vazia e executou a versão anterior da suíte:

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

Antes da implementação, a suíte principal possuía 288 testes. A versão final da
SUI-329 adicionou dez cenários HTTP e dois testes unitários de normalização,
totalizando 300 sem regressões. `PostgreSqlSchemaIT` passou de três para oito testes;
os dez cenários HTTP também são repetidos no PostgreSQL.

Uma execução intermediária identificou que fixtures antigos inseriam departamentos
diretamente por SQL sem a nova coluna. Após a compatibilização listada neste relatório,
a suíte completa foi repetida e terminou com sucesso.

### Pré-verificação da base local antes da V11

A base PostgreSQL local configurada em `backend/.env` foi consultada somente em modo
leitura em 15/09/2026. Ela possui quatro departamentos e três cargos, e a V11 ainda
não consta como aplicada no `flyway_schema_history`. A consulta foi repetida após a
correção com a expressão definitiva `LOWER(BTRIM(..., espacos_de_borda) COLLATE
"und-x-icu")`. Foram encontrados **zero grupos de nomes duplicados** por empresa em ambas
as tabelas. O maior nome normalizado calculado tinha 17 caracteres em departamentos
e 23 em cargos, abaixo do limite técnico de 600.

Nenhuma migration, correção de dados ou limpeza foi executada nessa base. O resultado
vale para o estado consultado; novos cadastros anteriores à aplicação da V11 devem
ser conferidos novamente.

### Reprodução da etapa PostgreSQL do PR

Em 15/09/2026, uma reprodução anterior usou a base local descartável
`qsoft_sui329_ci_20260915` no PostgreSQL 18.6. Com `DB_NAME` e
`SCHEMA_TEST_DB_URL` apontando para ela, o comando
`mvn -Ppostgres-integration verify` reproduziu o perfil usado no PR:

```text
Testes gerais: 297, Failures: 0, Errors: 0, Skipped: 0
Testes PostgreSQL: 139, Failures: 0, Errors: 0, Skipped: 0
PostgreSqlSchemaIT: 6, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

A V11 preliminar foi aplicada nessa base vazia, e `PostgreSqlSchemaIT` foi executado
junto das demais integrações PostgreSQL. A base principal permaneceu
inalterada. Após os testes, a base descartável foi removida por
`DROP DATABASE`, sem conexões ativas; seus dados não são recuperáveis.

Após corrigir a V11, a base descartável `qsoft_sui329_fix_20260915` recebeu a
versão final. Uma execução direcionada verificou oito testes `PostgreSqlSchemaIT`
e dez testes `CadastroOrganizacionalPostgreSqlIT`, todos sem falhas. Depois, o perfil
completo do PR foi reproduzido na mesma base:

```text
Testes gerais: 300, Failures: 0, Errors: 0, Skipped: 0
Testes PostgreSQL: 151, Failures: 0, Errors: 0, Skipped: 0
PostgreSqlSchemaIT: 8, Failures: 0, Errors: 0, Skipped: 0
CadastroOrganizacionalPostgreSqlIT: 10, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Os schemas legados temporários foram removidos pelos próprios testes. Depois da
execução completa, confirmei zero schemas `sui329_legacy_%` e zero conexões ativas;
somente a base descartável `qsoft_sui329_fix_20260915` foi removida por
`DROP DATABASE`. Seus dados não são recuperáveis. A base principal da aplicação
permaneceu inalterada.

O CI do GitHub ainda deverá executar esse perfil em PostgreSQL 17 após o push.

## Como testar automaticamente

No PowerShell, acesse a pasta `backend` e execute somente a SUI-329:

```powershell
cd backend
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-25.0.2'
& 'C:\apache-maven-3.9.12\bin\mvn.cmd' -Dtest=CadastroOrganizacionalIntegridadeTests test
```

Resultado esperado:

```text
Tests run: 10, Failures: 0, Errors: 0, Skipped: 0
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

O comando deve terminar com `BUILD SUCCESS`, 300 testes do backend e oito testes
`PostgreSqlSchemaIT`. Não aponte essa variável para a base principal da aplicação.

O workflow `.github/workflows/database-integration.yml` executa
`mvn -Ppostgres-integration verify` no PR. Nesse job, `DB_NAME` e
`SCHEMA_TEST_DB_URL` apontam para a mesma base PostgreSQL criada apenas para o job;
o perfil agora inclui também `PostgreSqlSchemaIT` e
`CadastroOrganizacionalPostgreSqlIT`. Para reproduzi-lo localmente,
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

- Os dez testes HTTP da SUI-329 são executados em H2 e repetidos no PostgreSQL 18.6
  local pelo perfil `postgres-integration`. A SUI-350 permanece responsável por uma
  cobertura ponta a ponta PostgreSQL mais ampla, além deste fluxo organizacional.
- Os IDs de empresa, departamento, cargo e usuário permanecem como chaves primárias
  globais por decisão de negócio. O mesmo ID não pode ser reutilizado em empresas
  diferentes. Nomes de departamento e cargo podem ser reutilizados entre empresas, mas
  não dentro da mesma empresa, ainda que a capitalização seja diferente.
- A migration V11 falhará de forma segura se uma base existente já possuir, dentro da
  mesma empresa, nomes equivalentes após capitalização e recorte de espaços de borda.
  Esses dados precisam ser
  saneados antes de executar a migration; nenhum registro é removido automaticamente.
- Se uma versão preliminar da V11 tiver sido aplicada manualmente em uma base
  local, seu checksum Flyway poderá diferir da versão final. Diagnostique o
  histórico antes de qualquer `repair`; não aponte os testes para a base principal.
- Inserções SQL diretas devem preencher a coluna de nome normalizado com
  `LOWER(BTRIM(nome_original, espacos_de_borda) COLLATE "und-x-icu")` no PostgreSQL;
  um valor inconsistente é rejeitado por `CHECK`. O perfil H2 usa a mesma lista de
  espaços no `BTRIM`, sem a collation PostgreSQL.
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
