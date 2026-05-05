#!/bin/bash

echo "🚀 Deploying Shift Roster to IBM Cloud with DB2"
echo "================================================"

# Check if IBM Cloud CLI is installed
if ! command -v ibmcloud &> /dev/null; then
    echo "❌ IBM Cloud CLI not found!"
    echo ""
    echo "Please install it first:"
    echo "  brew install ibmcloud-cli"
    echo ""
    echo "Or download from: https://cloud.ibm.com/docs/cli"
    exit 1
fi

# Check if DB2 JDBC driver exists
if [ ! -f "lib/db2jcc4.jar" ]; then
    echo ""
    echo "⚠️  DB2 JDBC driver not found!"
    echo ""
    echo "Downloading DB2 JDBC driver..."
    cd lib
    curl -L -o db2jcc4.jar "https://repo1.maven.org/maven2/com/ibm/db2/jcc/11.5.9.0/jcc-11.5.9.0.jar"
    if [ $? -ne 0 ]; then
        echo "❌ Failed to download JDBC driver"
        echo "Please download manually from: https://repo1.maven.org/maven2/com/ibm/db2/jcc/"
        exit 1
    fi
    cd ..
    echo "✅ JDBC driver downloaded"
fi

# Compile Java code
echo ""
echo "🔨 Compiling Java code..."
find src -name "*.java" -print | xargs javac -cp "lib/*:." -d bin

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
    echo ""
    echo "You may need to create an organization and space:"
    echo "  ibmcloud cf create-org my-org"
    echo "  ibmcloud cf create-space dev -o my-org"
    echo "  ibmcloud target -o my-org -s dev"
    exit 1
fi

# Push to IBM Cloud
echo ""
echo "☁️  Pushing to IBM Cloud..."
ibmcloud cf push shift-roster-app

if [ $? -ne 0 ]; then
    echo "❌ Deployment failed!"
    echo ""
    echo "Check the logs for details:"
    echo "  ibmcloud cf logs shift-roster-app --recent"
    exit 1
fi

# Show application info
echo ""
echo "✅ Deployment Complete!"
echo "======================="
ibmcloud cf app shift-roster-app

echo ""
echo "🌐 Your application is now running!"
echo ""
echo "📊 View logs:"
echo "   ibmcloud cf logs shift-roster-app --recent"
echo ""
echo "🔄 Restart app:"
echo "   ibmcloud cf restart shift-roster-app"
echo ""
echo "🎉 Done! Your app is connected to DB2 on Cloud!"

# Made with Bob