@echo off
echo Compiling Java Stock Management System...

REM Create classes directory structure
if not exist "WEB-INF\classes\model" mkdir "WEB-INF\classes\model"
if not exist "WEB-INF\classes\servlet" mkdir "WEB-INF\classes\servlet"

REM Download servlet-api.jar if not present
if not exist "WEB-INF\lib\servlet-api.jar" (
    echo Downloading servlet-api.jar...
    powershell -Command "Invoke-WebRequest -Uri 'https://repo1.maven.org/maven2/javax/servlet/javax.servlet-api/4.0.1/javax.servlet-api-4.0.1.jar' -OutFile 'WEB-INF\lib\servlet-api.jar'"
)

REM Compile Java files
echo Compiling model classes...
javac -cp "WEB-INF\lib\servlet-api.jar" -d "WEB-INF\classes" src\model\*.java

echo Compiling servlet classes...
javac -cp "WEB-INF\lib\servlet-api.jar;WEB-INF\classes" -d "WEB-INF\classes" src\servlet\*.java

if %ERRORLEVEL% EQU 0 (
    echo Compilation successful!
    echo.
    echo To run this application:
    echo 1. Install Apache Tomcat
    echo 2. Copy this entire folder to Tomcat's webapps directory
    echo 3. Start Tomcat
    echo 4. Visit http://localhost:8080/Simple_java_06/stocks
) else (
    echo Compilation failed!
)

pause