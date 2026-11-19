# Microlearning de decisão para gestor e administrador

## Escopo e privacidade

- O gestor recebe apenas métricas agregadas retornadas pelo endpoint do próprio departamento.
- O administrador da empresa (`TENANT_ADMIN`) recebe o consolidado da empresa, mesmo quando seleciona um departamento em outro bloco da página.
- O administrador da plataforma (`PLATFORM_ADMIN`) não recebe essas lições: os contratos de alertas FinOps e recorrência são restritos ao tenant autenticado e não aceitam empresa informada pelo cliente.
- A lição não recebe nem exibe nome, e-mail, identificador de funcionário, prompt ou resposta individual.
- “Evidência observada” descreve o cálculo. “Recomendação de apoio” orienta a investigação; correlação nunca é tratada como causa.

## Gatilhos documentados

| Sinal | Indicador | Limite | Ação existente |
| --- | --- | --- | --- |
| Orçamento consumido alto | Alerta FinOps `ORCAMENTO` | alerta ativo persistido; severidades de aviso/crítico são calculadas pelo motor FinOps | métricas de custo/uso |
| Uso fora da política | MET-09 | valor conclusivo maior que zero | alertas e métricas de uso |
| Taxa de sucesso em queda | MET-04 | queda de pelo menos 5 pontos percentuais, com períodos e fórmulas comparáveis | comparação dos indicadores técnicos |
| Oportunidade de recorrência | `recorrencia-contexto-v1` | estado `OPORTUNIDADE_DISPONIVEL`; o limite por contexto é o `minimoChamadas` retornado pela API (10 no contrato vigente) | recomendações do agente (admin da empresa) |

Valores ausentes, negativos, inconclusivos ou calculados com versões de fórmula diferentes não acionam lição. Alerta ou recorrência indisponível também não é convertido em sinal. Quando nenhum limite é atingido, a interface exibe explicitamente o estado “nenhum sinal”, sem afirmar ausência de risco.

As métricas seguem o intervalo selecionado no dashboard. Alertas FinOps e recorrência seguem o mês de referência e exibem esse mês na própria evidência. Enquanto essas fontes carregam, a interface não declara ausência de sinal. Se alguma consulta falhar, apresenta indisponibilidade parcial e orienta nova tentativa.

## Conteúdo de cada lição

Cada lição apresenta a evidência agregada, o significado limitado do sinal, verificações necessárias, duas opções de decisão com seus riscos e um link para uma ação já disponível. A decisão permanece humana; o mascote não executa alterações automaticamente.
