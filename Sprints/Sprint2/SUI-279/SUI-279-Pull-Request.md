## Task do Jira

[SUI-279](https://icarodias1978-1786100621291.atlassian.net/browse/SUI-279)

## O que foi implementado?

Foi implementado o RBAC do backend com regras explícitas para os perfis
`PLATFORM_ADMIN`, `TENANT_USER` e `MANAGER`, incluindo negação por padrão para
rotas sem autorização configurada.

A solução aplica isolamento multi-tenant nas consultas e alterações, confere no
banco o perfil, a situação ativa, a empresa e o vínculo departamental atuais do
usuário e impede acesso por manipulação de identificadores. Negativas de
autorização retornam HTTP 403 ou, quando necessário para não revelar a existência
de recursos fora do escopo departamental, HTTP 404.

Também foram implementados:

- promoção de funcionário existente a gerente, mantendo seu ID e e-mail;
- endpoints administrativos para cadastrar, listar, consultar e atualizar gerentes;
- suporte a vários gerentes por departamento e a no máximo um gerente principal;
- troca automática do gerente principal;
- transferência de gerente entre departamentos, removendo imediatamente o acesso ao departamento anterior;
- remoção da condição de principal quando o gerente é desativado, preservando seu vínculo gerencial;
- acesso do gerente somente à equipe e aos consumos de IA do próprio departamento;
- revogação de refresh tokens após promoção e alterações administrativas relevantes;
- verificação dinâmica do perfil para impedir o uso indevido de access tokens emitidos antes de uma promoção ou desativação;
- auditoria de negativas de autorização;
- migration Flyway `V12__create_department_managers.sql` com constraints e vínculos gerenciais;
- documentação dos contratos, permissões, erros e regras organizacionais;
- testes automatizados de RBAC, isolamento entre empresas, acesso departamental, ausência de persistência após HTTP 403 e integridade do vínculo gerencial.

## Como testar?

1. Configure o JDK 25 e, no diretório `backend`, execute a suíte automatizada:

   ```powershell
   .\mvnw.cmd test
   ```

2. Verifique o resultado esperado:

   ```text
   Tests run: 306, Failures: 0, Errors: 0, Skipped: 0
   BUILD SUCCESS
   ```

3. Com uma instância PostgreSQL descartável configurada pelas variáveis de ambiente do projeto, execute:

   ```powershell
   .\mvnw.cmd -Ppostgres-integration verify
   ```

4. Inicie a aplicação e autentique o `PLATFORM_ADMIN` em `POST /api/login`.

5. Crie uma empresa, dois departamentos, um cargo e funcionários usando os endpoints de `/api/v1/empresas`.

6. Promova um funcionário em:

   ```text
   POST /api/v1/empresas/{empresaId}/gerentes
   ```

   Use um corpo como:

   ```json
   {
     "funcionarioId": "FUNC-001",
     "principal": true
   }
   ```

   Verifique HTTP 201, perfil `MANAGER` e `principal: true`.

7. Autentique o gerente e consulte:

   ```text
   GET /api/v1/empresas/{empresaId}/departamentos/{departamentoId}/funcionarios
   ```

   Verifique HTTP 200 e ausência de senha, hash ou tokens na resposta.

8. Manipule o `empresaId`, o `departamentoId` e o `funcionarioId` para apontar para outro escopo. Verifique HTTP 403 para outra empresa e HTTP 404 para recursos fora do departamento.

9. Tente cadastrar ou atualizar um funcionário usando o token do gerente. Verifique HTTP 403 e confirme que nenhum registro foi criado ou alterado.

10. Transfira o gerente para outro departamento por `PUT /api/v1/empresas/{empresaId}/gerentes/{gerenteId}`. Verifique que o token anteriormente emitido não acessa mais o departamento antigo e acessa apenas o novo.

11. Desative um gerente principal pelo endpoint administrativo de usuário. Verifique que:

    - usuário e funcionário ficam inativos;
    - o token anterior recebe HTTP 403;
    - o vínculo em `department_managers` permanece;
    - a linha correspondente em `department_primary_managers` é removida;
    - a consulta administrativa retorna `principal: false`.

## Checklist

- [x] O código compila/executa
- [x] Os testes foram executados
- [x] Não foram adicionadas credenciais ou dados sensíveis
- [x] A documentação foi atualizada, se necessário
- [x] A task atende aos critérios de aceitação
