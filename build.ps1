# StudyDesk build script (Windows PowerShell 5.1+ / PowerShell 7+)
# Usage: .\build.ps1
$ErrorActionPreference = 'Stop'

$root = $PSScriptRoot
$src = Join-Path $root 'src'
$test = Join-Path $root 'test'
$bin = Join-Path $root 'bin'
$testBin = Join-Path $root 'test-bin'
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
    throw 'No JDK found. Set JAVA_HOME to a JDK 17+ installation, or edit the path in build.ps1.'
}

$javac = Join-Path $jdk 'bin\javac.exe'
Write-Host "Using JDK: $jdk"
& $javac -version

$classpath = (Get-ChildItem $lib -Filter '*.jar' | ForEach-Object { $_.FullName }) -join ';'
$srcFiles = (Get-ChildItem $src -Recurse -Filter '*.java' | ForEach-Object { $_.FullName })
$testFiles = (Get-ChildItem $test -Recurse -Filter '*.java' | ForEach-Object { $_.FullName })

New-Item -ItemType Directory -Force -Path $bin, $testBin | Out-Null
Remove-Item (Join-Path $bin '*') -Recurse -Force -ErrorAction SilentlyContinue
Remove-Item (Join-Path $testBin '*') -Recurse -Force -ErrorAction SilentlyContinue

Write-Host "Compiling $($srcFiles.Count) main source files..."
& $javac --release 17 -encoding UTF-8 -cp $classpath -d $bin $srcFiles
if ($LASTEXITCODE -ne 0) { throw 'Main source compilation failed.' }

Write-Host "Compiling $($testFiles.Count) test source files..."
& $javac --release 17 -encoding UTF-8 -cp "$bin;$classpath" -d $testBin $testFiles
if ($LASTEXITCODE -ne 0) { throw 'Test source compilation failed.' }

Write-Host 'Build OK.'
