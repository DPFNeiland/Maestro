## Task do Jira

[SUI-330](https://icarodias1978-1786100621291.atlassian.net/browse/SUI-330)

## O que foi implementado?

Foi generalizado o fluxo de ingestão para reconhecer e validar os 17 tipos de CSV previstos para o MVP. A identificação utiliza o nome do arquivo e confirma o tipo pelo conjunto de colunas do cabeçalho, conforme os contratos `v1` derivados do dicionário de dados do projeto.

O parser valida codificação UTF-8, sintaxe CSV, cabeçalho, quantidade de colunas, campos obrigatórios, tipos básicos, duplicidade de identificadores dentro do arquivo e o `company_id` quando presente. Tipos desconhecidos e esquemas incompatíveis retornam HTTP 400 com códigos de erro explícitos e não criam registros de staging.

Os registros aprovados são armazenados em staging como JSON e ficam disponíveis para consulta na prévia e para a futura etapa de persistência. Arquivos com linhas inválidas recebem o status `COM_ERROS`, sem produzir carga parcial nas tabelas finais. O fluxo já existente de `ai_usage_logs.csv`, incluindo sua confirmação transacional, foi preservado.

A migration V15 adiciona o tipo e a versão do esquema ao lote, além do conteúdo genérico das linhas. Também foram adicionados testes automatizados para os 17 tipos, arquivo válido, tipo desconhecido, esquema inválido, linha inválida e proteção contra persistência parcial.

## Como testar?

1. Acesse a pasta `backend` e configure o JDK 25 no PowerShell:

   ```powershell
   cd backend
   $env:JAVA_HOME = 'C:\Program Files\Java\jdk-25.0.2'
   ```

2. Execute os testes focados da SUI-330:

   ```powershell
   .\mvnw.cmd '-Dtest=CsvMvpParserTests,ImportacaoEndpointTests' test
   ```

3. Verifique o resultado esperado:

   ```text
   Tests run: 29, Failures: 0, Errors: 0, Skipped: 0
   BUILD SUCCESS
   ```

4. Execute a suíte completa do backend:

   ```powershell
   .\mvnw.cmd test
   ```

5. Verifique o resultado obtido na branch:

   ```text
   Tests run: 336, Failures: 0, Errors: 0, Skipped: 0
   BUILD SUCCESS
   ```

6. Para validar manualmente, autentique um `TENANT_USER` e envie um dos arquivos reconhecidos para `POST /api/v1/importacoes?empresaId={empresaId}`, como `multipart/form-data`, no campo `arquivo`.

7. Verifique HTTP 201, `status` igual a `PRONTO`, `tipoArquivo` correspondente ao CSV e `versaoEsquema` igual a `v1`. Consulte os registros em `GET /api/v1/importacoes/{loteId}/preview?empresaId={empresaId}`.

8. Envie um arquivo chamado `clientes.csv` e verifique HTTP 400 com `IMPORTACAO_TIPO_DESCONHECIDO`. Depois, envie um `employees.csv` com cabeçalho incompatível e verifique HTTP 400 com `IMPORTACAO_ESQUEMA_INVALIDO`, sem lote ou carga parcial no banco.

## Checklist

- [x] O código compila/executa — compilação e suíte Maven concluídas com `BUILD SUCCESS`.
- [x] Os testes foram executados — 29 testes focados e 336 testes na suíte completa, sem falhas ou erros.
- [x] Não foram adicionadas credenciais ou dados sensíveis — somente dados sintéticos e valores descartáveis de teste.
- [x] A documentação foi atualizada, se necessário — relatório de implementação e descrição do PR adicionados para a SUI-330.
- [x] A task atende aos critérios de aceitação — os 17 tipos são reconhecidos, tipos e esquemas inválidos são rejeitados explicitamente, não há carga parcial silenciosa e os registros aprovados ficam disponíveis no staging.

Como validação adicional antes do merge, o pipeline deve executar a migration V15 e os testes de integração em PostgreSQL. A execução PostgreSQL local não foi realizada porque o Docker Desktop não estava iniciado.
