# 🗓️ TSE Roster Management System - Web Edition

A comprehensive web-based shift roster management application with SQLite database persistence.

## ✨ Features

### Core Functionality
- ✅ **Team Management** - Add, view, and delete teams
- ✅ **Member Management** - Add, view, and delete team members
- ✅ **Manual Shift Assignment** - Click any cell to manually assign shifts
- ✅ **Automatic Roster Generation** - Generate complete monthly rosters automatically
- ✅ **Leave Tracking** - Request, approve, and track employee leaves
- ✅ **Availability Management** - Set member availability and preferences
- ✅ **SQLite Database** - Persistent storage that survives application restarts
- ✅ **Browser-Based Interface** - Modern, responsive web UI
- ✅ **Color-Coded Shifts** - Visual representation of different shift types

### Shift Types
| Code | Name | Color | Description |
|------|------|-------|-------------|
| PL | Planned Leave | Light Yellow | Planned leave or day off |
| WE | Weekend | Green Yellow | Weekend shift |
| WKS | Weekend Shift | Pale Green | Weekend shift |
| NS | Night Shift | Light Gray | Night shift (22:00-06:00) |
| FS | First Shift | Light Blue | Morning shift (06:00-14:00) |
| GS | General Shift | Light Salmon | General day shift (09:00-17:00) |
| SS | Second Shift | Light Golden Yellow | Evening shift (14:00-22:00) |

## 📁 Project Structure

```
ShiftRosterWeb/
├── src/
│   ├── Main.java                    # Application entry point
│   ├── database/
│   │   ├── DatabaseManager.java     # SQLite database operations
│   │   └── schema.sql               # Database schema
│   ├── models/
│   │   ├── Team.java                # Team model
│   │   ├── Member.java              # Member model
│   │   ├── ShiftType.java           # Shift type model
│   │   └── Leave.java               # Leave model
│   └── server/
│       ├── WebServer.java           # HTTP server
│       └── APIHandler.java          # REST API endpoints
├── public/
│   ├── index.html                   # Main HTML page
│   ├── css/
│   │   └── styles.css               # Application styles
│   └── js/
│       ├── api.js                   # API communication
│       ├── roster.js                # Roster management
│       └── app.js                   # Main application logic
├── lib/
│   ├── sqlite-jdbc-3.45.1.0.jar     # SQLite JDBC driver
│   └── json-20231013.jar            # JSON library
├── database/
│   └── roster.db                    # SQLite database (auto-created)
└── README.md
```

## 🚀 Setup Instructions

### Prerequisites
- Java Development Kit (JDK) 8 or higher
- Web browser (Chrome, Firefox, Safari, Edge)

### Step 1: Download Required Libraries

Download these JAR files and place them in the `lib/` directory:

1. **SQLite JDBC Driver**
   - Download: https://github.com/xerial/sqlite-jdbc/releases
   - File: `sqlite-jdbc-3.45.1.0.jar`
   - Direct link: https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.45.1.0/sqlite-jdbc-3.45.1.0.jar

2. **JSON Library**
   - Download: https://github.com/stleary/JSON-java/releases
   - File: `json-20231013.jar`
   - Direct link: https://repo1.maven.org/maven2/org/json/json/20231013/json-20231013.jar

### Step 2: Compile the Application

```bash
cd /Users/sushmitagour/Desktop/ShiftRosterWeb

# Compile all Java files
javac -cp "lib/*" -d bin src/Main.java src/database/*.java src/models/*.java src/server/*.java
```

### Step 3: Run the Application

```bash
# Run the application
java -cp "bin:lib/*" Main
```

**Note for Windows users:** Use semicolon (;) instead of colon (:)
```cmd
java -cp "bin;lib/*" Main
```

### Step 4: Access the Application

1. Open your web browser
2. Navigate to: **http://localhost:8080**
3. The application will automatically create the database on first run

## 📖 User Guide

### Getting Started

1. **Launch the Application**
   - Run the Java application as shown above
   - Open http://localhost:8080 in your browser

2. **Add Teams** (Optional - default teams are pre-loaded)
   - Go to "Teams" tab
   - Enter team name and description
   - Click "Add Team"

3. **Add Members**
   - Go to "Members" tab
   - Select a team
   - Enter member details (name, email, phone)
   - Click "Add Member"

4. **View/Create Roster**
   - Go to "Roster" tab
   - Select a month
   - Click "Load Roster" to view existing roster
   - Click "Auto Generate" to create a new roster automatically

5. **Manual Shift Assignment**
   - In the roster table, click any cell
   - Select a shift type from the modal
   - The shift is immediately saved to the database

6. **Manage Leaves**
   - Go to "Leaves" tab
   - Select member, dates, and leave type
   - Click "Request Leave"
   - Approve or reject pending leaves

### Features in Detail

#### Manual Shift Assignment
- Click any cell in the roster table
- A modal will appear with all available shift types
- Click a shift type to assign it
- Click "Remove Shift" to clear the assignment
- Changes are saved immediately to the database

#### Automatic Roster Generation
- Select a month
- Click "Auto Generate"
- The system will randomly assign shifts to all members for all days
- Existing assignments will be overwritten
- Useful for quickly creating a base roster that can be manually adjusted

#### Leave Management
- Request leaves for team members
- Track leave status (Pending, Approved, Rejected)
- Approve or reject pending leave requests
- View all leaves across all teams

#### Data Persistence
- All data is stored in SQLite database
- Database file: `database/roster.db`
- Data survives application restarts
- Can be backed up by copying the database file

## 🔧 API Endpoints

The application provides a REST API:

### Teams
- `GET /api/teams` - Get all teams
- `POST /api/teams` - Add new team
- `DELETE /api/teams?id={teamId}` - Delete team

### Members
- `GET /api/members` - Get all members
- `GET /api/members?teamId={teamId}` - Get members by team
- `POST /api/members` - Add new member
- `DELETE /api/members?id={memberId}` - Delete member

### Shifts
- `GET /api/shifts` - Get all shift types

### Roster
- `GET /api/roster?startDate={date}&endDate={date}` - Get roster
- `POST /api/roster` - Assign shift
- `DELETE /api/roster?memberId={id}&date={date}` - Remove shift
- `POST /api/generate` - Generate automatic roster

### Leaves
- `GET /api/leaves` - Get all leaves
- `POST /api/leaves` - Request leave
- `PUT /api/leaves` - Update leave status

## 🗄️ Database Schema

### Tables
1. **teams** - Team information
2. **members** - Team member details
3. **shift_types** - Available shift types (pre-populated)
4. **rosters** - Shift assignments
5. **leaves** - Leave requests and approvals
6. **availability** - Member availability preferences

## 🛠️ Troubleshooting

### Application won't start
- Check if Java is installed: `java -version`
- Ensure JAR files are in the `lib/` directory
- Check if port 8080 is available

### Database errors
- Delete `database/roster.db` to reset the database
- Check file permissions in the database directory

### Browser can't connect
- Ensure the Java application is running
- Check firewall settings
- Try http://127.0.0.1:8080 instead of localhost

### Compilation errors
- Verify all source files are present
- Check Java version (must be 8+)
- Ensure classpath includes lib directory

## 📝 Development

### Adding New Features
1. Backend: Add methods to `DatabaseManager.java`
2. API: Add endpoints in `APIHandler.java`
3. Frontend: Add functions in `app.js` or `roster.js`
4. UI: Update `index.html` and `styles.css`

### Database Backup
```bash
# Backup database
cp database/roster.db database/roster_backup_$(date +%Y%m%d).db

# Restore database
cp database/roster_backup_YYYYMMDD.db database/roster.db
```

## 🎯 Future Enhancements

Potential features to add:
- [ ] Export roster to Excel/PDF
- [ ] Email notifications for leave approvals
- [ ] Shift swap requests
- [ ] Overtime tracking
- [ ] Multi-user authentication
- [ ] Mobile app version
- [ ] Advanced scheduling algorithms
- [ ] Conflict detection
- [ ] Reporting and analytics

## 📄 License

This project is created for internal use. All rights reserved.

## 👨‍💻 Author

**Bob** - AI Software Engineer
Version 1.0 - April 2026

## 🆘 Support

For issues or questions:
1. Check the troubleshooting section
2. Review the user guide
3. Check database logs
4. Verify all dependencies are installed

---

**Enjoy managing your shift rosters! 🎉**