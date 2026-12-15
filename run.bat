@echo off
rem Compile and start the game. Needs a Java JDK, version 8 or newer.
cd /d "%~dp0"
if not exist bin mkdir bin
dir /s /b src\*.java > sources.txt
javac -d bin @sources.txt
del sources.txt
java -cp bin Gui.ChessGame
