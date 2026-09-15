# ValidarLGPD

Módulo de validação LGPD orientado por inventário versionado, com decisões de risco persistidas e vinculadas ao tenant autenticado.

## Requisitos

- Java 25
- Maven Wrapper 3.3.4
- Provedor OIDC/JWT acessível pela propriedade `JWT_ISSUER_URI`

## Comandos

Windows:
```bat
mvnw.cmd test
```

Linux/macOS:
```bash
./mvnw test
```

O build falha quando nenhum teste é encontrado.

## Contrato da validação

`GET /api/lgpd/validate` avalia **todo o inventário oficial** de `src/main/resources/lgpd-inventory-v1.json`. O cliente não envia uma lista de campos para omitir.

O resultado inclui:
- status (`CONFORME`, `PENDENTE_DE_ACEITE`, `NAO_CONFORME`);
- versão do inventário;
- tenant obtido do JWT;
- violações;
- riscos pendentes;
- conformidades;
- total de campos avaliados.

As regras de finalidade, necessidade, retenção, logs e exportação são lidas do inventário versionado. O cliente não pode redefinir essas propriedades.

## Decisões de risco

Aceite e revogação são endpoints separados e exigem uma autoridade de perfil:
- `ROLE_ADMIN`
- `ROLE_DPO`
- `ROLE_COMPLIANCE`

O autor da decisão é sempre o `sub` do JWT. O tenant também vem do claim `tenant_id`.

`POST /api/lgpd/risk-decisions` exige:
- tabela e campo existentes no inventário;
- justification;
- referência da migration compatível com o inventário;
- referência Jira e/ou ADR quando aplicável.

A decisão persiste:
- tenant;
- campo;
- versão do inventário;
- migration;
- status;
- usuário responsável;
- justificativa;
- Jira/ADR;
- data de decisão;
- data/usuário de revogação.

## Inventário e schema real

O ZIP recebido não contém migrations nem entidades de negócio do backend principal. Portanto, **não é possível gerar honestamente o inventário a partir do schema real nesta entrega**.

Para evitar uma falsa garantia, o inventário mantém a referência explícita `NOT_PROVIDED_IN_SOURCE_ZIP`. Assim que as migrations/entidades reais forem incorporadas ao módulo, o CI deve substituir essa referência por cada migration real e validar a correspondência tabela/campo.

O módulo não aceita campos fora do inventário como parte da validação: qualquer divergência do inventário é detectada como não conformidade.

## Checklist documental

- [x] Inventário versionado
- [x] Validação integral do inventário
- [x] Finalidade validada independentemente do request
- [x] Necessidade validada independentemente do request
- [x] Retenção validada independentemente do request
- [x] Presença em logs validada independentemente do request
- [x] Exportação validada independentemente do request
- [x] Tenant obtido do JWT
- [x] Usuário real do JWT registrado nas decisões
- [x] Perfis autorizados para aceite/revogação
- [x] Decisão vinculada à versão do inventário e migration
- [x] Revogação registrada
- [x] Teste de contrato do inventário
- [x] Testes de aceite e isolamento por tenant
- [x] Build configurado para falhar sem testes

## Logs e exportações

Este módulo não deve registrar valores pessoais analisados. Logs operacionais devem usar identificadores técnicos e mascaramento. Contratos de exportação devem ser verificados contra o inventário antes de exposição.

## CI

O mesmo comando `mvnw test` deve ser executado no CI. A pipeline deve falhar caso a suíte não seja descoberta ou exista divergência no contrato do inventário.
