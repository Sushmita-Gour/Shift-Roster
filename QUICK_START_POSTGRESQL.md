# 🚀 Quick Start: PostgreSQL Setup (5 Minutes)

## Step 1: Get Free PostgreSQL Database (2 minutes)

### Option A: ElephantSQL (Easiest)
1. Go to https://www.elephantsql.com/
2. Sign up (free)
3. Create instance → Select "Tiny Turtle (Free)"
4. Copy the URL (looks like: `postgres://user:pass@host:5432/db`)

### Option B: Supabase (More Storage)
1. Go to https://supabase.com/
2. Sign up with GitHub
3. Create project → Set password
4. Get connection string from Settings → Database

---

## Step 2: Download PostgreSQL Driver (1 minute)

```bash
cd /Users/sushmitagour/Desktop/ShiftRosterWeb/lib
curl -O https://jdbc.postgresql.org/download/postgresql-42.7.1.jar
```

Or download manually from: https://jdbc.postgresql.org/download/postgresql-42.7.1.jar
Then move to `ShiftRosterWeb/lib/` folder

---

## Step 3: Set Database URL (30 seconds)

**Mac/Linux:**
```bash
export DATABASE_URL='postgres://username:password@host:5432/database'
```

**Windows:**
```cmd
set DATABASE_URL=postgres://username:password@host:5432/database
```

Replace with your actual URL from Step 1!

---

## Step 4: Run Application (1 minute)

```bash
cd /Users/sushmitagour/Desktop/ShiftRosterWeb

# Compile
javac -cp "lib/*:." -d bin src/**/*.java src/**/**/*.java

# Run
java -cp "lib/*:bin" Main
```

---

## Step 5: Test (30 seconds)

1. Open browser: http://localhost:8080
2. Login: `admin` / `admin123`
3. Create a team
4. Restart application
5. Check if team still exists ✅

---

## ✅ Success Indicators

You should see:
```
📊 Database Configuration:
   Type: PostgreSQL
   JDBC URL: jdbc:postgresql://...
   User: your-username
   SSL: Required
✅ Database connected successfully
✅ Database schema initialized
🌐 Server started on port 8080
```

---

## 🎯 For IBM Cloud Deployment

Add to `manifest.yml`:
```yaml
env:
  DATABASE_URL: 'postgres://username:password@host:5432/database'
```

Then deploy:
```bash
ibmcloud cf push shift-roster-app
```

---

## 🆘 Quick Fixes

**"PostgreSQL configuration missing"**
→ Set DATABASE_URL environment variable

**"No suitable driver found"**
→ Download postgresql-42.7.1.jar to lib/ folder

**"Connection refused"**
→ Check your DATABASE_URL is correct

---

**That's it! Your data now persists forever! 🎉**

For detailed guide, see: [POSTGRESQL_SETUP.md](POSTGRESQL_SETUP.md)