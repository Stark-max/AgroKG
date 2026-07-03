param(
    [switch]$Detached
)

$ErrorActionPreference = "Stop"

$root = Split-Path -Parent $PSScriptRoot
$composeArgs = @("compose", "up", "--build")

if ($Detached) {
    $composeArgs += "-d"
}

Set-Location $root
& docker @composeArgs
