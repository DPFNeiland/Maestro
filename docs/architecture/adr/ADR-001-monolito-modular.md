# ADR-001 — Adoção de monólito modular

| Campo | Valor |
| --- | --- |
| Status | Aceito |
| Data da decisão | 26/08/2026 |
| Última atualização | 31/08/2026 |
| Responsáveis | Rodrigo Neiland e Equipe Ananditos |
| Escopo | Estrutura arquitetural da API de Negócio |
| Substitui | Não se aplica |
| Substituído por | Não se aplica |

## Contexto

A plataforma possui diferentes áreas de negócio, incluindo cadastro de empresas e usuários, autenticação, importação de dados, governança de IA, cálculo de indicadores, AI Credits, gateway de IA e dashboards.

Embora essas funcionalidades tenham responsabilidades distintas, o projeto será desenvolvido por uma equipe pequena, dentro do período acadêmico de um semestre. A adoção imediata de uma arquitetura de microserviços acrescentaria complexidade de implantação, comunicação, observabilidade, testes e gerenciamento de infraestrutura.

Ao mesmo tempo, um monólito organizado apenas pelas camadas `controller`, `service` e `repository` poderia gerar alto acoplamento entre as funcionalidades.

## Direcionadores da decisão

* Prazo acadêmico de um semestre e equipe de desenvolvimento pequena.
* Necessidade de separar oito áreas de negócio sem operar serviços distribuídos.
* Implantação e testes integrados simples para o MVP.
* Possibilidade de extrair módulos no futuro sem antecipar a complexidade de microserviços.
* Proteção das fronteiras de domínio e da propriedade lógica dos dados.

## Decisão

O backend será desenvolvido como um **monólito modular com Spring Boot**.

A aplicação será compilada e implantada como uma única unidade, mas seu código será dividido em módulos de negócio com responsabilidades e interfaces bem definidas.

Os módulos iniciais serão:

* Identidade e Acesso;
* Organização;
* Ingestão de Dados;
* Gateway de IA;
* Governança e FinOps;
* Métricas e Maturidade;
* AI Credits;
* Dashboards e Relatórios.

Cada módulo poderá possuir internamente suas próprias camadas de domínio, aplicação, infraestrutura e apresentação.

Um módulo não deverá acessar diretamente entidades ou repositórios internos de outro módulo. A comunicação deverá ocorrer por serviços públicos, interfaces ou eventos internos.

O componente Python de ETL e Analytics não fará parte do monólito Spring Boot, pois será executado como um processo analítico separado.

## Alternativas consideradas

### Microserviços

Não escolhidos porque exigiriam múltiplas aplicações, comunicação distribuída, descoberta de serviços, maior esforço de implantação e mais testes de integração.

### Monólito tradicional organizado apenas por camadas

Não escolhido porque funcionalidades diferentes compartilhariam facilmente serviços, entidades e repositórios, aumentando o acoplamento.

### Aplicação única sem divisão formal

Não escolhida porque dificultaria manutenção, testes e uma possível separação futura de funcionalidades.

## Justificativa técnica e de negócio

O monólito modular oferece o melhor equilíbrio entre velocidade de entrega e separação de responsabilidades. A equipe mantém uma única unidade de implantação e transações locais, enquanto os módulos tornam explícitas as fronteiras de negócio e reduzem o acoplamento.

Para o negócio, a escolha diminui o custo operacional inicial e concentra o esforço nas capacidades do MVP, sem impedir que módulos com necessidades específicas sejam extraídos no futuro.

## Consequências

### Positivas

* Implantação inicial mais simples;
* menor complexidade operacional;
* facilidade na realização de testes integrados;
* transações entre módulos mais simples;
* estrutura adequada ao tamanho da equipe;
* separação clara das funcionalidades;
* possibilidade de extrair módulos futuramente.

### Negativas e trade-offs

* todos os módulos do backend serão implantados juntos;
* uma falha grave pode afetar toda a aplicação;
* o banco de dados será compartilhado fisicamente;
* a equipe precisará fiscalizar o acoplamento entre módulos;
* mudanças em um módulo podem exigir nova implantação de toda a aplicação.

## Riscos e mitigações

| Risco | Impacto | Mitigação |
| --- | --- | --- |
| Fronteiras modulares serem ignoradas | Alto | Testes arquiteturais, revisão de dependências e APIs públicas por módulo. |
| Dependências circulares entre módulos | Alto | Validar o grafo de módulos no build e bloquear ciclos. |
| Banco compartilhado gerar acoplamento por tabelas | Alto | Definir um módulo proprietário por tabela e proibir acesso direto a repositórios externos. |
| Crescimento do monólito afetar implantação | Médio | Monitorar tamanho, tempo de build e pontos candidatos à extração. |
| Falha de um módulo afetar toda a aplicação | Médio | Isolar falhas externas, aplicar timeouts e manter observabilidade por módulo. |

## Relação com a arquitetura C4

| Diagrama | Elementos ou relacionamentos afetados |
| --- | --- |
| [Contexto — C4 Nível 1](../c4/01-contexto.md) | A decisão é interna e não altera o sistema de interesse apresentado no nível 1. |
| [Containers — C4 Nível 2](../c4/02-container.md) | A API de Negócio é representada como um único container de monólito modular. |
| [Módulos do backend](../c4/03-modulos-backend.md) | Define o limite interno da API, os oito módulos e suas dependências permitidas. |

## Critérios de conformidade

* Cada funcionalidade deverá pertencer a um módulo definido.
* Repositórios não poderão ser acessados diretamente por outros módulos.
* As dependências entre módulos deverão ser documentadas.
* Dependências circulares entre módulos não serão permitidas.
* Testes arquiteturais poderão ser implementados com ArchUnit.

## Histórico de revisão

| Data | Versão | Autor da alteração | Revisor | Resultado |
| --- | --- | --- | --- | --- |
| 26/08/2026 | 0.1 | Rodrigo Neiland | Não registrado | Registro inicial |
| 31/08/2026 | 1.0 | Equipe Ananditos | A definir | Padronizado para revisão no Pull Request |
