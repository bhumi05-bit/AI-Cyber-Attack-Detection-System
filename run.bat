@echo off
if exist out rmdir /s /q out
mkdir out
if not exist lib mkdir lib

dir /s /b "src\main\java\*.java" > out\sources.txt

javac -encoding UTF-8 -d out -cp "lib\*" @out\sources.txt
if errorlevel 1 (
    echo Build failed. Please verify JDK 17+ is installed and on PATH.
    pause
    exit /b 1
)

java -cp "out;lib\*" com.cyberguard.Main
pause
