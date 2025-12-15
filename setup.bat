@echo off
echo Setting up Simple Java Stock Management System...
echo.

REM Check if Java is installed
java -version >nul 2>&1
if %ERRORLEVEL% NEQ 0 (
    echo ERROR: Java is not installed or not in PATH
    echo Please install Java JDK and try again
    pause
    exit /b 1
)

echo Java is installed.

REM Check if Tomcat is available
set TOMCAT_HOME=
if exist "C:\apache-tomcat*" (
    for /d %%i in ("C:\apache-tomcat*") do set TOMCAT_HOME=%%i
)
if exist "C:\Program Files\Apache Software Foundation\Tomcat*" (
    for /d %%i in ("C:\Program Files\Apache Software Foundation\Tomcat*") do set TOMCAT_HOME=%%i
)

if "%TOMCAT_HOME%"=="" (
    echo.
    echo WARNING: Apache Tomcat not found in common locations.
    echo.
    echo To run this web application, you need Apache Tomcat.
    echo You can:
    echo 1. Download Tomcat from https://tomcat.apache.org/
    echo 2. Extract it to C:\ 
    echo 3. Run this setup again
    echo.
    echo Or manually:
    echo 1. Run build.bat to compile the project
    echo 2. Copy this folder to Tomcat's webapps directory
    echo 3. Start Tomcat and visit http://localhost:8080/Simple_java_06/stocks
    pause
    exit /b 1
)

echo Found Tomcat at: %TOMCAT_HOME%

REM Build the project
call build.bat

if %ERRORLEVEL% EQU 0 (
    echo.
    echo Copying application to Tomcat...
    if exist "%TOMCAT_HOME%\webapps\Simple_java_06" rmdir /s /q "%TOMCAT_HOME%\webapps\Simple_java_06"
    xcopy /e /i /y . "%TOMCAT_HOME%\webapps\Simple_java_06"
    
    echo.
    echo Starting Tomcat...
    start "" "%TOMCAT_HOME%\bin\startup.bat"
    
    echo.
    echo Waiting for Tomcat to start...
    timeout /t 10 /nobreak >nul
    
    echo Opening application in browser...
    start http://localhost:8080/Simple_java_06/stocks
    
    echo.
    echo Application should now be running!
    echo Visit: http://localhost:8080/Simple_java_06/stocks
    echo.
    echo To stop Tomcat, run: %TOMCAT_HOME%\bin\shutdown.bat
)

pause