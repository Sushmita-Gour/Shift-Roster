# 🚀 WebSphere Application Server (WAS) Deployment Guide
## Complete Setup: Application + PostgreSQL on Same Server

---

## 📋 Prerequisites

- WebSphere Application Server (Traditional) installed
- Root/sudo access to the server
- RHEL/CentOS or Ubuntu/Debian Linux
- Java 11+ installed
- Basic Linux command knowledge

---

## Part 1: Install PostgreSQL on WAS Server

### For RHEL/CentOS/Rocky Linux:

```bash
# 1. Install PostgreSQL repository
sudo yum install -y https://download.postgresql.org/pub/repos/yum/reporpms/EL-8-x86_64/pgdg-redhat-repo-latest.noarch.rpm

# 2. Disable built-in PostgreSQL module (if RHEL 8+)
sudo dnf -qy module disable postgresql

# 3. Install PostgreSQL 15
sudo yum install -y postgresql15-server postgresql15-contrib

# 4. Initialize database
sudo /usr/pgsql-15/bin/postgresql-15-setup initdb

# 5. Start and enable PostgreSQL
sudo systemctl start postgresql-15
sudo systemctl enable postgresql-15

# 6. Check status
sudo systemctl status postgresql-15
```

### For Ubuntu/Debian:

```bash
# 1. Add PostgreSQL repository
sudo sh -c 'echo "deb http://apt.postgresql.org/pub/repos/apt $(lsb_release -cs)-pgdg main" > /etc/apt/sources.list.d/pgdg.list'
wget --quiet -O - https://www.postgresql.org/media/keys/ACCC4CF8.asc | sudo apt-key add -

# 2. Update and install
sudo apt update
sudo apt install -y postgresql-15 postgresql-contrib-15

# 3. Start and enable PostgreSQL
sudo systemctl start postgresql
sudo systemctl enable postgresql

# 4. Check status
sudo systemctl status postgresql
```

---

## Part 2: Configure PostgreSQL

### Step 1: Create Database and User

```bash
# Switch to postgres user
sudo -i -u postgres

# Create database
createdb shiftroster

# Create user with password
createuser -P wasuser
# Enter password when prompted: waspass123

# Grant privileges
psql -c "GRANT ALL PRIVILEGES ON DATABASE shiftroster TO wasuser;"

# Exit postgres user
exit
```

### Step 2: Configure PostgreSQL Authentication

```bash
# Edit pg_hba.conf
sudo vi /var/lib/pgsql/15/data/pg_hba.conf
# Or for Ubuntu:
sudo vi /etc/postgresql/15/main/pg_hba.conf
```

Add this line BEFORE other rules:
```
# TYPE  DATABASE        USER            ADDRESS                 METHOD
local   shiftroster     wasuser                                 md5
host    shiftroster     wasuser         127.0.0.1/32            md5
host    shiftroster     wasuser         ::1/128                 md5
```

### Step 3: Restart PostgreSQL

```bash
# RHEL/CentOS
sudo systemctl restart postgresql-15

# Ubuntu/Debian
sudo systemctl restart postgresql
```

### Step 4: Test Connection

```bash
# Test connection
psql -h localhost -U wasuser -d shiftroster
# Enter password: waspass123

# If successful, you'll see:
# shiftroster=>

# Exit with:
\q
```

---

## Part 3: Initialize Database Schema

### Step 1: Upload Schema File

```bash
# Create directory for your app
sudo mkdir -p /opt/shiftroster
sudo chown wasadmin:wasadmin /opt/shiftroster

# Upload your schema file
# Use SCP or copy manually
scp src/database/schema-postgresql.sql wasadmin@your-server:/opt/shiftroster/
```

### Step 2: Run Schema

```bash
# Run the schema
psql -h localhost -U wasuser -d shiftroster -f /opt/shiftroster/schema-postgresql.sql
```

### Step 3: Verify Tables

```bash
psql -h localhost -U wasuser -d shiftroster -c "\dt"

# You should see:
#              List of relations
#  Schema |     Name      | Type  |  Owner  
# --------+---------------+-------+---------
#  public | availability  | table | wasuser
#  public | leaves        | table | wasuser
#  public | members       | table | wasuser
#  public | rosters       | table | wasuser
#  public | sessions      | table | wasuser
#  public | shift_types   | table | wasuser
#  public | teams         | table | wasuser
#  public | users         | table | wasuser
```

---

## Part 4: Prepare Application for WAS

### Step 1: Build Application WAR File

On your development machine:

```bash
cd /Users/sushmitagour/Desktop/ShiftRosterWeb

# Create WAR structure
mkdir -p build/WEB-INF/classes
mkdir -p build/WEB-INF/lib

# Copy compiled classes
cp -r bin/* build/WEB-INF/classes/

# Copy libraries
cp lib/*.jar build/WEB-INF/lib/

# Copy web resources
cp -r public/* build/

# Create web.xml
cat > build/WEB-INF/web.xml << 'EOF'
<?xml version="1.0" encoding="UTF-8"?>
<web-app xmlns="http://xmlns.jcp.org/xml/ns/javaee"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://xmlns.jcp.org/xml/ns/javaee
         http://xmlns.jcp.org/xml/ns/javaee/web-app_4_0.xsd"
         version="4.0">
    
    <display-name>Shift Roster Application</display-name>
    
    <servlet>
        <servlet-name>ShiftRosterServlet</servlet-name>
        <servlet-class>Main</servlet-class>
        <load-on-startup>1</load-on-startup>
    </servlet>
    
    <servlet-mapping>
        <servlet-name>ShiftRosterServlet</servlet-name>
        <url-pattern>/*</url-pattern>
    </servlet-mapping>
    
    <env-entry>
        <env-entry-name>DATABASE_URL</env-entry-name>
        <env-entry-type>java.lang.String</env-entry-type>
        <env-entry-value>postgresql://wasuser:waspass123@localhost:5432/shiftroster</env-entry-value>
    </env-entry>
</web-app>
EOF

# Create WAR file
cd build
jar -cvf ../ShiftRoster.war *
cd ..

# Your WAR file is ready: ShiftRoster.war
```

### Step 2: Upload WAR to WAS Server

```bash
# Upload WAR file
scp ShiftRoster.war wasadmin@your-server:/opt/shiftroster/
```

---

## Part 5: Deploy to WebSphere

### Option A: Using Admin Console (GUI)

1. **Access Admin Console**
   - Open browser: `https://your-server:9043/ibm/console`
   - Login with WAS admin credentials

2. **Deploy Application**
   - Navigate: Applications → New Application → New Enterprise Application
   - Choose file: `/opt/shiftroster/ShiftRoster.war`
   - Click "Next" through the wizard
   - Application name: `ShiftRoster`
   - Context root: `/shiftroster`
   - Click "Finish"

3. **Set Environment Variable**
   - Navigate: Applications → Application Types → WebSphere enterprise applications
   - Click: `ShiftRoster`
   - Under "Additional Properties" → Environment entries
   - Add new entry:
     - Name: `DATABASE_URL`
     - Value: `postgresql://wasuser:waspass123@localhost:5432/shiftroster`
   - Save

4. **Start Application**
   - Navigate: Applications → Application Types → WebSphere enterprise applications
   - Select: `ShiftRoster`
   - Click: "Start"

### Option B: Using wsadmin Command Line

```bash
# Connect to wsadmin
/opt/IBM/WebSphere/AppServer/bin/wsadmin.sh -lang jython

# Install application
AdminApp.install('/opt/shiftroster/ShiftRoster.war', 
    ['-appname', 'ShiftRoster', 
     '-contextroot', '/shiftroster',
     '-MapWebModToVH', [['.*', '.*', 'default_host']]])

# Save configuration
AdminConfig.save()

# Set environment variable
app = AdminConfig.getid('/Deployment:ShiftRoster/')
appDeploy = AdminConfig.showAttribute(app, 'deployedObject')
AdminConfig.create('Property', appDeploy, 
    [['name', 'DATABASE_URL'], 
     ['value', 'postgresql://wasuser:waspass123@localhost:5432/shiftroster']])

# Save and sync
AdminConfig.save()
AdminNodeManagement.syncActiveNodes()

# Start application
AdminApplication.startApplication('ShiftRoster')

# Exit
quit
```

---

## Part 6: Configure Firewall (if needed)

```bash
# Allow port 9080 (HTTP) and 9443 (HTTPS)
sudo firewall-cmd --permanent --add-port=9080/tcp
sudo firewall-cmd --permanent --add-port=9443/tcp
sudo firewall-cmd --reload
```

---

## Part 7: Verify Deployment

### Step 1: Check Application Status

```bash
# Check WAS logs
tail -f /opt/IBM/WebSphere/AppServer/profiles/AppSrv01/logs/server1/SystemOut.log
```

Look for:
```
✅ Database connected successfully
✅ Database schema initialized
🌐 Server started on port 8080
```

### Step 2: Test Application

```bash
# Test from server
curl http://localhost:9080/shiftroster/

# Test from browser
http://your-server:9080/shiftroster/
```

### Step 3: Test Database Connection

```bash
# Check database connections
psql -h localhost -U wasuser -d shiftroster -c "SELECT COUNT(*) FROM users;"

# Should show:
#  count 
# -------
#      2
# (1 row)
```

---

## Part 8: Production Configuration

### Step 1: Enable PostgreSQL Auto-start

```bash
# Already done in installation, but verify:
sudo systemctl is-enabled postgresql-15  # RHEL
sudo systemctl is-enabled postgresql     # Ubuntu
```

### Step 2: Configure PostgreSQL for Production

Edit postgresql.conf:
```bash
sudo vi /var/lib/pgsql/15/data/postgresql.conf
```

Recommended settings:
```conf
# Memory
shared_buffers = 256MB
effective_cache_size = 1GB
work_mem = 4MB

# Connections
max_connections = 100

# Logging
logging_collector = on
log_directory = 'log'
log_filename = 'postgresql-%Y-%m-%d.log'
log_line_prefix = '%t [%p]: [%l-1] user=%u,db=%d,app=%a,client=%h '
log_min_duration_statement = 1000  # Log slow queries (>1s)

# Performance
checkpoint_completion_target = 0.9
wal_buffers = 16MB
```

Restart PostgreSQL:
```bash
sudo systemctl restart postgresql-15
```

### Step 3: Setup Automated Backups

Create backup script:
```bash
sudo vi /opt/shiftroster/backup.sh
```

```bash
#!/bin/bash
BACKUP_DIR="/opt/shiftroster/backups"
DATE=$(date +%Y%m%d_%H%M%S)
BACKUP_FILE="$BACKUP_DIR/shiftroster_$DATE.sql"

# Create backup directory
mkdir -p $BACKUP_DIR

# Backup database
pg_dump -h localhost -U wasuser -d shiftroster > $BACKUP_FILE

# Compress backup
gzip $BACKUP_FILE

# Keep only last 7 days of backups
find $BACKUP_DIR -name "*.sql.gz" -mtime +7 -delete

echo "Backup completed: $BACKUP_FILE.gz"
```

Make executable:
```bash
sudo chmod +x /opt/shiftroster/backup.sh
```

Add to crontab (daily at 2 AM):
```bash
sudo crontab -e
```

Add line:
```
0 2 * * * /opt/shiftroster/backup.sh >> /opt/shiftroster/backup.log 2>&1
```

### Step 4: Monitor Database

Create monitoring script:
```bash
sudo vi /opt/shiftroster/monitor.sh
```

```bash
#!/bin/bash
echo "=== PostgreSQL Status ==="
systemctl status postgresql-15 | grep Active

echo -e "\n=== Database Size ==="
psql -h localhost -U wasuser -d shiftroster -c "SELECT pg_size_pretty(pg_database_size('shiftroster'));"

echo -e "\n=== Active Connections ==="
psql -h localhost -U wasuser -d shiftroster -c "SELECT count(*) FROM pg_stat_activity WHERE datname='shiftroster';"

echo -e "\n=== Table Sizes ==="
psql -h localhost -U wasuser -d shiftroster -c "SELECT tablename, pg_size_pretty(pg_total_relation_size(schemaname||'.'||tablename)) AS size FROM pg_tables WHERE schemaname='public' ORDER BY pg_total_relation_size(schemaname||'.'||tablename) DESC;"
```

Make executable:
```bash
sudo chmod +x /opt/shiftroster/monitor.sh
```

---

## Part 9: Troubleshooting

### Issue: Cannot connect to PostgreSQL

```bash
# Check if PostgreSQL is running
sudo systemctl status postgresql-15

# Check PostgreSQL logs
sudo tail -f /var/lib/pgsql/15/data/log/postgresql-*.log

# Test connection
psql -h localhost -U wasuser -d shiftroster
```

### Issue: Application cannot connect to database

```bash
# Check WAS logs
tail -f /opt/IBM/WebSphere/AppServer/profiles/AppSrv01/logs/server1/SystemOut.log

# Verify DATABASE_URL is set
# In WAS Admin Console: Applications → ShiftRoster → Environment entries

# Test from command line
export DATABASE_URL="postgresql://wasuser:waspass123@localhost:5432/shiftroster"
java -cp "lib/*:bin" Main
```

### Issue: Port already in use

```bash
# Find process using port
sudo lsof -i :9080

# Stop WAS server
/opt/IBM/WebSphere/AppServer/bin/stopServer.sh server1

# Start WAS server
/opt/IBM/WebSphere/AppServer/bin/startServer.sh server1
```

---

## Part 10: Security Hardening

### Step 1: Secure PostgreSQL Password

Instead of plain text password in DATABASE_URL, use environment variable:

```bash
# Add to WAS server profile
sudo vi /opt/IBM/WebSphere/AppServer/profiles/AppSrv01/bin/setupCmdLine.sh
```

Add at the end:
```bash
export DATABASE_URL="postgresql://wasuser:waspass123@localhost:5432/shiftroster"
```

### Step 2: Restrict PostgreSQL Access

Edit pg_hba.conf to only allow local connections:
```bash
sudo vi /var/lib/pgsql/15/data/pg_hba.conf
```

Ensure only these lines exist:
```
local   shiftroster     wasuser                                 md5
host    shiftroster     wasuser         127.0.0.1/32            md5
host    shiftroster     wasuser         ::1/128                 md5
```

### Step 3: Enable SSL for PostgreSQL (Optional)

```bash
# Generate self-signed certificate
sudo openssl req -new -x509 -days 365 -nodes -text \
  -out /var/lib/pgsql/15/data/server.crt \
  -keyout /var/lib/pgsql/15/data/server.key \
  -subj "/CN=localhost"

# Set permissions
sudo chown postgres:postgres /var/lib/pgsql/15/data/server.*
sudo chmod 600 /var/lib/pgsql/15/data/server.key

# Enable SSL in postgresql.conf
sudo vi /var/lib/pgsql/15/data/postgresql.conf
```

Add:
```conf
ssl = on
ssl_cert_file = 'server.crt'
ssl_key_file = 'server.key'
```

Restart PostgreSQL:
```bash
sudo systemctl restart postgresql-15
```

---

## Summary Checklist

- [ ] PostgreSQL installed and running
- [ ] Database `shiftroster` created
- [ ] User `wasuser` created with password
- [ ] Schema initialized (tables created)
- [ ] Application WAR file built
- [ ] Application deployed to WAS
- [ ] DATABASE_URL configured
- [ ] Application started successfully
- [ ] Can access application via browser
- [ ] Can login (admin/admin123)
- [ ] Automated backups configured
- [ ] Monitoring script created
- [ ] Firewall configured (if needed)
- [ ] Security hardening applied

---

## Quick Reference

### Important Paths

```
WAS Installation: /opt/IBM/WebSphere/AppServer
WAS Profile: /opt/IBM/WebSphere/AppServer/profiles/AppSrv01
WAS Logs: /opt/IBM/WebSphere/AppServer/profiles/AppSrv01/logs/server1
PostgreSQL Data: /var/lib/pgsql/15/data
PostgreSQL Logs: /var/lib/pgsql/15/data/log
Application: /opt/shiftroster
Backups: /opt/shiftroster/backups
```

### Important Commands

```bash
# PostgreSQL
sudo systemctl start postgresql-15
sudo systemctl stop postgresql-15
sudo systemctl restart postgresql-15
sudo systemctl status postgresql-15

# WAS
/opt/IBM/WebSphere/AppServer/bin/startServer.sh server1
/opt/IBM/WebSphere/AppServer/bin/stopServer.sh server1
/opt/IBM/WebSphere/AppServer/bin/serverStatus.sh -all

# Database
psql -h localhost -U wasuser -d shiftroster
pg_dump -h localhost -U wasuser -d shiftroster > backup.sql

# Monitoring
/opt/shiftroster/monitor.sh
tail -f /opt/IBM/WebSphere/AppServer/profiles/AppSrv01/logs/server1/SystemOut.log
```

---

**Deployment Complete! Your application is now running on WAS with PostgreSQL! 🎉**