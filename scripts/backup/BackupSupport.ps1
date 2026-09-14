Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'

function Read-MvpEnvironmentFile {
    param([Parameter(Mandatory)][string]$Path)

    if (-not (Test-Path -LiteralPath $Path -PathType Leaf)) {
        throw "Arquivo de ambiente não encontrado: $Path"
    }

    $values = @{}
    foreach ($line in Get-Content -LiteralPath $Path) {
        $trimmed = $line.Trim()
        if ($trimmed.Length -eq 0 -or $trimmed.StartsWith('#')) {
            continue
        }

        $separator = $trimmed.IndexOf('=')
        if ($separator -lt 1) {
            continue
        }

        $key = $trimmed.Substring(0, $separator).Trim()
        $value = $trimmed.Substring($separator + 1).Trim()
        $isDoubleQuoted = $value.Length -ge 2 -and $value[0] -eq '"' -and $value[$value.Length - 1] -eq '"'
        $isSingleQuoted = $value.Length -ge 2 -and $value[0] -eq "'" -and $value[$value.Length - 1] -eq "'"
        if ($isDoubleQuoted -or $isSingleQuoted) {
            $value = $value.Substring(1, $value.Length - 2)
        }
        $values[$key] = $value
    }
    return $values
}

function Get-MvpDatabaseSettings {
    param(
        [Parameter(Mandatory)][string]$RepositoryRoot,
        [string]$EnvironmentFile = 'backend/.env',
        [string]$DatabaseHost,
        [int]$DatabasePort,
        [string]$DatabaseName,
        [string]$DatabaseUser
    )

    $environmentPath = if ([IO.Path]::IsPathRooted($EnvironmentFile)) {
        $EnvironmentFile
    } else {
        Join-Path $RepositoryRoot $EnvironmentFile
    }
    $environment = Read-MvpEnvironmentFile -Path $environmentPath

    $resolvedHost = if ($DatabaseHost) { $DatabaseHost } elseif ($environment['DB_HOST']) { $environment['DB_HOST'] } else { '127.0.0.1' }
    $resolvedPort = if ($DatabasePort -gt 0) { $DatabasePort } elseif ($environment['DB_PORT']) { [int]$environment['DB_PORT'] } else { 5432 }
    $resolvedName = if ($DatabaseName) { $DatabaseName } else { $environment['DB_NAME'] }
    $resolvedUser = if ($DatabaseUser) { $DatabaseUser } else { $environment['DB_USERNAME'] }
    $password = $environment['DB_PASSWORD']

    if (-not $resolvedName -or -not $resolvedUser -or -not $password) {
        throw 'DB_NAME, DB_USERNAME e DB_PASSWORD devem estar definidos no ambiente.'
    }

    return [pscustomobject]@{
        Host = $resolvedHost
        Port = $resolvedPort
        Name = $resolvedName
        User = $resolvedUser
        Password = $password
    }
}

function Resolve-MvpPostgresTool {
    param(
        [Parameter(Mandatory)][string]$Name,
        [string]$PostgresBin
    )

    $executable = if ($IsWindows) { "$Name.exe" } else { $Name }
    $directories = @($PostgresBin, $env:POSTGRES_BIN, 'C:\Program Files\PostgreSQL\17\bin') |
        Where-Object { $_ }
    foreach ($directory in $directories) {
        $candidate = Join-Path $directory $executable
        if (Test-Path -LiteralPath $candidate -PathType Leaf) {
            return (Resolve-Path -LiteralPath $candidate).Path
        }
    }

    $command = Get-Command $executable -ErrorAction SilentlyContinue
    if ($command) {
        return $command.Source
    }
    throw "Ferramenta PostgreSQL não encontrada: $executable. Defina POSTGRES_BIN ou -PostgresBin."
}

function Invoke-MvpPostgresTool {
    param(
        [Parameter(Mandatory)][string]$Tool,
        [Parameter(Mandatory)][string[]]$Arguments,
        [Parameter(Mandatory)][string]$Password,
        [switch]$CaptureOutput
    )

    $previousPassword = [Environment]::GetEnvironmentVariable('PGPASSWORD', 'Process')
    try {
        [Environment]::SetEnvironmentVariable('PGPASSWORD', $Password, 'Process')
        $output = & $Tool @Arguments 2>&1
        $exitCode = $LASTEXITCODE
        if ($exitCode -ne 0) {
            $toolName = [IO.Path]::GetFileNameWithoutExtension($Tool)
            throw "$toolName terminou com código $exitCode."
        }
        if ($CaptureOutput) {
            return (($output | ForEach-Object { $_.ToString() }) -join "`n").Trim()
        }
    } finally {
        [Environment]::SetEnvironmentVariable('PGPASSWORD', $previousPassword, 'Process')
    }
}

function Write-MvpJsonEvidence {
    param(
        [Parameter(Mandatory)]$Value,
        [Parameter(Mandatory)][string]$Path
    )

    $parent = Split-Path -Parent $Path
    New-Item -ItemType Directory -Force -Path $parent | Out-Null
    $temporaryPath = "$Path.partial"
    $Value | ConvertTo-Json -Depth 12 | Set-Content -LiteralPath $temporaryPath -Encoding utf8
    Move-Item -LiteralPath $temporaryPath -Destination $Path -Force
}

function Get-MvpDurationMilliseconds {
    param([Parameter(Mandatory)][Diagnostics.Stopwatch]$Stopwatch)
    return [Math]::Round($Stopwatch.Elapsed.TotalMilliseconds, 3)
}
