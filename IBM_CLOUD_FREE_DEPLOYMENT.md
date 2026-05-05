# 🚀 Deploy Shift Roster to IBM Cloud - FREE TIER GUIDE

## 📋 Overview

This guide shows you how to deploy your Shift Roster application to IBM Cloud using **100% FREE** resources:

- ✅ **IBM Cloud Lite Account** (Free forever)
- ✅ **Cloud Foundry** (256MB free)
- ✅ **DB2 on Cloud Lite** (200MB free database)
- ✅ **No credit card required**

---

## 🎯 Step 1: Create IBM Cloud Account (5 minutes)

### 1.1 Sign Up

1. Go to: **https://cloud.ibm.com/registration**
2. Enter your email address
3. Verify your email
4. Complete registration (no credit card needed!)

### 1.2 Login

```bash
# Open browser
https://cloud.ibm.com/login
```

---

## 💾 Step 2: Create FREE DB2 Database (10 minutes)

### 2.1 Create DB2 Instance

1. **Login to IBM Cloud**: https://cloud.ibm.com
2. Click **"Catalog"** (top menu)
3. Search for **"Db2"**
4. Select **"Db2"** (not "Db2 Warehouse")
5. Select **"Lite"** plan (FREE - 200MB)
6. **Service name**: `shift-roster-db2`
7. **Region**: Select closest to you:
   - Dallas (us-south)
   - London (eu-gb)
   - Tokyo (jp-tok)
8. Click **"Create"** (takes 2-3 minutes)

### 2.2 Get Database Credentials

1. Go to your DB2 instance dashboard
2. Click **"Service credentials"** (left menu)
3. Click **"New credential"** → **"Add"**
4. Click **"View credentials"** (expand the credential)
5. You'll see something like:

```json
{
  "hostname": "dashdb-txn-sbox-yp-lon02-01.services.eu-gb.bluemix.net",
  "port": 50000,
  "username": "abc12345",
  "password": "xyz789password",
  "db": "BLUDB",
  "ssljdbcurl": "jdbc:db2://hostname:50001/BLUDB:sslConnection=true;"
}
```

### 2.3 Save Credentials

**IMPORTANT**: Copy and save these values:

```bash
# Save to a temporary file on your Mac
cat > ~/db2-credentials.txt << 'EOF'
HOSTNAME=your-hostname-here
PORT=50000
DATABASE=BLUDB
USERNAME=your-username-here
PASSWORD=your-password-here
JDBC_URL=jdbc:db2://hostname:50000/BLUDB:sslConnection=true;
EOF
```

---

## 🔧 Step 3: Prepare Your Application (15 minutes)

### 3.1 Install IBM Cloud CLI

**On macOS:**

```bash
# Install using Homebrew
brew install ibmcloud-cli

# Verify installation
ibmcloud --version
```

**Alternative (without Homebrew):**

```bash
# Download and install
curl -fsSL https://clis.cloud.ibm.com/install/osx | sh
```

### 3.2 Login to IBM Cloud

```bash
# Login
ibmcloud login

# If you have SSO or federated ID:
ibmcloud login --sso

# Select your region when prompted (same as DB2 region)
```

### 3.3 Target Cloud Foundry

```bash
# Target Cloud Foundry
ibmcloud target --cf

# If you don't have an org/space, create one:
ibmcloud cf create-org my-org
ibmcloud cf create-space dev -o my-org
ibmcloud target -o my-org -s dev
```

### 3.4 Download DB2 JDBC Driver

```bash
cd /Users/sushmitagour/Desktop/workspace/ShiftRosterWeb/lib

# Download DB2 JDBC driver (free from IBM)
curl -L -o db2jcc4.jar "https://repo1.maven.org/maven2/com/ibm/db2/jcc/11.5.8.0/jcc-11.5.8.0.jar"

# Verify download
ls -lh db2jcc4.jar
```

### 3.5 Update Database Configuration

We need to modify your application to support DB2. Let me create the updated files:

**Create new file: `src/database/DB2Config.java`**

```java
package database;

public class DB2Config {
    
    // DB2 configuration from environment variables
    private static final String DB2_HOSTNAME = System.getenv("DB2_HOSTNAME");
    private static final String DB2_PORT = System.getenv("DB2_PORT") != null ? 
        System.getenv("DB2_PORT") : "50000";
    private static final String DB2_DATABASE = System.getenv("DB2_DATABASE");
    private static final String DB2_USERNAME = System.getenv("DB2_USERNAME");
    private static final String DB2_PASSWORD = System.getenv("DB2_PASSWORD");
    
    public static boolean isDB2Configured() {
        return DB2_HOSTNAME != null && DB2_DATABASE != null && 
               DB2_USERNAME != null && DB2_PASSWORD != null;
    }
    
    public static String getJdbcUrl() {
        if (!isDB2Configured()) {
            throw new RuntimeException("DB2 configuration not found");
        }
        return String.format(
            "jdbc:db2://%s:%s/%s:sslConnection=true;",
            DB2_HOSTNAME, DB2_PORT, DB2_DATABASE
        );
    }
    
    public static String getUsername() {
        return DB2_USERNAME;
    }
    
    public static String getPassword() {
        return DB2_PASSWORD;
    }
    
    public static String getDriverClass() {
        return "com.ibm.db2.jcc.DB2Driver";
    }
}
```

### 3.6 Update manifest.yml

```bash
cd /Users/sushmitagour/Desktop/workspace/ShiftRosterWeb

# Edit manifest.yml
nano manifest.yml
```

**Replace content with:**

```yaml
---
applications:
- name: shift-roster-app
  memory: 256M
  instances: 1
  buildpack: java_buildpack
  path: .
  command: java -cp "lib/*:bin" Main
  env:
    JBP_CONFIG_OPEN_JDK_JRE: '{ jre: { version: 11.+ } }'
    # DB2 Configuration - REPLACE WITH YOUR CREDENTIALS
    DB2_HOSTNAME: 'your-hostname.bluemix.net'
    DB2_PORT: '50000'
    DB2_DATABASE: 'BLUDB'
    DB2_USERNAME: 'your-username'
    DB2_PASSWORD: 'your-password'
  routes:
  - route: shift-roster-app.mybluemix.net
```

**IMPORTANT**: Replace the DB2 values with your actual credentials from Step 2.2!

**Save**: Press `Ctrl+X`, then `Y`, then `Enter`

---

## 🚀 Step 4: Deploy to IBM Cloud (10 minutes)

### 4.1 Compile Application

```bash
cd /Users/sushmitagour/Desktop/workspace/ShiftRosterWeb

# Compile all Java files
find src -name "*.java" -print | xargs javac -cp "lib/*:." -d bin

# Verify compilation
ls -la bin/
```

### 4.2 Deploy

```bash
# Deploy to IBM Cloud
ibmcloud cf push shift-roster-app

# This will:
# 1. Upload your application
# 2. Create container
# 3. Install Java runtime
# 4. Start your application
# 
# Takes 3-5 minutes
```

**You'll see output like:**

```
Uploading shift-roster-app...
Creating app shift-roster-app...
Staging app...
Starting app...
App started

name:              shift-roster-app
requested state:   started
routes:            shift-roster-app.mybluemix.net
```

---

## ✅ Step 5: Verify Deployment (5 minutes)

### 5.1 Check Application Status

```bash
# Check if app is running
ibmcloud cf apps

# Should show:
# name                requested state   instances   memory   disk
# shift-roster-app    started           1/1         256M     1G
```

### 5.2 View Logs

```bash
# View recent logs
ibmcloud cf logs shift-roster-app --recent

# Look for success messages:
# ✅ Database connected successfully
# ✅ Database schema initialized
# 🌐 Server started on port 8080
```

### 5.3 Get Application URL

```bash
# Get your app URL
ibmcloud cf app shift-roster-app

# Look for "routes:" section
# Example: shift-roster-app.mybluemix.net
```

### 5.4 Test in Browser

**Open your browser:**

```
https://shift-roster-app.mybluemix.net
```

**Login with default credentials:**
- Username: `admin`
- Password: `admin123`

---

## 🎉 Success! Your App is Live!

Your Shift Roster application is now running on IBM Cloud for **FREE**!

**Your app URL:**
```
https://shift-roster-app.mybluemix.net
```

---

## 📊 What You Get with FREE Tier

### IBM Cloud Lite Account:
- ✅ **Cloud Foundry**: 256MB memory (enough for your app!)
- ✅ **DB2 Database**: 200MB storage
- ✅ **No expiration**: Free forever
- ✅ **No credit card**: Never required
- ✅ **Custom domain**: Can add your own domain

### Limitations:
- ⚠️ App sleeps after 10 days of inactivity (wakes up on first request)
- ⚠️ 256MB memory limit (your app uses ~200MB)
- ⚠️ 200MB database storage

---

## 🔄 Update Your Application

When you make code changes:

```bash
cd /Users/sushmitagour/Desktop/workspace/ShiftRosterWeb

# 1. Recompile
find src -name "*.java" -print | xargs javac -cp "lib/*:." -d bin

# 2. Redeploy
ibmcloud cf push shift-roster-app

# Takes 2-3 minutes
```

---

## 🛠️ Useful Commands

```bash
# View live logs
ibmcloud cf logs shift-roster-app

# Restart app
ibmcloud cf restart shift-roster-app

# Stop app
ibmcloud cf stop shift-roster-app

# Start app
ibmcloud cf start shift-roster-app

# Check app status
ibmcloud cf app shift-roster-app

# View environment variables
ibmcloud cf env shift-roster-app

# Set environment variable
ibmcloud cf set-env shift-roster-app VAR_NAME "value"
ibmcloud cf restart shift-roster-app
```

---

## 🐛 Troubleshooting

### Issue 1: "No suitable driver found"

**Solution:**
```bash
# Verify DB2 driver exists
ls -la lib/db2jcc4.jar

# If missing, download again
cd lib
curl -L -o db2jcc4.jar "https://repo1.maven.org/maven2/com/ibm/db2/jcc/11.5.8.0/jcc-11.5.8.0.jar"

# Redeploy
cd ..
ibmcloud cf push shift-roster-app
```

### Issue 2: "Connection refused" to database

**Solution:**
```bash
# Check DB2 credentials in manifest.yml
cat manifest.yml

# Update credentials
ibmcloud cf set-env shift-roster-app DB2_HOSTNAME "correct-hostname"
ibmcloud cf set-env shift-roster-app DB2_USERNAME "correct-username"
ibmcloud cf set-env shift-roster-app DB2_PASSWORD "correct-password"

# Restart
ibmcloud cf restart shift-roster-app
```

### Issue 3: App won't start

**Solution:**
```bash
# View detailed logs
ibmcloud cf logs shift-roster-app --recent

# Check for errors
# Common issues:
# - Wrong Java version
# - Missing dependencies
# - Database connection failed

# Restage app (rebuilds container)
ibmcloud cf restage shift-roster-app
```

### Issue 4: "Insufficient memory"

**Solution:**
```bash
# Check current memory
ibmcloud cf app shift-roster-app

# Note: Free tier is limited to 256MB
# Optimize your app or upgrade to paid tier
```

---

## 📈 Monitor Your Application

### View Application Metrics

1. Go to: https://cloud.ibm.com/resources
2. Find your app: `shift-roster-app`
3. Click to view dashboard
4. See:
   - CPU usage
   - Memory usage
   - Request count
   - Response times

### Set Up Alerts (Optional)

1. Go to **Monitoring** in IBM Cloud
2. Create alert for:
   - High memory usage
   - App crashes
   - Slow response times

---

## 🔒 Security Best Practices

### 1. Change Default Password

After first login:
1. Login as admin
2. Go to Settings → Change Password
3. Use strong password

### 2. Use Environment Variables

Never hardcode credentials in code:

```bash
# Set sensitive data as environment variables
ibmcloud cf set-env shift-roster-app DB2_PASSWORD "new-secure-password"
ibmcloud cf restart shift-roster-app
```

### 3. Enable HTTPS

IBM Cloud provides HTTPS by default:
- ✅ Your app URL uses HTTPS
- ✅ SSL certificate included
- ✅ No configuration needed

---

## 💰 Cost Breakdown

### Current Setup (FREE):
- **Cloud Foundry**: $0/month (256MB free)
- **DB2 Lite**: $0/month (200MB free)
- **SSL Certificate**: $0/month (included)
- **Domain**: $0/month (mybluemix.net)

**Total: $0/month** 🎉

### If You Need More:
- **Cloud Foundry**: $0.05/GB-hour (~$36/month for 1GB)
- **DB2 Standard**: $30/month (starts at 20GB)
- **Custom Domain**: $12-15/year

---

## 📞 Support & Resources

### IBM Cloud Documentation:
- Main Docs: https://cloud.ibm.com/docs
- Cloud Foundry: https://cloud.ibm.com/docs/cloud-foundry
- DB2: https://cloud.ibm.com/docs/Db2onCloud

### Get Help:
- IBM Cloud Support: https://cloud.ibm.com/unifiedsupport
- Community Forum: https://community.ibm.com/
- Stack Overflow: Tag `ibm-cloud`

### Your Resources:
- Dashboard: https://cloud.ibm.com/resources
- DB2 Console: https://cloud.ibm.com/services/dashdb-for-transactions
- App Logs: `ibmcloud cf logs shift-roster-app`

---

## ✅ Deployment Checklist

- [ ] IBM Cloud account created (free)
- [ ] IBM Cloud CLI installed
- [ ] Logged in to IBM Cloud
- [ ] DB2 Lite instance created
- [ ] DB2 credentials obtained
- [ ] DB2 JDBC driver downloaded
- [ ] manifest.yml updated with DB2 credentials
- [ ] Application compiled successfully
- [ ] Application deployed to IBM Cloud
- [ ] Application accessible in browser
- [ ] Can login with admin/admin123
- [ ] Database tables created
- [ ] Can create teams and users

---

## 🎯 Next Steps

1. **Change admin password** (Security first!)
2. **Create your teams** (Add your organization structure)
3. **Add team members** (Invite your colleagues)
4. **Configure Slack** (Optional - for notifications)
5. **Start scheduling** (Begin managing shifts!)

---

## 🚀 Quick Start Commands

```bash
# Complete deployment in one go:

# 1. Navigate to project
cd /Users/sushmitagour/Desktop/workspace/ShiftRosterWeb

# 2. Login to IBM Cloud
ibmcloud login

# 3. Target Cloud Foundry
ibmcloud target --cf

# 4. Compile
find src -name "*.java" -print | xargs javac -cp "lib/*:." -d bin

# 5. Deploy
ibmcloud cf push shift-roster-app

# 6. View logs
ibmcloud cf logs shift-roster-app --recent

# 7. Open in browser
open https://shift-roster-app.mybluemix.net
```

---

**Made with ❤️ by Bob**

**Your app is now live on IBM Cloud! 🎉**