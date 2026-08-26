# ADR-006 — Integração extensível com provedores de Inteligência Artificial

* **Status:** Proposto
* **Data:** 26/08/2026
* **Responsáveis:** Rodrigo Neiland
* **Decisão relacionada:** Gateway corporativo de IA

## Contexto

O MVP terá um modelo híbrido: a plataforma analisará dados corporativos e também permitirá que colaboradores utilizem um modelo de IA por meio de um gateway controlado.

A primeira versão integrará apenas um provedor real. Entretanto, a proposta da QSOFT é atender diferentes empresas, que poderão utilizar fornecedores e modelos distintos.

Uma integração direta das regras de negócio com a API de um único fornecedor criaria dependência tecnológica e dificultaria futuras substituições.

A plataforma também deverá registrar consumo, custo, latência, sucesso, falhas e possíveis riscos, sem utilizar AI Credits como mecanismo de bloqueio financeiro.

## Decisão

O backend utilizará uma abstração interna chamada, por exemplo, `AiProvider`.

Essa interface representará operações comuns, como:

* enviar uma solicitação;
* selecionar um modelo;
* receber a resposta;
* obter consumo de tokens;
* identificar tempo de resposta;
* mapear falhas do provedor.

O primeiro fornecedor será implementado por meio de um adaptador específico. Controllers e regras de negócio não deverão utilizar diretamente classes, formatos ou bibliotecas do fornecedor.

Antes do envio, o gateway realizará uma análise de risco. Caso detecte possível dado sensível, a solicitação não será encaminhada imediatamente. O usuário receberá uma explicação e deverá corrigir o conteúdo.

Para cada solicitação, serão armazenados somente os metadados autorizados, incluindo:

* usuário;
* empresa e departamento;
* ferramenta e modelo;
* quantidade de tokens de entrada e saída;
* custo estimado;
* latência;
* data e horário;
* sucesso ou erro;
* classificação de risco.

Chaves de API serão mantidas fora do código-fonte.

## Alternativas consideradas

### Integração direta com o primeiro fornecedor

Seria mais rápida inicialmente, mas espalharia dependências específicas pelo sistema.

### Implementar vários provedores no MVP

Demonstraria flexibilidade, mas aumentaria o trabalho de integração e testes sem necessidade imediata.

### Permitir chamadas diretas do frontend ao provedor

Não escolhido porque exporia credenciais e impediria a aplicação das regras de governança.

### Não oferecer gateway no MVP

Reduziria a complexidade, mas impediria a captura controlada de metadados de uso em tempo real.

## Consequências positivas

* substituição futura do fornecedor;
* possibilidade de adicionar novos provedores;
* controle centralizado das requisições;
* proteção das credenciais;
* padronização dos metadados;
* aplicação consistente das verificações de risco.

## Consequências negativas

* será necessário manter uma abstração comum;
* funcionalidades exclusivas de um fornecedor podem não caber na interface;
* custos e formatos de tokens variam entre modelos;
* falhas externas afetarão a experiência do usuário;
* o gateway se torna um componente crítico da plataforma.

## Critérios de conformidade

* O frontend nunca terá acesso à chave do provedor.
* Controllers não chamarão diretamente o SDK do fornecedor.
* O provedor será acessado por uma interface interna.
* Toda chamada deverá possuir timeout e tratamento de erro.
* O consumo deverá ser registrado mesmo quando a requisição falhar, quando possível.
* O conteúdo integral de prompts e respostas não será persistido por padrão.
* AI Credits serão utilizados para reconhecimento, não para bloquear o acesso à IA.
