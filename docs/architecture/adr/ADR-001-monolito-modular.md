    # ADR-001 — Adoção de monólito modular

* **Status:** Proposto
* **Data:** 26/08/2026
* **Responsáveis:** Rodrigo Neiland
* **Decisão relacionada:** Estrutura arquitetural do backend

## Contexto

A plataforma possui diferentes áreas de negócio, incluindo cadastro de empresas e usuários, autenticação, importação de dados, governança de IA, cálculo de indicadores, AI Credits, gateway de IA e dashboards.

Embora essas funcionalidades tenham responsabilidades distintas, o projeto será desenvolvido por uma equipe pequena, dentro do período acadêmico de um semestre. A adoção imediata de uma arquitetura de microserviços acrescentaria complexidade de implantação, comunicação, observabilidade, testes e gerenciamento de infraestrutura.

Ao mesmo tempo, um monólito organizado apenas pelas camadas `controller`, `service` e `repository` poderia gerar alto acoplamento entre as funcionalidades.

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

## Consequências positivas

* Implantação inicial mais simples;
* menor complexidade operacional;
* facilidade na realização de testes integrados;
* transações entre módulos mais simples;
* estrutura adequada ao tamanho da equipe;
* separação clara das funcionalidades;
* possibilidade de extrair módulos futuramente.

## Consequências negativas

* todos os módulos do backend serão implantados juntos;
* uma falha grave pode afetar toda a aplicação;
* o banco de dados será compartilhado fisicamente;
* a equipe precisará fiscalizar o acoplamento entre módulos;
* mudanças em um módulo podem exigir nova implantação de toda a aplicação.

## Critérios de conformidade

* Cada funcionalidade deverá pertencer a um módulo definido.
* Repositórios não poderão ser acessados diretamente por outros módulos.
* As dependências entre módulos deverão ser documentadas.
* Dependências circulares entre módulos não serão permitidas.
* Testes arquiteturais poderão ser implementados com ArchUnit.
