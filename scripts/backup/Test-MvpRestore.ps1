[CmdletBinding()]
param(
    [Parameter(Mandatory)][string]$BackupFile,
    [string]$EnvironmentFile = 'backend/.env',
    [string]$DatabaseHost,
    [int]$DatabasePort,
    [string]$DatabaseUser,
    [string]$PostgresBin,
    [string]$RestoreDatabaseName,
    [string]$EvidenceDirectory = 'artifacts/backup-restore',
    [switch]$RequireNonEmptySample
)

. (Join-Path $PSScriptRoot 'BackupSupport.ps1')

$repositoryRoot = (Resolve-Path (Join-Path $PSScriptRoot '../..')).Path
$restoreId = [DateTime]::UtcNow.ToString('yyyyMMddTHHmmssZ') + '-' + [Guid]::NewGuid().ToString('N').Substring(0, 8)
$resolvedEvidenceDirectory = if ([IO.Path]::IsPathRooted($EvidenceDirectory)) {
    $EvidenceDirectory
} else {
    Join-Path $repositoryRoot $EvidenceDirectory
}
$evidencePath = Join-Path $resolvedEvidenceDirectory "$restoreId.restore.json"
$startedAt = [DateTime]::UtcNow
$stopwatch = [Diagnostics.Stopwatch]::StartNew()
$step = 'configuration'
$manifest = $null
$resolvedBackupFile = $null
$databaseCreated = $false

try {
    $resolvedBackupFile = (Resolve-Path -LiteralPath $BackupFile).Path
    $manifestPath = "$resolvedBackupFile.manifest.json"
    if (-not (Test-Path -LiteralPath $manifestPath -PathType Leaf)) {
        throw "Manifesto do backup não encontrado: $manifestPath"
    }
    $manifest = Get-Content -LiteralPath $manifestPath -Raw | ConvertFrom-Json
    if ($manifest.status -ne 'SUCCESS') {
        throw 'Somente backups marcados como SUCCESS podem ser restaurados.'
    }

    if (-not $RestoreDatabaseName) {
        $suffix = ($restoreId -replace '[^A-Za-z0-9]', '').ToLowerInvariant()
        $RestoreDatabaseName = ('qsoft_restore_' + $suffix)
        if ($RestoreDatabaseName.Length -gt 63) {
            $RestoreDatabaseName = $RestoreDatabaseName.Substring(0, 63)
        }
    }
    if ($RestoreDatabaseName -notmatch '^[a-z][a-z0-9_]{0,62}$') {
        throw 'O nome do banco restaurado deve conter somente letras minúsculas, números e underscore.'
    }
    if ($RestoreDatabaseName -eq $manifest.sourceDatabase -or $RestoreDatabaseName -in @('postgres', 'template0', 'template1')) {
        throw 'O banco de restauração deve ser isolado e diferente da origem e dos bancos administrativos.'
    }

    $settings = Get-MvpDatabaseSettings -RepositoryRoot $repositoryRoot -EnvironmentFile $EnvironmentFile `
        -DatabaseHost $DatabaseHost -DatabasePort $DatabasePort -DatabaseName 'postgres' -DatabaseUser $DatabaseUser
    $createdb = Resolve-MvpPostgresTool -Name 'createdb' -PostgresBin $PostgresBin
    $pgRestore = Resolve-MvpPostgresTool -Name 'pg_restore' -PostgresBin $PostgresBin
    $psql = Resolve-MvpPostgresTool -Name 'psql' -PostgresBin $PostgresBin
    $connectionArguments = @('-h', $settings.Host, '-p', [string]$settings.Port, '-U', $settings.User)

    $step = 'checksum'
    $actualChecksum = (Get-FileHash -LiteralPath $resolvedBackupFile -Algorithm SHA256).Hash.ToLowerInvariant()
    if ($actualChecksum -ne $manifest.artifact.sha256) {
        throw 'O checksum SHA-256 do backup não corresponde ao manifesto.'
    }

    $step = 'create-isolated-database'
    Invoke-MvpPostgresTool -Tool $createdb -Password $settings.Password -Arguments @(
        $connectionArguments + @('--encoding=UTF8', '--template=template0', $RestoreDatabaseName)
    )
    $databaseCreated = $true

    $step = 'restore'
    Invoke-MvpPostgresTool -Tool $pgRestore -Password $settings.Password -Arguments @(
        $connectionArguments + @('--exit-on-error', '--single-transaction', '--no-owner', '--no-privileges',
            '--dbname', $RestoreDatabaseName, $resolvedBackupFile)
    )

    $step = 'integrity-validation'
    $actualSnapshot = Invoke-MvpPostgresTool -Tool $psql -Password $settings.Password -CaptureOutput -Arguments @(
        $connectionArguments + @('-X', '-A', '-t', '-v', 'ON_ERROR_STOP=1', '-d', $RestoreDatabaseName,
            '-f', (Join-Path $PSScriptRoot 'validation-snapshot.sql'))
    )
    $actualObject = $actualSnapshot | ConvertFrom-Json
    if ($actualSnapshot -ne $manifest.validationSnapshotCanonical) {
        throw 'As contagens ou indicadores restaurados divergem da origem.'
    }
    if ([long]$actualObject.relationships.totalViolations -ne 0) {
        throw 'A restauração contém relacionamentos inválidos.'
    }
    $sampleIsIncomplete = [long]$actualObject.companies -eq 0 `
        -or [long]$actualObject.users -eq 0 `
        -or [long]$actualObject.usageRecords -eq 0 `
        -or [long]$actualObject.buildRecords -eq 0
    if ($RequireNonEmptySample -and $sampleIsIncomplete) {
        throw 'A restauração não possui a amostra mínima definida.'
    }

    $stopwatch.Stop()
    $evidence = [ordered]@{
        kind = 'mvp-postgresql-restore-test'
        status = 'SUCCESS'
        restoreId = $restoreId
        backupId = $manifest.backupId
        backupSha256 = $actualChecksum
        startedAtUtc = $startedAt.ToString('o')
        completedAtUtc = [DateTime]::UtcNow.ToString('o')
        durationMs = Get-MvpDurationMilliseconds -Stopwatch $stopwatch
        sourceDatabase = $manifest.sourceDatabase
        restoredDatabase = $RestoreDatabaseName
        isolatedRestore = $databaseCreated -and $RestoreDatabaseName -ne $manifest.sourceDatabase
        validation = $actualObject
    }
    Write-MvpJsonEvidence -Value $evidence -Path $evidencePath
    Write-Output $evidencePath
} catch {
    $stopwatch.Stop()
    $backupId = if ($manifest) { $manifest.backupId } else { $null }
    $sourceDatabase = if ($manifest) { $manifest.sourceDatabase } else { $null }
    $failure = [ordered]@{
        kind = 'mvp-postgresql-restore-test'
        status = 'FAILED'
        restoreId = $restoreId
        backupId = $backupId
        startedAtUtc = $startedAt.ToString('o')
        completedAtUtc = [DateTime]::UtcNow.ToString('o')
        durationMs = Get-MvpDurationMilliseconds -Stopwatch $stopwatch
        sourceDatabase = $sourceDatabase
        restoredDatabase = $RestoreDatabaseName
        isolatedRestore = $databaseCreated -and $sourceDatabase -and $RestoreDatabaseName -ne $sourceDatabase
        databaseCreated = $databaseCreated
        failedStep = $step
        errorCode = 'RESTORE_FAILED'
    }
    Write-MvpJsonEvidence -Value $failure -Path $evidencePath
    Write-Error "Restauração falhou na etapa '$step'. Evidência: $evidencePath"
    exit 1
}
