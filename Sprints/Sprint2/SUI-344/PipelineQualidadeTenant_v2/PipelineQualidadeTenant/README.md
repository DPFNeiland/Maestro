# Pipeline Qualidade Tenant

Implementação da qualidade de ingestão no módulo `ingestao`.

## Contrato do CSV de Consumo IA

```text
record_id,department,numeric_value
r1,FINANCE,0.0
```

O tenant e o usuário **não fazem parte do payload**. O tenant é extraído da claim `tenant_id` do JWT e o usuário da claim `sub`.

## Regras principais

- FK de `department` é consultada por `tenant_id + code` no banco.
- Valores financeiros negativos são rejeitados.
- `0.0` é aceito como valor legítimo.
- Valor numérico ausente gera `PENDING`, não `REJECTED`.
- Normalização textual é aplicada antes da persistência e registrada como correção.
- `total = accepted + rejected + pending` sempre.
- `corrected` é uma dimensão complementar e pode se sobrepor a `accepted`/`pending`.
- Questões de qualidade são persistidas com arquivo, linha, campo, tipo, código de regra e motivo.
- Logs não exibem valores brutos da linha.

## Segurança

Configure `JWT_SECRET_BASE64` no ambiente para executar com JWT real. Segredos reais não devem ser versionados.
