#!/bin/sh
set -e
mkdir -p out lib
find src/main/java -name "*.java" > out/sources.txt
javac -encoding UTF-8 -d out -cp "lib/*" @out/sources.txt
java -cp "out:lib/*" com.cyberguard.Main
