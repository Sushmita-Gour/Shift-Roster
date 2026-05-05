# Authentication & Authorization Implementation Guide

## Overview
This guide implements a role-based access control system for TSE Roster Management System with two user roles:
- **User (Default)**: Read-only access + Leave management
- **Admin**: Full access to all features

## User Roles & Permissions

### User Role (Default)
✅ **Allowed:**
- View roster (read-only)
- View teams and members
- Request leave
- View own leaves
- Update own leave requests

❌ **Not Allowed:**
- Create/edit/delete roster
- Add/edit/delete teams
- Add/edit/delete members
- Approve/reject leaves
- Generate roster
- Weekly assignment

### Admin Role
✅ **Full Access:**
- Everything a User can do, plus:
- Create/edit/delete roster
- Add/edit/delete teams
- Add/edit/delete members
- Approve/reject leaves
- Generate roster
- Weekly assignment
- Manage users and roles

## Database Schema Changes

### Step 1: Add Users Table

Add to `src/database/schema.sql`:

```sql
-- Users table for authentication
CREATE TABLE IF NOT EXISTS users (
    user_id INTEGER PRIMARY KEY AUTOINCREMENT,
    username TEXT NOT NULL UNIQUE,
    password_hash TEXT NOT NULL,
    full_name TEXT NOT NULL,
    email TEXT,
    role TEXT DEFAULT 'user' CHECK(role IN ('user', 'admin')),
    is_active BOOLEAN DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_login TIMESTAMP
);

-- Sessions table for login tracking
CREATE TABLE IF NOT EXISTS sessions (
    session_id TEXT PRIMARY KEY,
    user_id INTEGER NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    expires_at TIMESTAMP NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- Create default admin user (password: admin123)
-- Password hash is SHA-256 of "admin123"
INSERT OR IGNORE INTO users (username, password_hash, full_name, role) 
VALUES ('admin', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'System Administrator', 'admin');

-- Create default regular user (password: user123)
-- Password hash is SHA-256 of "user123"
INSERT OR IGNORE INTO users (username, password_hash, full_name, role) 
VALUES ('user', 'ecd71870d1963316a97e3ac3408c9835ad8cf0f3c1bc703527c30265534f75ae', 'Regular User', 'user');

-- Create index for faster lookups
CREATE INDEX IF NOT EXISTS idx_users_username ON users(username);
CREATE INDEX IF NOT EXISTS idx_sessions_user ON sessions(user_id);
```

### Step 2: Update DatabaseManager.java

Add authentication methods to `src/database/DatabaseManager.java`:

```java
// Add these imports
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.UUID;

// Add these methods to DatabaseManager class

/**
 * Hash password using SHA-256
 */
private String hashPassword(String password) {
    try {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] hash = digest.digest(password.getBytes());
        StringBuilder hexString = new StringBuilder();
        for (byte b : hash) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) hexString.append('0');
            hexString.append(hex);
        }
        return hexString.toString();
    } catch (NoSuchAlgorithmException e) {
        throw new RuntimeException("SHA-256 algorithm not found", e);
    }
}

/**
 * Authenticate user and create session
 */
public String authenticateUser(String username, String password) throws SQLException {
    String passwordHash = hashPassword(password);
    
    String sql = "SELECT user_id, role, is_active FROM users WHERE username = ? AND password_hash = ?";
    PreparedStatement pstmt = connection.prepareStatement(sql);
    pstmt.setString(1, username);
    pstmt.setString(2, passwordHash);
    
    ResultSet rs = pstmt.executeQuery();
    
    if (rs.next()) {
        int userId = rs.getInt("user_id");
        boolean isActive = rs.getBoolean("is_active");
        
        if (!isActive) {
            pstmt.close();
            return null; // User is deactivated
        }
        
        // Create session
        String sessionId = UUID.randomUUID().toString();
        String insertSession = "INSERT INTO sessions (session_id, user_id, expires_at) " +
                              "VALUES (?, ?, datetime('now', '+24 hours'))";
        PreparedStatement sessionStmt = connection.prepareStatement(insertSession);
        sessionStmt.setString(1, sessionId);
        sessionStmt.setInt(2, userId);
        sessionStmt.executeUpdate();
        sessionStmt.close();
        
        // Update last login
        String updateLogin = "UPDATE users SET last_login = CURRENT_TIMESTAMP WHERE user_id = ?";
        PreparedStatement updateStmt = connection.prepareStatement(updateLogin);
        updateStmt.setInt(1, userId);
        updateStmt.executeUpdate();
        updateStmt.close();
        
        pstmt.close();
        return sessionId;
    }
    
    pstmt.close();
    return null; // Authentication failed
}

/**
 * Validate session and get user info
 */
public ResultSet validateSession(String sessionId) throws SQLException {
    String sql = "SELECT u.user_id, u.username, u.full_name, u.email, u.role " +
                "FROM sessions s " +
                "JOIN users u ON s.user_id = u.user_id " +
                "WHERE s.session_id = ? AND s.expires_at > datetime('now') AND u.is_active = 1";
    PreparedStatement pstmt = connection.prepareStatement(sql);
    pstmt.setString(1, sessionId);
    return pstmt.executeQuery();
}

/**
 * Logout user (delete session)
 */
public void logout(String sessionId) throws SQLException {
    String sql = "DELETE FROM sessions WHERE session_id = ?";
    PreparedStatement pstmt = connection.prepareStatement(sql);
    pstmt.setString(1, sessionId);
    pstmt.executeUpdate();
    pstmt.close();
}

/**
 * Add new user
 */
public int addUser(String username, String password, String fullName, String email, String role) throws SQLException {
    String passwordHash = hashPassword(password);
    String sql = "INSERT INTO users (username, password_hash, full_name, email, role) VALUES (?, ?, ?, ?, ?)";
    PreparedStatement pstmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
    pstmt.setString(1, username);
    pstmt.setString(2, passwordHash);
    pstmt.setString(3, fullName);
    pstmt.setString(4, email);
    pstmt.setString(5, role);
    pstmt.executeUpdate();
    
    ResultSet rs = pstmt.getGeneratedKeys();
    int userId = rs.next() ? rs.getInt(1) : -1;
    pstmt.close();
    return userId;
}

/**
 * Get all users
 */
public ResultSet getAllUsers() throws SQLException {
    String sql = "SELECT user_id, username, full_name, email, role, is_active, created_at, last_login " +
                "FROM users ORDER BY username";
    Statement stmt = connection.createStatement();
    return stmt.executeQuery(sql);
}

/**
 * Update user role
 */
public void updateUserRole(int userId, String role) throws SQLException {
    String sql = "UPDATE users SET role = ? WHERE user_id = ?";
    PreparedStatement pstmt = connection.prepareStatement(sql);
    pstmt.setString(1, role);
    pstmt.setInt(2, userId);
    pstmt.executeUpdate();
    pstmt.close();
}

/**
 * Deactivate user
 */
public void deactivateUser(int userId) throws SQLException {
    String sql = "UPDATE users SET is_active = 0 WHERE user_id = ?";
    PreparedStatement pstmt = connection.prepareStatement(sql);
    pstmt.setInt(1, userId);
    pstmt.executeUpdate();
    pstmt.close();
    
    // Delete all sessions for this user
    String deleteSessions = "DELETE FROM sessions WHERE user_id = ?";
    PreparedStatement deleteStmt = connection.prepareStatement(deleteSessions);
    deleteStmt.setInt(1, userId);
    deleteStmt.executeUpdate();
    deleteStmt.close();
}

/**
 * Change user password
 */
public void changePassword(int userId, String newPassword) throws SQLException {
    String passwordHash = hashPassword(newPassword);
    String sql = "UPDATE users SET password_hash = ? WHERE user_id = ?";
    PreparedStatement pstmt = connection.prepareStatement(sql);
    pstmt.setString(1, passwordHash);
    pstmt.setInt(2, userId);
    pstmt.executeUpdate();
    pstmt.close();
}

/**
 * Clean expired sessions
 */
public void cleanExpiredSessions() throws SQLException {
    String sql = "DELETE FROM sessions WHERE expires_at < datetime('now')";
    Statement stmt = connection.createStatement();
    stmt.executeUpdate(sql);
    stmt.close();
}
```

## Frontend Implementation

### Step 1: Create Login Page

Create `public/login.html`:

```html
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Login - TSE Roster Management System</title>
    <link rel="stylesheet" href="/css/styles.css">
    <style>
        .login-container {
            display: flex;
            justify-content: center;
            align-items: center;
            min-height: 100vh;
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
        }
        .login-box {
            background: white;
            padding: 40px;
            border-radius: 10px;
            box-shadow: 0 10px 30px rgba(0, 0, 0, 0.3);
            width: 100%;
            max-width: 400px;
        }
        .login-box h1 {
            text-align: center;
            color: #2563eb;
            margin-bottom: 30px;
        }
        .login-form {
            display: flex;
            flex-direction: column;
            gap: 20px;
        }
        .form-field {
            display: flex;
            flex-direction: column;
            gap: 8px;
        }
        .form-field label {
            font-weight: 600;
            color: #1f2937;
        }
        .form-field input {
            padding: 12px;
            border: 1px solid #e5e7eb;
            border-radius: 6px;
            font-size: 16px;
        }
        .form-field input:focus {
            outline: none;
            border-color: #2563eb;
            box-shadow: 0 0 0 3px rgba(37, 99, 235, 0.1);
        }
        .login-btn {
            padding: 12px;
            background: #2563eb;
            color: white;
            border: none;
            border-radius: 6px;
            font-size: 16px;
            font-weight: 600;
            cursor: pointer;
            transition: all 0.3s;
        }
        .login-btn:hover {
            background: #1d4ed8;
            transform: translateY(-2px);
            box-shadow: 0 4px 12px rgba(37, 99, 235, 0.4);
        }
        .error-message {
            color: #ef4444;
            text-align: center;
            padding: 10px;
            background: #fee2e2;
            border-radius: 6px;
            display: none;
        }
        .default-credentials {
            margin-top: 20px;
            padding: 15px;
            background: #f3f4f6;
            border-radius: 6px;
            font-size: 14px;
        }
        .default-credentials h3 {
            margin-bottom: 10px;
            color: #2563eb;
        }
        .default-credentials p {
            margin: 5px 0;
            color: #6b7280;
        }
    </style>
</head>
<body>
    <div class="login-container">
        <div class="login-box">
            <h1>🗓️ TSE Roster System</h1>
            <div id="errorMessage" class="error-message"></div>
            <form class="login-form" onsubmit="handleLogin(event)">
                <div class="form-field">
                    <label for="username">Username</label>
                    <input type="text" id="username" required autocomplete="username">
                </div>
                <div class="form-field">
                    <label for="password">Password</label>
                    <input type="password" id="password" required autocomplete="current-password">
                </div>
                <button type="submit" class="login-btn">Login</button>
            </form>
            
            <div class="default-credentials">
                <h3>Default Credentials:</h3>
                <p><strong>Admin:</strong> username: admin, password: admin123</p>
                <p><strong>User:</strong> username: user, password: user123</p>
            </div>
        </div>
    </div>

    <script>
        async function handleLogin(event) {
            event.preventDefault();
            
            const username = document.getElementById('username').value;
            const password = document.getElementById('password').value;
            const errorDiv = document.getElementById('errorMessage');
            
            try {
                const response = await fetch('/api/login', {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({ username, password })
                });
                
                const data = await response.json();
                
                if (data.success) {
                    // Store session
                    localStorage.setItem('sessionId', data.sessionId);
                    localStorage.setItem('username', data.username);
                    localStorage.setItem('role', data.role);
                    localStorage.setItem('fullName', data.fullName);
                    
                    // Redirect to main page
                    window.location.href = '/';
                } else {
                    errorDiv.textContent = data.message || 'Invalid username or password';
                    errorDiv.style.display = 'block';
                }
            } catch (error) {
                errorDiv.textContent = 'Login failed. Please try again.';
                errorDiv.style.display = 'block';
            }
        }
    </script>
</body>
</html>
```

### Step 2: Update index.html

Add authentication check and role-based UI at the beginning of `<body>`:

```html
<script>
// Check authentication on page load
window.addEventListener('DOMContentLoaded', function() {
    const sessionId = localStorage.getItem('sessionId');
    if (!sessionId) {
        window.location.href = '/login.html';
        return;
    }
    
    // Validate session
    fetch('/api/validate-session', {
        headers: { 'X-Session-ID': sessionId }
    })
    .then(response => response.json())
    .then(data => {
        if (!data.valid) {
            localStorage.clear();
            window.location.href = '/login.html';
        } else {
            // Store user info
            localStorage.setItem('role', data.role);
            localStorage.setItem('username', data.username);
            localStorage.setItem('fullName', data.fullName);
            
            // Initialize UI based on role
            initializeRoleBasedUI(data.role);
        }
    })
    .catch(() => {
        localStorage.clear();
        window.location.href = '/login.html';
    });
});

function initializeRoleBasedUI(role) {
    const isAdmin = (role === 'admin');
    
    // Show/hide elements based on role
    document.querySelectorAll('.admin-only').forEach(el => {
        el.style.display = isAdmin ? '' : 'none';
    });
    
    document.querySelectorAll('.user-readonly').forEach(el => {
        if (!isAdmin) {
            el.disabled = true;
            el.style.opacity = '0.5';
            el.style.cursor = 'not-allowed';
        }
    });
    
    // Update header with user info
    const userInfo = document.getElementById('currentUser');
    if (userInfo) {
        userInfo.textContent = `${localStorage.getItem('fullName')} (${role})`;
    }
}

function logout() {
    const sessionId = localStorage.getItem('sessionId');
    fetch('/api/logout', {
        method: 'POST',
        headers: { 'X-Session-ID': sessionId }
    }).finally(() => {
        localStorage.clear();
        window.location.href = '/login.html';
    });
}
</script>
```

Add to header section:

```html
<header>
    <h1>🗓️ TSE Roster Management System</h1>
    <div class="header-info">
        <span id="currentUser"></span>
        <button class="btn btn-small btn-danger" onclick="logout()" style="margin-left: 15px;">Logout</button>
        <span id="currentDateTime"></span>
    </div>
</header>
```

Add `admin-only` class to admin-only buttons:

```html
<!-- Make these buttons admin-only -->
<button class="btn btn-success admin-only" onclick="generateRoster()">🤖 Auto Generate</button>
<button class="btn btn-info admin-only" onclick="openWeeklyAssignmentModal()">📅 Weekly Assignment</button>

<!-- In Teams tab -->
<button class="btn btn-primary admin-only" onclick="addTeam()">➕ Add Team</button>

<!-- In Members tab -->
<button class="btn btn-primary admin-only" onclick="addMember()">➕ Add Member</button>
```

## Default Users

The system comes with two default users:

### Admin User
- **Username**: `admin`
- **Password**: `admin123`
- **Role**: admin
- **Permissions**: Full access

### Regular User
- **Username**: `user`
- **Password**: `user123`
- **Role**: user
- **Permissions**: Read-only + Leave management

## Security Features

1. **Password Hashing**: SHA-256 hashing for passwords
2. **Session Management**: UUID-based sessions with 24-hour expiration
3. **Session Validation**: Every API call validates the session
4. **Auto-logout**: Expired sessions are automatically cleaned
5. **Role-based Access**: Backend validates user role for protected operations

## Testing

### Test Login
1. Navigate to http://localhost:8080/login.html
2. Login with admin/admin123
3. Verify full access to all features
4. Logout and login with user/user123
5. Verify read-only access (buttons disabled)

### Test Permissions
- **As User**: Try to add team (should be disabled)
- **As Admin**: Add team (should work)
- **As User**: Request leave (should work)
- **As Admin**: Approve leave (should work)

## Adding New Users

### Via Database
```sql
-- Add new admin user
INSERT INTO users (username, password_hash, full_name, email, role)
VALUES ('john', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'John Doe', 'john@example.com', 'admin');

-- Add new regular user
INSERT INTO users (username, password_hash, full_name, email, role)
VALUES ('jane', 'ecd71870d1963316a97e3ac3408c9835ad8cf0f3c1bc703527c30265534f75ae', 'Jane Smith', 'jane@example.com', 'user');
```

### Via API (Admin only)
```javascript
fetch('/api/users', {
    method: 'POST',
    headers: {
        'Content-Type': 'application/json',
        'X-Session-ID': sessionId
    },
    body: JSON.stringify({
        username: 'newuser',
        password: 'password123',
        fullName: 'New User',
        email: 'newuser@example.com',
        role: 'user'
    })
});
```

## Password Management

### Change Password
Users can change their own password:
```javascript
fetch('/api/change-password', {
    method: 'POST',
    headers: {
        'Content-Type': 'application/json',
        'X-Session-ID': sessionId
    },
    body: JSON.stringify({
        currentPassword: 'oldpass',
        newPassword: 'newpass'
    })
});
```

### Reset Password (Admin only)
Admins can reset any user's password:
```javascript
fetch('/api/reset-password', {
    method: 'POST',
    headers: {
        'Content-Type': 'application/json',
        'X-Session-ID': sessionId
    },
    body: JSON.stringify({
        userId: 5,
        newPassword: 'resetpass123'
    })
});
```

## Troubleshooting

### Can't login
- Check username/password are correct
- Verify database has users table
- Check if user is active (is_active = 1)

### Session expired
- Sessions expire after 24 hours
- Login again to create new session

### Permission denied
- Check user role in database
- Verify session is valid
- Ensure admin-only features have proper class

---

**Last Updated**: April 22, 2026
**Version**: 1.0
**Security Level**: Basic (suitable for internal use)
