#!/usr/bin/env sh
# Compile and run the rules tests.
set -e
cd "$(dirname "$0")"
mkdir -p bin test-bin
javac -d bin $(find src -name '*.java')
javac -cp bin -d test-bin test/ChessTests.java
java -cp bin:test-bin ChessTests
