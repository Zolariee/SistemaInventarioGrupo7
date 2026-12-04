@echo off
cd /d "%~dp0"
java -jar "dist\SistemaInventarioGrupo7.jar" --demo
if errorlevel 1 pause
