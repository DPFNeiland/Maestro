# ADR-004 — Python para ETL e processamento analítico

* **Status:** Proposto
* **Data:** 26/08/2026
* **Responsáveis:** Rodrigo Neiland
* **Decisão relacionada:** Tratamento e análise dos dados

## Contexto

O projeto recebe 17 arquivos CSV contendo dados sintéticos e brutos sobre empresas, colaboradores, treinamentos, ferramentas de IA, consumo de tokens, custos, segurança e produtividade de software.

Os arquivos apresentam problemas intencionais, como:

* valores ausentes;
* moedas diferentes;
* meses sem faturamento;
* inconsistências textuais;
* ferramentas descontinuadas;
* possíveis duplicidades;
* dados sem indicadores previamente calculados.

A plataforma precisará limpar os dados, validar sua qualidade, padronizar valores e calcular indicadores como ROI, AI Literacy e AI Maturity Score.

Spring Boot é adequado para regras transacionais e APIs, mas Python possui um ecossistema mais apropriado para tratamento de dados, estatística e Machine Learning.

## Decisão

O tratamento dos CSVs e o processamento analítico serão implementados em Python.

A primeira versão será executada como um pipeline em lote, separado da API Spring Boot. O pipeline utilizará bibliotecas como Pandas e, quando necessário, Scikit-learn.

O pipeline será dividido nas seguintes etapas:

1. leitura dos arquivos brutos;
2. validação da estrutura;
3. limpeza e padronização;
4. tratamento de valores ausentes;
5. padronização monetária;
6. registro de inconsistências;
7. cálculo de métricas;
8. persistência dos dados tratados no PostgreSQL.

O Python será proprietário das tabelas ou schemas de preparação analítica. O Spring Boot consumirá os dados já tratados e não executará scripts Python durante requisições HTTP comuns.

O uso simultâneo de Python e R não será adotado inicialmente. Caso R seja necessário para uma análise específica, a decisão deverá ser registrada posteriormente.

## Alternativas consideradas

### Processar tudo no Spring Boot

Reduziria a quantidade de tecnologias, mas dificultaria análises estatísticas, exploração de dados e utilização de bibliotecas especializadas.

### Criar um microserviço Python com FastAPI

Permitiria processamento sob demanda, mas aumentaria a complexidade de comunicação, implantação e tratamento de falhas.

### Utilizar apenas R

Possui excelente suporte estatístico, mas Python apresenta maior integração com pipelines, automação e possíveis modelos de Machine Learning.

### Calcular indicadores diretamente no frontend

Não escolhido porque exporia regras de negócio, causaria inconsistências e dificultaria auditoria.

## Consequências positivas

* melhor suporte a manipulação e análise de dados;
* separação entre processamento analítico e regras transacionais;
* facilidade para criar testes de qualidade dos dados;
* possibilidade de reproduzir o pipeline;
* melhor preparação para modelos futuros de Machine Learning.

## Consequências negativas

* a equipe precisará manter duas tecnologias;
* será necessário coordenar os modelos de dados do Python e do Java;
* o processamento em lote não será imediatamente atualizado;
* falhas no pipeline poderão deixar indicadores desatualizados;
* o compartilhamento do banco exige definição clara de propriedade.

## Critérios de conformidade

* O pipeline deverá ser reproduzível.
* Os arquivos originais não deverão ser alterados.
* Registros descartados ou corrigidos deverão ser contabilizados.
* Erros de validação deverão produzir logs compreensíveis.
* Indicadores deverão registrar data de cálculo e versão da fórmula.
* O Spring Boot não deverá executar código Python durante uma requisição comum.
* Dados tratados somente serão publicados após a conclusão válida do pipeline.
