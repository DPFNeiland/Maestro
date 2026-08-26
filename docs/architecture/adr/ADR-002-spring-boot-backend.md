# ADR-002 — Spring Boot como tecnologia principal do backend

* **Status:** Proposto
* **Data:** 26/08/2026
* **Responsáveis:** Rodrigo Neiland
* **Decisão relacionada:** Tecnologia do backend

## Contexto

A plataforma precisa disponibilizar APIs para cadastro de empresas e usuários, autenticação, autorização, consultas de indicadores, AI Credits, importação de dados e integração com provedores de Inteligência Artificial.

Também é necessário aplicar regras de negócio, controlar transações, validar dados, acessar um banco relacional e implementar testes automatizados.

A equipe já possui experiência acadêmica com Java e Spring Boot, reduzindo o risco de aprendizado durante o desenvolvimento.

## Decisão

O backend será implementado utilizando:

* Java 25 LTS;
* Spring Boot 3;
* Spring Web;
* Spring Data JPA;
* Spring Security;
* Bean Validation;
* Maven para gerenciamento do projeto;
* JUnit e Mockito para testes.

O Spring Boot será responsável por:

* disponibilizar a API REST;
* executar as regras de negócio;
* autenticar e autorizar usuários;
* controlar transações;
* persistir dados;
* integrar-se ao provedor de IA;
* fornecer dados para o frontend;
* registrar eventos relevantes de auditoria.

As regras de negócio não deverão permanecer nos controllers. Os controllers serão responsáveis por receber requisições, validar o formato de entrada e devolver respostas HTTP.

## Alternativas consideradas

### Node.js com NestJS

Possui boa estrutura para APIs, mas exigiria uma mudança de stack e maior esforço de aprendizado para parte da equipe.

### Python com FastAPI ou Django

Facilitaria a integração com Analytics, mas misturaria as responsabilidades transacionais do sistema com o processamento analítico.

### Java sem Spring Boot

Ofereceria maior controle, mas aumentaria significativamente o volume de configuração e infraestrutura implementada manualmente.

## Consequências positivas

* aproveitamento do conhecimento da equipe;
* ecossistema maduro para aplicações corporativas;
* integração com JPA, segurança e validação;
* suporte a testes automatizados;
* facilidade de documentação da API;
* compatibilidade com a arquitetura modular escolhida.

## Consequências negativas

* maior consumo de memória que alternativas mais leves;
* necessidade de compreender corretamente o ecossistema Spring;
* risco de dependência excessiva do framework;
* configurações incorretas podem gerar problemas difíceis de diagnosticar;
* atualizações futuras do Spring podem exigir alterações.

## Critérios de conformidade

* Controllers não deverão conter regras de negócio.
* Dependências deverão ser injetadas pelo Spring.
* Entradas da API deverão ser representadas por DTOs.
* Entidades JPA não deverão ser expostas diretamente nas respostas.
* Versões do Java e do Spring deverão ser padronizadas no `pom.xml`, Docker e documentação.
