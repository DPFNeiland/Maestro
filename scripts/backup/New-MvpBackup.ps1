[CmdletBinding()]
param(
    [string]$EnvironmentFile = 'backend/.env',
    [string]$DatabaseHost,
    [int]$DatabasePort,
    [string]$DatabaseName,
    [string]$DatabaseUser,
    [string]$PostgresBin,
    [string]$OutputDirectory = 'artifacts/backups',
    [switch]$RequireNonEmptySample
)

. (Join-Path $PSScriptRoot 'BackupSupport.ps1')

$repositoryRoot = (Resolve-Path (Join-Path $PSScriptRoot '../..')).Path
$backupId = [DateTime]::UtcNow.ToString('yyyyMMddTHHmmssZ') + '-' + [Guid]::NewGuid().ToString('N').Substring(0, 8)
$startedAt = [DateTime]::UtcNow
$stopwatch = [Diagnostics.Stopwatch]::StartNew()
$step = 'configuration'
$resolvedOutputDirectory = if ([IO.Path]::IsPathRooted($OutputDirectory)) {
    $OutputDirectory
} else {
    Join-Path $repositoryRoot $OutputDirectory
}
New-Item -ItemType Directory -Force -Path $resolvedOutputDirectory | Out-Null
$failureEvidencePath = Join-Path $resolvedOutputDirectory "$backupId.backup-failed.json"
$partialDumpPath = $null
$dumpPath = $null
$manifestWritten = $false

try {
    $settings = Get-MvpDatabaseSettings -RepositoryRoot $repositoryRoot -EnvironmentFile $EnvironmentFile `
        -DatabaseHost $DatabaseHost -DatabasePort $DatabasePort -DatabaseName $DatabaseName -DatabaseUser $DatabaseUser
    $pgDump = Resolve-MvpPostgresTool -Name 'pg_dump' -PostgresBin $PostgresBin
    $psql = Resolve-MvpPostgresTool -Name 'psql' -PostgresBin $PostgresBin
    $safeDatabaseName = $settings.Name -replace '[^A-Za-z0-9_.-]', '_'
    $dumpName = "$backupId-$safeDatabaseName.dump"
    $dumpPath = Join-Path $resolvedOutputDirectory $dumpName
    $partialDumpPath = "$dumpPath.partial"
    $manifestPath = "$dumpPath.manifest.json"
    $connectionArguments = @('-h', $settings.Host, '-p', [string]$settings.Port, '-U', $settings.User)

    $step = 'validation-snapshot-before'
    $snapshotBefore = Invoke-MvpPostgresTool -Tool $psql -Password $settings.Password -CaptureOutput -Arguments @(
        $connectionArguments + @('-X', '-A', '-t', '-v', 'ON_ERROR_STOP=1', '-d', $settings.Name,
            '-f', (Join-Path $PSScriptRoot 'validation-snapshot.sql'))
    )
    $snapshotObject = $snapshotBefore | ConvertFrom-Json
    if ([long]$snapshotObject.relationships.totalViolations -ne 0) {
        throw 'A origem possui violações de relacionamento na amostra definida.'
    }
    $sampleIsIncomplete = [long]$snapshotObject.companies -eq 0 `
        -or [long]$snapshotObject.users -eq 0 `
        -or [long]$snapshotObject.usageRecords -eq 0 `
        -or [long]$snapshotObject.buildRecords -eq 0
    if ($RequireNonEmptySample -and $sampleIsIncomplete) {
        throw 'A origem não possui a amostra mínima de empresas, usuários, uso e indicadores.'
    }

    $step = 'database-backup'
    Invoke-MvpPostgresTool -Tool $pgDump -Password $settings.Password -Arguments @(
        $connectionArguments + @('--format=custom', '--no-owner', '--no-privileges', '--file', $partialDumpPath, $settings.Name)
    )
    Move-Item -LiteralPath $partialDumpPath -Destination $dumpPath
    $partialDumpPath = $null

    $step = 'validation-snapshot-after'
    $snapshotAfter = Invoke-MvpPostgresTool -Tool $psql -Password $settings.Password -CaptureOutput -Arguments @(
        $connectionArguments + @('-X', '-A', '-t', '-v', 'ON_ERROR_STOP=1', '-d', $settings.Name,
            '-f', (Join-Path $PSScriptRoot 'validation-snapshot.sql'))
    )
    if ($snapshotBefore -ne $snapshotAfter) {
        throw 'A origem mudou durante a captura. Execute o backup novamente em uma janela estável.'
    }

    $step = 'manifest'
    $checksum = (Get-FileHash -LiteralPath $dumpPath -Algorithm SHA256).Hash.ToLowerInvariant()
    $serverVersion = Invoke-MvpPostgresTool -Tool $psql -Password $settings.Password -CaptureOutput -Arguments @(
        $connectionArguments + @('-X', '-A', '-t', '-v', 'ON_ERROR_STOP=1', '-d', $settings.Name, '-c', 'SHOW server_version')
    )
    $stopwatch.Stop()
    $manifest = [ordered]@{
        kind = 'mvp-postgresql-backup'
        status = 'SUCCESS'
        backupId = $backupId
        startedAtUtc = $startedAt.ToString('o')
        completedAtUtc = [DateTime]::UtcNow.ToString('o')
        durationMs = Get-MvpDurationMilliseconds -Stopwatch $stopwatch
        sourceDatabase = $settings.Name
        postgresVersion = $serverVersion
        artifact = [ordered]@{
            fileName = $dumpName
            format = 'PostgreSQL custom'
            sizeBytes = (Get-Item -LiteralPath $dumpPath).Length
            sha256 = $checksum
        }
        sourceStableDuringCapture = $true
        validationSnapshotCanonical = $snapshotAfter
        validation = $snapshotObject
    }
    Write-MvpJsonEvidence -Value $manifest -Path $manifestPath
    $manifestWritten = $true
    Write-Output $dumpPath
} catch {
    $stopwatch.Stop()
    if ($partialDumpPath -and (Test-Path -LiteralPath $partialDumpPath)) {
        Remove-Item -LiteralPath $partialDumpPath -Force
    }
    if (-not $manifestWritten -and $dumpPath -and (Test-Path -LiteralPath $dumpPath)) {
        Remove-Item -LiteralPath $dumpPath -Force
    }
    $failure = [ordered]@{
        kind = 'mvp-postgresql-backup'
        status = 'FAILED'
        backupId = $backupId
        startedAtUtc = $startedAt.ToString('o')
        completedAtUtc = [DateTime]::UtcNow.ToString('o')
        durationMs = Get-MvpDurationMilliseconds -Stopwatch $stopwatch
        failedStep = $step
        errorCode = 'BACKUP_FAILED'
    }
    Write-MvpJsonEvidence -Value $failure -Path $failureEvidencePath
    Write-Error "Backup falhou na etapa '$step'. Evidência: $failureEvidencePath"
    exit 1
}
