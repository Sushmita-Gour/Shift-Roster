# PostgreSQL Setup Guide for Shift Roster Application

## 🎯 Overview

The application now uses **PostgreSQL** for persistent data storage, replacing SQLite. This ensures your data persists across application restarts, deployments, and server maintenance.

---

## 📋 Prerequisites

1. **PostgreSQL JDBC Driver** (already configured in code)
2. **Free PostgreSQL Database** (we'll set this up)

---

## 🆓 Option 1: ElephantSQL (Recommended for Testing)

**Free Tier:** 20 MB storage, 5 concurrent connections

### Step 1: Create Account
1. Go to https://www.elephantsql.com/
2. Click "Get a managed database today"
3. Sign up with email or GitHub

### Step 2: Create Database Instance
1. Click "Create New Instance"
2. **Name:** `shift-roster-db` (or any name)
3. **Plan:** Select "Tiny Turtle (Free)"
4. **Region:** Select closest to you
5. Click "Review" → "Create instance"

### Step 3: Get Connection Details
1. Click on your new instance
2. Copy the **URL** (looks like: `postgres://username:password@host:5432/database`)
3. Save this URL - you'll need it!

### Step 4: Set Environment Variable

**For Local Development (Mac/Linux):**
```bash
export DATABASE_URL='postgres://username:password@host:5432/database'
```

**For Local Development (Windows):**
```cmd
set DATABASE_URL=postgres://username:password@host:5432/database
```

**Make it Permanent (Mac/Linux):**
```bash
echo 'export DATABASE_URL="postgres://username:password@host:5432/database"' >> ~/.bashrc
source ~/.bashrc
```

---

## 🚀 Option 2: Supabase (Recommended for Production)

**Free Tier:** 500 MB storage, unlimited API requests

### Step 1: Create Account
1. Go to https://supabase.com/
2. Click "Start your project"
3. Sign up with GitHub

### Step 2: Create Project
1. Click "New Project"
2. **Name:** `shift-roster`
3. **Database Password:** Create a strong password (save it!)
4. **Region:** Select closest to you
5. Click "Create new project" (takes 2-3 minutes)

### Step 3: Get Connection Details
1. Go to Project Settings → Database
2. Scroll to "Connection string"
3. Select "URI" tab
4. Copy the connection string
5. Replace `[YOUR-PASSWORD]` with your actual password

### Step 4: Set Environment Variable
```bash
export DATABASE_URL='postgres://postgres:[YOUR-PASSWORD]@db.xxx.supabase.co:5432/postgres'
```

---

## 📦 Download PostgreSQL JDBC Driver

### Step 1: Download Driver
Download the PostgreSQL JDBC driver JAR file:
- **Direct Link:** https://jdbc.postgresql.org/download/postgresql-42.7.1.jar
- Or visit: https://jdbc.postgresql.org/download/

### Step 2: Add to Project
```bash
# Navigate to your project
cd /Users/sushmitagour/Desktop/ShiftRosterWeb

# Create lib directory if it doesn't exist
mkdir -p lib

# Move the downloaded JAR to lib folder
mv ~/Downloads/postgresql-42.7.1.jar lib/
```

### Step 3: Verify
```bash
ls -la lib/
# Should show:
# postgresql-42.7.1.jar
# json-20231013.jar
# slf4j-api-2.0.9.jar
# slf4j-simple-2.0.9.jar
```

---

## 🔧 Local Development Setup

### Step 1: Set Environment Variable
```bash
# Using ElephantSQL or Supabase URL
export DATABASE_URL='postgres://username:password@host:5432/database'
```

### Step 2: Compile Application
```bash
cd /Users/sushmitagour/Desktop/ShiftRosterWeb

# Compile with PostgreSQL driver
javac -cp "lib/*:." -d bin src/**/*.java src/**/**/*.java
```

### Step 3: Run Application
```bash
# Run with environment variable
./run.sh

# Or manually:
java -cp "lib/*:bin" Main
```

### Step 4: Verify Connection
You should see:
```
📊 Database Configuration:
   Type: PostgreSQL
   JDBC URL: jdbc:postgresql://host:5432/database
   User: username
   SSL: Required
✅ Database connected successfully
✅ Database schema initialized
```

---

## ☁️ IBM Cloud Deployment

### Step 1: Update manifest.yml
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
    DATABASE_URL: 'postgres://username:password@host:5432/database'
```

### Step 2: Deploy
```bash
# Login to IBM Cloud
ibmcloud login
ibmcloud target --cf

# Deploy
ibmcloud cf push shift-roster-app
```

### Alternative: Set Environment Variable After Deployment
```bash
# Deploy first
ibmcloud cf push shift-roster-app

# Then set environment variable
ibmcloud cf set-env shift-roster-app DATABASE_URL 'postgres://username:password@host:5432/database'

# Restart app
ibmcloud cf restart shift-roster-app
```

---

## 🔍 Troubleshooting

### Error: "PostgreSQL configuration missing"
**Solution:** Set the DATABASE_URL environment variable
```bash
export DATABASE_URL='postgres://username:password@host:5432/database'
```

### Error: "No suitable driver found"
**Solution:** Download PostgreSQL JDBC driver to lib/ folder
```bash
cd lib
wget https://jdbc.postgresql.org/download/postgresql-42.7.1.jar
```

### Error: "Connection refused"
**Solution:** Check your database URL and credentials
- Verify the URL is correct
- Check username and password
- Ensure database is running

### Error: "SSL connection required"
**Solution:** Already handled in code with `?sslmode=require`

### Database Not Initializing
**Solution:** Check schema file exists
```bash
ls -la src/database/schema-postgresql.sql
```

---

## 📊 Database Management

### View Your Data (ElephantSQL)
1. Go to ElephantSQL dashboard
2. Click your instance
3. Click "Browser" tab
4. Run SQL queries to view data

### View Your Data (Supabase)
1. Go to Supabase dashboard
2. Click "Table Editor"
3. Browse your tables visually

### Backup Database
```bash
# Using pg_dump (if PostgreSQL client installed)
pg_dump -h host -U username -d database > backup.sql

# Or use your provider's backup feature
```

---

## ✅ Verification Checklist

- [ ] PostgreSQL JDBC driver in `lib/` folder
- [ ] DATABASE_URL environment variable set
- [ ] Application compiles without errors
- [ ] Application connects to database successfully
- [ ] Can login with default credentials (admin/admin123)
- [ ] Can create teams and users
- [ ] Data persists after application restart

---

## 🎯 Quick Start Commands

```bash
# 1. Download JDBC driver
cd /Users/sushmitagour/Desktop/ShiftRosterWeb/lib
wget https://jdbc.postgresql.org/download/postgresql-42.7.1.jar

# 2. Set database URL (use your actual URL)
export DATABASE_URL='postgres://username:password@host:5432/database'

# 3. Compile
cd /Users/sushmitagour/Desktop/ShiftRosterWeb
javac -cp "lib/*:." -d bin src/**/*.java src/**/**/*.java

# 4. Run
java -cp "lib/*:bin" Main

# 5. Access application
# Open browser: http://localhost:8080
# Login: admin / admin123
```

---

## 📞 Support

### Free PostgreSQL Providers:
- **ElephantSQL:** https://www.elephantsql.com/ (20 MB free)
- **Supabase:** https://supabase.com/ (500 MB free)
- **Neon:** https://neon.tech/ (3 GB free)
- **Railway:** https://railway.app/ (512 MB free)

### JDBC Driver:
- **Download:** https://jdbc.postgresql.org/download/
- **Documentation:** https://jdbc.postgresql.org/documentation/

---

## 🎉 Benefits of PostgreSQL

✅ **Data Persistence:** Data survives restarts and deployments
✅ **Scalability:** Handle more users and data
✅ **Reliability:** Production-grade database
✅ **Free Tiers:** Multiple providers offer free hosting
✅ **Standard SQL:** Industry-standard database
✅ **Backup & Recovery:** Built-in backup features
✅ **Security:** SSL connections, user authentication

---

**Made with ❤️ by Bob**