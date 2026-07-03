param(
    [int]$Port = 8090
)

$ErrorActionPreference = "Stop"

$root = Split-Path -Parent $PSScriptRoot
$gradle = Get-Command "gradle.bat" -ErrorAction SilentlyContinue

if (-not $gradle) {
    $gradle = Get-Command "gradle" -ErrorAction SilentlyContinue
}

if (-not $gradle) {
    throw "Gradle was not found in PATH. Install Gradle or run scripts\stack-up.ps1."
}

$env:SERVER_PORT = "$Port"

Set-Location $root
& $gradle.Source --no-daemon bootRun
