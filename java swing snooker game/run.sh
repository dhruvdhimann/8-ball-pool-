#!/bin/bash
set -e

# Find Java compiler and runtime
if command -v /opt/homebrew/opt/openjdk/bin/javac >/dev/null 2>&1; then
    JAVAC="/opt/homebrew/opt/openjdk/bin/javac"
    JAVA="/opt/homebrew/opt/openjdk/bin/java"
elif command -v /Library/Java/JavaVirtualMachines/temurin-25.jdk/Contents/Home/bin/javac >/dev/null 2>&1; then
    JAVAC="/Library/Java/JavaVirtualMachines/temurin-25.jdk/Contents/Home/bin/javac"
    JAVA="/Library/Java/JavaVirtualMachines/temurin-25.jdk/Contents/Home/bin/java"
else
    JAVAC="javac"
    JAVA="java"
fi

echo "Compiling 8 Ball Pool..."
mkdir -p bin
$JAVAC -d bin $(find src -name "*.java")

echo "Starting 8 Ball Pool Game..."
$JAVA -cp bin pool.Main
