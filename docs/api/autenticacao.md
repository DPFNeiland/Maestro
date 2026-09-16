# Autenticação, bloqueio e auditoria

## Endpoints

| Método e rota | Acesso | Finalidade |
| --- | --- | --- |
| `POST /api/login` | Público | Autenticar credenciais e emitir access/refresh tokens. |
| `POST /api/refresh` | Público | Rotacionar um refresh token válido e emitir uma nova sessão. |
| `POST /api/logout` | Público | Revogar o refresh token informado. |
| `GET /api/admin/authentication-events` | `PLATFORM_ADMIN` | Consultar a trilha técnica de autenticação. |

Login, refresh e logout retornam respostas com `Cache-Control: no-store`. Falhas de
autenticação usam a mesma resposta HTTP 401, sem revelar se a conta existe, está
inativa ou está bloqueada.

## Regra de proteção do login

Os valores padrão do MVP são:

| Variável de ambiente | Padrão | Significado |
| --- | --- | --- |
| `AUTH_LOGIN_MAX_FAILED_ATTEMPTS` | `5` | Limiar de falhas que bloqueia a conta. |
| `AUTH_LOGIN_FAILURE_WINDOW` | `PT15M` | Janela móvel em que as falhas são acumuladas. |
| `AUTH_LOGIN_LOCK_DURATION` | `PT15M` | Duração do bloqueio temporário. |

As durações seguem o formato ISO-8601 de `Duration`. Todos os três valores devem
ser positivos; uma configuração inválida impede a inicialização da aplicação.

O primeiro erro abre a janela e incrementa o contador. Erros dentro da janela
incrementam o mesmo contador. Ao alcançar o limiar, a conta recebe
`locked_until` e o evento de bloqueio é gravado imediatamente. Enquanto esse
instante estiver no futuro, qualquer senha é rejeitada com HTTP 401.

Um login válido antes do limiar limpa contador e início da janela. Quando o
bloqueio expira, a conta volta a aceitar autenticação automaticamente: um login
válido limpa o estado; uma nova falha inicia outra janela com contador igual a
um. Contas e tentativas simultâneas são serializadas por bloqueio de escrita no
registro do usuário.

## Eventos auditados

A tabela `authentication_login_events` registra eventos de forma estruturada:

| Campo | Conteúdo |
| --- | --- |
| `occurred_at` | Timestamp UTC gerado pelo backend. |
| `company_id` | Tenant conhecido; pode ser nulo para administrador global ou usuário desconhecido. |
| `user_id` | Identificador do usuário quando ele é conhecido. |
| `email_normalized` | E-mail normalizado quando disponível. |
| `event_type` | `LOGIN`, `REFRESH`, `LOGOUT`, `REVOCATION` ou `AUTHORIZATION`. |
| `result` | `SUCCESS`, `FAILURE`, `BLOCKED`, `REVOKED` ou `DENIED`. |
| `origin` | Endereço remoto observado diretamente pela aplicação. |

A origem não é recebida do corpo da requisição e cabeçalhos encaminhados, como
`X-Forwarded-For`, não são aceitos diretamente. Em uma implantação com proxy, a
infraestrutura deve configurar uma cadeia de proxies confiáveis antes de usar
esses cabeçalhos.

Senhas, hashes de senha, access tokens, refresh tokens completos, hashes de
refresh token e segredos JWT não fazem parte da entidade nem da resposta de
auditoria.

Refresh bem-sucedido registra a revogação do token anterior e a renovação.
Refresh inválido ou expirado registra falha quando o usuário puder ser
identificado. Logout de token ativo registra revogação e sucesso; token
desconhecido ou já revogado registra falha sem expor detalhes ao cliente.

## Consulta técnica

Negativas de papel ou escopo são gravadas como `AUTHORIZATION`/`DENIED`, sem o
conteúdo do token ou valores do corpo da requisição.

`GET /api/admin/authentication-events` aceita os filtros opcionais
`tenantId`, `usuarioId`, `tipo` e `resultado`. A paginação começa em zero,
usa `tamanho=50` por padrão e limita cada página a 100 eventos. O resultado é
ordenado do evento mais recente para o mais antigo e não pode ser armazenado em
cache.

Somente o administrador global `PLATFORM_ADMIN` possui acesso. Usuários de
tenant recebem HTTP 403; token ausente ou inválido recebe HTTP 401.

## Cobertura automatizada

`AutenticacaoEndpointTests` comprova:

- sucesso antes do limiar sem bloqueio indevido;
- bloqueio ao atingir cinco falhas;
- rejeição durante o bloqueio;
- reinício da contagem após a expiração;
- auditoria de login, refresh, logout e revogação;
- presença de timestamp, tenant, usuário, tipo, resultado e origem;
- ausência de senha, token e segredo na consulta;
- acesso à consulta somente pelo administrador global.
