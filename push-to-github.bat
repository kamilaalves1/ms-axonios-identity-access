@echo off
cd /d "%~dp0"

git init
git add .
git commit -m "Initial commit: Identity & Access microservice"
git branch -M main
git remote add origin https://github.com/kamilaalves1/ms-axonios-identity-access.git
git push -u origin main

echo.
echo Concluido! Repositorio: https://github.com/kamilaalves1/ms-axonios-identity-access
pause
