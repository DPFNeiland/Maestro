# Sprint 1 - Projeto Integrado / Análise de Dados (ESPM)

Repositório estruturado para a **Sprint 1** do projeto de Ciência de Dados e Negócios, contendo scripts de tratamento de dados, análises exploratórias, bases processadas, gráficos gerados e logs de uso de IA.

---

## 📂 Estrutura do Repositório

```text
Sprint1-Guga/
│
├── Base_Features/
│   ├── base_features_final.csv          # Base final com features engajadas para modelagem
│   ├── base_historica_formatada.csv     # Base histórica limpa e padronizada
│   └── .Rhistory
│
├── Base_Intermediaria/
│   └── base_ml_intermediaria.csv        # Dataset intermediário para machine learning
│
├── Graficos/
│   ├── distribuicao_tarefas.png         # Visualização da distribuição de tarefas
│   ├── execucoes_vs_tokens.png          # Gráfico de análises de execuções vs. tokens
│   └── matriz_correlacao.png            # Matriz de correlação entre as variáveis
│
├── R_Exportado/
│   ├── ai_billing.csv                   # Custos / Billing de ferramentas de IA
│   ├── ai_budgets.csvt                  # Orçamentos de IA
│   ├── ai_licenses.csv                  # Gestão de licenças de IA
│   ├── ai_models.csv                    # Modelos de IA utilizados
│   ├── ai_tools.csv                     # Ferramentas de IA mapeadas
│   └── ai_usage_logs.csv                # Logs detalhados de uso
│
├── Analise Exploratoria.Rmd             # Script em R Markdown para EDA inicial
├── formatar_basehist.ipynb              # Notebook Jupyter para formatação da base histórica
├── pipe_tratamento_ml.ipynb             # Pipeline de pré-processamento e tratamento para ML
└── .Rhistory
```

---

## 📊 Mapeamento de Arquivos, Tasks e Matérias

Abaixo encontra-se a tabela detalhando a relação entre os artefatos do projeto, as respectivas *tasks* vinculadas e as matérias/contextos acadêmicos associados:

| Arquivo / Diretório | Task Vinculada | Matéria / Contexto | Descrição Principal |
| :--- | :--- | :--- | :--- |
| `Analise Exploratoria.Rmd` | Task 1: Análise Exploratória de Dados (EDA) | Estatística / Análise de Dados | Investigação estatística inicial, distribuições e visualizações preliminares. |
| `formatar_basehist.ipynb` | Task 2: Limpeza e Tratamento da Base Histórica | Engenharia de Dados / Python | Pipeline em Python para limpeza de nulos, padronização de colunas e tipos. |
| `base_historica_formatada.csv` | Task 2: Limpeza e Tratamento da Base Histórica | Engenharia de Dados | Dataset intermediário limpo gerado a partir da base histórica bruta. |
| `pipe_tratamento_ml.ipynb` | Task 3: Pré-processamento e Feature Engineering | Machine Learning | Pipeline de transformação de variáveis, encoding e normalização para modelagem. |
| `base_ml_intermediaria.csv` | Task 3: Pré-processamento | Machine Learning | Base intermediária pronta para validação de algoritmos de ML. |
| `base_features_final.csv` | Task 4: Extração e Seleção de Features | Machine Learning / Negócios | Base consolidada com todas as features de entrada para os modelos preditivos. |
| `Graficos/matriz_correlacao.png` | Task 1 / Task 4: Análise de Correlação | Estatística / Visualização de Dados | Identificação de multicolinearidade e correlações lineares entre variáveis numéricas. |
| `Graficos/distribuicao_tarefas.png` | Task 5: Relatório de Atividades e Tarefas | Gestão de Projetos / Martech | Visualização da carga e distribuição de tarefas do escopo. |
| `Graficos/execucoes_vs_tokens.png` | Task 6: Análise de Custo e Consumo de IA | Operações de IA / Martech | Monitoramento de consumo de tokens vs. execuções de modelos. |
| `R_Exportado/ai_*.csv` | Task 6: Auditoria de Custos e Ferramentas | Governança de Dados / Martech | Logs, orçamentos, billing e licenças de ferramentas de IA utilizadas no projeto. |

---

## 🚀 Como Executar

1. **Pré-requisitos**:
   - Python 3.8+ (com Jupyter Notebook / JupyterLab)
   - R / RStudio (para execução dos arquivos `.Rmd`)

2. **Fluxo de Execução**:
   - Execute o notebook `formatar_basehist.ipynb` para gerar a base histórica limpa.
   - Execute o pipeline `pipe_tratamento_ml.ipynb` para processar e gerar a base final de features.
   - Abra e compile `Analise Exploratoria.Rmd` no RStudio para reproduzir os relatórios estatísticos.
