# 🚀 Quick Start Guide - Shift Roster Management System

## ⚡ Fastest Way to Get Started

### Step 1: Run Setup (First Time Only)
```bash
cd /Users/sushmitagour/Desktop/ShiftRosterWeb
./setup.sh
```

This will:
- Download required libraries (SQLite JDBC, JSON)
- Compile the application
- Set up directories

### Step 2: Start the Application
```bash
./run.sh
```

### Step 3: Open in Browser
Open your browser and go to:
```
http://localhost:8080
```

## 🎯 That's It!

The application is now running and ready to use!

## 📋 What You'll See

### Main Interface
- **Roster Tab** - View and manage shift assignments
- **Teams Tab** - Add/delete teams
- **Members Tab** - Add/delete team members
- **Leaves Tab** - Manage leave requests

### Quick Actions

#### Create Your First Roster
1. Click "Roster" tab
2. Select current month (pre-selected)
3. Click "Auto Generate" button
4. ✅ Done! Roster created for all members

#### Add a New Team Member
1. Click "Members" tab
2. Select a team from dropdown
3. Enter member name
4. Click "Add Member"
5. ✅ Member added!

#### Manually Assign a Shift
1. Go to "Roster" tab
2. Click any cell in the table
3. Select a shift type
4. ✅ Shift assigned and saved!

## 🔧 Troubleshooting

### Setup fails?
```bash
# Make sure you have Java installed
java -version

# If not installed, install Java JDK 8 or higher
```

### Can't access http://localhost:8080?
- Check if the application is running
- Look for "Server started successfully!" message
- Try http://127.0.0.1:8080 instead

### Port 8080 already in use?
- Stop other applications using port 8080
- Or modify the PORT in `src/server/WebServer.java`

## 💡 Pro Tips

1. **Auto-Generate First** - Generate a base roster, then manually adjust
2. **Color Codes** - Each shift type has a unique color for easy identification
3. **Click to Edit** - Click any roster cell to change the shift
4. **Database Backup** - Copy `database/roster.db` to backup your data
5. **Multiple Months** - Generate rosters for different months independently

## 📊 Default Data

The application comes with:
- **6 Shift Types** - PL, WE, NS, FS, GS, SS (pre-configured)
- **Empty Teams** - Add your own teams and members
- **SQLite Database** - All data persists between sessions

## 🆘 Need Help?

Check the full documentation:
```bash
cat README.md
```

Or view in browser after starting the app.

## 🎉 Enjoy!

You're all set to manage shift rosters efficiently!

---

**Quick Commands Reference:**
```bash
./setup.sh          # First-time setup
./run.sh            # Start application
Ctrl+C              # Stop application
```

**Browser URL:**
```
http://localhost:8080