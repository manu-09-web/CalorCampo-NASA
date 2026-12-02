@echo off
rem Compila y ejecuta "Calor extremo y agua para el campo" (requiere JDK 11 o superior)
chcp 65001 > nul
cd /d "%~dp0"
if exist out rmdir /s /q out
mkdir out
dir /s /b src\*.java > out\fuentes.txt
javac -encoding UTF-8 -d out @out\fuentes.txt
if errorlevel 1 (
    echo Error al compilar.
    pause
    exit /b 1
)
java -Dstdout.encoding=UTF-8 -cp out calorcampo.Main datos\clima_chiapas_nasa_power.csv
pause
