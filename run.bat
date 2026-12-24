@echo off
setlocal
cd /d "%~dp0"
chcp 65001 >nul
if not exist out mkdir out
javac -encoding UTF-8 --release 17 -d out *.java
if errorlevel 1 (
    echo Please install JDK 17 or newer and check PATH.
    pause
    exit /b 1
)
java -Dfile.encoding=UTF-8 -cp out Main
if errorlevel 1 pause
