# Contrato do Gateway de IA

## Objetivo e limite desta entrega

O módulo `gatewayia` oferece uma porta independente de fornecedor e uma implementação
real da [Responses API da OpenAI](https://developers.openai.com/api/reference/resources/responses/methods/create).
A ferramenta `OpenAI API` e o modelo `gpt-4o-mini` constam na base sintética do projeto.
Para o MVP, a OpenAI é o provedor técnico global da plataforma; a lista
`approved_ai_tools.csv` continuará sendo aplicada posteriormente como regra de uso por
empresa, sem alterar a escolha do adapter desta entrega.

Esta entrega implementa o adapter de saída. Endpoint público, seleção da ferramenta por
empresa, avaliação prévia de risco/custo e persistência das métricas pertencem a tarefas
posteriores do gateway.

## Contrato interno

O caso de uso `GerarRespostaIaUseCase` depende da porta `ProvedorIa`. O domínio não
recebe objetos, exceções ou SDKs da OpenAI.

Entrada (`SolicitacaoIa`):

| Campo | Tipo/unidade | Regra |
| --- | --- | --- |
| `modelo` | texto | Opcional; ausente usa o modelo configurado. |
| `entrada` | texto | Obrigatória, não vazia e limitada por configuração (50.000 caracteres por padrão). |
| `maximoTokensSaida` | tokens | Inteiro positivo, limitado a 4.096 por padrão. |

Saída (`RespostaIa`):

| Campo | Tipo/unidade | Origem na Responses API |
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
| `latencia` | duração | Tempo medido pelo adapter. |

`usoTokens` é obrigatório em respostas concluídas e opcional em recusas ou respostas
incompletas, pois o provedor pode não devolver a seção `usage` nesses resultados. Os
motivos externos `max_output_tokens` e `content_filter` são convertidos respectivamente
para `LIMITE_TOKENS_SAIDA` e `FILTRO_DE_CONTEUDO`; outros motivos viram `OUTRO`.

O adapter envia `store=false`. O código não registra prompt, resposta, token completo ou
credencial. Não há repetição automática nesta primeira versão, evitando duplicar consumo
ou cobrança em chamadas cujo resultado seja incerto.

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
falha de processamento, limites locais e HTTP 429 temporário e financeiro. Também comprova
que mensagens externas e credenciais não vazam pelo contrato. O teste não consome créditos
nem depende da disponibilidade do provedor.

Para executar:

```powershell
cd backend
./mvnw.cmd -Dtest=OpenAiResponsesAdapterTests test
```
