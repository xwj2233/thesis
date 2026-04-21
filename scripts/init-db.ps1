param(
    [string]$MysqlPath = "C:\Program Files\MySQL\MySQL Server 8.4\bin\mysql.exe",
    [string]$DbUser = "root",
    [string]$DbPassword,
    [string]$DbName = "property_db"
)

$ErrorActionPreference = "Stop"

if (-not (Test-Path $MysqlPath)) {
    throw "mysql executable not found: $MysqlPath"
}

$baseDir = Split-Path -Parent $PSScriptRoot
$schemaFile = Join-Path $baseDir "sql\property_db.sql"
$seedFile = Join-Path $baseDir "sql\project_demo_seed.sql"

if (-not (Test-Path $schemaFile)) {
    throw "schema file not found: $schemaFile"
}

if (-not (Test-Path $seedFile)) {
    throw "seed file not found: $seedFile"
}

$passwordArg = if ([string]::IsNullOrWhiteSpace($DbPassword)) { "" } else { "-p$DbPassword" }
$schemaPath = ((Resolve-Path $schemaFile).Path -replace '\\', '/')
$seedPath = ((Resolve-Path $seedFile).Path -replace '\\', '/')

Write-Host "Initializing database $DbName ..."
& $MysqlPath -u $DbUser $passwordArg --default-character-set=utf8mb4 -e "CREATE DATABASE IF NOT EXISTS $DbName DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
& $MysqlPath -u $DbUser $passwordArg --default-character-set=utf8mb4 -e "source $schemaPath"
& $MysqlPath -u $DbUser $passwordArg --default-character-set=utf8mb4 -e "source $seedPath"
Write-Host "Database initialized successfully."
