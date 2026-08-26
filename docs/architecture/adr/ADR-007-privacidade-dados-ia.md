# ADR-007 — Minimização e proteção dos dados nas interações com IA

* **Status:** Proposto
* **Data:** 26/08/2026
* **Responsáveis:** Rodrigo Neiland
* **Decisão relacionada:** Privacidade, segurança e auditoria

## Contexto

O uso de ferramentas abertas de IA pode fazer com que colaboradores enviem informações corporativas, pessoais ou confidenciais para serviços externos. Esse comportamento está relacionado ao problema de Shadow AI identificado no projeto.

Ao mesmo tempo, a plataforma precisa produzir indicadores de custo, produtividade, segurança e maturidade. Para isso, não é necessário armazenar integralmente todas as conversas.

O armazenamento indiscriminado de prompts e respostas aumentaria os riscos de exposição, acesso indevido e utilização de dados para finalidades diferentes daquelas apresentadas ao usuário.

## Decisão

A plataforma adotará o princípio de minimização dos dados armazenados.

Por padrão, não serão persistidos:

* texto integral do prompt;
* resposta integral do modelo;
* arquivos enviados ao modelo;
* credenciais;
* informações sensíveis detectadas durante a análise.

Serão armazenados apenas os metadados necessários para métricas e auditoria, como:

* identificador do usuário;
* empresa e departamento;
* provedor, ferramenta e modelo;
* tokens consumidos;
* custo estimado;
* latência;
* sucesso ou falha;
* data e horário;
* categoria de risco;
* ação tomada pelo sistema.

O conteúdo do prompt poderá permanecer temporariamente na memória somente durante a análise e o envio. Logs técnicos não deverão registrar o conteúdo completo.

Quando a análise identificar possível dado sensível:

1. a solicitação será interrompida antes do envio;
2. o usuário receberá uma explicação do risco;
3. o usuário deverá corrigir ou remover a informação;
4. somente a nova versão poderá seguir para o provedor;
5. o evento de risco será registrado sem armazenar o conteúdo detectado.

As políticas de retenção dos metadados deverão ser configuráveis por empresa. Antes de uso em produção, as regras deverão passar por revisão de segurança, privacidade e LGPD.

## Alternativas consideradas

### Armazenar todas as conversas

Facilitaria auditorias detalhadas, mas aumentaria significativamente os riscos de privacidade, segurança e exposição de dados corporativos.

### Não armazenar nenhum dado

Reduziria riscos, mas impossibilitaria cálculos de custo, maturidade, uso e segurança.

### Remover automaticamente dados sensíveis

Poderia melhorar a experiência, mas uma remoção incorreta poderia alterar o significado da solicitação. No MVP, será preferível pedir que o usuário faça a correção.

### Apenas alertar e permitir o envio original

Não escolhido porque permitiria que o dado detectado fosse enviado ao provedor mesmo após a identificação do risco.

## Consequências positivas

* redução da quantidade de dados sensíveis armazenados;
* menor impacto em caso de vazamento;
* suporte aos indicadores sem registrar conversas completas;
* maior transparência para o usuário;
* estímulo a boas práticas de utilização de IA.

## Consequências negativas

* investigações posteriores terão menos contexto;
* classificações incorretas podem gerar alertas desnecessários;
* sem o conteúdo não será possível avaliar detalhadamente a qualidade do prompt;
* diferentes empresas poderão exigir políticas distintas;
* a solução não garante conformidade legal automaticamente.

## Critérios de conformidade

* Prompts e respostas não poderão aparecer nos logs.
* Metadados deverão estar vinculados à empresa correta.
* Eventos de segurança não deverão armazenar o dado sensível detectado.
* Usuários deverão ser informados quando uma solicitação for interrompida.
* O acesso aos eventos deverá ser restrito por perfil.
* Dados deverão possuir uma política de retenção definida antes da produção.
* A equipe deverá testar tentativas de acesso entre empresas diferentes.
