@echo off
setlocal
cd /d "%~dp0"

REM Lance le generateur. config.properties est lu dans ce dossier.
REM Usage : run.bat          (tous les patients)
REM         run.bat 3        (patient id=3)

if defined JAVA_HOME goto :jdk
set "JAVA=java"
goto :run

:jdk
set "JAVA=%JAVA_HOME%\bin\java.exe"

:run
"%JAVA%" -cp "dist\qr-generator.jar;lib\*" mg.gestion.qr.Main %*
endlocal
