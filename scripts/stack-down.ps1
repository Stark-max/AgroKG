param(
    [switch]$Volumes
)

$ErrorActionPreference = "Stop"

$root = Split-Path -Parent $PSScriptRoot
$composeArgs = @("compose", "down")

if ($Volumes) {
    $composeArgs += "--volumes"
}

Set-Location $root
& docker @composeArgs
