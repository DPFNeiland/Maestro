# Cadastro de empresas e estrutura organizacional

## Objetivo e acesso

Esta API administra empresas, departamentos, cargos e usuários corporativos. Todas
as rotas deste documento exigem um access token com o papel `PLATFORM_ADMIN`:

```http
Authorization: Bearer <access-token>
```

Uma requisição sem token recebe HTTP 401. Um usuário autenticado com outro papel
recebe HTTP 403. As respostas de sucesso usam JSON e `Cache-Control: no-store`.

## Endpoints

| Recurso | Cadastro | Consulta | Atualização |
| --- | --- | --- | --- |
| Empresa | `POST /api/v1/empresas` | `GET /api/v1/empresas/{empresaId}` | `PUT /api/v1/empresas/{empresaId}` |
| Departamento | `POST /api/v1/empresas/{empresaId}/departamentos` | `GET /api/v1/empresas/{empresaId}/departamentos/{departamentoId}` | `PUT /api/v1/empresas/{empresaId}/departamentos/{departamentoId}` |
| Cargo | `POST /api/v1/empresas/{empresaId}/cargos` | `GET /api/v1/empresas/{empresaId}/cargos/{cargoId}` | `PUT /api/v1/empresas/{empresaId}/cargos/{cargoId}` |
| Usuário | `POST /api/v1/empresas/{empresaId}/usuarios` | `GET /api/v1/empresas/{empresaId}/usuarios/{usuarioId}` | `PUT /api/v1/empresas/{empresaId}/usuarios/{usuarioId}` |

Os cadastros retornam HTTP 201. Consultas e atualizações retornam HTTP 200.
As operações `POST` são estritamente de criação: um identificador já existente
retorna HTTP 409 e não altera o registro original. Alterações devem utilizar `PUT`.

## Empresa

Corpo do cadastro:

```json
{
  "id": "EMP-001",
  "nome": "Empresa Exemplo",
  "setor": "Tecnologia",
  "porte": "Média",
  "quantidadeColaboradores": 120
}
```

O identificador é imutável. No `PUT`, envie os demais campos sem `id`:

```json
{
  "nome": "Empresa Exemplo Atualizada",
  "setor": "Serviços de Tecnologia",
  "porte": "Grande",
  "quantidadeColaboradores": 180
}
```

## Departamento e cargo

Departamento e cargo possuem o mesmo formato de cadastro:

```json
{
  "id": "DEP-ENG",
  "nome": "Engenharia"
}
```

No `PUT`, somente o nome é alterável:

```json
{
  "nome": "Garantia de Qualidade"
}
```

Cada departamento e cargo é validado dentro da empresa presente na URL. Um
identificador pertencente a outra empresa não é aceito como referência de usuário.

## Usuário

Antes do usuário, a empresa, o departamento e o cargo referenciados precisam existir.
O cadastro recebe:

```json
{
  "id": "USR-001",
  "departamentoId": "DEP-ENG",
  "cargoId": "CAR-DEV",
  "senioridade": "Pleno",
  "dataContratacao": "2026-09-01",
  "centroCusto": "CC-ENG",
  "email": "pessoa@example.com",
  "senha": "senha-usuario-segura",
  "perfil": "TENANT_USER",
  "ativo": true
}
```

O e-mail é normalizado para minúsculas e deve ser único. A senha precisa ter entre
12 e 72 bytes UTF-8 e é armazenada somente como hash BCrypt. A API administrativa
aceita `TENANT_USER`; contas `PLATFORM_ADMIN` são provisionadas exclusivamente pelo
bootstrap seguro.

No `PUT`, o `id` não é informado. A senha é opcional: quando ausente ou vazia, o hash
atual é preservado.

```json
{
  "departamentoId": "DEP-QA",
  "cargoId": "CAR-QA",
  "senioridade": "Sênior",
  "dataContratacao": "2026-09-01",
  "centroCusto": "CC-QA",
  "email": "pessoa.qa@example.com",
  "perfil": "TENANT_USER",
  "ativo": true
}
```

A representação de resposta expõe as relações necessárias para validar a estrutura:

```json
{
  "id": "USR-001",
  "email": "pessoa.qa@example.com",
  "empresa": {
    "id": "EMP-001",
    "nome": "Empresa Exemplo Atualizada",
    "setor": "Serviços de Tecnologia",
    "porte": "Grande",
    "quantidadeColaboradores": 180
  },
  "departamento": {
    "id": "DEP-QA",
    "nome": "Garantia de Qualidade",
    "empresa": { "id": "EMP-001" }
  },
  "cargo": {
    "id": "CAR-QA",
    "nome": "Analista de QA",
    "empresa": { "id": "EMP-001" }
  },
  "senioridade": "Sênior",
  "dataContratacao": "2026-09-01",
  "centroCusto": "CC-QA",
  "perfil": "TENANT_USER",
  "ativo": true
}
```

Os objetos `empresa` aninhados em `departamento` e `cargo` são retornados completos;
o exemplo os abrevia apenas para destacar o vínculo.

## Erros tratados

Os erros usam `application/problem+json` e uma propriedade `codigo`.

| HTTP | Situação |
| --- | --- |
| 400 | Campo obrigatório ausente, formato inválido ou limite excedido. |
| 401 | Token ausente, expirado ou inválido. |
| 403 | Papel diferente de `PLATFORM_ADMIN`. |
| 404 | Empresa, departamento, cargo ou usuário não encontrado no escopo informado. |
| 409 | Identificador, nome de cargo na empresa ou e-mail de usuário duplicado. |

## Persistência e compatibilidade

A migration `V10__create_job_roles.sql` cria a tabela normalizada `job_roles` e o vínculo
opcional `employees.job_role_id`. O campo textual legado `employees.job_role` foi
preservado e continua preenchido. Assim, consultas e cargas antigas que ainda dependem
dele não precisam ser alteradas imediatamente.

## Teste automatizado

`CadastroOrganizacionalEndpointTests` executa o fluxo HTTP completo com H2 em modo de
compatibilidade PostgreSQL. O teste autentica o administrador, cadastra e consulta todos
os recursos, atualiza a estrutura, valida o escopo das relações diretamente no banco e
confirma que a senha foi persistida como hash BCrypt. Ao final, autentica o usuário
corporativo criado e confirma que ele recebe HTTP 403 ao tentar acessar a administração.
Um segundo cenário repete os IDs de empresa, departamento, cargo e usuário, confirma
HTTP 409 em todos os casos e verifica que os registros originais permanecem inalterados.

No diretório `backend`:

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-25.0.2'
& 'C:\apache-maven-3.9.12\bin\mvn.cmd' -Dtest=CadastroOrganizacionalEndpointTests test
```
