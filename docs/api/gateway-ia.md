# Contrato do Gateway de IA

## Objetivo e limite desta entrega

O módulo `gatewayia` oferece uma porta independente de fornecedor e uma implementação
real da [Responses API da OpenAI](https://developers.openai.com/api/reference/resources/responses/methods/create).
A ferramenta `OpenAI API` e o modelo `gpt-4o-mini` constam na base sintética do projeto.
Para o MVP, a OpenAI é o provedor técnico global da plataforma; a lista
`approved_ai_tools.csv` continuará sendo aplicada posteriormente como regra de uso por
empresa, sem alterar a escolha do adapter desta entrega.

Esta entrega implementa o adapter de saída e a persistência segura dos metadados de uso.
Endpoint público, seleção da ferramenta por empresa e o motor de avaliação prévia de
risco/custo pertencem a tarefas posteriores do gateway.

## Contrato interno

O caso de uso `GerarRespostaIaUseCase` depende da porta `ProvedorIa`. O domínio não
recebe objetos, exceções ou SDKs da OpenAI. Toda execução também recebe um
`ContextoUsoIa` com `tenantId`, `usuarioId` e categoria de risco opcional.

Entrada (`SolicitacaoIa`):

| Campo | Tipo/unidade | Regra |
| --- | --- | --- |
| `modelo` | texto | Opcional; ausente usa o modelo configurado. |
| `entrada` | texto | Obrigatória, não vazia e limitada por configuração (50.000 caracteres por padrão). |
| `maximoTokensSaida` | tokens | Inteiro positivo, limitado a 4.096 por padrão. |

Saída (`RespostaIa`):

| Campo | Tipo/unidade | Origem/regra |
| --- | --- | --- |
| `provedor` | texto | Valor interno `openai`. |
| `requisicaoId` | texto | `id`. |
| `modelo` | texto | `model`. |
| `resultado` | enum | `CONCLUIDA`, `RECUSADA` ou `INCOMPLETA`. |
| `texto` | texto opcional | Itens `output_text`; pode ser parcial na resposta incompleta. |
| `motivoTermino` | enum | Motivo interno, sem expor texto de recusa do fornecedor. |
| `usoTokens.entrada` | tokens | `usage.input_tokens`. |
| `usoTokens.saida` | tokens | `usage.output_tokens`. |
| `usoTokens.total` | tokens | `usage.total_tokens`. |
| `custoUsd` | USD | Opcional; somente uma fonte explícita pode informá-lo. |
| `latencia` | duração | Tempo medido pelo adapter. |

`usoTokens` é opcional em qualquer resultado, pois o provedor pode não devolver a seção
`usage`; seus contadores também permanecem individualmente ausentes quando não forem
informados. Os
motivos externos `max_output_tokens` e `content_filter` são convertidos respectivamente
para `LIMITE_TOKENS_SAIDA` e `FILTRO_DE_CONTEUDO`; outros motivos viram `OUTRO`.

O adapter envia `store=false`. O código não registra prompt, resposta, token completo ou
credencial. Não há repetição automática nesta primeira versão, evitando duplicar consumo
ou cobrança em chamadas cujo resultado seja incerto.

## Metadados persistidos

A tabela `ai_gateway_usage_metadata` é uma trilha específica do Gateway e não substitui
`ai_usage_logs`, que representa o consumo consolidado da base analítica. O esquema
permitido contém somente:

| Campo | Regra |
| --- | --- |
| `usage_metadata_id`, `occurred_at` | Identificação e timestamp do evento. |
| `company_id`, `user_id` | Tenant e usuário responsáveis pela chamada. |
| `provider`, `model` | Provedor e modelo efetivamente selecionados. |
| `input_tokens`, `output_tokens` | Contadores independentes e opcionais retornados pelo provedor. |
| `cost_usd` | Custo opcional; permanece `NULL` enquanto não houver valor calculado por fonte explícita. |
| `latency_ms` | Latência retornada pelo adapter ou medida localmente nas falhas. |
| `status` | `CONCLUIDA`, `RECUSADA`, `INCOMPLETA`, `BLOQUEADA` ou `ERRO`. |
| `error_type`, `error_code` | Classificação técnica segura, sem mensagem externa. |
| `risk_category` | `BAIXO`, `MEDIO`, `ALTO` ou `CRITICO`, quando aplicável. |
| `external_request_id` | Identificador técnico opcional para rastreamento. |

Não existem campos de prompt, resposta ou corpo HTTP. Códigos e identificadores externos
fora do formato técnico permitido são descartados. O custo não é inferido a partir de uma
tabela desatualizada nem preenchido com zero: quando indisponível, permanece ausente.
Chamadas concluídas e falhas normalizadas são registradas automaticamente pelo caso de
uso. `RegistrarBloqueioIaUseCase` registra a decisão de risco por uma operação que sequer
recebe o conteúdo bloqueado.

## Configuração

| Variável | Obrigatória | Padrão |
| --- | --- | --- |
| `OPENAI_API_KEY` | Somente para chamada real | Vazia |
| `OPENAI_BASE_URL` | Não | `https://api.openai.com/v1` |
| `OPENAI_MODEL` | Não | `gpt-4o-mini` |
| `OPENAI_TIMEOUT` | Não | `PT30S` |
| `OPENAI_MAX_INPUT_CHARACTERS` | Não | `50000` |
| `OPENAI_MAX_OUTPUT_TOKENS` | Não | `4096` |

A chave deve ser fornecida pelo ambiente ou por um gerenciador de segredos e nunca
versionada. Conforme a [documentação de autenticação da OpenAI](https://platform.openai.com/docs/api-reference/authentication),
ela é enviada como Bearer token. HTTP sem TLS é aceito somente para `localhost` e
`127.0.0.1`, permitindo o teste controlado.

Se a chave estiver ausente, a aplicação inicia normalmente, mas uma chamada ao adapter
retorna `CONFIGURACAO`. Isso mantém módulos que ainda não usam o gateway executáveis.

## Erros normalizados

| Tipo interno | Situação principal | Temporário |
| --- | --- | --- |
| `CONFIGURACAO` | Chave ausente | Não |
| `AUTENTICACAO` | HTTP 401 | Não |
| `ACESSO_NEGADO` | HTTP 403 | Não |
| `REQUISICAO_INVALIDA` | Limite local ou HTTP 4xx não temporário | Não |
| `LIMITE` | HTTP 429 de taxa/velocidade | Sim |
| `LIMITE` | HTTP 429 de crédito, orçamento ou cota mensal | Não |
| `TEMPO_ESGOTADO` | Timeout/HTTP 408 | Sim |
| `INDISPONIVEL` | Falha de rede ou serviço | Conforme a causa |
| `PROCESSAMENTO_FALHOU` | Resposta com status `failed` | Conforme o código |
| `PROCESSAMENTO_CANCELADO` | Resposta com status `cancelled` | Não |
| `RESPOSTA_INVALIDA` | JSON ou contrato inesperado | Não |

Mensagens externas não são propagadas. Apenas um código externo com caracteres seguros
pode ser preservado para diagnóstico. Em erros HTTP, o header `x-request-id` também é
preservado como `requisicaoExternaId`, sem armazenar prompt, resposta ou credencial.

## Teste de integração controlado

`OpenAiResponsesAdapterTests` inicia um servidor HTTP local efêmero e exercita o fluxo
caso de uso → porta → adapter. A suíte valida sucesso textual, recusa, resposta incompleta,
falha de processamento, limites locais e HTTP 429 temporário e financeiro.
`MetadadoUsoIaPersistenceTests` inspeciona a tabela após chamada concluída, bloqueada e
com erro, além de verificar que conteúdo integral não aparece nos registros nem nos logs
capturados. Os testes não consomem créditos nem dependem da disponibilidade do provedor.

Para executar:

```powershell
cd backend
./mvnw.cmd -Dtest=OpenAiResponsesAdapterTests test
```
