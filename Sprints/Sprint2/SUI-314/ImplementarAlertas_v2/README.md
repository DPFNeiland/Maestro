# ImplementarAlertas

Motor de alertas FinOps em Spring Boot com Strategy Pattern, persistência de alertas, deduplicação, histórico, resolução e isolamento por tenant via JWT.

## Regras principais

- **Orçamento:** gera `WARNING` a partir de `finops.alerts.budget-warning-threshold` e `CRITICAL` ao atingir/exceder 100%.
- **Licença:** gera `WARNING` dentro de `finops.alerts.license-warning-days` e `CRITICAL` após a expiração.
- **Faturamento:** considera a data esperada e a última fatura identificada. A ausência não transforma o custo em zero.
- **Deduplicação:** `tenant + período + categoria + referência`.
- **Segurança:** endpoints exigem JWT com o claim `tenant_id`.

## Endpoints

`POST /api/finops/alerts/evaluate` — avalia e persiste novos alertas.

`GET /api/finops/alerts?period=2026-09` — consulta o histórico do tenant autenticado.

`PATCH /api/finops/alerts/{alertId}/resolve` — resolve um alerta do tenant autenticado.

## Exemplo de payload

```json
{
  "period": "2026-09",
  "currentSpend": 9500.00,
  "budgetLimit": 10000.00,
  "currency": "USD",
  "licenseExpirationDate": "2026-09-20",
  "billing": {
    "frequency": "MONTHLY",
    "expectedInvoiceDate": "2026-09-05",
    "lastInvoiceDate": null,
    "sourceReference": "invoice:2026-09"
  }
}
```

O `tenantId` **não é recebido pelo body**. Ele é obtido do JWT autenticado.

## Configuração

Os limiares podem ser alterados sem recompilar:

```properties
FINOPS_BUDGET_WARNING_THRESHOLD=0.80
FINOPS_LICENSE_WARNING_DAYS=15
JWT_SECRET=uma-chave-secreta-com-tamanho-adequado
```

O H2 local é usado por padrão para desenvolvimento e testes. Em ambiente real, `DB_URL`, `DB_USERNAME` e `DB_PASSWORD` devem apontar para o banco da aplicação.

## Maven Wrapper

No Linux/macOS, execute:

```bash
./mvnw test
```

No Windows:

```bat
mvnw.cmd test
```

O wrapper deve ter permissão de execução no Git.
