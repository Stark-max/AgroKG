param(
    [switch]$SkipTests
)

$ErrorActionPreference = "Stop"

$root = Split-Path -Parent $PSScriptRoot
$gradle = Get-Command "gradle.bat" -ErrorAction SilentlyContinue

if (-not $gradle) {
    $gradle = Get-Command "gradle" -ErrorAction SilentlyContinue
}

if (-not $gradle) {
    throw "Gradle was not found in PATH. Install Gradle or use Docker Compose."
}

$arguments = @("--no-daemon", "clean", "bootJar")

if ($SkipTests) {
    $arguments += "-x"
    $arguments += "test"
}

Set-Location $root
& $gradle.Source @arguments
