# StudyDesk build script (Windows PowerShell 5.1+ / PowerShell 7+)
# Usage: .\build.ps1
$ErrorActionPreference = 'Stop'

$root = $PSScriptRoot
$src = Join-Path $root 'src'
$bin = Join-Path $root 'bin'
$lib = Join-Path $root 'lib'

$jdkCandidates = @()
if ($env:JAVA_HOME) { $jdkCandidates += $env:JAVA_HOME }
$javacOnPath = Get-Command javac -ErrorAction SilentlyContinue
if ($javacOnPath) {
    $jdkCandidates += (Split-Path -Parent (Split-Path -Parent $javacOnPath.Source))
}

$jdk = $null
foreach ($candidate in $jdkCandidates) {
    if ($candidate -and (Test-Path (Join-Path $candidate 'bin\javac.exe'))) {
        $jdk = $candidate
        break
    }
}
if (-not $jdk) {
    throw 'No JDK found. Set JAVA_HOME to a JDK 17+ installation.'
}

$javac = Join-Path $jdk 'bin\javac.exe'
Write-Host "Using JDK: $jdk"
& $javac -version

$classpath = (Get-ChildItem $lib -Filter '*.jar' | ForEach-Object { $_.FullName }) -join ';'
$srcFiles = (Get-ChildItem $src -Recurse -Filter '*.java' | ForEach-Object { $_.FullName })

New-Item -ItemType Directory -Force -Path $bin | Out-Null
Remove-Item (Join-Path $bin '*') -Recurse -Force -ErrorAction SilentlyContinue

Write-Host "Compiling $($srcFiles.Count) source files..."
& $javac --release 17 -encoding UTF-8 -cp $classpath -d $bin $srcFiles
if ($LASTEXITCODE -ne 0) { throw 'Compilation failed.' }

Write-Host 'Build OK.'
