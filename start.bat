@echo off
title JobMatch - Intelligent Recruitment System
color 0A
echo.
echo  ╔═══════════════════════════════════════════════════════════════╗
echo  ║         JOBMATCH - Intelligent Job Recruitment System        ║
echo  ║                                                               ║
echo  ║   Team:  2500030259 - KONDAVETI GURUCHARAN                   ║
echo  ║          2500030370 - SHAIK MASTAN SAHEB                     ║
echo  ║          2500030215 - NALLURI RUSHMANTH                      ║
echo  ╚═══════════════════════════════════════════════════════════════╝
echo.

echo [Step 1/3] Checking Java Installation...
java -version >nul 2>&1
if %ERRORLEVEL% NEQ 0 (
    echo.
    echo  [ERROR] Java not found! Please install JDK 8 or higher and add it to PATH.
    echo  Download: https://www.oracle.com/java/technologies/downloads/
    echo.
    pause
    exit /b 1
)
echo  Java found OK.
echo.

echo [Step 2/3] Compiling JobMatch Source Files...
if not exist out (
    mkdir out
)
javac -cp src -d out src\models\*.java src\trees\*.java src\graphs\*.java src\sorting\*.java src\algorithms\*.java src\Main.java 2>&1
if %ERRORLEVEL% NEQ 0 (
    echo.
    echo  [ERROR] Compilation failed! Check the errors above.
    echo.
    pause
    exit /b 1
)
echo  Compilation successful!
echo.

echo [Step 3/3] Launching JobMatch System...
echo.
java -cp out Main
echo.
echo  JobMatch session ended. Goodbye!
pause
