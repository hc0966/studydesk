# StudyDesk launcher (PowerShell 7+)
# Usage: .\run.ps1          - normal empty/local database
#        .\run.ps1 -Demo    - insert sample data on first run
param([switch]$Demo)

$ErrorActionPreference = 'Stop'
$root = $PSScriptRoot
$lib = Join-Path $root 'lib'

$jdkCandidates = @()
if ($env:JAVA_HOME) { $jdkCandidates += $env:JAVA_HOME }
$javacOnPath = Get-Command javac -ErrorAction SilentlyContinue
if ($javacOnPath) {
    $jdkCandidates += (Split-Path -Parent (Split-Path -Parent $javacOnPath.Source))
}

$jdk = $null
foreach ($candidate in $jdkCandidates) {
    if ($candidate -and (Test-Path (Join-Path $candidate 'bin\java.exe'))) {
        $jdk = $candidate
        break
    }
}
if (-not $jdk) { throw 'No JDK found. Set JAVA_HOME to a JDK 17+ installation.' }

& (Join-Path $root 'build.ps1')
if ($LASTEXITCODE -ne 0) { throw 'Build failed.' }

$classpath = (Get-ChildItem $lib -Filter '*.jar' | ForEach-Object { $_.FullName }) -join ';'
$appArgs = @()
if ($Demo) { $appArgs += '--demo' }

& (Join-Path $jdk 'bin\java.exe') -cp "$root\bin;$classpath" com.studydesk.App @appArgs
