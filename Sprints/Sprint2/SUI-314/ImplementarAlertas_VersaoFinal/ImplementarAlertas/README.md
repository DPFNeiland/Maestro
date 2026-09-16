# ImplementarAlertas

Motor de alertas FinOps em Spring Boot com Strategy Pattern, persistência de alertas, deduplicação, histórico, resolução e isolamento por tenant via JWT.

## Regras principais

- **Orçamento:** gera `WARNING` a partir de `finops.alerts.budget-warning-threshold` e `CRITICAL` ao atingir/exceder 100%.
- **Licença:** gera `WARNING` dentro de `finops.alerts.license-warning-days` e `CRITICAL` após a expiração.
- **Faturamento:** considera a data esperada e a última fatura identificada. A ausência não transforma o custo em zero.
- **Deduplicação:** `tenant + período + categoria + referência`.
- **Segurança:** endpoints exigem JWT com o claim `tenant_id`.

## Endpoints

`POST /api/finops/alerts/evaluate` — avalia as regras e cria ou atualiza os alertas correspondentes.

`GET /api/finops/alerts?period=2026-09&page=0&size=50` — consulta o histórico do tenant autenticado. O tamanho da página é limitado a 100 itens.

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

`JWT_SECRET` é obrigatório em todos os ambientes e deve possuir pelo menos 32 bytes. Em desenvolvimento, defina uma chave local por variável de ambiente.

Para desenvolvimento local, ative explicitamente o profile `dev`; ele usa H2 e exige que uma chave JWT local seja informada por `JWT_SECRET`. Em ambiente real, ative o profile `prod` e configure `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` e `JWT_SECRET`; nesse profile o Hibernate usa `validate` e não altera o schema automaticamente. O schema de produção é versionado pelo Flyway em `src/main/resources/db/migration`. Em produção, `JWT_ISSUER` e `JWT_AUDIENCE` são obrigatórios e validados; no desenvolvimento eles são opcionais.

## Execução local

Ative o profile de desenvolvimento explicitamente:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

## Maven Wrapper

No Linux/macOS, execute:

```bash
./mvnw test
```

No Windows:

```bat
mvnw.cmd test
```

O wrapper deve ter permissão de execução no Git e sua distribuição é protegida por SHA-512.

## Comportamento dos alertas

Quando a mesma condição continua ativa, o alerta existente é atualizado. Isso permite transições como `WARNING -> CRITICAL` sem criar duplicatas. Um alerta `RESOLVED` volta para `OPEN` quando uma nova avaliação confirma que a condição de alerta continua ativa.

Os timestamps da API são representados como instantes (`ISO-8601`) e as regras que dependem de data usam o relógio de negócio configurado para `America/Sao_Paulo`. O contrato JSON rejeita campos desconhecidos.

## Produção

Use `SPRING_PROFILES_ACTIVE=prod` e forneça `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`, `JWT_ISSUER` e `JWT_AUDIENCE`. O profile de produção exige JWT com assinatura HS256, issuer e audience configurados.
