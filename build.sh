#!/bin/bash
set -e

echo "🔨 Building Shift Roster Application for Render.com"
echo "===================================================="

# Create bin directory if it doesn't exist
mkdir -p bin

# Compile all Java files
echo "Compiling Java files..."
find src -name "*.java" -print | xargs javac -cp "lib/*:." -d bin

if [ $? -eq 0 ]; then
    echo "✅ Compilation successful!"
    echo "📦 Application ready for deployment"
else
    echo "❌ Compilation failed!"
    exit 1
fi

# Made with Bob
