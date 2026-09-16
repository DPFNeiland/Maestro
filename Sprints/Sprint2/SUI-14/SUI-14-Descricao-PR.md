## Task do Jira

[SUI-14](https://icarodias1978-1786100621291.atlassian.net/browse/SUI-14)

## O que foi implementado?

Foram implementados testes automatizados de integração para o cadastro de usuário e sua autorização por perfil, cobrindo os quatro cenários de BDD exigidos pela US2:

- cadastro válido, com retorno HTTP 201 e persistência dos vínculos de empresa, departamento, cargo e perfil;
- tentativa de cadastro com e-mail duplicado, com retorno HTTP 409 e sem criação de registro adicional;
- tentativa de cadastro sem perfil selecionado, com retorno HTTP 400 e sem persistência;
- tentativa de cadastro por usuário com perfil `TENANT_USER`, sem permissão administrativa, com retorno HTTP 403 e banco de dados inalterado.

Os testes utilizam autenticação JWT, endpoint e serviços reais da aplicação, migrations Flyway e banco H2 descartável. Também verificam normalização de e-mail sem diferenciação entre letras maiúsculas e minúsculas, rollback transacional e armazenamento da senha como hash BCrypt.

Nenhum arquivo de produção ou dependência do projeto foi alterado.

## Como testar?

1. Acesse a pasta `backend` e configure o JDK 25 no PowerShell:

   ```powershell
   cd backend
   $env:JAVA_HOME = 'C:\Program Files\Java\jdk-25.0.2'
   ```

2. Execute somente os quatro cenários automatizados da SUI-14:

   ```powershell
   .\mvnw.cmd -Dtest=CadastroUsuarioRbacBddTests test
   ```

3. Verifique o resultado esperado:

   ```text
   Tests run: 4, Failures: 0, Errors: 0, Skipped: 0
   BUILD SUCCESS
   ```

4. Execute a suíte completa do backend para verificar regressões:

   ```powershell
   .\mvnw.cmd test
   ```

5. Verifique o resultado obtido na validação da branch:

   ```text
   Tests run: 313, Failures: 0, Errors: 0, Skipped: 0
   BUILD SUCCESS
   ```

## Checklist

- [x] O código compila/executa
- [x] Os testes foram executados
- [x] Não foram adicionadas credenciais ou dados sensíveis
- [x] A documentação foi atualizada, se necessário
- [x] A task atende aos critérios de aceitação
