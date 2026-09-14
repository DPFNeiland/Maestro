# Índice de Cobertura de KPI

O módulo calcula cobertura de KPI usando um contrato configurado por KPI, sem aceitar do cliente uma flag de ausência ou a população esperada.

## Contrato
- `kpiName` e `period` identificam o indicador/período.
- `indicatorValue` é o valor do KPI e preserva zero como valor válido.
- `observedCount` pode ser `null` para representar ausência de dados.
- `lastUpdateDate` e `referenceDate` permitem cálculo determinístico de frescor.
- unidade, população esperada, fonte, janela de atualização e faixas são definidos em `application.properties`.

## Estados
`AVAILABLE`, `PARTIAL`, `MISSING`, `STALE` e `NOT_APPLICABLE`.

A invariância aplicada é `0 <= observedCount <= expectedCount` quando há observação. Os limites são comparados antes do arredondamento da cobertura.

## Segurança
O endpoint exige JWT e extrai `tenant_id` da autenticação. O tenant não faz parte do payload.

## Java/Maven
Use Java 25 para reproduzir a configuração declarada no `pom.xml`. O Maven Wrapper foi marcado como executável (`mvnw`) e deve ser preferido aos comandos Maven instalados globalmente.
