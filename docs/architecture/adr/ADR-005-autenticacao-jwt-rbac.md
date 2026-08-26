# ADR-005 — Autenticação com JWT e autorização baseada em papéis

* **Status:** Proposto
* **Data:** 26/08/2026
* **Responsáveis:** Rodrigo Neiland
* **Decisão relacionada:** Segurança e controle de acesso

## Contexto

A plataforma possuirá diferentes perfis de usuário, com limites distintos de visualização:

* o colaborador visualiza seus próprios dados;
* o gestor visualiza dados autorizados de sua equipe ou departamento;
* o diretor ou administrador visualiza informações corporativas;
* informações de uma empresa não podem ser acessadas por outra.

A aplicação terá um frontend separado consumindo uma API REST. Portanto, será necessário autenticar cada requisição e aplicar autorização tanto pelo perfil quanto pelo escopo organizacional.

## Decisão

A autenticação será implementada com Spring Security e JWT.

Após fornecer credenciais válidas, o usuário receberá um token assinado. O token será enviado nas requisições à API pelo cabeçalho `Authorization`.

A autorização utilizará RBAC, inicialmente com os papéis:

* `COLLABORATOR`;
* `MANAGER`;
* `DIRECTOR`;
* `ADMIN`.

O papel do usuário não será suficiente isoladamente. A aplicação também verificará:

* empresa à qual o usuário pertence;
* departamento autorizado;
* propriedade do recurso solicitado;
* situação ativa ou bloqueada da conta.

O JWT conterá somente as informações mínimas necessárias, como identificador do usuário, empresa, papéis e datas de emissão e expiração. Senhas serão armazenadas com hash seguro.

O sistema também registrará tentativas de login e aplicará bloqueio temporário após repetidas falhas.

## Alternativas consideradas

### Sessões armazenadas no servidor

Facilitariam a revogação imediata, mas exigiriam armazenamento e sincronização das sessões.

### Autenticação externa com OAuth2 ou OpenID Connect

Seria adequada para integração corporativa, mas adicionaria dependência de um provedor externo e maior complexidade para o MVP.

### API Key por usuário

Não escolhida porque é mais adequada à comunicação entre sistemas do que ao login de pessoas.

### Verificação de perfil somente no frontend

Não escolhida porque o usuário poderia chamar diretamente os endpoints da API.

## Consequências positivas

* API sem estado de sessão;
* integração simples com frontend;
* suporte do Spring Security;
* papéis e escopos claramente definidos;
* facilidade de testar endpoints protegidos.

## Consequências negativas

* tokens válidos são difíceis de revogar imediatamente;
* tokens com duração excessiva aumentam o risco;
* configurações incorretas podem expor endpoints;
* todas as consultas ainda precisam aplicar o isolamento por empresa;
* armazenamento inseguro no frontend pode permitir roubo do token.

## Critérios de conformidade

* Nenhum endpoint protegido dependerá apenas de validação do frontend.
* O token deverá possuir expiração.
* O segredo ou chave de assinatura não poderá estar no Git.
* Senhas deverão utilizar algoritmo de hash seguro.
* Usuários não poderão consultar outra empresa.
* Gestores não poderão consultar departamentos não autorizados.
* Colaboradores somente poderão consultar os próprios dados.
* Tentativas de acesso negado deverão ser registradas para auditoria.
