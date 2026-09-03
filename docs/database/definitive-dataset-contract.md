# Contrato da base definitiva

## Objetivo

Este documento define como os 17 CSVs da exportação tratada devem ser interpretados
antes de chegar ao domínio e ao PostgreSQL. O dicionário da base sintética é a fonte
da semântica dos campos; a exportação em R é a fonte operacional utilizada na carga.

Campos vazios da base original representam informação não disponível ou não aplicável.
Eles não são erros e devem ser persistidos como `NULL` quando a coluna for opcional.

## Precedência das fontes

1. `data_dictionary.md`: significado oficial das colunas e dos valores ausentes.
2. CSVs de `R_Exportado`: dados operacionais que serão processados.
3. Este contrato: tradução entre as convenções da exportação e o modelo relacional.

Colunas calculadas pela exportação não substituem a semântica dos campos originais.

## Normalização obrigatória

| Arquivo/campo tratado | Convenção encontrada | Valor para o domínio/banco |
| --- | --- | --- |
| `ai_usage_logs.latency_ms` | vazio ou `-1` | `NULL` |
| `ai_usage_logs.cost_center` | vazio | `NULL` |
| `employees.cost_center` | vazio | `NULL` |
| `ai_billing.model_id` | `Nao_Especificado` | `NULL` |
| `ai_billing.cost_center` | `Nao_Atribuido` | `NULL` |
| preços de `ai_models` | `0` com `tipo_cobranca = Licenca_Fixa` | `NULL` |
| `training_records.score` | `0` com status diferente de `Concluido` | `NULL` |
| `pull_requests.review_count` | `0` imputado a partir de nulo | restaurar `NULL` pela origem |

O código `NormalizadorBaseTratada` centraliza essas conversões. Valores negativos
reais, datas inválidas, identificadores ausentes e números fora das faixas do esquema
devem ser rejeitados, nunca corrigidos silenciosamente.

## Campos derivados da exportação

- `employees.usa_ia`: não é fonte do indicador de adoção. Adoção observada deve ser
  calculada pelos eventos de uso e o denominador deve ser explicitado no indicador.
- `ai_tools.is_subscription`: não é confiável na exportação atual. O valor deve ser
  derivado de `licensing_type`.
- `ai_models.tipo_cobranca`: auxilia a distinguir cobrança por token de licença fixa,
  mas não substitui `licensing_type` como atributo oficial da ferramenta.
- `ai_billing.amount_normalized`: representa o custo convertido para USD. É uma medida
  analítica derivada; `total_cost` e a moeda original continuam sendo preservados.

Para cobranças sem modelo, o dicionário estabelece faturamento por licença em BRL.
A exportação converte a moeda informada para USD sem substituir `total_cost` e acrescenta
`amount_normalized`. Na carga, deve-se restaurar `currency = BRL` para o valor original
e manter o valor normalizado separado para análises.

## Perda de informação em `review_count`

A exportação substituiu 257 valores originalmente ausentes por zero. Como também existem
pull requests com zero revisões reais, o CSV tratado sozinho não permite distinguir os
casos. A carga definitiva deve usar uma das alternativas abaixo:

1. restaurar a ausência por `pull_request_id` a partir do CSV original; ou
2. receber do processo de tratamento uma coluna booleana de disponibilidade do dado.

Até isso ocorrer, o zero imputado não deve ser usado como evidência de ausência de revisão.

## Mapeamento de colunas

| CSV | Coluna de origem | Coluna no PostgreSQL |
| --- | --- | --- |
| `ai_budgets` | `year` | `budget_year` |
| `ai_budgets` | `month` | `budget_month` |
| `ai_usage_logs` | `timestamp` | `occurred_at` |
| `security_events` | `timestamp` | `occurred_at` |
| `builds` | `timestamp` | `occurred_at` |
| `builds` | `duration` | `duration_seconds` |
| `deployments` | `timestamp` | `occurred_at` |

`company_id` de builds, deployments, issues e pull requests deve ser obtido pelo
`project_id`. A relação projeto-empresa é obrigatória e deve existir antes da carga.

`approved_ai_tools.allowed_departments` deve ser separado por vírgula ou ponto e vírgula.
Os nomes devem ser resolvidos dentro da empresa e persistidos em
`approved_ai_tool_departments`. `Todos os departamentos` expande para os departamentos
da empresa. Campo vazio é válido quando a ferramenta não está aprovada.

## Ordem mínima de carga

1. empresas;
2. departamentos;
3. colaboradores e projetos;
4. ferramentas e modelos;
5. aprovações e departamentos autorizados;
6. licenças, orçamentos e faturamento;
7. logs de uso e eventos de segurança;
8. builds, deployments, issues, pull requests e treinamentos.

Essa ordem respeita as chaves estrangeiras e evita desabilitar integridade referencial.

## Nulabilidade física

A migration `V2__align_definitive_dataset_nullability.sql` permite `NULL` em:

- `employees.cost_center`;
- `ai_usage_logs.latency_ms`;
- `ai_usage_logs.cost_center`;
- `pull_requests.review_count`.

As demais nulabilidades já estavam representadas na migration inicial.

## Critérios de aceite da futura carga

- sentinelas não são persistidos;
- registros válidos são idempotentes pela chave de origem;
- rejeições informam arquivo, linha, campo e motivo;
- totais carregados e rejeitados são reconciliados com cada CSV;
- valores monetários preservam valor e moeda originais;
- indicadores permanecem calculados fora das tabelas brutas;
- nenhum conteúdo de prompt ou dado pessoal é introduzido.
