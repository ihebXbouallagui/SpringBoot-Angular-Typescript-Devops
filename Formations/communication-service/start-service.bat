@echo off
echo ========================================
echo Demarrage du Communication Service
echo Port: 8083
echo ========================================
cd /d "%~dp0"
java -jar target\communication-service-1.0.0-SNAPSHOT.jar
pause
