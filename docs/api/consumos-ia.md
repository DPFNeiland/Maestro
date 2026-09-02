# POST de consumo de IA — T3.2

## Escopo e segurança

`POST /api/v1/consumos-ia` recebe **um registro** de metadados por requisição.
O controller somente converte o DTO HTTP e chama `RegistrarConsumoIaUseCase`.
Validação de negócio e transação continuam no serviço/domínio; o banco garante
integridade das referências e unicidade do identificador.

**Disponível somente para desenvolvimento/testes (`dev` ou `test`).** O perfil
`dev` escuta em `127.0.0.1` por padrão. Não expor na rede, em proxy ou túnel.
Não há autenticação implementada: `empresaId` no payload NÃO comprova autorização.
Antes de publicar, integrar JWT/RBAC e extrair/validar o escopo organizacional
no contexto autenticado, conforme a [ADR-005](../architecture/adr/ADR-005-autenticacao-jwt-rbac.md).
Perfis que não incluem `dev` ou `test` não registram este controller.

Não são adicionados endpoints GET, carga de CSV, cadastro de referências,
cálculo de custos ou integração com provedores de IA nesta task.

## Requisição

- `Content-Type: application/json`
- `Accept: application/json` (ou `*/*`)
- Corpo: objeto JSON. Não enviar lista, prompts, respostas, conversas ou campos extras.
- Campos desconhecidos, JSON malformado e números fracionários para contadores são rejeitados.
- Use tipos JSON nativos: números sem aspas e identificadores como strings.

| Campo | Tipo | Obrigatório | Regras |
| --- | --- | --- | --- |
| `id` | string | Sim | Chave da fonte; não vazia; máximo 64 caracteres; única globalmente. |
| `ocorridoEm` | string | Sim | Data/hora local válida, exatamente `uuuu-MM-dd'T'HH:mm:ss`, ano de `0001` a `9999`, sem fuso ou fração. Segue o `TIMESTAMP` do modelo atual; o produtor deve manter uma convenção de horário consistente. |
| `colaboradorId` | string | Sim | Até 64 caracteres; colaborador existente na empresa informada. |
| `empresaId` | string | Sim | Até 64 caracteres; empresa existente. Não é credencial de acesso. |
| `departamentoId` | string | Sim | Até 64 caracteres; departamento existente na empresa informada. |
| `ferramentaId` | string | Sim | Até 64 caracteres; ferramenta existente. |
| `modeloId` | string | Sim | Até 64 caracteres; modelo existente e vinculado à ferramenta informada. |
| `aplicacao` | string | Sim | Não vazia; até 150 caracteres. |
| `quantidadeRequisicoes` | inteiro | Sim | De 0 a 2147483647. Zero é permitido pelo modelo atual. |
| `tokensEntrada` | inteiro | Sim | De 0 a 9223372036854775807. |
| `tokensSaida` | inteiro | Sim | De 0 a 9223372036854775807. |
| `latenciaMs` | número | Não | `null` ou entre 0 e 999999999.999, sem perda ao representar com 3 casas decimais. `-1` não é aceito no endpoint. |
| `status` | string | Sim | `success`, `error`, `rate_limited` ou `timeout`; normalizado para minúsculas. |
| `projetoId` | string | Não | Até 64 caracteres; se informado, deve existir na empresa. |
| `centroCusto` | string | Não | Até 100 caracteres. |

Textos têm espaços externos removidos. `projetoId` e `centroCusto` vazios são
normalizados para `null`. Campos opcionais podem ser omitidos ou enviados como `null`.
Os sentinelas da exportação tratada devem ser normalizados na futura ingestão,
não enviados como valores de negócio a este endpoint.

Todos os campos textuais, inclusive identificadores, status e opcionais, devem conter
Unicode válido e não podem conter NUL (`U+0000`). A validação ocorre antes de remover
espaços externos: NUL nas bordas também é rejeitado, não descartado silenciosamente.
Surrogates isolados são rejeitados; acentos, caracteres combinantes e pares válidos
(como emojis) são preservados. Entradas incompatíveis retornam `400 CONSUMO_INVALIDO`
antes da gravação, sem substituição por `?`.

A faixa de `ocorridoEm` vai de `0001-01-01T00:00:00` a `9999-12-31T23:59:59`, inclusive.
É uma restrição técnica do contrato de ano com quatro dígitos, compatível com Java e
PostgreSQL, não uma regra de idade do evento: datas futuras dentro da faixa continuam
permitidas. Datas fora dela retornam `400 CONSUMO_INVALIDO`, sem gravação.
O campo `ocorridoEm` usa o [mapeamento JDBC direto de `LocalDateTime` do Hibernate](https://docs.hibernate.org/orm/7.4/javadocs/org/hibernate/type/SqlTypes.html#LOCAL_DATE_TIME),
mantendo a coluna `TIMESTAMP` existente. Isso evita conversões intermediárias por
`java.sql.Timestamp`/fuso local que poderiam alterar datas históricas ou horários
de transição de horário de verão. Não há conversão para UTC neste contrato local.

Notação científica é aceita quando representa uma latência válida (por exemplo, `1e2`).
O domínio verifica magnitude e escala significativa antes de normalizar para três casas,
evitando expandir expoentes extremos. Zeros finais e representações de zero continuam válidos.

## Exemplo de execução local

Configure o PostgreSQL conforme o [guia de conexão](../database/postgresql-connection.md)
e inicie o backend a partir de `backend`:

```powershell
.\mvnw.cmd spring-boot:run
```

Em outro terminal, substitua os identificadores abaixo por referências existentes
e compatíveis no seu banco. A task não carrega automaticamente os CSVs.

```powershell
$payload = @{
    id = "USAGE-EXEMPLO-001"
    ocorridoEm = "2026-09-02T10:15:00"
    colaboradorId = "EMP-001"
    empresaId = "COMP-001"
    departamentoId = "DEP-001"
    ferramentaId = "TOOL-001"
    modeloId = "MODEL-001"
    aplicacao = "Extensao VSCode"
    quantidadeRequisicoes = 1
    tokensEntrada = 120
    tokensSaida = 80
    latenciaMs = 250.125
    status = "success"
    projetoId = $null
    centroCusto = $null
} | ConvertTo-Json

Invoke-WebRequest -UseBasicParsing -Method Post `
    -Uri "http://127.0.0.1:8080/api/v1/consumos-ia" `
    -ContentType "application/json; charset=utf-8" `
    -Body ([System.Text.Encoding]::UTF8.GetBytes($payload))
```

## Resposta e erros

| HTTP | Resultado | Persistência |
| --- | --- | --- |
| `201 Created` | JSON com os mesmos 15 campos do contrato, já normalizados. | Um registro gravado em `ai_usage_logs` e transação concluída. |
| `400 Bad Request` | Corpo ausente/malformado, campo obrigatório ausente, tipo errado, status ou limite inválido. | Nenhuma gravação. |
| `409 Conflict` | Identificador já registrado (`CONSUMO_DUPLICADO`). | Não duplica nem modifica o registro existente. |
| `422 Unprocessable Content` | Referências inexistentes ou incompatíveis (`REFERENCIAS_INVALIDAS`). | Transação revertida. |
| `415 Unsupported Media Type` | Corpo não enviado como JSON. | Nenhuma gravação. |
| `406 Not Acceptable` | Cliente não aceita JSON. | Nenhuma gravação. |
| `500 Internal Server Error` | Falha interna, sem detalhes técnicos na resposta (`ERRO_INTERNO`). | Não presumir ausência de gravação: uma falha de serialização pode ocorrer após o commit. |

O POST não atualiza registros existentes. Reenvios com o mesmo `id` retornam `409`,
mesmo com corpo idêntico. O cliente deve preservar a chave de origem para evitar
duplicar um evento com IDs diferentes. Não há GET nesta task; por isso não é
publicado um cabeçalho `Location` apontando para uma rota de consulta inexistente.

Erros tratados usam `application/problem+json`, com `type`, `title`, `status`,
`detail`, `instance` e `codigo`. Exemplo:

```json
{
  "type": "about:blank",
  "title": "Conflict",
  "status": 409,
  "detail": "Já existe um consumo com esse identificador. O registro existente não foi alterado.",
  "instance": "/api/v1/consumos-ia",
  "codigo": "CONSUMO_DUPLICADO"
}
```

Erros de entrada não retornam SQL, stack traces nem valores rejeitados.
Falhas inesperadas de infraestrutura continuam sendo erros do servidor (`5xx`),
não são convertidas em validação de negócio.
Somente violações de chave estrangeira reconhecidas pelo adaptador geram
`REFERENCIAS_INVALIDAS`; falhas de `NOT NULL`, conexão ou outras restrições não
são automaticamente classificadas como referências inválidas.

Quando a validação do payload identifica campos obrigatórios inválidos, o problema
inclui `erros`, sem os valores recebidos. Exemplo desse atributo:

```json
{
  "erros": [
    {"campo": "empresaId", "mensagem": "Campo obrigatório; não pode ser nulo ou vazio."}
  ]
}
```

Erros de JSON malformado ou regras do domínio podem não ter um campo identificado
e continuam usando a mensagem segura geral. O handler HTTP geral não contém códigos
de consumo; a tradução dos erros de negócio é restrita ao controller deste endpoint
e aos mesmos perfis locais em que ele é registrado.

## Testes automatizados

A partir de `backend`:

```powershell
.\mvnw.cmd clean verify
.\mvnw.cmd -Ppostgres-integration verify
```

`ConsumoIaEndpointTests` executa requisições HTTP reais em porta aleatória com H2,
sem substituir o serviço/repositório por mocks. `ConsumoIaEndpointPostgreSqlIT`
executa o mesmo contrato sobre PostgreSQL no perfil `dev`, incluindo confirmação
da gravação e ausência de alterações após rejeições. Os testes criam referências
com IDs próprios e removem somente esses dados ao final.

O fluxo HTTP é executado fora de uma transação de teste para verificar o commit/rollback
real da camada de serviço. Os testes anteriores de regras e arquitetura permanecem ativos.
As regressões cobrem também expoentes extremos, concorrência de duas gravações com
o mesmo ID, campos obrigatórios na resposta e separação entre falhas internas,
violações de chave estrangeira e erros de outros controllers.
Também cobrem NUL e Unicode malformado em todos os campos textuais, preservação de
acentos/emojis no banco e na resposta, rejeição de datas fora do contrato e gravação
nos dois limites válidos, incluindo leitura pelo serviço sem alteração de data/hora.
Testes isolados garantem que essas entradas inválidas não
chegam ao repositório.
