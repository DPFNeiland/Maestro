# ADR-003 — PostgreSQL como banco de dados principal

* **Status:** Proposto
* **Data:** 26/08/2026
* **Responsáveis:** Rodrigo Neiland
* **Decisão relacionada:** Persistência de dados

## Contexto

A plataforma trabalhará com dados estruturados e relacionados, incluindo:

* empresas;
* departamentos;
* colaboradores;
* perfis de acesso;
* ferramentas e modelos de IA;
* registros de utilização;
* custos e orçamentos;
* treinamentos;
* eventos de segurança;
* indicadores;
* AI Credits;
* histórico de alterações.

Esses dados possuem relacionamentos, regras de integridade e necessidade de consultas agregadas para geração de dashboards.

A aplicação também precisa impedir que dados de uma empresa sejam visualizados por usuários de outra empresa.

## Decisão

O PostgreSQL será utilizado como banco de dados relacional principal.

No MVP, todas as empresas utilizarão a mesma instância e o mesmo banco, com separação lógica dos dados por meio de identificadores como `company_id`.

As tabelas corporativas deverão possuir relacionamento direto ou indireto com uma empresa. Toda consulta de negócio deverá considerar a empresa do usuário autenticado.

O banco será compartilhado fisicamente entre os módulos, mas cada tabela deverá possuir um módulo responsável por sua manutenção.

Alterações estruturais no banco deverão ser realizadas por migrations versionadas. Recomenda-se o uso do Flyway.

## Alternativas consideradas

### MySQL

Atenderia aos requisitos relacionais, mas o PostgreSQL oferece recursos avançados de consulta, integridade e tipos de dados, além de boa integração com Spring Boot e ferramentas analíticas.

### MongoDB

Não escolhido porque os dados possuem muitos relacionamentos e exigem integridade referencial e consultas agregadas consistentes.

### Um banco de dados separado por módulo

Não escolhido para o MVP porque aumentaria a complexidade de configuração, transações, backup e implantação.

### Um banco separado para cada empresa

Ofereceria maior isolamento, mas aumentaria significativamente a complexidade operacional do MVP.

## Consequências positivas

* integridade referencial;
* suporte a transações;
* consultas analíticas e agregações;
* tecnologia gratuita e amplamente utilizada;
* integração com Spring Data JPA;
* facilidade de utilização pelo Python;
* possibilidade de crescimento futuro.

## Consequências negativas

* o isolamento entre empresas dependerá de regras corretas na aplicação;
* consultas sem filtro de empresa podem causar exposição indevida de dados;
* o compartilhamento físico cria acoplamento no banco;
* migrations precisarão ser coordenadas;
* consultas analíticas pesadas poderão afetar a API.

## Critérios de conformidade

* Toda tabela corporativa deverá estar associada a uma empresa.
* Consultas deverão filtrar os dados pela empresa autenticada.
* Chaves estrangeiras deverão ser utilizadas quando aplicável.
* Senhas não poderão ser armazenadas em texto puro.
* Mudanças estruturais deverão possuir migrations versionadas.
* Cada tabela deverá possuir um módulo proprietário definido.
* Credenciais do banco não poderão ser adicionadas ao Git.
