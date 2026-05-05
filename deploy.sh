#!/bin/bash

echo "🚀 Deploying Shift Roster to IBM Cloud"
echo "========================================"
echo ""

# Check if we're in the right directory
if [ ! -f "manifest.yml" ]; then
    echo "❌ Error: manifest.yml not found!"
    echo "Please run this script from the ShiftRosterWeb directory"
    exit 1
fi

# Check if IBM Cloud CLI is installed
if ! command -v ibmcloud &> /dev/null; then
    echo "❌ Error: IBM Cloud CLI not installed!"
    echo "Install it with: brew install ibmcloud-cli"
    exit 1
fi

# Check if already logged in
echo "🔐 Checking IBM Cloud login status..."
if ! ibmcloud target &> /dev/null; then
    echo "Please login to IBM Cloud:"
    ibmcloud login
    if [ $? -ne 0 ]; then
        echo "❌ Login failed!"
        exit 1
    fi
fi

# Target Cloud Foundry
echo ""
echo "🎯 Targeting Cloud Foundry..."
ibmcloud target --cf
if [ $? -ne 0 ]; then
    echo "❌ Failed to target Cloud Foundry!"
    echo "You may need to create an org and space first."
    exit 1
fi

# Verify required files
echo ""
echo "📦 Verifying required files..."
MISSING_FILES=0

if [ ! -f "lib/db2jcc4.jar" ]; then
    echo "❌ Missing: lib/db2jcc4.jar"
    MISSING_FILES=1
fi

if [ ! -f "lib/json-20231013.jar" ]; then
    echo "❌ Missing: lib/json-20231013.jar"
    MISSING_FILES=1
fi

if [ ! -d "bin" ]; then
    echo "❌ Missing: bin/ directory (code not compiled)"
    MISSING_FILES=1
fi

if [ $MISSING_FILES -eq 1 ]; then
    echo ""
    echo "❌ Missing required files. Please ensure:"
    echo "   1. All JAR files are in lib/ directory"
    echo "   2. Code is compiled (run: javac -cp 'lib/*' -d bin src/**/*.java src/**/**/*.java)"
    exit 1
fi

echo "✅ All required files present"

# Deploy to IBM Cloud
echo ""
echo "☁️  Deploying to IBM Cloud..."
echo "This may take 3-5 minutes..."
echo ""

ibmcloud cf push shift-roster-app

if [ $? -ne 0 ]; then
    echo ""
    echo "❌ Deployment failed!"
    echo ""
    echo "Common issues:"
    echo "  1. Not enough memory quota (need 512MB)"
    echo "  2. DB2 credentials incorrect"
    echo "  3. Compilation errors"
    echo ""
    echo "View logs with: ibmcloud cf logs shift-roster-app --recent"
    exit 1
fi

# Show success message
echo ""
echo "✅ Deployment Complete!"
echo "======================="
echo ""

# Get app info
ibmcloud cf app shift-roster-app

echo ""
echo "🌐 Your application is now running at:"
APP_URL=$(ibmcloud cf apps | grep shift-roster-app | awk '{print $6}')
echo "   https://$APP_URL"
echo ""

echo "📊 Useful commands:"
echo "   View logs:    ibmcloud cf logs shift-roster-app --recent"
echo "   Restart app:  ibmcloud cf restart shift-roster-app"
echo "   Stop app:     ibmcloud cf stop shift-roster-app"
echo "   App status:   ibmcloud cf app shift-roster-app"
echo ""

echo "🎉 Done! Your Shift Roster app is live on IBM Cloud!"
echo ""
echo "Login with default credentials:"
echo "   Username: admin"
echo "   Password: admin123"
echo ""

# Made with Bob