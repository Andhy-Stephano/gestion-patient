@echo off
setlocal
cd /d "%~dp0"

REM =====================================================================
REM  Build du framework MVC (package mg.gestion.framework)
REM  Produit : dist\gestion-framework.jar
REM =====================================================================

REM Le chemin peut etre passe en argument ou defini dans TOMCAT_HOME.
if not "%~1"=="" set "TOMCAT_HOME=%~1"
if not defined TOMCAT_HOME if defined CATALINA_HOME set "TOMCAT_HOME=%CATALINA_HOME%"
if not defined TOMCAT_HOME if exist "C:\Users\DELL\Documents\S_4\Mr_Naina\apache-tomcat-10.0.16\lib\servlet-api.jar" set "TOMCAT_HOME=C:\Users\DELL\Documents\S_4\Mr_Naina\apache-tomcat-10.0.16"
if not defined TOMCAT_HOME if exist "C:\Program Files\Apache Software Foundation\Tomcat 10.0.16\lib\servlet-api.jar" set "TOMCAT_HOME=C:\Program Files\Apache Software Foundation\Tomcat 10.0.16"
if not defined TOMCAT_HOME if exist "C:\Program Files\Apache Software Foundation\Tomcat 10.0\lib\servlet-api.jar" set "TOMCAT_HOME=C:\Program Files\Apache Software Foundation\Tomcat 10.0"
if not defined TOMCAT_HOME (
    echo ERREUR: chemin de Tomcat introuvable.
    echo Lancez le script avec le dossier Tomcat en argument :
    echo   build-framework.bat "C:\Users\DELL\Documents\S_4\Mr_Naina\apache-tomcat-10.0.16"
    exit /b 1
)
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
    echo Verifiez le chemin passe en argument ou la variable TOMCAT_HOME.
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

if not exist "..\patient-app\lib" mkdir "..\patient-app\lib"
copy /Y "%DIST%\%JAR_NAME%" "..\patient-app\lib\%JAR_NAME%" >nul
if errorlevel 1 (
    echo ERREUR: copie du JAR vers patient-app\lib echouee.
    exit /b 1
)

echo.
echo OK : %DIST%\%JAR_NAME%
echo Copie : ..\patient-app\lib\%JAR_NAME%
endlocal
