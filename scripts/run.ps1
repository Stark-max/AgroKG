$ErrorActionPreference = "Stop"

$root = Split-Path -Parent $PSScriptRoot
$port = if ($args.Count -gt 0) { $args[0] } else { "8090" }

& (Join-Path $PSScriptRoot "build.ps1")
Set-Location $root
java -cp (Join-Path $root "out") kg.agro.App $port
