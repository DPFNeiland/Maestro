# Plataforma de Governança, Maturidade e Valor em IA

Projeto Integrado IV desenvolvido pela equipe **Ananditos**, da ESPM, em parceria com a **QSOFT**.

A solução tem como objetivo ajudar empresas a compreender como a Inteligência Artificial é utilizada por seus colaboradores, quanto esse uso custa, quais resultados gera e quais riscos precisam ser tratados. A plataforma transforma dados dispersos de consumo de IA em indicadores, análises, previsões e recomendações para apoiar decisões de gestores e colaboradores.

> **Status atual (26/08/2026):** Sprint 0 - planejamento do MVP, levantamento de requisitos, diagnóstico estratégico, definição de indicadores, arquitetura inicial e configuração do repositório.

## Problema

Empresas adotam ferramentas de IA com rapidez, mas frequentemente não possuem uma visão consolidada sobre:

- custos e consumo de tokens;
- produtividade e retorno sobre o investimento;
- diferenças de adoção entre áreas, cargos e colaboradores;
- maturidade organizacional no uso de IA;
- exposição de informações corporativas em ferramentas abertas;
- necessidade de capacitação e boas práticas;
- critérios confiáveis e padronizados para tomada de decisão.

Esse cenário favorece a chamada **Shadow AI**: o uso de ferramentas de IA sem visibilidade, governança ou orientação suficiente por parte da organização.

## Proposta de valor

A plataforma centraliza dados de utilização de IA e os converte em informações acionáveis. A proposta não é apenas medir volume de uso, mas relacionar IA a valor de negócio, eficiência, custo, segurança e desenvolvimento das pessoas.

O produto será projetado para atender diferentes empresas e departamentos, com isolamento de dados por organização e indicadores comparáveis dentro do contexto de cada área ou faixa de cargo.

## Escopo priorizado do MVP

O recorte oficial do MVP está documentado em:

- [Definição e Priorização do Escopo do MVP](docs/product/mvp-scope.md);
- [Backlog Priorizado do MVP](docs/product/backlog-priorizado.md).

O núcleo obrigatório prioriza:

- organização, autenticação, RBAC e isolamento por empresa;
- ingestão mensal dos 17 CSVs com qualidade, idempotência e rastreabilidade;
- indicadores de adoção, consumo, FinOps, segurança, AI Literacy e produtividade, com comparação entre períodos;
- ROI inicial para equipes de software e AI Maturity Score microssegmentado;
- APIs e dashboards para diretor, gestor e colaborador;
- testes, reconciliação dos indicadores e validação de pelo menos dois ciclos mensais end-to-end com PO e equipe;
- registro e acompanhamento de ações de custo, risco e capacitação.

Gateway com um provedor real, AI Credits básico e recomendações são os primeiros incrementos após o núcleo estar demonstrável. O gateway avaliará risco e custo em toda solicitação, apresentando alertas somente quando houver gatilho; bloqueio automático por orçamento não faz parte da regra provisória. Recursos preditivos, otimização, gamificação avançada, filtros adicionais e histórico privado opcional de conversas permanecem priorizados no backlog, sem bloquear a validação da hipótese principal.

## Visão completa das capacidades do produto

As capacidades abaixo representam a visão funcional completa e não significam que todas pertencem ao recorte essencial do primeiro MVP. A classificação oficial entre Must, Should, Could e Won't now está nos documentos de produto relacionados acima.

### Gestão de organizações e acesso

- cadastro e administração de empresas;
- cadastro de usuários e perfis de acesso;
- autenticação com JWT;
- autorização baseada em papéis (RBAC);
- isolamento dos dados entre empresas;
- bloqueio e tratamento de tentativas inválidas de acesso.

### Ingestão e governança de dados

- importação recorrente dos 17 arquivos CSV previstos no projeto;
- validação de formato, estrutura e qualidade dos dados;
- processamento idempotente, evitando duplicidades;
- rastreabilidade e auditoria das importações;
- registro de erros e rejeições para correção;
- preparação dos dados para análises estatísticas e modelos preditivos.

### Gateway de Inteligência Artificial

- integração funcional com um provedor real de IA;
- arquitetura baseada em adaptadores, preparada para novos provedores;
- registro apenas de metadados, métricas e classificações de risco;
- identificação de possíveis dados sensíveis antes do envio;
- avaliação de risco e custo antes de cada envio;
- alerta educativo somente quando houver gatilho, com explicação do risco ou previsão de estouro do orçamento;
- ausência de bloqueio automático por limite financeiro até decisão do PO e da governança;
- acompanhamento de tokens, modelo utilizado, custo, contexto organizacional e resultado da requisição.

### Dashboards e indicadores

- visão organizacional para diretores;
- visão da área e da equipe para gestores;
- visão individual para colaboradores;
- indicadores de adoção, custo, segurança e produtividade;
- acompanhamento de consumo e distribuição de tokens;
- indicadores de FinOps;
- ROI inicial voltado a equipes de software;
- evolução histórica por empresa, departamento, equipe e colaborador.

### AI Maturity Score

- modelo padrão de maturidade definido pela QSOFT;
- pesos, metas e faixas configuráveis por empresa;
- construção dos indicadores com apoio de análise exploratória e técnicas multivariadas;
- comparação contextual por área, função ou faixa de cargo;
- interpretação dos resultados para apoio à decisão.

### AI Credits e engajamento

- pontos virtuais de reconhecimento por boas práticas;
- níveis, missões e histórico de evolução;
- recomendações de capacitação e melhoria;
- ranking completo acessível somente ao gestor;
- participantes do Top 3 informados apenas sobre a própria posição;
- uso do ranking como indicador complementar, nunca como único critério para decisões sobre pessoas;
- AI Credits sem bloqueio ou restrição de acesso à IA.

### Inteligência analítica e apoio à decisão

- análise exploratória dos dados;
- construção e validação de modelos preditivos;
- previsão de uso, desempenho ou consumo de IA;
- recomendações inteligentes integradas à plataforma;
- modelagem matemática para otimização de recursos;
- simulação de cenários *what-if*;
- alertas e sugestões de ação para gestores e colaboradores.

## Perfis de usuário

| Perfil | Principais capacidades |
| --- | --- |
| Diretor | Visualizar empresas, departamentos, indicadores globais, custos, ROI, maturidade, riscos e distribuição de tokens. |
| Gestor | Acompanhar sua área, equipe, metas, recomendações, ranking completo e oportunidades de capacitação. |
| Colaborador | Consultar o próprio consumo, evolução, AI Credits, alertas, recomendações e posição quando estiver no Top 3. |

## Arquitetura planejada

O projeto adotará inicialmente um **monolito modular**, documentado por diagramas C4 e Architecture Decision Records (ADRs). A arquitetura deverá manter responsabilidades bem separadas e permitir a evolução posterior de integrações e serviços.

```mermaid
flowchart TD
    A["Diretor, gestor e colaborador"] --> B["Aplicação web responsiva"]
    B --> C["Monolito modular"]
    C --> D[("Banco de dados")]
    C --> E["Gateway de IA"]
    E --> F["Um provedor real"]
```

Os módulos previstos incluem identidade e acesso, empresas, ingestão de dados, gateway de IA, métricas, dashboards, maturidade, gamificação, modelos preditivos, otimização e recomendações.

A organização executável dos pacotes, as responsabilidades das camadas e as regras de dependência estão descritas em [Estrutura Inicial do Monólito Modular](docs/architecture/backend-structure.md).

As entidades JPA, os relacionamentos, as restrições e o procedimento de validação do PostgreSQL estão documentados em [Modelo ORM e esquema físico do MVP](docs/database/orm-schema.md).

As convenções da exportação tratada, os valores ausentes e as regras para importação
estão definidos no [Contrato da base definitiva](docs/database/definitive-dataset-contract.md).

> Stack atual do backend: Java 25, Spring Boot 4.1.1, Spring Modulith 2.1.1 e Maven 3.9.12 por meio do Maven Wrapper.

## Entregáveis do semestre

O projeto integra os componentes curriculares do semestre em uma única solução:

| Área | Entregas previstas |
| --- | --- |
| Projeto Integrado IV | Product Vision, hipótese de inovação, backlog, planejamento ágil, MVP integrado, Sprint Reviews, pitch e validação final com a QSOFT. |
| Modelagem e Construção de Software | Documento de visão, requisitos, arquitetura C4, ADRs, monolito modular, TDD, CI/CD, integração final e documentação técnica. |
| Programação Back End | Estrutura da aplicação, APIs, banco de dados, regras de negócio, interface responsiva e integração frontend-backend. |
| Qualidade de Software | Master Test Plan, testes automatizados, métricas de qualidade, processos baseados em CMMI, auditorias PPQA e relatório de melhoria contínua. |
| Estatística Multivariada | Definição de indicadores, preparação dos dados, EDA, técnicas multivariadas, indicador composto e AI Maturity Score. |
| Machine Learning | Preparação dos dados, engenharia de atributos, treinamento, tuning, validação, API de inferência e recomendações. |
| Análise Preditiva | Definição do alvo, construção da base histórica, modelos preditivos, métricas de erro, integração aos dashboards e alertas. |
| Pesquisa Operacional | Função objetivo, restrições, análise multicritério, solver, simulações *what-if* e recomendações de otimização. |
| Marketing Estratégico | Diagnóstico de mercado, benchmarking, SWOT, segmentação, proposta de valor, Business Model Canvas, 7 Ps, lançamento e apresentação executiva. |

## Roadmap

| Etapa | Principais itens do Jira | Situação em 26/08/2026 |
| --- | --- | --- |
| Direcionamento e Sprint 0 | PUI-20, PUI-26, PUI-32, PUI-39; SUI-7, SUI-48, SUI-50, SUI-94 e SUI-95 | Em andamento |
| Arquitetura e estrutura base | SUI-49 a SUI-53; SUI-75 a SUI-80 | Planejado |
| Dados, indicadores e inteligência | SUI-11 a SUI-26; SUI-66 a SUI-74; SUI-84 a SUI-92; SUI-105 a SUI-113 | Planejado |
| Qualidade e integração | SUI-54 a SUI-65; SUI-81 a SUI-83; SUI-96 a SUI-98 | Planejado |
| Demonstração e validação final | SUI-99 a SUI-101 | Planejado |

O Jira é a fonte oficial para responsáveis, critérios de aceite, Definition of Done e andamento das entregas.

## Processo de desenvolvimento

Cada tarefa deve ser desenvolvida em uma branch própria e integrada por Pull Request:

```text
Desenvolvimento -> Pull Request -> Code Review -> Testes -> Homologação -> Merge
```

Convenção de branches:

```text
feature/SUI-000-descricao-curta
fix/SUI-000-descricao-curta
test/SUI-000-descricao-curta
docs/SUI-000-descricao-curta
```

Regras principais:

- a branch `main` deve permanecer estável;
- não são permitidos commits diretos na `main`;
- todo merge exige Pull Request e aprovação de outro integrante;
- testes e critérios de aceite devem ser verificados antes do merge;
- alterações devem estar vinculadas à respectiva issue do Jira;
- o histórico deve utilizar mensagens de commit claras e padronizadas.

Exemplos de commits:

```text
feat(auth): implementar autenticação JWT
test(usuario): adicionar testes de RBAC
fix(ingestao): impedir duplicidade no processamento
docs(arquitetura): registrar decisão do gateway de IA
```

## Execução local

### Pré-requisitos

- JDK 25 instalado e disponível no `PATH` ou configurado em `JAVA_HOME`.
- Acesso à internet na primeira execução para baixar o Maven 3.9.12 e as dependências.
- Não é necessário instalar Maven globalmente: utilize o wrapper versionado no repositório.
- PostgreSQL 17 instalado localmente ou Docker com suporte a Compose para executar a aplicação no perfil `dev`.

Confirme a versão do Java:

```powershell
java -version
```

O resultado deve indicar a versão 25. O build é interrompido quando executado com outra versão principal do Java.

### Build e testes do backend

No Windows, execute a partir da raiz do repositório:

```powershell
cd backend
.\mvnw.cmd --version
.\mvnw.cmd clean verify
```

No Linux ou macOS:

```bash
cd backend
chmod +x mvnw
./mvnw --version
./mvnw clean verify
```

O comando `clean verify` remove resultados anteriores, resolve as dependências, compila a aplicação, executa os testes e gera o JAR executável em `backend/target/qsoft-ai-governance.jar`.

Para executar somente os testes:

```powershell
.\mvnw.cmd test
```

### PostgreSQL para desenvolvimento

Na raiz do repositório, crie o arquivo local de configuração do backend e defina uma senha:

```powershell
Copy-Item backend/.env.example backend/.env
docker compose --env-file backend/.env up -d postgres
```

O único local adotado para o arquivo é `backend/.env`. O backend encontra esse mesmo arquivo quando é iniciado pela raiz do repositório ou pelo diretório `backend`. Variáveis configuradas no sistema operacional ou na IDE têm precedência.

O procedimento completo, incluindo PostgreSQL instalado localmente, validação e solução de problemas, está em [PostgreSQL — configuração e validação da conexão](docs/database/postgresql-connection.md).

### Inicialização da aplicação

No Windows:

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

No Linux ou macOS:

```bash
cd backend
./mvnw spring-boot:run
```

Após a mensagem `Started QsoftAiGovernanceApplication`, consulte o endpoint de saúde em [http://localhost:8080/actuator/health](http://localhost:8080/actuator/health). Encerre a aplicação com `Ctrl+C`.

Também é possível executar o JAR gerado a partir da raiz:

```powershell
java -jar backend/target/qsoft-ai-governance.jar
```

O perfil padrão `dev` utiliza PostgreSQL e executa as migrations Flyway na inicialização. Os testes comuns utilizam H2 no perfil `test`.

Para comprovar conexão, persistência e consulta no PostgreSQL real:

```powershell
cd backend
.\mvnw.cmd -Ppostgres-integration verify
```

Nenhuma credencial deve ser versionada. Arquivos `.env` devem permanecer ignorados, mantendo apenas `backend/.env.example` sem valores sensíveis.

## Segurança e privacidade

### API de consumo de IA (T3.2 e T3.3)

O endpoint `POST /api/v1/consumos-ia` registra metadados de consumo pela camada de serviço.
O `GET /api/v1/consumos-ia/{id}?empresaId=...` consulta um registro, e o
`GET /api/v1/consumos-ia?empresaId=...&inicio=...&fim=...` lista registros com paginação.
A consulta por chave também aceita `id` na query string para identificadores com caracteres reservados.
Os contratos JSON, os filtros, os códigos HTTP e os exemplos de execução estão no
[Contrato dos endpoints de consumo de IA](docs/api/consumos-ia.md).

Até a implementação de JWT/RBAC, os endpoints ficam disponíveis somente nos perfis `dev` e `test`.
O filtro `empresaId` informado localmente não comprova autorização.
O perfil `dev` escuta em `127.0.0.1` por padrão: não publique esta API na rede nem altere
essa proteção antes de implementar a autorização prevista na ADR-005.

### Princípios do MVP

O MVP seguirá os seguintes princípios:

- minimização da coleta de dados;
- no núcleo do MVP, armazenamento de metadados e métricas sem persistência integral de prompts e respostas;
- isolamento de dados entre empresas;
- autenticação e autorização para acesso aos dashboards;
- visibilidade restrita de dados individuais e rankings;
- detecção educativa de possíveis informações sensíveis;
- registros de auditoria para operações críticas;
- uso responsável dos indicadores, sem transformar a IA no único critério de avaliação de pessoas.

Um histórico privado e opcional para reutilização de conversas pelo próprio colaborador permanece como ideia futura. Antes de implementá-lo, a equipe deverá revisar a ADR de dados sensíveis e definir consentimento, criptografia, retenção, exclusão, isolamento e aderência à LGPD.

## Fora do escopo do MVP

- integração funcional simultânea com múltiplos provedores de IA;
- integrações corporativas em tempo real com todas as ferramentas utilizadas pelos clientes;
- armazenamento obrigatório, irrestrito ou sem consentimento de prompts, respostas e conversas privadas;
- bloqueios punitivos baseados em AI Credits ou desempenho;
- benchmark público entre empresas concorrentes;
- aplicativo móvel;
- plataforma completa de cursos ou LMS;
- ROI genérico e validado para todos os setores econômicos;
- funcionalidades de Green AI.

## Equipe

| Integrante | Responsabilidades no projeto |
| --- | --- |
| Gustavo Santos Abreu | Product Owner e Analista de Dados |
| Rodrigo Naohan Rodrigues Neiland | Scrum Master e Tech Lead |
| Betina Volpi Nazário | UX/UI |
| Ícaro Dias Marculino | Implementador e Tester |

## Contexto acadêmico

Este repositório faz parte do Projeto Integrado IV do curso de Ciência de Dados e Negócios da ESPM. A solução é desenvolvida como projeto acadêmico em parceria com a QSOFT, reunindo conhecimentos de produto, marketing, engenharia de software, qualidade, estatística, Machine Learning, análise preditiva e pesquisa operacional.
