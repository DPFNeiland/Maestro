# ConsolidarCusto_FinOpsIA

Módulo de consolidação FinOps para custos de IA, com isolamento por tenant, reconciliação contra fonte independente e conversão cambial rastreável.

## Fluxo
1. O tenant é obtido exclusivamente do `tenant_id` do JWT.
2. O cliente envia apenas `period` e as parcelas; não envia `authenticatedTenant` nem `expectedTotal`.
3. Cada parcela é validada e rejeitada se cruzar tenant, tiver campos inválidos ou `parcelId` duplicado.
4. Ausência (`originalAmount == null`) permanece ausência e não é convertida em zero.
5. Valores são convertidos para USD por `ExchangeRateProvider`, preservando taxa, data e fonte no resultado.
6. A reconciliação consulta uma fonte independente (`IndependentExpectedTotalProvider`).
7. O resultado informa `COMPLETE`, `PARTIAL` ou `INVALID`.

## Segurança
- Endpoint protegido por JWT.
- A rota exige a autoridade `SCOPE_finops:read`, derivada dos claims `scope`/`scp` do JWT.
- `tenant_id` e `sub` são derivados da autenticação; nenhum tenant é aceito por payload/header como autoridade.
- `FINOPS_SOURCE_SERVICE_TOKEN` deve existir somente em secret manager/variável de ambiente.
- Não registre token, payload financeiro bruto ou credenciais em logs.

## Configuração
Use variáveis de ambiente em produção:
- `JWT_HMAC_SECRET`
- `FINOPS_RECONCILIATION_URL`
- `FINOPS_SOURCE_SERVICE_TOKEN`
- `FINOPS_FX_BRL_TO_USD`
- `FINOPS_FX_EUR_TO_USD`
- `FINOPS_FX_EFFECTIVE_DATE`
- `FINOPS_FX_SOURCE`

As taxas configuradas são um mecanismo local de demonstração/integração; em produção, substituir por uma fonte de câmbio oficial que forneça taxa, data e origem.

## Reconciliação
A fonte independente esperada deve disponibilizar:
`GET /api/finops/reference-totals/{tenantId}/{period}`
com autenticação serviço-a-serviço e retornar um `BigDecimal` em JSON. O serviço consulta essa fonte somente quando a consolidação não é `INVALID`.

## Testes
Pré-requisito: Java 25. Execute `./mvnw test` (Linux/macOS) ou `mvnw.cmd test` (Windows). O Surefire falha caso nenhum teste seja encontrado.
