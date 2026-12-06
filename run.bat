@echo off
setlocal
if not exist out mkdir out
dir /s /b src\*.java > sources.txt
if /i "%1"=="test" (
    dir /s /b test\*.java >> sources.txt
    javac -encoding UTF-8 -d out @sources.txt
    if errorlevel 1 (
        del sources.txt
        exit /b 1
    )
    del sources.txt
    java -cp out ConsoleTests
    exit /b %errorlevel%
)
javac -encoding UTF-8 -d out @sources.txt
if errorlevel 1 (
    del sources.txt
    exit /b 1
)
del sources.txt
java -cp out Main
