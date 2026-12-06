$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
if (Test-Path '.env.local.ps1') { . .\.env.local.ps1 }
if (-not $env:DB_PASSWORD) { throw '请设置 DB_USER 和 DB_PASSWORD，或创建本机 .env.local.ps1。' }
& .\gradlew.bat bootRun
