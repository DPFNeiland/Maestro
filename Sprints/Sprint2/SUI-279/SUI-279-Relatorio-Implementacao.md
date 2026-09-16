# SUI-279 — Implementar RBAC e Isolamento Multi-Tenant

## Identificação

- Task: [SUI-279](https://icarodias1978-1786100621291.atlassian.net/browse/SUI-279)
- Sprint: Sprint 2
- Data da implementação: 16/09/2026
- Objetivo: aplicar autorização no backend, isolamento entre empresas e acesso gerencial restrito ao departamento.

## Resumo do que foi feito

Foi acrescentado o perfil técnico `MANAGER`, criado a partir da promoção de um
funcionário existente. A segurança agora possui regras explícitas para administração,
operações do tenant e leitura gerencial, com negação por padrão para rotas não mapeadas.

O escopo gerencial é confirmado no banco em cada requisição. Assim, a aplicação não
confia em um departamento gravado no token e uma transferência elimina imediatamente
o acesso ao departamento anterior. Consultas de equipe e consumo filtram empresa,
departamento e funcionário na própria query.

A revisão de segurança acrescentou a conferência do papel e da situação atuais do
usuário no banco, revogação de refresh tokens após promoção/atualização e auditoria
das negativas. Isso impede que um access token de `TENANT_USER` emitido antes da
promoção conserve permissões incompatíveis com `MANAGER`.

## Implementação

### Persistência

A migration `V12__create_department_managers.sql`:

- inclui `MANAGER` nas constraints de papel e escopo de `auth_users`;
- cria `department_managers`, mantendo um único departamento por gerente;
- cria `department_primary_managers`, permitindo zero ou um principal por departamento;
- vincula gerentes a funcionários e departamentos com chaves estrangeiras compostas.

O funcionário promovido mantém o mesmo registro, ID e e-mail. A troca de principal
remove a condição do anterior automaticamente. A transferência do gerente, de sua
lotação como funcionário e da condição de principal ocorre dentro da mesma transação.

### Endpoints e autorização

- `POST`, `GET` e `PUT /api/v1/empresas/{empresaId}/gerentes` para administração por `PLATFORM_ADMIN`.
- `GET /api/v1/empresas/{empresaId}/departamentos/{departamentoId}/funcionarios` para lista gerencial.
- `GET /api/v1/empresas/{empresaId}/departamentos/{departamentoId}/funcionarios/{funcionarioId}` para detalhe.
- `GET .../funcionarios/{funcionarioId}/consumos-ia` para consumo individual da equipe.
- `TENANT_USER` continua limitado aos endpoints corporativos já existentes.
- `MANAGER` não pode cadastrar ou atualizar funcionários, importar dados nem usar a API geral de consumo.
- `PLATFORM_ADMIN` não recebe acesso implícito aos dados corporativos de consumo.
- O administrador pode atualizar ou desativar um gerente pelo endpoint de usuário,
  preservando o perfil, o departamento e o vínculo gerencial; se ele era principal,
  essa condição é removida na mesma transação. Transferências usam o endpoint específico.
- Os matchers gerenciais enumeram lista, detalhe e consumo, sem curinga para futuras rotas.

Os DTOs gerenciais retornam somente dados organizacionais, e-mail, cargo,
senioridade, centro de custo, situação ativa e perfil; não há senha, hash ou token.

### Documentação

- `docs/api/rbac-multi-tenant.md`: matriz de permissão, contratos, payloads e erros.
- `README.md`: estado atual do RBAC e referência ao novo contrato.
- `docs/api/consumos-ia.md`: acesso gerencial ao consumo.
- `docs/architecture/adr/ADR-005-autenticacao-jwt-rbac.md`: papéis técnicos e validação dinâmica do vínculo.

## Critérios de aceite

| Critério | Evidência | Resultado |
| --- | --- | --- |
| Cada endpoint protegido possui autorização explícita | Rotas gerenciais enumeradas, grupos corporativos por papel e `anyRequest().denyAll()` | Atendido |
| Usuário sem permissão recebe 403 e não persiste alteração | Testes de POST e PUT de usuário com token `MANAGER` conferem banco inalterado | Atendido |
| Usuário não acessa registros de outra empresa manipulando IDs | Teste cross-tenant retorna 403 | Atendido |
| Consultas incluem o escopo do tenant | Queries filtram `company_id`; equipe também filtra `department_id` e funcionário | Atendido |
| Testes cobrem dois perfis e acesso cross-tenant | Cobertura de `PLATFORM_ADMIN`, `TENANT_USER` e `MANAGER`, além de cross-tenant/departamento | Atendido |

## Como testar automaticamente

No diretório `backend`, com Java 25:

```powershell
.\mvnw.cmd test
```

Resultado obtido em 16/09/2026: `306` testes executados, `0` falhas,
`0` erros e `0` testes ignorados (`BUILD SUCCESS`).

Com PostgreSQL descartável configurado pelas variáveis do projeto:

```powershell
.\mvnw.cmd -Ppostgres-integration verify
```

Esse perfil inclui `RbacMultiTenantPostgreSqlIT`, que valida constraints e um fluxo
HTTP de isolamento entre empresas. Nesta estação, a execução local PostgreSQL não foi
repetida porque o Docker Desktop não estava em execução; o teste foi incluído no mesmo
perfil utilizado pelo workflow de integração com PostgreSQL.

## Roteiro manual no Insomnia

1. Inicie a aplicação com PostgreSQL e autentique o `PLATFORM_ADMIN` em `POST /api/login`.
2. Crie empresa, dois departamentos, cargo e funcionários `TENANT_USER` pelos endpoints organizacionais.
3. Promova um funcionário em `POST /api/v1/empresas/{empresaId}/gerentes` com `principal: true`; espere `201` e `perfil: MANAGER`.
4. Consulte a lista e o detalhe de gerentes com o token administrativo; confirme empresa, departamento, cargo e condição de principal.
5. Promova outro gerente como principal do mesmo departamento; confirme que o anterior retorna `principal: false`.
6. Autentique o gerente e consulte a lista e o detalhe dos funcionários do seu departamento; espere `200` e ausência de senha/hash/token.
7. Troque o `empresaId` por outra empresa; espere `403`. Troque o departamento ou funcionário por outro fora do escopo; espere `404`.
8. Tente `POST` e `PUT` de usuário com o token do gerente; espere `403` e confirme que o banco não mudou.
9. Transfira o gerente via `PUT /gerentes/{gerenteId}`. Com o mesmo token anterior, confirme `404` no departamento antigo e `200` no novo.
10. Consulte `.../funcionarios/{funcionarioId}/consumos-ia` para um funcionário do departamento e confirme que outro departamento não é retornado.

## Pontos de atenção

- A V12 deve ser aplicada pelo Flyway; não criar as tabelas gerenciais manualmente.
- Não editar o papel para `MANAGER` diretamente em `auth_users`, pois a promoção também cria o vínculo organizacional.
- O endpoint comum permite manutenção administrativa do gerente, mas exige que perfil e departamento sejam preservados; transferência e condição de principal usam o endpoint específico.
- Os perfis de diretor e colaborador com visão individual continuam fora do escopo desta task.
