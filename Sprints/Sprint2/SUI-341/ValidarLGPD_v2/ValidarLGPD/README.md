# ValidarLGPD

Módulo de validação LGPD orientado por inventário versionado.

## Requisitos

- Java 25
- Maven Wrapper 3.3.4
- Um provedor OIDC/JWT acessível pela propriedade `JWT_ISSUER_URI`

## Regras principais

O inventário oficial está em `src/main/resources/lgpd-inventory-v1.json` e possui versão explícita. O payload da API não define finalidade, necessidade, retenção, logs ou exportação: essas propriedades vêm do inventário versionado.

Os estados são:

- `CONFORME`: sem violações e sem riscos pendentes.
- `PENDENTE_DE_ACEITE`: sem violações, mas com risco que ainda precisa de aceite formal.
- `NAO_CONFORME`: existe pelo menos uma violação de finalidade, necessidade, retenção ou controle de exposição.

Aceites de risco são persistidos com tenant, usuário responsável, justificativa, data e referência Jira/ADR.

O tenant e o usuário são obtidos do JWT (`tenant_id` e `sub`). O request não aceita `authenticatedTenantId`.

## Limitação do repositório recebido

O ZIP original não contém migrations, entidades de negócio ou um PDF. Por isso, esta implementação cria um contrato de schema versionado explícito e uma base inicial de inventário. Quando o schema/migrations reais forem incorporados ao módulo, o inventário deve ser validado automaticamente contra eles no CI.

## Testes

```bash
./mvnw test
```

Windows:

```bat
mvnw.cmd test
```
