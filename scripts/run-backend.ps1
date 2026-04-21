param(
    [string]$DbUrl = "jdbc:mysql://localhost:3306/property_db?useSSL=false&serverTimezone=Asia/Shanghai&characterEncoding=utf-8&allowPublicKeyRetrieval=true",
    [string]$DbUser = "root",
    [string]$DbPassword = "",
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
$env:DB_PASSWORD = $DbPassword
$env:JWT_SECRET = $JwtSecret
$env:SPRING_PROFILES_ACTIVE = $SpringProfile

Write-Host "Starting backend on profile $SpringProfile ..."
Set-Location $serverDir
mvn spring-boot:run
