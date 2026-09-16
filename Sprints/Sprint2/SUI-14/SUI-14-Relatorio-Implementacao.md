# SUI-14 — Testes automatizados do cadastro de usuário e RBAC

## Task do Jira

[SUI-14](https://icarodias1978-1786100621291.atlassian.net/browse/SUI-14)

## Objetivo

Automatizar os quatro cenários de BDD definidos no DoD da US2 para o cadastro de usuário e sua autorização por perfil:

1. cadastro realizado com sucesso;
2. rejeição de e-mail duplicado;
3. rejeição de cadastro sem perfil selecionado;
4. acesso negado para perfil sem permissão.

## O que foi implementado

Foi criada a classe de integração `CadastroUsuarioRbacBddTests`, com quatro testes JUnit 5 executando a aplicação Spring Boot em porta aleatória e banco H2 isolado.

Os testes utilizam os componentes reais da aplicação:

- endpoint `POST /api/v1/empresas/{empresaId}/usuarios`;
- autenticação em `POST /api/login`;
- JWT e regras reais do Spring Security;
- validação Jakarta Bean Validation;
- serviços transacionais e repositórios reais;
- migrations Flyway;
- persistência em `employees` e `auth_users`.

Nenhum arquivo de produção foi alterado.

## Cobertura dos critérios de aceite

| Cenário do DoD | Teste automatizado | Validações principais |
| --- | --- | --- |
| Sucesso | `cadastraUsuarioComSucesso` | HTTP 201; vínculos de empresa, departamento e cargo; perfil `TENANT_USER`; registros persistidos; senha armazenada como hash BCrypt. |
| E-mail duplicado | `rejeitaEmailDuplicadoSemCriarRegistroAdicional` | HTTP 409; código `USUARIO_DUPLICADO`; comparação sem diferenciar maiúsculas/minúsculas; nenhum colaborador órfão; somente um e-mail persistido. |
| Perfil não selecionado | `rejeitaPerfilNaoSelecionadoSemPersistir` | HTTP 400; código `REQUISICAO_INVALIDA`; erro associado ao campo `perfil`; nenhuma alteração em `employees` ou `auth_users`. |
| Acesso negado por perfil | `negaCadastroParaPerfilSemPermissaoSemPersistir` | Um `TENANT_USER` recebe HTTP 403; quantidades do banco permanecem iguais; o usuário solicitado não é criado. |

## Arquivos impactados

- `backend/src/test/java/espm/qsoftaigovernance/identidade/CadastroUsuarioRbacBddTests.java`
- `Sprints/Sprint2/SUI-14/SUI-14-Relatorio-Implementacao.md`

## Como testar

### Pré-requisitos

- JDK 25 configurado em `JAVA_HOME`;
- executar os comandos a partir da pasta `backend`;
- não é necessário PostgreSQL, pois os testes usam um banco H2 descartável e aplicam as migrations automaticamente.

### Executar somente os quatro cenários da SUI-14

No PowerShell:

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-25.0.2'
.\mvnw.cmd -Dtest=CadastroUsuarioRbacBddTests test
```

Resultado esperado:

```text
Tests run: 4, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

### Executar toda a suíte do backend

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-25.0.2'
.\mvnw.cmd test
```

Resultado obtido em 16/09/2026:

```text
Tests run: 313, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

## Decisões técnicas

- Os cenários foram escritos em JUnit 5 com nomes BDD por meio de `@DisplayName`, seguindo a infraestrutura de testes já utilizada pelo projeto.
- Não foi adicionada dependência de Cucumber porque a task não exige arquivos `.feature` e o projeto não utiliza essa ferramenta.
- Cada execução cria identificadores aleatórios para evitar colisões entre cenários.
- Os cenários negativos consultam diretamente o banco antes e depois das requisições para comprovar ausência de persistência parcial.
- O cenário de e-mail duplicado usa variação de letras maiúsculas para também validar a normalização do e-mail.

## Conclusão

Os quatro cenários exigidos pelo DoD da SUI-14 estão cobertos por testes automatizados e a suíte completa permanece estável. Com base nas execuções locais, a task atende aos critérios de aceitação.
