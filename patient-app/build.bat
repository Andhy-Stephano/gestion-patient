@echo off
setlocal
cd /d "%~dp0"

REM =====================================================================
REM  Build + deploiement de l'application patient-app sur Tomcat 10.0
REM  Prerequis : Tomcat arrete (les fichiers deployes sont verrouilles).
REM  Resultat : %TOMCAT_HOME%\webapps\patient-app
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
    echo   build.bat "C:\Users\DELL\Documents\S_4\Mr_Naina\apache-tomcat-10.0.16"
    exit /b 1
)
set "APP_NAME=patient-app"

set "SERVLET_API=%TOMCAT_HOME%\lib\servlet-api.jar"
set "SRC=src\main\java"
set "RES=src\main\resources"
set "WEB=src\main\webapp"
set "LIB=lib"
set "BUILD=build"
set "CLASSES=%BUILD%\classes"
set "WEBAPPS=%TOMCAT_HOME%\webapps\%APP_NAME%"

if defined JAVA_HOME (
    set "JAVAC=%JAVA_HOME%\bin\javac.exe"
) else (
    set "JAVAC=javac"
)

if not exist "%SERVLET_API%" (
    echo ERREUR: servlet-api.jar introuvable :
    echo   %SERVLET_API%
    echo Verifiez le chemin passe en argument ou la variable TOMCAT_HOME.
    exit /b 1
)

if not exist "%TOMCAT_HOME%\webapps" (
    echo ERREUR: dossier webapps de Tomcat introuvable.
    exit /b 1
)

if exist "%BUILD%" rmdir /s /q "%BUILD%"
mkdir "%CLASSES%" 2>nul

dir /s /b "%SRC%\*.java" > "%BUILD%\sources.txt"

echo Compilation des sources...
"%JAVAC%" --release 17 -parameters -encoding UTF-8 ^
    -cp "%SERVLET_API%;%LIB%\*" -d "%CLASSES%" @"%BUILD%\sources.txt"
if errorlevel 1 (
    echo ERREUR: compilation echouee.
    exit /b 1
)

if exist "%RES%" (
    xcopy "%RES%\*" "%CLASSES%\" /E /I /Y >nul
)

echo Deploiement vers %WEBAPPS% ...
if exist "%WEBAPPS%" rmdir /s /q "%WEBAPPS%"
xcopy "%WEB%" "%WEBAPPS%\" /E /I /Y >nul
mkdir "%WEBAPPS%\WEB-INF\classes" 2>nul
xcopy "%CLASSES%\*" "%WEBAPPS%\WEB-INF\classes\" /E /I /Y >nul
if not exist "%WEBAPPS%\WEB-INF\lib" mkdir "%WEBAPPS%\WEB-INF\lib"
if exist "%LIB%\*.jar" xcopy "%LIB%\*.jar" "%WEBAPPS%\WEB-INF\lib\" /Y >nul

echo.
echo OK : application deployee.
echo Demarrez Tomcat puis ouvrez : http://localhost:8080/%APP_NAME%/login
endlocal
