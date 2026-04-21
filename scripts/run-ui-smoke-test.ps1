param(
    [string]$BaseUrl = "http://127.0.0.1:8011",
    [switch]$Headed
)

$ErrorActionPreference = "Stop"

$baseDir = Split-Path -Parent $PSScriptRoot
$nodeDir = Join-Path $baseDir ".tools\node-v22.20.0-win-x64\node-v22.20.0-win-x64"
$uiDir = Join-Path $baseDir "property-ui"

if (-not (Test-Path $nodeDir)) {
    throw "Node.js not found: $nodeDir"
}

$env:PATH = "$nodeDir;$env:PATH"
Set-Location $uiDir

$args = @("run", "test:ui:smoke", "--", "--base-url=$BaseUrl")
if ($Headed) {
    $args += "--headed"
}

& (Join-Path $nodeDir "npm.cmd") @args
