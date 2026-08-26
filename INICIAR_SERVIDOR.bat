@echo off
title Barbearia do Pedro - Backend API Server
echo ========================================================
echo  Iniciando Servidor Backend - Barbearia do Pedro
echo ========================================================
cd /d "%~dp0backend"
set DEBUG=true
set DATABASE_URL_OVERRIDE=sqlite+aiosqlite:///./barbearia_local.db
echo Servidor rodando na porta 8000 (0.0.0.0:8000)...
echo Pressione Ctrl+C para encerrar o servidor.
echo.
.\venv\Scripts\python.exe -m uvicorn app.main:app --host 0.0.0.0 --port 8000 --reload
pause
