#!/bin/bash

# Create bin directory if it doesn't exist
mkdir -p bin

echo "Compiling Library Management System..."
# Compile all java files using classpath pointing to libraries in lib/
find src -name "*.java" | xargs javac -cp "lib/*" -d bin

if [ $? -eq 0 ]; then
    echo "Compilation successful. Compiled files placed in 'bin/'."
else
    echo "Compilation failed!"
    exit 1
fi
