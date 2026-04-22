param(
    [string]$DbUrl = "jdbc:mysql://localhost:3306/property_db?useSSL=false&serverTimezone=Asia/Shanghai&characterEncoding=utf-8&allowPublicKeyRetrieval=true",
    [string]$DbUser = "root",
    [string]$DbPassword,
    [string]$JwtSecret = "property-management-jwt-secret-key-demo",
    [string]$SpringProfile = "dev"
)

$ErrorActionPreference = "Stop"

$baseDir = Split-Path -Parent $PSScriptRoot
$mavenBin = Join-Path $baseDir ".tools\apache-maven-3.9.9\apache-maven-3.9.9\bin"
$serverDir = Join-Path $baseDir "property-server"

if (-not (Test-Path $mavenBin)) {
    throw "Maven not found: $mavenBin"
}

$env:PATH = "$mavenBin;$env:PATH"
$env:DB_URL = $DbUrl
$env:DB_USERNAME = $DbUser
$env:JWT_SECRET = $JwtSecret
$env:SPRING_PROFILES_ACTIVE = $SpringProfile

if ($PSBoundParameters.ContainsKey('DbPassword')) {
    $env:DB_PASSWORD = $DbPassword
} elseif (-not $env:DB_PASSWORD) {
    Write-Host "DB_PASSWORD not provided. Using Spring config default or inherited environment value."
}

Write-Host "Starting backend on profile $SpringProfile ..."
Write-Host "Database URL: $DbUrl"
Write-Host "Database user: $DbUser"
Set-Location $serverDir
mvn spring-boot:run
