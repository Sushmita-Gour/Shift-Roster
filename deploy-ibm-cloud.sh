#!/bin/bash

echo "🚀 Deploying Shift Roster to IBM Cloud with PostgreSQL"
echo "========================================================"

# Check if DATABASE_URL is set
if [ -z "$DATABASE_URL" ]; then
    echo ""
    echo "⚠️  WARNING: DATABASE_URL environment variable not set!"
    echo ""
    echo "You need a PostgreSQL database. Get one free from:"
    echo "  • ElephantSQL: https://www.elephantsql.com/ (20 MB free)"
    echo "  • Supabase: https://supabase.com/ (500 MB free)"
    echo ""
    echo "Then set the environment variable:"
    echo "  export DATABASE_URL='postgres://username:password@host:5432/database'"
    echo ""
    read -p "Do you want to continue anyway? (y/N) " -n 1 -r
    echo
    if [[ ! $REPLY =~ ^[Yy]$ ]]; then
        exit 1
    fi
fi

# Check if PostgreSQL JDBC driver exists
if [ ! -f "lib/postgresql-42.7.1.jar" ]; then
    echo ""
    echo "⚠️  PostgreSQL JDBC driver not found!"
    echo ""
    echo "Downloading PostgreSQL JDBC driver..."
    cd lib
    curl -O https://jdbc.postgresql.org/download/postgresql-42.7.1.jar
    if [ $? -ne 0 ]; then
        echo "❌ Failed to download JDBC driver"
        echo "Please download manually from: https://jdbc.postgresql.org/download/"
        exit 1
    fi
    cd ..
    echo "✅ JDBC driver downloaded"
fi

# Compile Java code
echo ""
echo "🔨 Compiling Java code..."
javac -cp "lib/*:." -d bin src/**/*.java src/**/**/*.java

if [ $? -ne 0 ]; then
    echo "❌ Compilation failed!"
    exit 1
fi
echo "✅ Compilation successful"

# Login to IBM Cloud
echo ""
echo "🔐 Logging in to IBM Cloud..."
ibmcloud login

if [ $? -ne 0 ]; then
    echo "❌ IBM Cloud login failed!"
    exit 1
fi

# Target Cloud Foundry
echo ""
echo "🎯 Targeting Cloud Foundry..."
ibmcloud target --cf

if [ $? -ne 0 ]; then
    echo "❌ Failed to target Cloud Foundry!"
    exit 1
fi

# Update manifest.yml with DATABASE_URL if set
if [ -n "$DATABASE_URL" ]; then
    echo ""
    echo "📝 Updating manifest.yml with DATABASE_URL..."
    # Create temporary manifest with DATABASE_URL
    sed "s|# DATABASE_URL:.*|DATABASE_URL: '$DATABASE_URL'|" manifest.yml > manifest-temp.yml
    mv manifest-temp.yml manifest.yml
fi

# Push to IBM Cloud
echo ""
echo "☁️  Pushing to IBM Cloud..."
ibmcloud cf push shift-roster-app

if [ $? -ne 0 ]; then
    echo "❌ Deployment failed!"
    exit 1
fi

# Set DATABASE_URL as environment variable if not in manifest
if [ -n "$DATABASE_URL" ]; then
    echo ""
    echo "🔧 Setting DATABASE_URL environment variable..."
    ibmcloud cf set-env shift-roster-app DATABASE_URL "$DATABASE_URL"
    
    echo ""
    echo "🔄 Restarting application..."
    ibmcloud cf restart shift-roster-app
fi

# Show application info
echo ""
echo "✅ Deployment Complete!"
echo "======================="
ibmcloud cf app shift-roster-app

echo ""
echo "🌐 Your application is now running at:"
ibmcloud cf apps | grep shift-roster-app | awk '{print "   https://"$6}'

echo ""
echo "📊 To view logs:"
echo "   ibmcloud cf logs shift-roster-app --recent"
echo ""
echo "🎉 Done! Your data will now persist across restarts!"

# Made with Bob
