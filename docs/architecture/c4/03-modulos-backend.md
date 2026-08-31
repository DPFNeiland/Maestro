# Limites e Módulos do Backend — Complemento ao C4 Nível 2

> **Versão:** 1.1<br>
> **Atualizado em:** 31/08/2026<br>
> **Status:** Pronto para revisão da equipe<br>
> **Fonte editável:** este arquivo Markdown<br>
> **Exportação:** [03-modulos-backend.svg](exports/03-modulos-backend.svg)

## Objetivo e escopo

Este diagrama complementar apresenta os limites internos da **API Spring Boot com Spring Modulith**, adotada como monólito modular. Ele identifica os módulos de negócio, suas camadas internas, dependências permitidas e os elementos da plataforma que permanecem fora do monólito.

## Diagrama

```mermaid
flowchart TB
    colaborador["Colaborador"]
    gestor["Gestor"]
    diretor["Diretor / Administrador"]
    provedor["Sistema externo<br/>Provedor de IA"]

    subgraph plataforma["Limite do sistema — Plataforma de Governança de IA"]
        direction TB

        frontend["Aplicação Web<br/>React"]

        subgraph backend["Limite interno — Java 25 + Spring Boot 4.1.1<br/>Spring Modulith 2.1.1 / Monólito Modular"]
            direction TB

            identidade["Identidade e Acesso<br/>JWT, RBAC, usuários e perfis"]
            organizacao["Organização<br/>Empresas, áreas, equipes e colaboradores"]
            ingestao["Ingestão de Dados<br/>Lotes, idempotência, validação e rastreabilidade"]
            gateway["Gateway de IA<br/>Risco, AiProvider, adaptadores e metadados"]
            governanca["Governança e FinOps<br/>Consumo, tokens, custos, riscos e auditoria"]
            metricas["Métricas e Maturidade<br/>KPIs, ROI, AI Literacy e Maturity Score"]
            creditos["AI Credits<br/>Pontos, níveis, missões e ranking"]
            dashboards["Dashboards e Relatórios<br/>Consultas por perfil e recomendações"]

            camadas["Camadas internas de cada módulo<br/>Apresentação → Aplicação → Domínio ← Infraestrutura<br/>Fronteiras verificadas no build"]
            persistencia["Persistência modular<br/>Repositórios privados e propriedade lógica das tabelas"]
        end

        analytics["Pipeline de ETL e Analytics<br/>Python — processo em lote"]
        banco[("PostgreSQL<br/>Banco físico compartilhado")]
    end

    colaborador -->|"Usa funcionalidades autorizadas"| frontend
    gestor -->|"Consulta equipe e indicadores"| frontend
    diretor -->|"Administra acessos e consulta visão corporativa"| frontend

    frontend -->|"Login e autorização"| identidade
    frontend -->|"Uso corporativo de IA"| gateway
    frontend -->|"Dashboards, consultas e relatórios"| dashboards

    gateway -->|"Valida identidade e permissões"| identidade
    gateway -->|"Obtém contexto da empresa e do usuário"| organizacao
    gateway -->|"Publica consumo, custo e classificação de risco"| governanca
    gateway -->|"HTTPS pelo adaptador AiProvider"| provedor

    ingestao -->|"Associa lotes e registros à organização"| organizacao
    metricas -->|"Consulta estrutura organizacional"| organizacao
    creditos -->|"Consome eventos e indicadores aprovados"| metricas
    dashboards -->|"Consulta KPIs, ROI e maturidade"| metricas
    dashboards -->|"Consulta custos, consumo, risco e auditoria"| governanca
    dashboards -->|"Consulta evolução e ranking conforme o perfil"| creditos

    analytics -->|"Publica dados tratados e indicadores"| banco
    persistencia -->|"SQL; cada módulo acessa apenas seus repositórios"| banco

    classDef pessoa fill:#e8f1fb,stroke:#1f5f99,color:#17324d,stroke-width:1px
    classDef externo fill:#f4f4f4,stroke:#666,color:#222,stroke-width:1px
    classDef container fill:#e7f6ec,stroke:#2d7a46,color:#173c24,stroke-width:1px
    classDef modulo fill:#fff3d6,stroke:#a66b00,color:#4a3300,stroke-width:1px
    classDef regra fill:#f2eafa,stroke:#7751a8,color:#34224d,stroke-width:1px
    classDef database fill:#e9eef8,stroke:#4f6387,color:#23314a,stroke-width:1px

    class colaborador,gestor,diretor pessoa
    class provedor externo
    class frontend,analytics container
    class identidade,organizacao,ingestao,gateway,governanca,metricas,creditos,dashboards modulo
    class camadas,persistencia regra
    class banco database
```

## Módulos e responsabilidades

| Módulo | Responsabilidades | Dados sob sua propriedade lógica |
| --- | --- | --- |
| Identidade e Acesso | Autenticação, emissão e validação de JWT, RBAC, usuários, perfis e autorização. | Usuários, credenciais protegidas, papéis, permissões e sessões/tokens quando aplicável. |
| Organização | Empresas, departamentos, equipes, colaboradores e isolamento lógico por organização. | Empresas, áreas, equipes, vínculos e contexto organizacional. |
| Ingestão de Dados | Registro de lotes, validação, idempotência, rejeições, erros e rastreabilidade das importações. | Lotes, arquivos recebidos, ocorrências de validação e histórico de processamento. |
| Gateway de IA | Análise de risco, abstração `AiProvider`, adaptador do fornecedor, timeouts, falhas e coleta de metadados. | Solicitações autorizadas, status técnico e metadados permitidos de uso. |
| Governança e FinOps | Consumo, tokens, custos, orçamento, classificação de risco e auditoria do uso de IA. | Consumo, custos, orçamentos, riscos e eventos de auditoria relacionados. |
| Métricas e Maturidade | KPIs, ROI, AI Literacy, AI Maturity Score, metas, pesos, versões de fórmula e histórico. | Indicadores, metas, scores, parâmetros e histórico de cálculo. |
| AI Credits | Pontos, níveis, missões, evolução, reconhecimento e regras de visibilidade do ranking. | Créditos, missões, níveis e histórico de pontuação. |
| Dashboards e Relatórios | Modelos de consulta para colaborador, gestor e diretor, relatórios e recomendações. | Projeções ou modelos de leitura quando necessários; não assume propriedade dos dados transacionais dos demais módulos. |

## Camadas internas

Cada módulo adotará suas próprias camadas sem expor detalhes internos aos demais. O Spring Modulith reconhece e verifica as fronteiras entre módulos; o ArchUnit complementa essa verificação impondo o fluxo permitido entre as camadas internas.

| Camada | Responsabilidade |
| --- | --- |
| Apresentação | Controllers REST, DTOs de entrada e saída e validação do formato das requisições. |
| Aplicação | Casos de uso, coordenação de transações, portas públicas e publicação/consumo de eventos internos. |
| Domínio | Entidades, objetos de valor, regras e serviços de domínio. |
| Infraestrutura | Implementações de repositórios, persistência, adaptadores externos e configuração técnica. |

## Regras de dependência

- Um módulo não acessa diretamente entidades ou repositórios internos de outro módulo.
- A comunicação ocorre por serviços públicos, interfaces ou eventos internos.
- Dependências circulares não são permitidas.
- O build executa `ApplicationModules.verify()` para validar o grafo e o encapsulamento dos módulos.
- Apresentação depende de Aplicação; Aplicação coordena o Domínio; Infraestrutura implementa portas definidas pelas camadas internas.
- O Domínio não depende das camadas de Apresentação ou Infraestrutura.
- Cada tabela possui um único módulo proprietário.
- O banco é compartilhado fisicamente, mas a propriedade e a manutenção das tabelas são modulares.
- O pipeline Python permanece fora do monólito e publica somente dados validados.
- A Aplicação Web não acessa diretamente o PostgreSQL nem o provedor externo.
- O Gateway de IA é o único módulo autorizado a chamar o provedor de IA.
- AI Credits é um mecanismo de reconhecimento e não pode bloquear o acesso à IA.

## Dependências representadas

| Origem | Destino | Contrato permitido |
| --- | --- | --- |
| Aplicação Web | Identidade e Acesso | Autenticação e autorização por API REST. |
| Aplicação Web | Gateway de IA | Envio de solicitação de IA por API REST autenticada. |
| Aplicação Web | Dashboards e Relatórios | Consultas e relatórios por API REST. |
| Gateway de IA | Identidade e Acesso | Identidade, papéis e permissões do solicitante. |
| Gateway de IA | Organização | Contexto da empresa, área e usuário. |
| Gateway de IA | Governança e FinOps | Publicação de consumo, custo, latência e risco. |
| Ingestão de Dados | Organização | Validação e associação dos dados importados. |
| Métricas e Maturidade | Organização | Contextualização dos indicadores. |
| AI Credits | Métricas e Maturidade | Eventos ou indicadores aprovados para cálculo de reconhecimento. |
| Dashboards e Relatórios | Métricas e Maturidade | KPIs, ROI e scores. |
| Dashboards e Relatórios | Governança e FinOps | Consumo, custos, riscos e auditoria. |
| Dashboards e Relatórios | AI Credits | Evolução e ranking filtrados pelo perfil. |

As dependências representam a proposta inicial do MVP e devem ser confirmadas na revisão da equipe antes da aprovação definitiva.

## Decisões arquiteturais relacionadas

- [ADR-001 — Monólito modular](../adr/ADR-001-monolito-modular.md)
- [ADR-002 — Spring Boot no backend](../adr/ADR-002-spring-boot-backend.md)
- [ADR-003 — PostgreSQL](../adr/ADR-003-postgresql.md)
- [ADR-004 — Python para ETL e Analytics](../adr/ADR-004-python-etl-analytics.md)
- [ADR-005 — Autenticação JWT e RBAC](../adr/ADR-005-autenticacao-jwt-rbac.md)
- [ADR-006 — Integração com provedores de IA](../adr/ADR-006-integracao-provedores-ia.md)
- [ADR-007 — Privacidade dos dados de IA](../adr/ADR-007-privacidade-dados-ia.md)
- [ADR-008 — Comunicação REST/JSON sobre HTTPS](../adr/ADR-008-comunicacao-api-rest.md)
- [ADR-009 — React na Aplicação Web](../adr/ADR-009-react-frontend.md)

O [índice de ADRs](../adr/README.md) mantém a matriz completa entre as decisões aceitas e os elementos destes diagramas.

## Histórico de revisão

| Data | Versão | Responsável | Revisor | Resultado |
| --- | --- | --- | --- | --- |
| 31/08/2026 | 1.0 | Equipe Ananditos | A definir | Aguardando revisão |
| 31/08/2026 | 1.1 | Equipe Ananditos | A definir | Adicionados Spring Modulith 2.1.1 e regras das camadas internas |

## Critérios atendidos

- Limite interno do monólito modular representado.
- Oito módulos de negócio e suas responsabilidades identificados.
- Gateway de IA explicitamente representado.
- Dependências permitidas, camadas e regras de isolamento documentadas.
- Spring Modulith definido para verificar fronteiras e ciclos entre módulos.
- Banco físico compartilhado e propriedade lógica modular diferenciados.
- Fonte Mermaid renderizável e exportação SVG associada.
