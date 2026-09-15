# Pipeline Qualidade Tenant

Implementação da qualidade de ingestão no módulo `ingestao`, usando o fluxo do backend deste projeto (`FluxoImportacaoService`, `CsvConsumoIaParser`, `NormalizadorBaseTratada` e o repositório de lotes).

## Contrato do CSV de Consumo IA

Cabeçalhos obrigatórios:

```text
record_id,department,numeric_value
```

O contrato também aceita a coluna opcional `allowed_departments`:

```text
record_id,department,allowed_departments,numeric_value
r1, finance , "finance; hr; finance ",0.0
```

O tenant e o usuário **não fazem parte do payload**. O tenant é extraído da claim `tenant_id` do JWT e o usuário da claim `sub`.

## Regras de qualidade

- A FK de `department` é consultada por `tenant_id + code` no banco.
- Valores financeiros negativos são rejeitados.
- `0.0` é preservado como valor legítimo.
- Valor numérico ausente gera `PENDING`, não `REJECTED`.
- `allowed_departments` é normalizado de forma determinística: trim, uppercase, remoção de vazios/duplicidades e ordenação lexical.
- Valores normalizados são persistidos no staging.
- Correções e rejeições são persistidas como ocorrências de qualidade com lote, linha, campo, regra, motivo, valor normalizado e status.
- `total = accepted + rejected + pending` sempre.
- `corrected` é uma dimensão complementar e pode se sobrepor a `accepted`, `rejected` ou `pending`.
- O CSV não pode informar `tenant_id` nem `authenticatedTenantId`.
- O tenant recebido pelo serviço vem exclusivamente da autenticação.
- Logs e mensagens do fluxo não registram a linha bruta nem valores sensíveis do arquivo.

## Lote de importação

Cada processamento cria um `LoteImportacao` com:

- tenant e usuário autenticados;
- arquivo e timestamp;
- total, aceitos, rejeitados, pendentes e corrigidos;
- invariância de reconciliação entre total, aceitos, rejeitados e pendentes.

## Endpoints protegidos

- `POST /api/ingestao/consumo-ia`
- `GET /api/ingestao/staging`
- `GET /api/ingestao/issues`
- `GET /api/ingestao/lotes`

Todos exigem autenticação JWT e filtram os dados pelo tenant autenticado.

## Testes

A suíte cobre autenticação, isolamento por tenant, FK por tenant, valor zero, ausência numérica, valores inválidos/negativos, normalização e reconciliação do lote.

O build está configurado para falhar quando nenhum teste for encontrado.

## Java e Maven

- Java: 25 (conforme `pom.xml` do projeto)
- Maven Wrapper: Maven 3.9.16

No Linux/macOS:

```bash
chmod +x mvnw
./mvnw test
```

No Windows:

```cmd
mvnw.cmd test
```

Este ZIP não contém PDF. O README descreve apenas classes e testes presentes neste artefato; não são referenciadas classes ou testes externos.
