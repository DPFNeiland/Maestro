# Contrato do Gateway de IA

## Objetivo e limite desta entrega

O módulo `gatewayia` oferece uma porta independente de fornecedor e uma implementação
real da [Responses API da OpenAI](https://developers.openai.com/api/reference/resources/responses/methods/create).
A ferramenta `OpenAI API` e o modelo `gpt-4o-mini` constam na base sintética do projeto;
a ferramenta está aprovada para parte das empresas em `approved_ai_tools.csv`.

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
| `entrada` | texto | Obrigatória e não vazia. |
| `maximoTokensSaida` | tokens | Inteiro positivo. |

Saída (`RespostaIa`):

| Campo | Tipo/unidade | Origem na Responses API |
| --- | --- | --- |
| `provedor` | texto | Valor interno `openai`. |
| `requisicaoId` | texto | `id`. |
| `modelo` | texto | `model`. |
| `texto` | texto | Itens `output_text` da resposta. |
| `usoTokens.entrada` | tokens | `usage.input_tokens`. |
| `usoTokens.saida` | tokens | `usage.output_tokens`. |
| `usoTokens.total` | tokens | `usage.total_tokens`. |
| `latencia` | duração | Tempo medido pelo adapter. |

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
| `AUTENTICACAO` | HTTP 401/403 | Não |
| `REQUISICAO_INVALIDA` | HTTP 400/404/409/422 | Não |
| `LIMITE` | HTTP 429 | Sim |
| `TEMPO_ESGOTADO` | Timeout/HTTP 408 | Sim |
| `INDISPONIVEL` | Falha de rede ou serviço | Conforme a causa |
| `RESPOSTA_INVALIDA` | JSON ou contrato inesperado | Não |

Mensagens externas não são propagadas. Apenas um código externo com caracteres seguros
pode ser preservado para diagnóstico.

## Teste de integração controlado

`OpenAiResponsesAdapterTests` inicia um servidor HTTP local efêmero e exercita o fluxo
caso de uso → porta → adapter. Um cenário valida a requisição e a conversão da resposta;
outro simula HTTP 429 e comprova a normalização do erro sem vazamento da mensagem externa
ou da credencial. O teste não consome créditos nem depende da disponibilidade do provedor.

Para executar:

```powershell
cd backend
./mvnw.cmd -Dtest=OpenAiResponsesAdapterTests test
```
