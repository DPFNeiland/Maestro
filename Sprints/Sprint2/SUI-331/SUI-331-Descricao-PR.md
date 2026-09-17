## Task do Jira

[SUI-331](https://icarodias1978-1786100621291.atlassian.net/browse/SUI-331)

## O que foi implementado?

Foi implementada a idempotência do processamento dos lotes CSV por tenant, tipo de arquivo, versão de esquema e hash SHA-256 do conteúdo.

O reenvio de um arquivo idêntico cria uma nova tentativa rastreável, com identificador próprio e status `DUPLICADO`, vinculada ao lote canônico por `loteDuplicadoDeId`. Essa tentativa não cria novas linhas de staging e não repete a persistência final.

Arquivos corrigidos podem ser enviados informando o parâmetro opcional `loteAnteriorId`. Nesse caso, o novo lote mantém o vínculo com a versão anterior e recebe um `versaoProcessamento` incremental. O fluxo impede que duas versões diferentes sejam criadas diretamente a partir do mesmo lote anterior.

Também foram implementados:

- controle transacional da chave de idempotência;
- proteção contra concorrência no PostgreSQL com `ON CONFLICT`;
- compatibilidade dos testes H2 por meio de `MERGE`;
- status `DUPLICADO` no domínio, banco e contrato HTTP;
- erro HTTP 409 `IMPORTACAO_CONFLITO_REPROCESSAMENTO` para conflitos de versionamento;
- bloqueio da confirmação e do cancelamento de lotes duplicados;
- migração Flyway `V16__add_import_idempotency_and_versions.sql`;
- constraints para integridade da linhagem e unicidade da versão posterior;
- backfill das chaves de idempotência para lotes existentes;
- atualização do README e do contrato OpenAPI da importação;
- testes automatizados da primeira carga, reprocessamento idempotente e versão corrigida.

## Como testar?

1. Configure o JDK 25 e execute a suíte completa na pasta `backend`:

   ```powershell
   $env:JAVA_HOME='C:\Program Files\Java\jdk-25.0.2'
   .\mvnw.cmd test
   ```

2. Verifique o resultado esperado da suíte: **338 testes executados, 0 falhas e 0 erros**.

3. Para executar somente os testes HTTP da importação:

   ```powershell
   $env:JAVA_HOME='C:\Program Files\Java\jdk-25.0.2'
   .\mvnw.cmd '-Dtest=ImportacaoEndpointTests' test
   ```

4. Inicie a aplicação, autentique um usuário com acesso ao tenant e envie um CSV válido:

   ```http
   POST /api/v1/importacoes?empresaId={empresaId}
   Content-Type: multipart/form-data
   Authorization: Bearer {token}
   ```

   Use o campo multipart `arquivo`. Verifique HTTP 201, status `PRONTO`, `versaoProcessamento` igual a `1` e um identificador de lote.

5. Confirme o lote de `ai_usage_logs.csv`:

   ```http
   POST /api/v1/importacoes/{loteId}/confirmacao?empresaId={empresaId}
   ```

   Verifique HTTP 200, status `CONFIRMADO` e somente uma carga em `ai_usage_logs`.

6. Reenvie exatamente o mesmo arquivo. Verifique:

   - HTTP 200;
   - novo identificador de processamento;
   - status `DUPLICADO`;
   - `loteDuplicadoDeId` apontando para o primeiro lote;
   - nenhuma linha adicional em `import_batch_rows`;
   - nenhuma linha adicional em `ai_usage_logs`.

7. Envie primeiro um arquivo com erro de conteúdo e registre seu identificador. Depois envie o arquivo corrigido usando:

   ```http
   POST /api/v1/importacoes?empresaId={empresaId}&loteAnteriorId={loteAnteriorId}
   ```

   Verifique HTTP 201, `versaoProcessamento` igual a `2`, `loteAnteriorId` preenchido e possibilidade de confirmar a versão corrigida.

8. Tente enviar outra correção usando novamente o mesmo lote anterior. Verifique HTTP 409 com o código `IMPORTACAO_CONFLITO_REPROCESSAMENTO` e ausência de novos registros.

9. No pipeline com PostgreSQL descartável, execute:

   ```powershell
   .\mvnw.cmd -Ppostgres-integration verify
   ```

   Verifique a aplicação das 16 migrations e a presença das colunas e constraints adicionadas pela V16.

## Checklist

- [x] O código compila/executa
- [x] Os testes foram executados
- [x] Não foram adicionadas credenciais ou dados sensíveis
- [x] A documentação foi atualizada, se necessário
- [x] A task atende aos critérios de aceitação
