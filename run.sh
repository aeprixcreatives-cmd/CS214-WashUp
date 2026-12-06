#!/usr/bin/env bash
set -e
mkdir -p out
if [ "$1" = "test" ]; then
    javac -encoding UTF-8 -d out $(find src test -name '*.java')
    java -cp out ConsoleTests
else
    javac -encoding UTF-8 -d out $(find src -name '*.java')
    java -cp out Main
fi
