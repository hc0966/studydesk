# StudyDesk test runner (Windows PowerShell 5.1+ / PowerShell 7+)
# Usage: .\test.ps1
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
$junitJar = Join-Path $lib 'junit-platform-console-standalone-1.11.4.jar'

& (Join-Path $jdk 'bin\java.exe') -jar $junitJar `
    --class-path "$root\bin;$root\test-bin;$classpath" `
    --scan-class-path (Join-Path $root 'test-bin') `
    --details=tree `
    --disable-banner
