@echo off
echo Simple Stock Management System - Standalone Server

REM Compile the server
echo Compiling standalone server...
if not exist "WEB-INF\classes\server" mkdir "WEB-INF\classes\server"

javac -d "WEB-INF\classes" -cp "WEB-INF\classes;WEB-INF\lib\*" src\server\SimpleWebServer.java src\model\*.java

if %ERRORLEVEL% NEQ 0 (
    echo Compilation failed!
    pause
    exit /b 1
)

echo Compilation successful!
echo.
echo Starting server...
echo The application will be available at: http://localhost:8084
echo Database: inventory.db
echo Press Ctrl+C to stop the server
echo.

java -cp "WEB-INF\classes;WEB-INF\lib\*" server.SimpleWebServer

pause