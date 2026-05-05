#!/bin/bash

# Shift Roster Web Application - Run Script

echo "╔════════════════════════════════════════════════════════╗"
echo "║     Shift Roster Management System - Starting...      ║"
echo "╚════════════════════════════════════════════════════════╝"
echo ""

# Load environment variables from .env file if it exists
if [ -f ".env" ]; then
    echo "📝 Loading PostgreSQL configuration from .env..."
    export $(cat .env | grep -v '^#' | xargs)
    echo "✅ PostgreSQL configured: $PG_DATABASE on $PG_HOST"
    echo ""
fi

# Check if compiled
if [ ! -d "bin" ] || [ ! -f "bin/Main.class" ]; then
    echo "⚠️  Application not compiled. Running setup..."
    ./setup.sh
    if [ $? -ne 0 ]; then
        echo "❌ Setup failed. Please run ./setup.sh manually"
        exit 1
    fi
fi

# Check if libraries exist
if [ ! -f "lib/postgresql-42.7.1.jar" ] || [ ! -f "lib/json-20231013.jar" ]; then
    echo "⚠️  Required libraries not found. Running setup..."
    ./setup.sh
    if [ $? -ne 0 ]; then
        echo "❌ Setup failed. Please run ./setup.sh manually"
        exit 1
    fi
fi

# Run the application
echo "🚀 Starting Shift Roster Management System..."
echo ""
java -cp "bin:lib/*" Main

# Made with Bob
