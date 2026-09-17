# SUI-330 — Implementar Ingestão e Validação dos 17 CSVs

## Task do Jira

[SUI-330](https://icarodias1978-1786100621291.atlassian.net/browse/SUI-330)

## Objetivo

Implementar a entrada operacional dos 17 tipos de CSV previstos para o MVP, identificando o tipo do arquivo, validando o contrato estrutural antes da carga e disponibilizando registros aprovados para a etapa de persistência.

## O que foi implementado

- Catálogo central dos 17 contratos CSV na versão interna `v1`.
- Identificação do tipo pelo nome do arquivo, sem diferenciar maiúsculas de minúsculas.
- Confirmação do tipo pelo conjunto exato de colunas do cabeçalho; a ordem das colunas pode variar.
- Validação de UTF-8, sintaxe CSV, campos obrigatórios, quantidade de colunas e tipos básicos:
  - texto;
  - inteiro;
  - decimal;
  - data;
  - data e hora;
  - ano e mês;
  - booleano.
- Validação de `company_id` contra o tenant autenticado quando o contrato contém essa coluna.
- Detecção de identificadores duplicados dentro do mesmo arquivo.
- Rejeição integral, antes da criação de staging, para tipo desconhecido ou esquema incompatível.
- Armazenamento genérico dos registros válidos em staging como JSON, mantendo o isolamento do lote por empresa.
- Inclusão de `tipoArquivo` e `versaoEsquema` nas respostas de lote e histórico.
- Manutenção da compatibilidade do fluxo existente de `ai_usage_logs.csv`, inclusive prévia e confirmação no destino.
- Para os outros 16 tipos, o lote validado fica com status `PRONTO` e disponível no staging. A confirmação definitiva retorna HTTP 422 até que as tasks específicas de persistência sejam implementadas.
- Arquivo com linhas estruturalmente inválidas fica com status `COM_ERROS`; linhas aprovadas continuam visíveis na prévia, mas nenhuma carga parcial é gravada nas tabelas finais.
- Respostas de erro controladas em `application/problem+json`:
  - `IMPORTACAO_TIPO_DESCONHECIDO` — HTTP 400;
  - `IMPORTACAO_ESQUEMA_INVALIDO` — HTTP 400.

## Tipos reconhecidos

1. `companies.csv`
2. `departments.csv`
3. `employees.csv`
4. `ai_tools.csv`
5. `ai_models.csv`
6. `ai_usage_logs.csv`
7. `ai_billing.csv`
8. `ai_budgets.csv`
9. `ai_licenses.csv`
10. `training_records.csv`
11. `approved_ai_tools.csv`
12. `security_events.csv`
13. `projects.csv`
14. `pull_requests.csv`
15. `issues.csv`
16. `builds.csv`
17. `deployments.csv`

Os cabeçalhos foram definidos a partir de `Sprints/Sprint1/SUI-123/synthetic_ai_usage_dataset/data_dictionary.md` e dos CSVs sintéticos fornecidos pelo projeto.

## Banco de dados

A migração `V15__generalize_csv_import_staging.sql` acrescenta:

- `import_batches.file_type`;
- `import_batches.schema_version`;
- constraints para os 17 tipos e para a versão `v1`;
- `import_batch_rows.record_data`, que guarda o registro validado para a futura etapa de persistência.

Os novos campos do lote possuem valores padrão compatíveis com lotes legados de `ai_usage_logs.csv`.

## Matriz dos critérios de aceite

| Critério | Evidência | Situação |
|---|---|---|
| Reconhecer cada um dos 17 tipos ou rejeitar tipo desconhecido com motivo explícito | Teste parametrizado dos 17 nomes e contratos; erro HTTP específico para nome desconhecido | Atendido |
| Esquema inválido não produzir carga parcial silenciosa | Cabeçalho incompatível retorna HTTP 400 e não cria `import_batches`; lote `COM_ERROS` não pode ser confirmado | Atendido |
| Registros aprovados de arquivo válido disponíveis para persistência | Linhas válidas são armazenadas em `record_data`, consultáveis na prévia e associadas ao tipo/versão do lote | Atendido |
| Testes para arquivo válido, tipo desconhecido e esquema inválido | Testes unitários do parser e testes HTTP/persistência do fluxo completo | Atendido |

## Testes automatizados adicionados

- Reconhecimento e validação de cada um dos 17 tipos de CSV.
- Rejeição explícita de `clientes.csv` como tipo desconhecido.
- Rejeição de `employees.csv` com cabeçalho incompatível sem criação de staging.
- Upload válido de `companies.csv`, consulta da prévia e verificação de tipo/versão.
- Arquivo `employees.csv` com uma linha válida e uma inválida:
  - lote `COM_ERROS`;
  - linha válida disponível na prévia;
  - linha inválida com motivo explícito;
  - confirmação rejeitada;
  - tabela final inalterada.
- Regressão do fluxo existente de `ai_usage_logs.csv`, incluindo confirmação transacional.

## Como testar

### Suíte focada da SUI-330

No PowerShell, dentro da pasta `backend`:

```powershell
$env:JAVA_HOME='C:\Program Files\Java\jdk-25.0.2'
.\mvnw.cmd '-Dtest=CsvMvpParserTests,ImportacaoEndpointTests' test
```

Resultado local obtido: **29 testes, 0 falhas e 0 erros**.

### Suíte completa

```powershell
$env:JAVA_HOME='C:\Program Files\Java\jdk-25.0.2'
.\mvnw.cmd test
```

Resultado local obtido: **336 testes, 0 falhas e 0 erros**.

### Teste manual da API

1. Inicie a aplicação e autentique um usuário com acesso ao tenant.
2. Envie `POST /api/v1/importacoes?empresaId={empresaId}` como `multipart/form-data`, usando o campo `arquivo`.
3. Para um dos 17 arquivos válidos, verifique HTTP 201, `status: PRONTO`, `tipoArquivo` correto e `versaoEsquema: v1`.
4. Consulte `GET /api/v1/importacoes/{loteId}/preview?empresaId={empresaId}` e confirme que os registros aprovados aparecem em `dados`.
5. Envie um arquivo chamado `clientes.csv` e verifique HTTP 400 com código `IMPORTACAO_TIPO_DESCONHECIDO`.
6. Envie `employees.csv` com cabeçalho incorreto e verifique HTTP 400 com código `IMPORTACAO_ESQUEMA_INVALIDO`.
7. Confirme no banco que o caso de esquema inválido não criou lote nem linhas de staging.

## Arquivos e módulos impactados

- `ingestao/application`: contratos do caso de uso, catálogo dos tipos e erros.
- `ingestao/application/spi`: interface genérica do parser.
- `ingestao/application/internal`: orquestração do lote por tipo.
- `ingestao/infrastructure`: parser dos 17 CSVs e staging JDBC genérico.
- `ingestao/interfaces`: respostas HTTP e tradução dos novos erros.
- `db/migration`: migração V15 do staging.
- `src/test`: testes unitários e HTTP da ingestão.

## Pontos de atenção

- A persistência definitiva dos outros 16 tipos não faz parte da SUI-330; esta task entrega os registros validados e preparados no staging.
- A validação PostgreSQL via Docker deve ser executada pelo pipeline de integração. Localmente, o Docker Desktop não estava iniciado; a migração V15 foi aplicada com sucesso em todos os contextos H2 da suíte completa.
- Não foram adicionadas credenciais, tokens ou dados sensíveis.

## Checklist

- [x] O código compila/executa
- [x] Os testes focados foram executados
- [x] A suíte completa foi executada
- [x] Não foram adicionadas credenciais ou dados sensíveis
- [x] A documentação foi atualizada
- [x] A task atende aos critérios de aceitação

