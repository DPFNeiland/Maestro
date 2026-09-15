# Índice de Cobertura de KPI

Módulo responsável por calcular cobertura e frescor de KPIs a partir da fonte oficial do indicador.

## Contrato da API
O cliente envia somente:
- `kpiName`
- `period`

O cliente não fornece `observedCount`, `expectedCount`, `indicatorValue`, `lastUpdatedAt` nem `referenceDate`.

A `referenceDate` é obtida pelo servidor via `Clock` UTC. Isso impede que o cliente manipule o resultado de frescor.

## Fonte oficial do KPI
Cada KPI é configurado em `application.properties`. Quando `expected-count-mode=SOURCE`, a população esperada vem do snapshot retornado pela fonte, permitindo variação por tenant e período.

O snapshot deve conter:
- `indicatorValue`
- `observedCount` (pode ser `null` para ausência)
- `expectedCount`
- `lastUpdatedAt`

A chamada à fonte usa autenticação serviço-a-serviço com `KPI_SOURCE_SERVICE_TOKEN` e propaga somente o tenant autenticado em `X-Tenant-Id`. O serviço de cobertura não repassa o JWT do usuário. O JWT do usuário não é repassado à fonte. O token de serviço deve existir apenas no ambiente/secret manager.

## Estados
`AVAILABLE`, `PARTIAL`, `MISSING`, `STALE` e `NOT_APPLICABLE`.

Precedência:
1. `expectedCount = 0` -> `NOT_APPLICABLE`
2. `observedCount = null` -> `MISSING`
3. `lastUpdatedAt = null` -> `STALE`
4. timestamp além da janela -> `STALE`
5. `observedCount = expectedCount` -> `AVAILABLE`
6. caso contrário -> `PARTIAL`

## Cobertura e classificação
`coverage = observed / expected * 100`.

Os limites são comparados antes do arredondamento final para duas casas.

`coverageTier` pode ser `HIGH`, `MEDIUM`, `LOW` ou `INSUFFICIENT`. Dados `STALE` são classificados como `LOW` por segurança operacional; dados `MISSING` como `INSUFFICIENT`.

Um resultado é conclusivo somente quando o estado é `AVAILABLE` e a cobertura está no mínimo no threshold `MEDIUM`.

## Configuração
`expected-count-mode=CONFIGURED` usa uma população fixa no arquivo de configuração.
`expected-count-mode=SOURCE` exige `expectedCount` no snapshot e é o modo recomendado para populações que variam por tenant/período.

Em produção, `KPI_ROI_SOURCE` deve apontar para a fonte real. Não use `localhost` como fonte de produção.

## Segurança
O endpoint exige JWT com a autoridade `SCOPE_kpi:read`, e `tenant_id` + `sub` são obrigatórios no token. O tenant nunca faz parte do payload da API.

## Erros da fonte
- `401/403/404` da fonte -> `502 Bad Gateway`
- indisponibilidade/timeout/5xx -> `503 Service Unavailable`
- resposta inválida/vazia -> `502 Bad Gateway`

Os testes cobrem autenticação serviço-a-serviço, propagação do tenant, fronteiras de frescor, zero válido, `NOT_APPLICABLE`, ausência, configuração inválida e segurança do endpoint. O CI executa os testes com Java 25.

## Java/Maven
Use Java 25. O Maven Wrapper é a forma recomendada de executar o build:

```bash
./mvnw test
```
