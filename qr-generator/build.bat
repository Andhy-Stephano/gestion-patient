@echo off
setlocal
cd /d "%~dp0"

REM =====================================================================
REM  Build du generateur de QR codes (programme autonome)
REM  Produit : dist\qr-generator.jar (classe principale mg.gestion.qr.Main)
REM =====================================================================

set "SRC=src\main\java"
set "RES=src\main\resources"
set "LIB=lib"
set "BUILD=build"
set "CLASSES=%BUILD%\classes"
set "DIST=dist"
set "JAR_NAME=qr-generator.jar"

if defined JAVA_HOME goto :jdk
set "JAVAC=javac"
set "JAR=jar"
goto :afterjdk

:jdk
set "JAVAC=%JAVA_HOME%\bin\javac.exe"
set "JAR=%JAVA_HOME%\bin\jar.exe"

:afterjdk
if exist "%BUILD%" rmdir /s /q "%BUILD%"
mkdir "%CLASSES%" 2>nul
if not exist "%DIST%" mkdir "%DIST%"

dir /s /b "%SRC%\*.java" > "%BUILD%\sources.txt"

echo Compilation du generateur QR...
"%JAVAC%" --release 17 -encoding UTF-8 -cp "%LIB%\*" -d "%CLASSES%" @"%BUILD%\sources.txt"
if errorlevel 1 (
    echo ERREUR: compilation echouee.
    exit /b 1
)

if exist "%RES%" (
    xcopy "%RES%\*" "%CLASSES%\" /E /I /Y >nul
)

if exist "%DIST%\%JAR_NAME%" del /f /q "%DIST%\%JAR_NAME%"
"%JAR%" --create --file "%DIST%\%JAR_NAME%" --main-class mg.gestion.qr.Main -C "%CLASSES%" .
if errorlevel 1 (
    echo ERREUR: creation du JAR echouee.
    exit /b 1
)

echo.
echo OK : %DIST%\%JAR_NAME%
echo Execution : run.bat  (tous)  ou  run.bat ^<id^>  (un patient)
endlocal
