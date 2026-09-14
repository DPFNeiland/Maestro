# SUI-328 — Relatório de implementação e validação

**Task:** Implementar Cadastro de Empresas e Estrutura Organizacional  
**Data da validação:** 13/09/2026  
**Situação técnica:** implementação concluída e apta para revisão  
**Jira:** não alterado automaticamente; a finalização permanece sujeita à análise da equipe

## Resultado entregue

Foi implementado o fluxo administrativo para cadastrar, consultar e atualizar empresa,
departamento, cargo e usuário. A consulta do usuário retorna conjuntamente empresa,
departamento, cargo, perfil, senioridade e demais atributos organizacionais.

As novas operações são protegidas por JWT e aceitam somente o administrador global
`PLATFORM_ADMIN`. O cadastro do usuário corporativo cria, na mesma transação, o registro
organizacional em `employees` e a credencial em `auth_users`.

## Decisões para evitar conflito com a lógica existente

- O campo legado `employees.job_role` não foi removido nem renomeado.
- A tabela normalizada `job_roles` foi adicionada pela migration V10.
- O novo `employees.job_role_id` é opcional para que registros antigos continuem válidos.
- Novos cadastros preenchem simultaneamente o vínculo normalizado e o nome textual legado.
- A empresa de um colaborador permanece imutável; somente o vínculo com departamento e
  cargo pode ser atualizado dentro do mesmo tenant.
- A estrutura de autenticação, login, refresh, logout e bloqueio existente foi reutilizada.
- A senha nunca é retornada e é persistida com BCrypt.
- A atualização sem senha preserva o hash já existente.
- O módulo `identidade` depende somente da API pública do módulo `organizacao`; o teste do
  Spring Modulith foi atualizado para declarar e verificar essa dependência.

## Componentes implementados

### Organização

- Caso de uso público para empresa, departamento, cargo e colaborador.
- Serviço transacional com validação de campos e limites.
- Porta de persistência e adapter Spring Data JPA.
- Entidade e repositório de cargo.
- Repositórios com consultas limitadas por empresa.
- Controllers REST e tratamento padronizado de erros.

### Identidade

- Caso de uso de administração de usuários.
- Serviço que coordena organização e autenticação em uma única transação.
- Persistência de credencial com normalização de e-mail e BCrypt.
- Consulta e atualização de usuário por empresa.
- Controllers REST e tratamento dos erros de usuário.
- Proteção de `/api/v1/empresas` e subrotas para `PLATFORM_ADMIN`.

### Banco de dados

- `V10__create_job_roles.sql`: cria `job_roles`, índices, unicidade por empresa e chave
  estrangeira composta entre colaborador, empresa e cargo.
- `employees.job_role_id`: nova coluna relacional e compatível com registros legados.
- Testes de metamodelo JPA e schema PostgreSQL atualizados para considerar a nova entidade.

### Documentação e testes

- Contrato completo em `docs/api/cadastro-organizacional.md`.
- Teste de integração HTTP em `CadastroOrganizacionalEndpointTests`.
- Confirmação automatizada de HTTP 403 quando `TENANT_USER` tenta acessar a administração.
- Teste de regressão que rejeita IDs repetidos com HTTP 409 sem sobrescrever registros.
- Este relatório como evidência para análise da task.

## Correção identificada durante a validação manual

O teste no Insomnia revelou que um segundo `POST` de departamento com o mesmo ID
retornava 201. Como as entidades usam IDs atribuídos pela aplicação, o `save` do Spring
Data JPA podia executar `merge` e transformar indevidamente o cadastro em atualização.

Foi adicionada uma verificação explícita de existência antes da criação de empresa,
departamento, cargo e colaborador. O banco continua protegendo concorrência pela chave
primária, enquanto o fluxo comum agora retorna 409 de maneira determinística. Um novo
teste comprova também que os valores originais não são modificados.

## Endpoints entregues

| Método | Rota | Sucesso |
| --- | --- | --- |
| POST | `/api/v1/empresas` | 201 |
| GET | `/api/v1/empresas/{empresaId}` | 200 |
| PUT | `/api/v1/empresas/{empresaId}` | 200 |
| POST | `/api/v1/empresas/{empresaId}/departamentos` | 201 |
| GET | `/api/v1/empresas/{empresaId}/departamentos/{departamentoId}` | 200 |
| PUT | `/api/v1/empresas/{empresaId}/departamentos/{departamentoId}` | 200 |
| POST | `/api/v1/empresas/{empresaId}/cargos` | 201 |
| GET | `/api/v1/empresas/{empresaId}/cargos/{cargoId}` | 200 |
| PUT | `/api/v1/empresas/{empresaId}/cargos/{cargoId}` | 200 |
| POST | `/api/v1/empresas/{empresaId}/usuarios` | 201 |
| GET | `/api/v1/empresas/{empresaId}/usuarios/{usuarioId}` | 200 |
| PUT | `/api/v1/empresas/{empresaId}/usuarios/{usuarioId}` | 200 |

## Evidências do Definition of Done

| Critério de aceite | Evidência | Resultado |
| --- | --- | --- |
| Endpoints documentados para criar, consultar e atualizar empresa, departamento, cargo e usuário | Contrato `docs/api/cadastro-organizacional.md` e 12 rotas listadas acima | Atendido |
| Requisição válida persiste os relacionamentos esperados | O teste consulta `employees` e confirma `company_id`, `department_id`, `job_role_id` e o campo legado `job_role`; também confirma a credencial e o hash | Atendido |
| Consulta do usuário retorna empresa, departamento, cargo e perfil | O teste valida os objetos aninhados e `perfil = TENANT_USER` no POST, GET e PUT | Atendido |
| Teste automatizado comprova o fluxo completo de cadastro e consulta | `CadastroOrganizacionalEndpointTests.cadastraConsultaEAtualizaEstruturaCompletaComRelacionamentosPersistidos` percorre o fluxo real por HTTP | Atendido |

Conclusão: os quatro critérios de aceite da SUI-328 estão cobertos. A decisão de mover a
task no Jira deve ser tomada após code review e, se desejado, validação manual no ambiente
PostgreSQL da equipe.

## Execuções realizadas

Ambiente utilizado:

- Java 25.0.2;
- Maven 3.9.12;
- Spring Boot 4.1.1;
- H2 2.4 em modo PostgreSQL para os testes comuns.

Teste direcionado:

```powershell
& 'C:\apache-maven-3.9.12\bin\mvn.cmd' -Dtest=CadastroOrganizacionalEndpointTests test
```

Resultado: **2 testes, 0 falhas, 0 erros, 0 ignorados — BUILD SUCCESS**.

Suíte completa:

```powershell
& 'C:\apache-maven-3.9.12\bin\mvn.cmd' test
```

Resultado após integração com a `main`: **288 testes, 0 falhas, 0 erros, 0 ignorados — BUILD SUCCESS**.

O teste PostgreSQL dedicado não foi executado automaticamente nesta validação para não
aplicar migrations em um banco local sem a seleção explícita de uma base descartável. O
`PostgreSqlSchemaIT` foi atualizado para validar 25 tabelas, 10 migrations, a coluna
`job_role_id` e 23 entidades JPA quando a equipe executar esse perfil.

## Como reproduzir a validação automatizada

Abra o PowerShell na raiz do projeto e execute:

```powershell
cd backend
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-25.0.2'
& 'C:\apache-maven-3.9.12\bin\mvn.cmd' -Dtest=CadastroOrganizacionalEndpointTests test
```

Se `mvn` já estiver no `PATH`, o último comando pode ser substituído por:

```powershell
mvn.cmd -Dtest=CadastroOrganizacionalEndpointTests test
```

O resultado esperado termina com:

```text
Tests run: 2, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Para verificar regressões em todo o backend:

```powershell
mvn.cmd test
```

O resultado de referência após integração com a `main` é `Tests run: 288` e `BUILD SUCCESS`.

## Roteiro de validação manual

Use uma base PostgreSQL de desenvolvimento ou teste, nunca produção.

1. Configure `backend/.env` com banco, segredo JWT e credenciais do bootstrap:
   `AUTH_BOOTSTRAP_ADMIN_EMAIL` e `AUTH_BOOTSTRAP_ADMIN_PASSWORD`.
2. Inicie o PostgreSQL e execute o backend com `mvn.cmd spring-boot:run` dentro de
   `backend`. O Flyway deverá aplicar as migrations até a V10.
3. Faça `POST /api/login` com o administrador global e copie `accessToken`.
4. Envie o token como `Authorization: Bearer <token>` nas rotas administrativas.
5. Cadastre, nesta ordem, empresa, departamento, cargo e usuário usando os exemplos do
   contrato da API.
6. Consulte o usuário e confirme os objetos `empresa`, `departamento`, `cargo` e o campo
   `perfil`.
7. Atualize empresa, departamento, cargo e usuário e faça uma nova consulta.
8. Confirme que a senha não aparece em nenhuma resposta e que um token de `TENANT_USER`
   recebe HTTP 403 nessas rotas.

## Arquivos principais para revisão

- `backend/src/main/resources/db/migration/V10__create_job_roles.sql`
- `backend/src/main/java/espm/qsoftaigovernance/organizacao/application/EstruturaOrganizacionalUseCase.java`
- `backend/src/main/java/espm/qsoftaigovernance/organizacao/application/internal/EstruturaOrganizacionalService.java`
- `backend/src/main/java/espm/qsoftaigovernance/organizacao/infrastructure/persistence/EstruturaOrganizacionalRepositoryJpa.java`
- `backend/src/main/java/espm/qsoftaigovernance/organizacao/interfaces/OrganizacaoAdminController.java`
- `backend/src/main/java/espm/qsoftaigovernance/identidade/application/internal/AdministrarUsuarioService.java`
- `backend/src/main/java/espm/qsoftaigovernance/identidade/interfaces/UsuarioAdminController.java`
- `backend/src/test/java/espm/qsoftaigovernance/organizacao/CadastroOrganizacionalEndpointTests.java`
- `docs/api/cadastro-organizacional.md`

## Escopo que permanece para as próximas tasks

Esta entrega cria a base organizacional necessária, mas não encerra a T4/SUI-14. Os quatro
cenários BDD de cadastro e RBAC — sucesso, e-mail duplicado, perfil não selecionado e
acesso negado por perfil — serão tratados na task de QA depois das dependências SUI-329 e
SUI-279, conforme a ordem combinada.
