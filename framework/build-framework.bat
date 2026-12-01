@echo off
setlocal
cd /d "%~dp0"

REM =====================================================================
REM  Build du framework MVC (package mg.gestion.framework)
REM  Produit : dist\gestion-framework.jar
REM =====================================================================

REM Chemin de Tomcat 10.1 (a adapter si besoin)
set "TOMCAT_HOME=C:\Program Files\Apache Software Foundation\Tomcat 10.1"
set "SERVLET_API=%TOMCAT_HOME%\lib\servlet-api.jar"

set "SRC=src\main\java"
set "OUT=build\classes"
set "DIST=dist"
set "JAR_NAME=gestion-framework.jar"

if defined JAVA_HOME (
    set "JAVAC=%JAVA_HOME%\bin\javac.exe"
    set "JAR=%JAVA_HOME%\bin\jar.exe"
) else (
    set "JAVAC=javac"
    set "JAR=jar"
)

if not exist "%SERVLET_API%" (
    echo ERREUR: servlet-api.jar introuvable :
    echo   %SERVLET_API%
    echo Modifiez TOMCAT_HOME dans ce script.
    exit /b 1
)

if exist build rmdir /s /q build
mkdir "%OUT%" 2>nul
if not exist dist mkdir dist

dir /s /b "%SRC%\*.java" > build\sources.txt

echo Compilation du framework...
"%JAVAC%" --release 17 -parameters -encoding UTF-8 -cp "%SERVLET_API%" -d "%OUT%" @build\sources.txt
if errorlevel 1 (
    echo ERREUR: compilation du framework echouee.
    exit /b 1
)

if exist "%DIST%\%JAR_NAME%" del /f /q "%DIST%\%JAR_NAME%"
"%JAR%" -cf "%DIST%\%JAR_NAME%" -C "%OUT%" .
if errorlevel 1 (
    echo ERREUR: creation du JAR echouee.
    exit /b 1
)

echo.
echo OK : %DIST%\%JAR_NAME%
endlocal
