[CmdletBinding()]
param(
    [string]$EnvironmentFile = 'backend/.env',
    [string]$DatabaseHost,
    [int]$DatabasePort,
    [string]$DatabaseUser,
    [string]$PostgresBin,
    [string]$FixtureDatabaseName
)

. (Join-Path $PSScriptRoot 'BackupSupport.ps1')

$repositoryRoot = (Resolve-Path (Join-Path $PSScriptRoot '../..')).Path
$settings = Get-MvpDatabaseSettings -RepositoryRoot $repositoryRoot -EnvironmentFile $EnvironmentFile `
    -DatabaseHost $DatabaseHost -DatabasePort $DatabasePort -DatabaseName 'postgres' -DatabaseUser $DatabaseUser

if (-not $FixtureDatabaseName) {
    $FixtureDatabaseName = 'qsoft_backup_fixture_' + [DateTime]::UtcNow.ToString('yyyyMMddHHmmss')
}
if ($FixtureDatabaseName -notmatch '^[a-z][a-z0-9_]{0,62}$') {
    throw 'O nome do banco de fixture deve conter somente letras minúsculas, números e underscore.'
}

$createdb = Resolve-MvpPostgresTool -Name 'createdb' -PostgresBin $PostgresBin
$psql = Resolve-MvpPostgresTool -Name 'psql' -PostgresBin $PostgresBin
$connectionArguments = @('-h', $settings.Host, '-p', [string]$settings.Port, '-U', $settings.User)

Invoke-MvpPostgresTool -Tool $createdb -Password $settings.Password -Arguments @(
    $connectionArguments + @('--encoding=UTF8', '--template=template0', $FixtureDatabaseName)
)

try {
    $migrationDirectory = Join-Path $repositoryRoot 'backend/src/main/resources/db/migration'
    Get-ChildItem -LiteralPath $migrationDirectory -Filter 'V*__*.sql' |
        Sort-Object { [int]($_.BaseName -replace '^V([0-9]+).*$', '$1') } |
        ForEach-Object {
            Invoke-MvpPostgresTool -Tool $psql -Password $settings.Password -Arguments @(
                $connectionArguments + @('-X', '-v', 'ON_ERROR_STOP=1', '-d', $FixtureDatabaseName, '-f', $_.FullName)
            )
        }

    Invoke-MvpPostgresTool -Tool $psql -Password $settings.Password -Arguments @(
        $connectionArguments + @('-X', '-v', 'ON_ERROR_STOP=1', '-d', $FixtureDatabaseName,
            '-f', (Join-Path $PSScriptRoot 'backup-fixture.sql'))
    )
    Write-Output $FixtureDatabaseName
} catch {
    throw "A fixture isolada '$FixtureDatabaseName' não foi inicializada por completo. $($_.Exception.Message)"
}
