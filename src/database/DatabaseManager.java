package database;

import java.sql.*;
import java.io.*;
import java.nio.file.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.UUID;
import java.text.SimpleDateFormat;
import java.text.ParseException;

/**
 * Database Manager for PostgreSQL and DB2 operations
 * Handles all database connections and operations
 */
public class DatabaseManager {
    private static DatabaseManager instance;
    private Connection connection;
    
    /**
     * Helper method to convert string date to SQL Date for PostgreSQL compatibility
     */
    private java.sql.Date toSqlDate(String dateString) throws SQLException {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            java.util.Date utilDate = sdf.parse(dateString);
            return new java.sql.Date(utilDate.getTime());
        } catch (ParseException e) {
            throw new SQLException("Invalid date format: " + dateString + ". Expected yyyy-MM-dd", e);
        }
    }
    
    /**
     * Helper method to set date parameter - uses setDate for PostgreSQL, setString for SQLite
     */
    private void setDateParameter(PreparedStatement pstmt, int parameterIndex, String dateString) throws SQLException {
        // Both PostgreSQL and DB2 use setDate
        pstmt.setDate(parameterIndex, toSqlDate(dateString));
    }
    
    private String getSchemaPath() {
        // Both PostgreSQL and DB2 use the same schema file
        return "src/database/schema.sql";
    }
    
    private DatabaseManager() {
        try {
            // Load JDBC driver (PostgreSQL or DB2)
            Class.forName(DatabaseConfig.getDriverClass());
            
            // Print configuration
            DatabaseConfig.printConfig();
            
            // Connect to database
            String jdbcUrl = DatabaseConfig.getJdbcUrl();
            String username = DatabaseConfig.getUsername();
            String password = DatabaseConfig.getPassword();
            
            if (username != null && password != null) {
                connection = DriverManager.getConnection(jdbcUrl, username, password);
            } else {
                connection = DriverManager.getConnection(jdbcUrl);
            }
            connection.setAutoCommit(true);
            
            // Initialize schema
            initializeSchema();
            
            System.out.println("✅ Database connected successfully");
        } catch (Exception e) {
            System.err.println("❌ Database connection failed: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to connect to database", e);
        }
    }
    
    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }
    
    public Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                String jdbcUrl = DatabaseConfig.getJdbcUrl();
                String username = DatabaseConfig.getUsername();
                String password = DatabaseConfig.getPassword();
                
                if (username != null && password != null) {
                    connection = DriverManager.getConnection(jdbcUrl, username, password);
                } else {
                    connection = DriverManager.getConnection(jdbcUrl);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return connection;
    }
    
    private void initializeSchema() {
        try {
            String schemaPath = getSchemaPath();
            String schema = new String(Files.readAllBytes(Paths.get(schemaPath)));
            
            StringBuilder cleanedSchema = new StringBuilder();
            for (String line : schema.split("\n")) {
                String trimmedLine = line.trim();
                if (!trimmedLine.startsWith("--")) {
                    cleanedSchema.append(line).append("\n");
                }
            }

            String[] statements = cleanedSchema.toString().split(";");

            Statement stmt = connection.createStatement();
            for (String sql : statements) {
                sql = sql.trim();
                if (sql.isEmpty()) {
                    continue;
                }

                try {
                    stmt.execute(sql);
                } catch (SQLException e) {
                    if (!e.getMessage().contains("already exists")) {
                        System.err.println("⚠️  SQL Warning: " + e.getMessage());
                    }
                }
            }
            stmt.close();
            System.out.println("✅ Database schema initialized");
        } catch (Exception e) {
            System.err.println("❌ Schema initialization failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    // Team Operations
    public ResultSet getAllTeams() throws SQLException {
        String sql = "SELECT * FROM teams ORDER BY team_name";
        Statement stmt = connection.createStatement();
        return stmt.executeQuery(sql);
    }
    
    public int addTeam(String teamName, String description) throws SQLException {
        String sql = "INSERT INTO teams (team_name, description) VALUES (?, ?)";
        PreparedStatement pstmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        pstmt.setString(1, teamName);
        pstmt.setString(2, description);
        pstmt.executeUpdate();
        
        ResultSet rs = pstmt.getGeneratedKeys();
        int teamId = rs.next() ? rs.getInt(1) : -1;
        pstmt.close();
        return teamId;
    }
    
    public void updateTeam(int teamId, String teamName, String description) throws SQLException {
        String sql = "UPDATE teams SET team_name = ?, description = ? WHERE team_id = ?";
        PreparedStatement pstmt = connection.prepareStatement(sql);
        pstmt.setString(1, teamName);
        pstmt.setString(2, description);
        pstmt.setInt(3, teamId);
        pstmt.executeUpdate();
        pstmt.close();
    }
    
    public void deleteTeam(int teamId) throws SQLException {
        String sql = "DELETE FROM teams WHERE team_id = ?";
        PreparedStatement pstmt = connection.prepareStatement(sql);
        pstmt.setInt(1, teamId);
        pstmt.executeUpdate();
        pstmt.close();
    }
    
    // Member Operations
    public ResultSet getAllMembers() throws SQLException {
        String sql = "SELECT m.*, t.team_name FROM members m " +
                    "JOIN teams t ON m.team_id = t.team_id " +
                    "WHERE m.is_active = TRUE ORDER BY t.team_name, m.member_name";
        Statement stmt = connection.createStatement();
        return stmt.executeQuery(sql);
    }
    
    public ResultSet getMembersByTeam(int teamId) throws SQLException {
        String sql = "SELECT m.*, t.team_name FROM members m " +
                    "JOIN teams t ON m.team_id = t.team_id " +
                    "WHERE m.team_id = ? AND m.is_active = TRUE ORDER BY m.member_name";
        PreparedStatement pstmt = connection.prepareStatement(sql);
        pstmt.setInt(1, teamId);
        return pstmt.executeQuery();
    }
    
    public int addMember(int teamId, String memberName, String email, String phone) throws SQLException {
        String sql = "INSERT INTO members (team_id, member_name, email, phone) VALUES (?, ?, ?, ?)";
        PreparedStatement pstmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        pstmt.setInt(1, teamId);
        pstmt.setString(2, memberName);
        pstmt.setString(3, email);
        pstmt.setString(4, phone);
        pstmt.executeUpdate();
        
        ResultSet rs = pstmt.getGeneratedKeys();
        int memberId = rs.next() ? rs.getInt(1) : -1;
        pstmt.close();
        return memberId;
    }
    
    public void deleteMember(int memberId) throws SQLException {
        String sql = "UPDATE members SET is_active = FALSE WHERE member_id = ?";
        PreparedStatement pstmt = connection.prepareStatement(sql);
        pstmt.setInt(1, memberId);
        pstmt.executeUpdate();
        pstmt.close();
    }
    
    public void linkMemberToUser(int memberId, int userId) throws SQLException {
        String sql = "UPDATE members SET user_id = ? WHERE member_id = ?";
        PreparedStatement pstmt = connection.prepareStatement(sql);
        pstmt.setInt(1, userId);
        pstmt.setInt(2, memberId);
        pstmt.executeUpdate();
        pstmt.close();
    }
    
    // Shift Type Operations
    public ResultSet getAllShiftTypes() throws SQLException {
        String sql = "SELECT * FROM shift_types ORDER BY shift_code";
        Statement stmt = connection.createStatement();
        return stmt.executeQuery(sql);
    }
    
    // Roster Operations
    public ResultSet getRosterByDateRange(String startDate, String endDate) throws SQLException {
        String sql = "SELECT r.*, m.member_name, t.team_name, s.shift_code, s.shift_name, s.shift_color " +
                    "FROM rosters r " +
                    "JOIN members m ON r.member_id = m.member_id " +
                    "JOIN teams t ON m.team_id = t.team_id " +
                    "JOIN shift_types s ON r.shift_id = s.shift_id " +
                    "WHERE r.shift_date BETWEEN ? AND ? " +
                    "ORDER BY r.shift_date, t.team_name, m.member_name";
        PreparedStatement pstmt = connection.prepareStatement(sql);
        setDateParameter(pstmt, 1, startDate);
        setDateParameter(pstmt, 2, endDate);
        return pstmt.executeQuery();
    }
    
    public void assignShift(int memberId, String date, int shiftId, boolean isManual, String notes) throws SQLException {
        String sql;
        if (DatabaseConfig.isPostgreSQLConfigured()) {
            sql = "INSERT INTO rosters (member_id, shift_date, shift_id, is_manual, notes, updated_at) " +
                  "VALUES (?, ?, ?, ?, ?, CURRENT_TIMESTAMP) " +
                  "ON CONFLICT (member_id, shift_date) " +
                  "DO UPDATE SET shift_id = EXCLUDED.shift_id, is_manual = EXCLUDED.is_manual, " +
                  "notes = EXCLUDED.notes, updated_at = CURRENT_TIMESTAMP";
        } else {
            sql = "INSERT OR REPLACE INTO rosters (member_id, shift_date, shift_id, is_manual, notes, updated_at) " +
                  "VALUES (?, ?, ?, ?, ?, datetime('now'))";
        }
        PreparedStatement pstmt = connection.prepareStatement(sql);
        pstmt.setInt(1, memberId);
        setDateParameter(pstmt, 2, date);
        pstmt.setInt(3, shiftId);
        pstmt.setBoolean(4, isManual);
        pstmt.setString(5, notes);
        pstmt.executeUpdate();
        pstmt.close();
    }
    
    public void deleteRosterEntry(int memberId, String date) throws SQLException {
        String sql = "DELETE FROM rosters WHERE member_id = ? AND shift_date = ?";
        PreparedStatement pstmt = connection.prepareStatement(sql);
        pstmt.setInt(1, memberId);
        setDateParameter(pstmt, 2, date);
        pstmt.executeUpdate();
        pstmt.close();
    }
    
    // Leave Operations
    public ResultSet getAllLeaves() throws SQLException {
        String sql = "SELECT l.*, m.member_name, m.user_id, t.team_name " +
                    "FROM leaves l " +
                    "JOIN members m ON l.member_id = m.member_id " +
                    "JOIN teams t ON m.team_id = t.team_id " +
                    "ORDER BY l.start_date DESC";
        Statement stmt = connection.createStatement();
        return stmt.executeQuery(sql);
    }
    
    public ResultSet getLeavesByMember(int memberId) throws SQLException {
        String sql = "SELECT * FROM leaves WHERE member_id = ? ORDER BY start_date DESC";
        PreparedStatement pstmt = connection.prepareStatement(sql);
        pstmt.setInt(1, memberId);
        return pstmt.executeQuery();
    }
    
    /**
     * Check if a member has overlapping leaves for the given date range
     */
    public boolean hasOverlappingLeave(int memberId, String startDate, String endDate) throws SQLException {
        String sql = "SELECT COUNT(*) FROM leaves WHERE member_id = ? AND " +
                     "((start_date <= ? AND end_date >= ?) OR " +
                     "(start_date <= ? AND end_date >= ?) OR " +
                     "(start_date >= ? AND end_date <= ?))";
        PreparedStatement pstmt = connection.prepareStatement(sql);
        pstmt.setInt(1, memberId);
        setDateParameter(pstmt, 2, endDate);
        setDateParameter(pstmt, 3, endDate);
        setDateParameter(pstmt, 4, startDate);
        setDateParameter(pstmt, 5, startDate);
        setDateParameter(pstmt, 6, startDate);
        setDateParameter(pstmt, 7, endDate);
        
        ResultSet rs = pstmt.executeQuery();
        boolean hasOverlap = rs.next() && rs.getInt(1) > 0;
        pstmt.close();
        return hasOverlap;
    }
    
    /**
     * Check if a member has overlapping leaves excluding a specific leave ID (for updates)
     */
    public boolean hasOverlappingLeaveExcluding(int memberId, String startDate, String endDate, int excludeLeaveId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM leaves WHERE member_id = ? AND leave_id != ? AND " +
                     "((start_date <= ? AND end_date >= ?) OR " +
                     "(start_date <= ? AND end_date >= ?) OR " +
                     "(start_date >= ? AND end_date <= ?))";
        PreparedStatement pstmt = connection.prepareStatement(sql);
        pstmt.setInt(1, memberId);
        pstmt.setInt(2, excludeLeaveId);
        setDateParameter(pstmt, 3, endDate);
        setDateParameter(pstmt, 4, endDate);
        setDateParameter(pstmt, 5, startDate);
        setDateParameter(pstmt, 6, startDate);
        setDateParameter(pstmt, 7, startDate);
        setDateParameter(pstmt, 8, endDate);
        
        ResultSet rs = pstmt.executeQuery();
        boolean hasOverlap = rs.next() && rs.getInt(1) > 0;
        pstmt.close();
        return hasOverlap;
    }
    
    /**
     * Get the shift_id for Leave shift type
     */
    private int getLeaveShiftId() throws SQLException {
        String sql = "SELECT shift_id FROM shift_types WHERE shift_code = 'L' LIMIT 1";
        Statement stmt = connection.createStatement();
        ResultSet rs = stmt.executeQuery(sql);
        int leaveShiftId = 1; // Default to 1 if not found
        if (rs.next()) {
            leaveShiftId = rs.getInt("shift_id");
        }
        rs.close();
        stmt.close();
        return leaveShiftId;
    }
    
    /**
     * Sync leave to roster table - adds roster entries for each day of the leave
     */
    private void syncLeaveToRoster(int memberId, String startDate, String endDate) throws SQLException {
        int leaveShiftId = getLeaveShiftId();
        
        String sql;
        if (DatabaseConfig.isPostgreSQLConfigured()) {
            sql = "INSERT INTO rosters (member_id, shift_date, shift_id, is_manual, notes, updated_at) " +
                  "VALUES (?, ?, ?, TRUE, 'Leave', CURRENT_TIMESTAMP) " +
                  "ON CONFLICT (member_id, shift_date) " +
                  "DO UPDATE SET shift_id = EXCLUDED.shift_id, is_manual = TRUE, " +
                  "notes = 'Leave', updated_at = CURRENT_TIMESTAMP";
        } else {
            sql = "INSERT OR REPLACE INTO rosters (member_id, shift_date, shift_id, is_manual, notes, updated_at) " +
                  "VALUES (?, ?, ?, 1, 'Leave', datetime('now'))";
        }
        
        PreparedStatement pstmt = connection.prepareStatement(sql);
        
        // Parse dates and iterate through each day
        java.sql.Date start = java.sql.Date.valueOf(startDate);
        java.sql.Date end = java.sql.Date.valueOf(endDate);
        
        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.setTime(start);
        
        while (!cal.getTime().after(end)) {
            String currentDate = new java.sql.Date(cal.getTimeInMillis()).toString();
            pstmt.setInt(1, memberId);
            setDateParameter(pstmt, 2, currentDate);
            pstmt.setInt(3, leaveShiftId);
            pstmt.executeUpdate();
            cal.add(java.util.Calendar.DATE, 1);
        }
        
        pstmt.close();
    }
    
    /**
     * Remove leave entries from roster table
     */
    private void removeLeaveFromRoster(int memberId, String startDate, String endDate) throws SQLException {
        int leaveShiftId = getLeaveShiftId();
        
        String sql = "DELETE FROM rosters WHERE member_id = ? AND shift_date >= ? AND shift_date <= ? AND shift_id = ?";
        PreparedStatement pstmt = connection.prepareStatement(sql);
        pstmt.setInt(1, memberId);
        setDateParameter(pstmt, 2, startDate);
        setDateParameter(pstmt, 3, endDate);
        pstmt.setInt(4, leaveShiftId);
        int deletedRows = pstmt.executeUpdate();
        pstmt.close();
        
        System.out.println("✅ Removed " + deletedRows + " leave entries from roster table");
    }
    
    public int addLeave(int memberId, String leaveType, String startDate, String endDate, String reason) throws SQLException {
        // Check for overlapping leaves
        if (hasOverlappingLeave(memberId, startDate, endDate)) {
            throw new SQLException("This member already has a leave planned for overlapping dates");
        }
        
        String sql = "INSERT INTO leaves (member_id, leave_type, start_date, end_date, reason) VALUES (?, ?, ?, ?, ?)";
        PreparedStatement pstmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        pstmt.setInt(1, memberId);
        pstmt.setString(2, leaveType);
        setDateParameter(pstmt, 3, startDate);
        setDateParameter(pstmt, 4, endDate);
        pstmt.setString(5, reason);
        pstmt.executeUpdate();
        
        ResultSet rs = pstmt.getGeneratedKeys();
        int leaveId = rs.next() ? rs.getInt(1) : -1;
        pstmt.close();
        
        // Sync to roster table
        syncLeaveToRoster(memberId, startDate, endDate);
        System.out.println("✅ Leave synced to roster table");
        
        return leaveId;
    }
    
    public void updateLeaveStatus(int leaveId, String status, String approvedBy) throws SQLException {
        String sql;
        if (DatabaseConfig.isPostgreSQLConfigured()) {
            sql = "UPDATE leaves SET status = ?, approved_by = ?, approved_at = CURRENT_TIMESTAMP WHERE leave_id = ?";
        } else {
            sql = "UPDATE leaves SET status = ?, approved_by = ?, approved_at = datetime('now') WHERE leave_id = ?";
        }
        PreparedStatement pstmt = connection.prepareStatement(sql);
        pstmt.setString(1, status);
        pstmt.setString(2, approvedBy);
        pstmt.setInt(3, leaveId);
        pstmt.executeUpdate();
        pstmt.close();
    }
    
    public void updateLeave(int leaveId, String leaveType, String startDate, String endDate, String reason) throws SQLException {
        // First, get the member_id and old dates for this leave
        String getMemberSql = "SELECT member_id, start_date, end_date FROM leaves WHERE leave_id = ?";
        PreparedStatement getMemberStmt = connection.prepareStatement(getMemberSql);
        getMemberStmt.setInt(1, leaveId);
        ResultSet rs = getMemberStmt.executeQuery();
        
        if (!rs.next()) {
            getMemberStmt.close();
            throw new SQLException("Leave not found");
        }
        
        int memberId = rs.getInt("member_id");
        String oldStartDate = rs.getString("start_date");
        String oldEndDate = rs.getString("end_date");
        getMemberStmt.close();
        
        // Check for overlapping leaves (excluding this leave)
        if (hasOverlappingLeaveExcluding(memberId, startDate, endDate, leaveId)) {
            throw new SQLException("This member already has a leave planned for overlapping dates");
        }
        
        // Remove old roster entries
        removeLeaveFromRoster(memberId, oldStartDate, oldEndDate);
        
        // Update the leave
        String sql = "UPDATE leaves SET leave_type = ?, start_date = ?, end_date = ?, reason = ? WHERE leave_id = ?";
        PreparedStatement pstmt = connection.prepareStatement(sql);
        pstmt.setString(1, leaveType);
        setDateParameter(pstmt, 2, startDate);
        setDateParameter(pstmt, 3, endDate);
        pstmt.setString(4, reason);
        pstmt.setInt(5, leaveId);
        pstmt.executeUpdate();
        pstmt.close();
        
        // Add new roster entries
        syncLeaveToRoster(memberId, startDate, endDate);
        System.out.println("✅ Leave update synced to roster table");
    }
    
    public void deleteLeave(int leaveId) throws SQLException {
        // First, get the member_id and dates for this leave
        String getLeaveInfoSql = "SELECT member_id, start_date, end_date FROM leaves WHERE leave_id = ?";
        PreparedStatement getInfoStmt = connection.prepareStatement(getLeaveInfoSql);
        getInfoStmt.setInt(1, leaveId);
        ResultSet rs = getInfoStmt.executeQuery();
        
        if (rs.next()) {
            int memberId = rs.getInt("member_id");
            String startDate = rs.getString("start_date");
            String endDate = rs.getString("end_date");
            
            // Remove from roster table
            removeLeaveFromRoster(memberId, startDate, endDate);
            System.out.println("✅ Leave removed from roster table");
        }
        getInfoStmt.close();
        
        // Delete the leave
        String sql = "DELETE FROM leaves WHERE leave_id = ?";
        PreparedStatement pstmt = connection.prepareStatement(sql);
        pstmt.setInt(1, leaveId);
        pstmt.executeUpdate();
        pstmt.close();
    }
    
    // Availability Operations
    public ResultSet getAvailability(int memberId, String date) throws SQLException {
        String sql = "SELECT * FROM availability WHERE member_id = ? AND date = ?";
        PreparedStatement pstmt = connection.prepareStatement(sql);
        pstmt.setInt(1, memberId);
        setDateParameter(pstmt, 2, date);
        return pstmt.executeQuery();
    }
    
    public void setAvailability(int memberId, String date, boolean isAvailable, Integer preferredShiftId, String notes) throws SQLException {
        String sql;
        if (DatabaseConfig.isPostgreSQLConfigured()) {
            sql = "INSERT INTO availability (member_id, date, is_available, preferred_shift_id, notes) " +
                  "VALUES (?, ?, ?, ?, ?) " +
                  "ON CONFLICT (member_id, date) " +
                  "DO UPDATE SET is_available = EXCLUDED.is_available, " +
                  "preferred_shift_id = EXCLUDED.preferred_shift_id, notes = EXCLUDED.notes";
        } else {
            sql = "INSERT OR REPLACE INTO availability (member_id, date, is_available, preferred_shift_id, notes) " +
                  "VALUES (?, ?, ?, ?, ?)";
        }
        PreparedStatement pstmt = connection.prepareStatement(sql);
        pstmt.setInt(1, memberId);
        setDateParameter(pstmt, 2, date);
        pstmt.setBoolean(3, isAvailable);
        if (preferredShiftId != null) {
            pstmt.setInt(4, preferredShiftId);
        } else {
            pstmt.setNull(4, Types.INTEGER);
        }
        pstmt.setString(5, notes);
        pstmt.executeUpdate();
        pstmt.close();
    }
    
    // Authentication Operations
    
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
            String insertSession;
            if (DatabaseConfig.isPostgreSQLConfigured()) {
                insertSession = "INSERT INTO sessions (session_id, user_id, expires_at) " +
                              "VALUES (?, ?, CURRENT_TIMESTAMP + INTERVAL '24 hours')";
            } else {
                insertSession = "INSERT INTO sessions (session_id, user_id, expires_at) " +
                              "VALUES (?, ?, datetime('now', '+24 hours'))";
            }
            PreparedStatement sessionStmt = connection.prepareStatement(insertSession);
            sessionStmt.setString(1, sessionId);
            sessionStmt.setInt(2, userId);
            sessionStmt.executeUpdate();
            sessionStmt.close();
            
            // Update last login
            String updateLogin;
            if (DatabaseConfig.isPostgreSQLConfigured()) {
                updateLogin = "UPDATE users SET last_login = CURRENT_TIMESTAMP WHERE user_id = ?";
            } else {
                updateLogin = "UPDATE users SET last_login = datetime('now') WHERE user_id = ?";
            }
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
        String sql;
        if (DatabaseConfig.isPostgreSQLConfigured()) {
            sql = "SELECT u.user_id, u.username, u.full_name, u.email, u.role, m.team_id " +
                  "FROM sessions s " +
                  "JOIN users u ON s.user_id = u.user_id " +
                  "LEFT JOIN members m ON u.user_id = m.user_id " +
                  "WHERE s.session_id = ? AND s.expires_at > CURRENT_TIMESTAMP AND u.is_active = TRUE";
        } else {
            sql = "SELECT u.user_id, u.username, u.full_name, u.email, u.role, m.team_id " +
                  "FROM sessions s " +
                  "JOIN users u ON s.user_id = u.user_id " +
                  "LEFT JOIN members m ON u.user_id = m.user_id " +
                  "WHERE s.session_id = ? AND s.expires_at > datetime('now') AND u.is_active = 1";
        }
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
     * Add new user and create corresponding member
     */
    public int addUser(String username, String password, String fullName, String email, String phone, int teamId, String role) throws SQLException {
        String passwordHash = hashPassword(password);
        
        // Insert user
        String userSql = "INSERT INTO users (username, password_hash, full_name, email, role) VALUES (?, ?, ?, ?, ?)";
        PreparedStatement userStmt = connection.prepareStatement(userSql, Statement.RETURN_GENERATED_KEYS);
        userStmt.setString(1, username);
        userStmt.setString(2, passwordHash);
        userStmt.setString(3, fullName);
        userStmt.setString(4, email);
        userStmt.setString(5, role);
        userStmt.executeUpdate();
        
        ResultSet rs = userStmt.getGeneratedKeys();
        int userId = rs.next() ? rs.getInt(1) : -1;
        userStmt.close();
        
        // Insert corresponding member linked to this user
        if (userId > 0) {
            String memberSql = "INSERT INTO members (team_id, member_name, email, phone, user_id) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement memberStmt = connection.prepareStatement(memberSql);
            memberStmt.setInt(1, teamId);
            memberStmt.setString(2, fullName);
            memberStmt.setString(3, email);
            memberStmt.setString(4, phone);
            memberStmt.setInt(5, userId);
            memberStmt.executeUpdate();
            memberStmt.close();
        }
        
        return userId;
    }
    
    /**
     * Get all users
     */
    public ResultSet getAllUsers() throws SQLException {
        String sql = "SELECT u.user_id, u.username, u.full_name, u.email, u.role, u.is_active, u.created_at, u.last_login, " +
                    "m.team_id, m.phone, t.team_name " +
                    "FROM users u " +
                    "LEFT JOIN members m ON u.user_id = m.user_id " +
                    "LEFT JOIN teams t ON m.team_id = t.team_id " +
                    "ORDER BY u.username";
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
        String sql = "UPDATE users SET is_active = FALSE WHERE user_id = ?";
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
     * Delete user (hard delete)
     */
    public void deleteUser(int userId) throws SQLException {
        // First delete all sessions for this user
        String deleteSessions = "DELETE FROM sessions WHERE user_id = ?";
        PreparedStatement deleteSessionsStmt = connection.prepareStatement(deleteSessions);
        deleteSessionsStmt.setInt(1, userId);
        deleteSessionsStmt.executeUpdate();
        deleteSessionsStmt.close();
        
        // Delete the associated member record
        String deleteMember = "DELETE FROM members WHERE user_id = ?";
        PreparedStatement deleteMemberStmt = connection.prepareStatement(deleteMember);
        deleteMemberStmt.setInt(1, userId);
        deleteMemberStmt.executeUpdate();
        deleteMemberStmt.close();
        
        // Then delete the user
        String sql = "DELETE FROM users WHERE user_id = ?";
        PreparedStatement pstmt = connection.prepareStatement(sql);
        pstmt.setInt(1, userId);
        pstmt.executeUpdate();
        pstmt.close();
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
        String sql;
        if (DatabaseConfig.isPostgreSQLConfigured()) {
            sql = "DELETE FROM sessions WHERE expires_at < CURRENT_TIMESTAMP";
        } else {
            sql = "DELETE FROM sessions WHERE expires_at < datetime('now')";
        }
        Statement stmt = connection.createStatement();
        stmt.executeUpdate(sql);
        stmt.close();
    }
    
    /**
     * Execute a custom query with parameters
     * Used by schedulers and other utilities
     */
    public ResultSet executeQuery(String sql, Object... params) throws SQLException {
        PreparedStatement pstmt = connection.prepareStatement(sql);
        for (int i = 0; i < params.length; i++) {
            Object param = params[i];
            // Handle date strings for PostgreSQL compatibility
            if (param instanceof String && DatabaseConfig.isPostgreSQLConfigured()) {
                String strParam = (String) param;
                // Check if it looks like a date (yyyy-MM-dd format)
                if (strParam.matches("\\d{4}-\\d{2}-\\d{2}")) {
                    try {
                        pstmt.setDate(i + 1, toSqlDate(strParam));
                        continue;
                    } catch (SQLException e) {
                        // If conversion fails, fall back to setObject
                    }
                }
            }
            pstmt.setObject(i + 1, param);
        }
        return pstmt.executeQuery();
    }
    
    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("✅ Database connection closed");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}

// Made with Bob
