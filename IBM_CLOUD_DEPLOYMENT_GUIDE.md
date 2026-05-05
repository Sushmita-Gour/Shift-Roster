# 🚀 IBM Cloud Deployment Guide
## Complete Step-by-Step Instructions for ShiftRosterWeb

---

## 📋 Table of Contents

1. [Prerequisites](#prerequisites)
2. [Setup Free PostgreSQL Database](#setup-database)
3. [Prepare Application](#prepare-application)
4. [Deploy to IBM Cloud](#deploy-to-ibm-cloud)
5. [Verify Deployment](#verify-deployment)
6. [Troubleshooting](#troubleshooting)

---

## 🎯 Prerequisites

### What You Need:

✅ **IBM Cloud Account** (Free tier available)
- Sign up at: https://cloud.ibm.com/registration

✅ **IBM Cloud CLI** installed
- Download: https://cloud.ibm.com/docs/cli

✅ **Git** installed (optional but recommended)

✅ **Your Application** (ShiftRosterWeb)
- Located at: `/Users/sushmitagour/Desktop/ShiftRosterWeb`

---

## 💾 STEP 1: Setup Free PostgreSQL Database

### Option A: Neon (Recommended - 3GB Free)

#### 1.1 Create Neon Account

```bash
# Open browser and go to:
https://neon.tech/
```

1. Click **"Sign up"**
2. Sign up with **GitHub** (fastest) or email
3. Verify your email if needed

#### 1.2 Create Database Project

1. Click **"Create a project"**
2. **Project name:** `shiftroster`
3. **Region:** Select closest to you:
   - For India: `AWS Asia Pacific (Mumbai)`
   - For US: `AWS US East (N. Virginia)`
   - For Europe: `AWS Europe (Frankfurt)`
4. Click **"Create project"**

#### 1.3 Get Connection String

After project creation, you'll see a connection string:

```
postgresql://neondb_owner:npg_xxxxxxxxxxxxx@ep-cool-name-12345.us-east-2.aws.neon.tech/neondb?sslmode=require
```

**IMPORTANT:** Copy this entire string! You'll need it later.

**Save it temporarily:**
```bash
# On your Mac, save to a file:
echo "postgresql://neondb_owner:npg_xxxxx@ep-xxx.aws.neon.tech/neondb?sslmode=require" > ~/neon-db-url.txt
```

---

### Option B: Supabase (Alternative - 500MB Free)

#### 1.1 Create Supabase Account

```bash
# Open browser:
https://supabase.com/
```

1. Click **"Start your project"**
2. Sign up with **GitHub**

#### 1.2 Create Project

1. Click **"New Project"**
2. **Name:** `shiftroster`
3. **Database Password:** Create strong password (save it!)
4. **Region:** Select closest to you
5. Click **"Create new project"** (takes 2-3 minutes)

#### 1.3 Get Connection String

1. Go to **Project Settings** → **Database**
2. Scroll to **"Connection string"**
3. Select **"URI"** tab
4. Copy the connection string
5. Replace `[YOUR-PASSWORD]` with your actual password

```
postgresql://postgres:your-password@db.xxx.supabase.co:5432/postgres
```

---

## 🔧 STEP 2: Prepare Application

### 2.1 Install IBM Cloud CLI

**On macOS:**
```bash
# Install using Homebrew
brew install ibmcloud-cli

# Or download installer from:
# https://cloud.ibm.com/docs/cli?topic=cli-install-ibmcloud-cli
```

**Verify installation:**
```bash
ibmcloud --version
# Should show: ibmcloud version 2.x.x
```

### 2.2 Login to IBM Cloud

```bash
# Login
ibmcloud login

# If you have SSO:
ibmcloud login --sso

# Select your region when prompted:
# For US: us-south
# For Europe: eu-gb
# For Asia: jp-tok
```

### 2.3 Target Cloud Foundry

```bash
# Target Cloud Foundry environment
ibmcloud target --cf

# If you don't have an org/space, create one:
ibmcloud cf create-org my-org
ibmcloud cf create-space dev -o my-org
ibmcloud target -o my-org -s dev
```

### 2.4 Download PostgreSQL JDBC Driver

```bash
cd /Users/sushmitagour/Desktop/ShiftRosterWeb/lib

# Download PostgreSQL driver (if not already present)
curl -O https://jdbc.postgresql.org/download/postgresql-42.7.1.jar

# Verify
ls -la postgresql-42.7.1.jar
```

### 2.5 Update manifest.yml

```bash
cd /Users/sushmitagour/Desktop/ShiftRosterWeb

# Edit manifest.yml
nano manifest.yml
```

**Update with your database URL:**

```yaml
---
applications:
- name: shift-roster-app
  memory: 512M
  instances: 1
  buildpack: java_buildpack
  path: .
  command: java -cp "lib/*:bin" Main
  env:
    JBP_CONFIG_OPEN_JDK_JRE: '{ jre: { version: 11.+ } }'
    DATABASE_URL: 'postgresql://your-neon-connection-string-here'
  routes:
  - route: shift-roster-app.mybluemix.net
```

**Replace** `postgresql://your-neon-connection-string-here` with your actual Neon or Supabase URL!

**Save and exit:** Press `Ctrl+X`, then `Y`, then `Enter`

---

## 🚀 STEP 3: Deploy to IBM Cloud

### 3.1 Compile Application

```bash
cd /Users/sushmitagour/Desktop/ShiftRosterWeb

# Compile all Java files
find src -name "*.java" -print | xargs javac -cp "lib/*:." -d bin

# Verify compilation
ls -la bin/
```

### 3.2 Deploy Using Script (Easiest)

```bash
# Make deploy script executable
chmod +x deploy-ibm-cloud.sh

# Run deployment
./deploy-ibm-cloud.sh
```

**The script will:**
1. ✅ Check for PostgreSQL driver
2. ✅ Compile application
3. ✅ Deploy to IBM Cloud
4. ✅ Show deployment status

---

### 3.3 Deploy Manually (Alternative)

```bash
cd /Users/sushmitagour/Desktop/ShiftRosterWeb

# Push to IBM Cloud
ibmcloud cf push shift-roster-app
```

**Deployment process:**
```
Uploading files...
Creating app...
Staging app...
Starting app...
```

This takes **2-5 minutes**.

---

## ✅ STEP 4: Verify Deployment

### 4.1 Check Application Status

```bash
# Check app status
ibmcloud cf apps

# Should show:
# name                requested state   instances   memory   disk   urls
# shift-roster-app    started           1/1         512M     1G     shift-roster-app.mybluemix.net
```

### 4.2 View Logs

```bash
# View recent logs
ibmcloud cf logs shift-roster-app --recent

# Look for these success messages:
# ✅ Database connected successfully
# ✅ Database schema initialized
# 🌐 Server started on port 8080
```

### 4.3 Get Application URL

```bash
# Get your app URL
ibmcloud cf app shift-roster-app

# Look for "routes:" section
# Example: shift-roster-app.mybluemix.net
```

### 4.4 Test Application

**Open in browser:**
```
https://shift-roster-app.mybluemix.net
```

**Or test with curl:**
```bash
curl https://shift-roster-app.mybluemix.net
```

### 4.5 Login to Application

1. Open: `https://shift-roster-app.mybluemix.net`
2. Login with default credentials:
   - **Username:** `admin`
   - **Password:** `admin123`
3. You should see the dashboard!

---

## 🔍 STEP 5: Verify Database Connection

### 5.1 Check Database Tables

**Using Neon Console:**
1. Go to https://console.neon.tech/
2. Select your project
3. Click **"SQL Editor"**
4. Run query:
```sql
SELECT tablename FROM pg_tables WHERE schemaname = 'public';
```

You should see:
- users
- teams
- members
- rosters
- shifts
- leaves
- availability
- sessions

### 5.2 Check Default Users

```sql
SELECT username, full_name, role FROM users;
```

Should show:
- admin | System Administrator | admin
- user | Regular User | user

---

## 🎯 STEP 6: Post-Deployment Configuration

### 6.1 Set Environment Variables (If Needed)

```bash
# Set additional environment variables
ibmcloud cf set-env shift-roster-app SLACK_WEBHOOK_URL "your-slack-webhook"
ibmcloud cf set-env shift-roster-app SMTP_HOST "smtp.gmail.com"

# Restart app to apply changes
ibmcloud cf restart shift-roster-app
```

### 6.2 Scale Application (If Needed)

```bash
# Increase memory
ibmcloud cf scale shift-roster-app -m 1G

# Increase instances
ibmcloud cf scale shift-roster-app -i 2

# Both
ibmcloud cf scale shift-roster-app -m 1G -i 2
```

### 6.3 Map Custom Domain (Optional)

```bash
# Map custom domain
ibmcloud cf map-route shift-roster-app yourdomain.com --hostname roster

# Now accessible at: roster.yourdomain.com
```

---

## 🛠️ STEP 7: Troubleshooting

### Issue 1: "PostgreSQL configuration missing"

**Problem:** DATABASE_URL not set correctly

**Solution:**
```bash
# Check current environment variables
ibmcloud cf env shift-roster-app

# Set DATABASE_URL
ibmcloud cf set-env shift-roster-app DATABASE_URL 'postgresql://your-connection-string'

# Restart
ibmcloud cf restart shift-roster-app
```

---

### Issue 2: "No suitable driver found"

**Problem:** PostgreSQL JDBC driver missing

**Solution:**
```bash
cd /Users/sushmitagour/Desktop/ShiftRosterWeb/lib

# Download driver
curl -O https://jdbc.postgresql.org/download/postgresql-42.7.1.jar

# Verify it's there
ls -la postgresql-42.7.1.jar

# Redeploy
ibmcloud cf push shift-roster-app
```

---

### Issue 3: Application won't start

**Problem:** Various startup issues

**Solution:**
```bash
# View detailed logs
ibmcloud cf logs shift-roster-app --recent

# Check app events
ibmcloud cf events shift-roster-app

# Restart app
ibmcloud cf restart shift-roster-app

# If still failing, restage
ibmcloud cf restage shift-roster-app
```

---

### Issue 4: "Connection refused" to database

**Problem:** Database URL incorrect or database not accessible

**Solution:**

1. **Verify database URL:**
```bash
# Check your Neon/Supabase dashboard
# Ensure URL is correct and includes ?sslmode=require
```

2. **Test database connection:**
```bash
# Install psql if not present
brew install postgresql

# Test connection
psql "postgresql://your-connection-string"
```

3. **Update DATABASE_URL:**
```bash
ibmcloud cf set-env shift-roster-app DATABASE_URL 'postgresql://correct-url'
ibmcloud cf restart shift-roster-app
```

---

### Issue 5: Application crashes after deployment

**Problem:** Memory or resource issues

**Solution:**
```bash
# Increase memory
ibmcloud cf scale shift-roster-app -m 1G

# Check logs for specific error
ibmcloud cf logs shift-roster-app --recent

# Restart
ibmcloud cf restart shift-roster-app
```

---

## 📊 STEP 8: Monitoring & Maintenance

### 8.1 View Application Metrics

```bash
# View app info
ibmcloud cf app shift-roster-app

# View app statistics
ibmcloud cf app shift-roster-app --guid
```

### 8.2 Stream Live Logs

```bash
# Stream logs in real-time
ibmcloud cf logs shift-roster-app

# Press Ctrl+C to stop
```

### 8.3 Check Application Health

```bash
# Check if app is running
ibmcloud cf apps | grep shift-roster-app

# Should show "started" status
```

### 8.4 Restart Application

```bash
# Restart (keeps same container)
ibmcloud cf restart shift-roster-app

# Restage (rebuilds container)
ibmcloud cf restage shift-roster-app
```

---

## 🔄 STEP 9: Update Application

### When You Make Code Changes:

```bash
cd /Users/sushmitagour/Desktop/ShiftRosterWeb

# 1. Recompile
find src -name "*.java" -print | xargs javac -cp "lib/*:." -d bin

# 2. Redeploy
ibmcloud cf push shift-roster-app

# Or use the script
./deploy-ibm-cloud.sh
```

**Zero-downtime deployment:**
```bash
# Deploy new version alongside old
ibmcloud cf push shift-roster-app-v2

# Test new version
curl https://shift-roster-app-v2.mybluemix.net

# If good, map route to new version
ibmcloud cf map-route shift-roster-app-v2 mybluemix.net --hostname shift-roster-app

# Unmap old version
ibmcloud cf unmap-route shift-roster-app mybluemix.net --hostname shift-roster-app

# Delete old version
ibmcloud cf delete shift-roster-app -f
```

---

## 💰 STEP 10: Cost Management

### Free Tier Limits (IBM Cloud Lite):

- **Memory:** 256 MB free
- **Your app uses:** 512 MB
- **Cost:** ~$0.05/hour = ~$36/month

### Optimize Costs:

```bash
# Reduce memory if possible
ibmcloud cf scale shift-roster-app -m 384M

# Stop app when not in use
ibmcloud cf stop shift-roster-app

# Start when needed
ibmcloud cf start shift-roster-app
```

### Database Costs:

- **Neon:** FREE (3 GB)
- **Supabase:** FREE (500 MB)
- **Total:** $0/month for database!

---

## 📋 Quick Reference Commands

### Essential Commands:

```bash
# Login
ibmcloud login

# Target Cloud Foundry
ibmcloud target --cf

# Deploy
ibmcloud cf push shift-roster-app

# View logs
ibmcloud cf logs shift-roster-app --recent

# Restart
ibmcloud cf restart shift-roster-app

# Check status
ibmcloud cf apps

# Set environment variable
ibmcloud cf set-env shift-roster-app VAR_NAME "value"

# Scale
ibmcloud cf scale shift-roster-app -m 1G -i 2

# Delete app
ibmcloud cf delete shift-roster-app
```

---

## ✅ Deployment Checklist

- [ ] IBM Cloud account created
- [ ] IBM Cloud CLI installed
- [ ] Logged in to IBM Cloud
- [ ] Cloud Foundry targeted
- [ ] PostgreSQL database created (Neon/Supabase)
- [ ] Database connection string obtained
- [ ] PostgreSQL JDBC driver downloaded
- [ ] manifest.yml updated with DATABASE_URL
- [ ] Application compiled successfully
- [ ] Application deployed to IBM Cloud
- [ ] Deployment logs checked (no errors)
- [ ] Application URL obtained
- [ ] Application accessible in browser
- [ ] Login successful (admin/admin123)
- [ ] Database tables created
- [ ] Can create teams and users
- [ ] Data persists after restart

---

## 🎉 Success!

Your application is now deployed on IBM Cloud!

**Access your app:**
```
https://shift-roster-app.mybluemix.net
```

**Login:**
- Username: `admin`
- Password: `admin123`

**Next Steps:**
1. Change default admin password
2. Create your teams
3. Add users
4. Start scheduling shifts!

---

## 📞 Support Resources

**IBM Cloud Documentation:**
- https://cloud.ibm.com/docs

**Cloud Foundry CLI:**
- https://docs.cloudfoundry.org/cf-cli/

**Neon Documentation:**
- https://neon.tech/docs

**Supabase Documentation:**
- https://supabase.com/docs

**Need Help?**
- IBM Cloud Support: https://cloud.ibm.com/unifiedsupport
- Community Forum: https://community.ibm.com/

---

**Made with ❤️ by Bob**