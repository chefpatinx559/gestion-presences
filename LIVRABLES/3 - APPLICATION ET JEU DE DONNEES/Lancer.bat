@echo off
REM Lance l application de gestion des presences (Java 21 requis)
cd /d "%~dp0"
java -jar gestion-presences.jar
if errorlevel 1 pause
