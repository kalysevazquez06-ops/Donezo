@echo off
REM Compiles and runs Donezo on Windows. Double-click this file, or run it from Command Prompt
REM while inside the Donezo folder.

if not exist out mkdir out
javac -d out src\*.java
if errorlevel 1 (
    echo.
    echo Compile failed. Read the error above.
    pause
    exit /b 1
)

java -cp "out;lib\sqlite-jdbc-3.36.0.3.jar" DonezoApp
pause
