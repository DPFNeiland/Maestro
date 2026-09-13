# Backup e restauração do MVP

## Escopo e política mínima

O PostgreSQL é o único armazenamento persistente criado pelo MVP atual. O backup inclui
todo o esquema e todos os registros do banco, inclusive empresas, usuários, hashes de
senha e refresh token, auditoria de autenticação, registros de uso e metadados do Gateway
de IA. A senha de conexão, arquivos `.env`, logs locais e artefatos reproduzíveis pelo
Git/build não fazem parte do dump.

Para demonstração e homologação, a política mínima é:

- backup diário às 02:00 no horário do ambiente e antes de demonstrações ou implantações;
- retenção de 7 cópias diárias e 4 cópias semanais;
- armazenamento fora do repositório, com acesso restrito e criptografia do volume;
- teste de restauração pelo menos uma vez por sprint e antes da demonstração final;
- cópia adicional dos dumps para um local diferente do volume do PostgreSQL.

O agendamento e a cópia externa pertencem à infraestrutura do ambiente. Os comandos
versionados abaixo são a unidade reproduzível usada pelo agendador.

## Pré-requisitos

- PowerShell 7;
- cliente PostgreSQL 17 com `pg_dump`, `pg_restore`, `psql` e `createdb`;
- arquivo `backend/.env` com `DB_NAME`, `DB_USERNAME`, `DB_PASSWORD` e `DB_PORT`;
- migrations do banco aplicadas na origem.

Se as ferramentas não estiverem no `PATH`, defina `POSTGRES_BIN` ou informe
`-PostgresBin`. A senha é transmitida aos processos somente por `PGPASSWORD` e removida
do processo ao final; ela não aparece nos argumentos, dumps, manifestos ou evidências.

## Gerar o backup

Na raiz do repositório:

```powershell
pwsh ./scripts/backup/New-MvpBackup.ps1 -RequireNonEmptySample
```

O resultado é um dump customizado do PostgreSQL e um manifesto JSON em
`artifacts/backups`. O manifesto registra identificador UTC, banco de origem, versão do
PostgreSQL, duração, tamanho, SHA-256 e a amostra de validação. Os artefatos são ignorados
pelo Git porque contêm dados pessoais e materiais derivados de credenciais. O diretório
padrão serve somente para o ensaio local. Em demonstração ou homologação, informe
`-OutputDirectory` apontando para um volume criptografado e com acesso restrito.

A consulta de validação é executada antes e depois do dump. Se as duas fotografias forem
diferentes, a origem foi alterada durante a captura: o dump é removido, a execução é
marcada como `FAILED` e deve ser repetida em uma janela estável.

O parâmetro `-RequireNonEmptySample` exige ao menos uma empresa, um usuário, um registro
de uso e um build. Sem ele, bancos legitimamente vazios ainda podem ser protegidos.

## Restaurar e validar em ambiente isolado

Use o caminho devolvido pelo backup:

```powershell
pwsh ./scripts/backup/Test-MvpRestore.ps1 `
  -BackupFile ./artifacts/backups/<backup>.dump `
  -RequireNonEmptySample
```

O script cria um banco novo com nome `qsoft_restore_<identificador-do-restore>`. Cada
execução recebe um nome diferente, permitindo testar o mesmo backup mais de uma vez. Ele
recusa o nome do banco de origem e nunca usa `--clean`, `--create` ou qualquer comando que
sobrescreva a origem. O banco restaurado é mantido para inspeção e deve ser removido
manualmente depois da aprovação da evidência.

Antes do restore, o SHA-256 é comparado com o manifesto. Depois, a consulta
`validation-snapshot.sql` compara origem e cópia quanto a:

- quantidade de empresas e usuários;
- quantidade de registros de uso e builds;
- indicadores derivados de requisições, tokens e builds bem-sucedidos;
- vínculos usuário–empresa–colaborador;
- vínculos do uso com empresa, colaborador, departamento, modelo e projeto;
- vínculo dos builds com seus projetos.

O relatório em `artifacts/backup-restore` registra tempo, resultado, banco isolado e
contagens. O processo somente grava `SUCCESS` depois do restore, da comparação e da
verificação dos relacionamentos.

## Teste reproduzível com uma origem descartável

Quando não houver uma homologação populada, crie uma origem isolada com as migrations e
uma amostra sintética:

```powershell
$fixture = pwsh ./scripts/backup/Initialize-MvpBackupFixture.ps1
$backup = pwsh ./scripts/backup/New-MvpBackup.ps1 `
  -DatabaseName $fixture -RequireNonEmptySample
pwsh ./scripts/backup/Test-MvpRestore.ps1 `
  -BackupFile $backup -RequireNonEmptySample
```

A amostra contém duas empresas, dois usuários, dois registros de uso e dois builds. Os
indicadores esperados são 5 requisições, 150 tokens de entrada, 60 tokens de saída e um
build bem-sucedido.

Essa fixture valida exclusivamente o procedimento de dump, restore e integridade dos
dados. Como as migrations são aplicadas diretamente pelo `psql`, ela não cria o histórico
interno do Flyway e não substitui o ensaio periódico sobre uma homologação inicializada
pela aplicação.

O último ensaio controlado e sanitizado fica versionado em
[`evidence/backup-restore-20260913.json`](evidence/backup-restore-20260913.json). Dumps e
relatórios operacionais completos permanecem fora do Git por poderem conter dados do
ambiente.

## Tratamento de falhas

Falhas de conexão, dump, checksum, criação do banco, restore ou validação encerram o
script com código diferente de zero. Um JSON com `status: FAILED`, etapa, duração e código
de erro é criado. Dumps parciais ou completos sem manifesto são removidos e nunca recebem
manifesto de sucesso. A evidência de restore informa separadamente se o banco isolado
chegou a ser criado.

Não copie o dump para a retenção definitiva quando o manifesto ou relatório indicar
falha. Preserve o JSON de erro para diagnóstico e execute novamente somente após corrigir
a causa.
