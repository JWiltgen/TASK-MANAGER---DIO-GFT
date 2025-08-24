@echo off
REM Compile App.java with MySQL JDBC driver
set JAR=lib\mysql-connector-j-9.3.0.jar
set SRC=src\App.java
set BIN=bin

javac -cp ".;%JAR%" -d %BIN% %SRC%
if %ERRORLEVEL% neq 0 (
    echo Compilation failed.
    pause
    exit /b %ERRORLEVEL%
)

echo Running App...
java -cp ".;%JAR%;%BIN%" App
echo.
pause
