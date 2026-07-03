$ErrorActionPreference = "Stop"

$root = Split-Path -Parent $PSScriptRoot
$out = Join-Path $root "out"
$sources = Get-ChildItem -Path (Join-Path $root "src/main/java") -Filter "*.java" -Recurse | ForEach-Object { $_.FullName }

if (-not (Test-Path $out)) {
    New-Item -ItemType Directory -Path $out | Out-Null
}

javac -encoding UTF-8 -d $out $sources
Write-Host "Compiled $($sources.Count) Java files into $out"
