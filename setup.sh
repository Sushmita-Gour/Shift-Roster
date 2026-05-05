#!/bin/bash

# Shift Roster Web Application - Setup Script
# This script downloads required libraries and sets up the project

echo "╔════════════════════════════════════════════════════════╗"
echo "║   Shift Roster Management System - Setup Script       ║"
echo "╚════════════════════════════════════════════════════════╝"
echo ""

# Create directories
echo "📁 Creating directories..."
mkdir -p lib
mkdir -p bin

# Download PostgreSQL JDBC Driver
echo "⬇️  Downloading PostgreSQL JDBC Driver..."
curl -L -o lib/postgresql-42.7.1.jar \
  https://repo1.maven.org/maven2/org/postgresql/postgresql/42.7.1/postgresql-42.7.1.jar

if [ $? -eq 0 ]; then
    echo "✅ PostgreSQL JDBC Driver downloaded successfully"
else
    echo "❌ Failed to download PostgreSQL JDBC Driver"
    exit 1
fi

# Download JSON Library
echo "⬇️  Downloading JSON Library..."
curl -L -o lib/json-20231013.jar \
  https://repo1.maven.org/maven2/org/json/json/20231013/json-20231013.jar

if [ $? -eq 0 ]; then
    echo "✅ JSON Library downloaded successfully"
else
    echo "❌ Failed to download JSON Library"
    exit 1
fi

# Download SLF4J API
echo "⬇️  Downloading SLF4J API..."
curl -L -o lib/slf4j-api-2.0.9.jar \
  https://repo1.maven.org/maven2/org/slf4j/slf4j-api/2.0.9/slf4j-api-2.0.9.jar

if [ $? -eq 0 ]; then
    echo "✅ SLF4J API downloaded successfully"
else
    echo "❌ Failed to download SLF4J API"
    exit 1
fi

# Download SLF4J Simple Implementation
echo "⬇️  Downloading SLF4J Simple..."
curl -L -o lib/slf4j-simple-2.0.9.jar \
  https://repo1.maven.org/maven2/org/slf4j/slf4j-simple/2.0.9/slf4j-simple-2.0.9.jar

if [ $? -eq 0 ]; then
    echo "✅ SLF4J Simple downloaded successfully"
else
    echo "❌ Failed to download SLF4J Simple"
    exit 1
fi

# Compile the application
echo ""
echo "🔨 Compiling application..."
javac -cp "lib/*" -d bin src/Main.java src/database/*.java src/models/*.java src/server/*.java src/utils/*.java

if [ $? -eq 0 ]; then
    echo "✅ Application compiled successfully"
else
    echo "❌ Compilation failed"
    exit 1
fi

echo ""
echo "╔════════════════════════════════════════════════════════╗"
echo "║              Setup completed successfully!             ║"
echo "╚════════════════════════════════════════════════════════╝"
echo ""
echo "🚀 To start the application, run:"
echo "   ./run.sh"
echo ""
echo "   Or manually:"
echo "   java -cp \"bin:lib/*\" Main"
echo ""
echo "📱 Then open your browser to: http://localhost:8080"
echo ""

# Made with Bob
