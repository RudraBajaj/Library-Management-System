@echo off
echo Compiling Library API Server...
javac -cp ".;lib/mysql-connector-j-9.6.0.jar" LibraryAPIServer.java
if %errorlevel% neq 0 (
    echo Compilation failed.
    pause
    exit /b %errorlevel%
)
echo Starting Backend Server on port 8080...
java -cp ".;lib/mysql-connector-j-9.6.0.jar" LibraryAPIServer
pause
