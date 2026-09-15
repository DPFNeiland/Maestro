## Task do Jira

[SUI-329](https://icarodias1978-1786100621291.atlassian.net/browse/SUI-329)

## O que foi implementado?

Foram adicionados testes automatizados do cadastro organizacional multiempresa para
cadastro válido, duplicidades e referências inexistentes ou pertencentes a outra
empresa. Os testes verificam os códigos HTTP e confirmam que operações rejeitadas não
criam registros parciais em `employees` ou `auth_users`.

A migration V11 passou a impor unicidade de nomes de departamento e cargo por empresa,
sem diferenciar maiúsculas e minúsculas, usando a mesma regra de normalização de
espaços Unicode da aplicação. Os IDs permanecem globalmente únicos, conforme a
decisão de negócio. A V11 também foi testada sobre dados legados da V10, inclusive
quanto ao rollback seguro diante de nomes duplicados. Os contratos da API e o
relatório de implementação foram atualizados.

## Como testar?

1. Em uma base PostgreSQL **descartável**, configure `DB_NAME`, `DB_USERNAME`,
   `DB_PASSWORD` e `SCHEMA_TEST_DB_URL` para essa base. Na pasta `backend`, execute
   `mvn -Ppostgres-integration verify` (ou `./mvnw -Ppostgres-integration verify` no
   ambiente Linux do CI). O resultado local esperado é `BUILD SUCCESS`, com 300
   testes gerais e 151 testes PostgreSQL, sem falhas ou erros.
2. Com a aplicação em execução, autentique um `PLATFORM_ADMIN` e acesse no Insomnia
   `POST /api/v1/empresas`, `POST /api/v1/empresas/{empresaId}/departamentos`,
   `POST /api/v1/empresas/{empresaId}/cargos` e
   `POST /api/v1/empresas/{empresaId}/usuarios`, usando `Bearer <accessToken>`.
3. Verifique HTTP 201 e os vínculos persistidos no fluxo válido; HTTP 404 e nenhuma
   linha nova em `employees` ou `auth_users` para empresa/departamento/cargo
   inexistente ou fora da empresa; e HTTP 409 sem registro adicional para ID,
   e-mail ou nome de departamento/cargo duplicado na mesma empresa, mesmo com outra
   capitalização. Confirme que o mesmo nome é aceito em outra empresa.

## Checklist

- [x] O código compila/executa — `mvn -Ppostgres-integration verify` terminou com `BUILD SUCCESS` localmente.
- [x] Os testes foram executados — 300 testes gerais e 151 PostgreSQL, sem falhas ou erros.
- [x] Não foram adicionadas credenciais ou dados sensíveis — apenas valores de teste descartáveis; nenhuma credencial real foi versionada.
- [x] A documentação foi atualizada, se necessário — contrato da API e relatório da SUI-329 atualizados.
- [x] A task atende aos critérios de aceitação — referências inválidas recebem HTTP 4xx sem persistência parcial, unicidade é verificável e cadastros duplicados são rejeitados.

O CI do pull request ainda deve confirmar a execução em PostgreSQL 17 antes do merge.
Como ressalva do code review, a V11 não rejeita nomes compostos apenas por espaços em
cargas SQL diretas; as validações HTTP e os critérios do DoD permanecem atendidos.
