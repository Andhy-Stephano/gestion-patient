@echo off
setlocal
cd /d "%~dp0"

REM Consommateur RabbitMQ (Sprint 3) : attend les nouveaux patients et genere leur QR.
REM Prerequis : RabbitMQ demarre (Docker), MySQL demarre.

if defined JAVA_HOME goto :jdk
set "JAVA=java"
goto :run

:jdk
set "JAVA=%JAVA_HOME%\bin\java.exe"

:run
"%JAVA%" -cp "dist\qr-generator.jar;lib\*" mg.gestion.qr.QrConsumer %*
endlocal
