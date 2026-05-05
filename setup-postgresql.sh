#!/bin/bash

# PostgreSQL Configuration Setup Script
# This script sets up environment variables for PostgreSQL connection

echo "🐘 PostgreSQL Configuration Setup"
echo "=================================="
echo ""

# Default values (customize these)
PG_HOST="${PG_HOST:-localhost}"
PG_PORT="${PG_PORT:-5432}"
PG_DATABASE="${PG_DATABASE:-shift_roster}"
PG_USER="${PG_USER:-postgres}"
PG_PASSWORD="${PG_PASSWORD:-postgres}"

echo "Current Configuration:"
echo "  Host: $PG_HOST"
echo "  Port: $PG_PORT"
echo "  Database: $PG_DATABASE"
echo "  User: $PG_USER"
echo ""

# Export environment variables
export PG_HOST="$PG_HOST"
export PG_PORT="$PG_PORT"
export PG_DATABASE="$PG_DATABASE"
export PG_USER="$PG_USER"
export PG_PASSWORD="$PG_PASSWORD"

echo "✅ Environment variables set!"
echo ""
echo "Testing PostgreSQL connection..."

# Test connection
if command -v psql &> /dev/null; then
    PGPASSWORD="$PG_PASSWORD" psql -h "$PG_HOST" -p "$PG_PORT" -U "$PG_USER" -d postgres -c "SELECT version();" &> /dev/null
    if [ $? -eq 0 ]; then
        echo "✅ PostgreSQL connection successful!"
        
        # Check if database exists
        PGPASSWORD="$PG_PASSWORD" psql -h "$PG_HOST" -p "$PG_PORT" -U "$PG_USER" -d postgres -tc "SELECT 1 FROM pg_database WHERE datname = '$PG_DATABASE'" | grep -q 1
        if [ $? -eq 0 ]; then
            echo "✅ Database '$PG_DATABASE' exists"
        else
            echo "⚠️  Database '$PG_DATABASE' does not exist"
            echo "Creating database..."
            PGPASSWORD="$PG_PASSWORD" psql -h "$PG_HOST" -p "$PG_PORT" -U "$PG_USER" -d postgres -c "CREATE DATABASE $PG_DATABASE;"
            if [ $? -eq 0 ]; then
                echo "✅ Database created successfully!"
            else
                echo "❌ Failed to create database"
                exit 1
            fi
        fi
        
        # Initialize schema
        echo ""
        echo "Initializing database schema..."
        PGPASSWORD="$PG_PASSWORD" psql -h "$PG_HOST" -p "$PG_PORT" -U "$PG_USER" -d "$PG_DATABASE" -f src/database/schema-postgresql.sql
        if [ $? -eq 0 ]; then
            echo "✅ Schema initialized successfully!"
        else
            echo "❌ Failed to initialize schema"
            exit 1
        fi
    else
        echo "❌ PostgreSQL connection failed!"
        echo "Please check your credentials and ensure PostgreSQL is running."
        exit 1
    fi
else
    echo "⚠️  psql command not found. Skipping connection test."
    echo "Make sure PostgreSQL is installed and running."
fi

echo ""
echo "🎉 Setup complete!"
echo ""
echo "To use these settings, run:"
echo "  source setup-postgresql.sh"
echo ""
echo "Or add to your ~/.bashrc or ~/.zshrc:"
echo "  export PG_HOST=$PG_HOST"
echo "  export PG_PORT=$PG_PORT"
echo "  export PG_DATABASE=$PG_DATABASE"
echo "  export PG_USER=$PG_USER"
echo "  export PG_PASSWORD=$PG_PASSWORD"

# Made with Bob
