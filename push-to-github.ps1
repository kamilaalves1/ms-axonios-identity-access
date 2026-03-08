# Execute no PowerShell (ou Git Bash: use os comandos abaixo sem "git" se já estiver no PATH)
# Repositório: https://github.com/kamilaalves1/ms-axonios-identity-access

$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot

git init
git add .
git commit -m "Initial commit: Identity & Access microservice"
git branch -M main
git remote add origin https://github.com/kamilaalves1/ms-axonios-identity-access.git
git push -u origin main

Write-Host "Concluído! Repositório: https://github.com/kamilaalves1/ms-axonios-identity-access" -ForegroundColor Green
