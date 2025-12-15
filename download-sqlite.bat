@echo off
echo Downloading SQLite JDBC Driver...

if not exist "WEB-INF\lib" mkdir "WEB-INF\lib"

powershell -Command "Invoke-WebRequest -Uri 'https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.45.0.0/sqlite-jdbc-3.45.0.0.jar' -OutFile 'WEB-INF\lib\sqlite-jdbc-3.45.0.0.jar'"

if %ERRORLEVEL% EQU 0 (
    echo SQLite JDBC Driver downloaded successfully!
) else (
    echo Failed to download SQLite JDBC Driver.
    echo Please download manually from: https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.45.0.0/sqlite-jdbc-3.45.0.0.jar
    echo And place it in WEB-INF\lib\
)

pause
