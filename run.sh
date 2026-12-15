#!/usr/bin/env sh
# Compile and start the game. Needs a Java JDK, version 8 or newer.
set -e
cd "$(dirname "$0")"
mkdir -p bin
javac -d bin $(find src -name '*.java')
java -cp bin Gui.ChessGame
