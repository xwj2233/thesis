param(
    [ValidateSet("dev", "build", "preview")]
    [string]$Mode = "dev"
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

switch ($Mode) {
    "dev" { & (Join-Path $nodeDir "npm.cmd") run dev }
    "build" { & (Join-Path $nodeDir "npm.cmd") run build }
    "preview" { & (Join-Path $nodeDir "npm.cmd") run preview }
}
