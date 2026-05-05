package server;

import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import database.DatabaseManager;
import database.DatabaseConfig;
import utils.SlackNotifier;
import utils.ConfigManager;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.*;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;

/**
 * REST API Handler for all endpoints
 */
public class APIHandler implements HttpHandler {
    private DatabaseManager db;
    private String endpoint;
    private SlackNotifier slackNotifier;
    private ConfigManager configManager;
    
    public APIHandler(DatabaseManager db, String endpoint) {
        this.db = db;
        this.endpoint = endpoint;
        
        System.out.println("🔧 Initializing APIHandler for endpoint: " + endpoint);
        this.configManager = ConfigManager.getInstance();
        
        String webhookUrl = configManager.getSlackWebhookUrl();
        boolean slackEnabled = configManager.isSlackEnabled();
        
        System.out.println("   - Slack Webhook URL: " + (webhookUrl != null && !webhookUrl.isEmpty() ? "SET" : "NOT SET"));
        System.out.println("   - Slack Enabled: " + slackEnabled);
        
        this.slackNotifier = new SlackNotifier(webhookUrl, slackEnabled);
        System.out.println("   - SlackNotifier initialized");
    }
    
    /**
     * Reload Slack configuration
     */
    private void reloadSlackConfig() {
        configManager.reloadSlackConfig();
        slackNotifier.setWebhookUrl(configManager.getSlackWebhookUrl());
        slackNotifier.setEnabled(configManager.isSlackEnabled());
    }
    
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        // Enable CORS
        exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type, X-Session-ID");
        
        // Handle OPTIONS request
        if (exchange.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
            exchange.sendResponseHeaders(200, -1);
            return;
        }
        
        String method = exchange.getRequestMethod();
        String response = "";
        int statusCode = 200;
        
        try {
            switch (endpoint) {
                case "login":
                    response = handleLogin(method, exchange);
                    break;
                case "logout":
                    response = handleLogout(method, exchange);
                    break;
                case "validate-session":
                    response = handleValidateSession(method, exchange);
                    break;
                case "change-password":
                    response = handleChangePassword(method, exchange);
                    break;
                case "users":
                    response = handleUsers(method, exchange);
                    break;
                case "teams":
                    response = handleTeams(method, exchange);
                    break;
                case "members":
                    response = handleMembers(method, exchange);
                    break;
                case "members/link":
                    response = handleLinkMember(method, exchange);
                    break;
                case "shifts":
                    response = handleShifts(method, exchange);
                    break;
                case "roster":
                    response = handleRoster(method, exchange);
                    break;
                case "roster/delete":
                    response = handleDeleteRoster(method, exchange);
                    break;
                case "leaves":
                    response = handleLeaves(method, exchange);
                    break;
                case "availability":
                    response = handleAvailability(method, exchange);
                    break;
                case "generate":
                    response = handleGenerate(method, exchange);
                    break;
                default:
                    response = "{\"error\": \"Unknown endpoint\"}";
                    statusCode = 404;
            }
        } catch (Exception e) {
            response = "{\"error\": \"" + e.getMessage().replace("\"", "'") + "\"}";
            statusCode = 500;
            e.printStackTrace();
        }
        
        // Send response
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(statusCode, response.getBytes().length);
        OutputStream os = exchange.getResponseBody();
        os.write(response.getBytes());
        os.close();
    }
    
    // Authentication Handlers
    private String handleLogin(String method, HttpExchange exchange) throws IOException, SQLException {
        if (!method.equals("POST")) {
            return "{\"error\": \"Method not allowed\"}";
        }
        
        String body = readRequestBody(exchange);
        JSONObject json = new JSONObject(body);
        String username = json.getString("username");
        String password = json.getString("password");
        
        String sessionId = db.authenticateUser(username, password);
        
        if (sessionId != null) {
            // Get user info
            ResultSet rs = db.validateSession(sessionId);
            if (rs.next()) {
                JSONObject response = new JSONObject();
                response.put("success", true);
                response.put("sessionId", sessionId);
                response.put("username", rs.getString("username"));
                response.put("fullName", rs.getString("full_name"));
                response.put("role", rs.getString("role"));
                response.put("teamId", rs.getObject("team_id")); // Can be null
                response.put("message", "Login successful");
                rs.close();
                return response.toString();
            }
        }
        
        JSONObject response = new JSONObject();
        response.put("success", false);
        response.put("message", "Invalid username or password");
        return response.toString();
    }
    
    private String handleLogout(String method, HttpExchange exchange) throws IOException, SQLException {
        if (!method.equals("POST")) {
            return "{\"error\": \"Method not allowed\"}";
        }
        
        String sessionId = exchange.getRequestHeaders().getFirst("X-Session-ID");
        if (sessionId != null) {
            db.logout(sessionId);
        }
        
        JSONObject response = new JSONObject();
        response.put("success", true);
        response.put("message", "Logged out successfully");
        return response.toString();
    }
    
    private String handleValidateSession(String method, HttpExchange exchange) throws SQLException {
        if (!method.equals("GET")) {
            return "{\"error\": \"Method not allowed\"}";
        }
        
        String sessionId = exchange.getRequestHeaders().getFirst("X-Session-ID");
        if (sessionId == null) {
            JSONObject response = new JSONObject();
            response.put("valid", false);
            return response.toString();
        }
        
        ResultSet rs = db.validateSession(sessionId);
        if (rs.next()) {
            JSONObject response = new JSONObject();
            response.put("valid", true);
            response.put("userId", rs.getInt("user_id"));
            response.put("username", rs.getString("username"));
            response.put("fullName", rs.getString("full_name"));
            response.put("role", rs.getString("role"));
            response.put("teamId", rs.getObject("team_id")); // Can be null
            rs.close();
            return response.toString();
        }
        
        JSONObject response = new JSONObject();
        response.put("valid", false);
        return response.toString();
    }
    
    private String handleChangePassword(String method, HttpExchange exchange) throws SQLException, IOException {
        if (!method.equals("POST")) {
            return "{\"error\": \"Method not allowed\"}";
        }
        
        // Validate session
        String sessionId = exchange.getRequestHeaders().getFirst("X-Session-ID");
        if (sessionId == null) {
            return "{\"error\": \"Unauthorized\"}";
        }
        
        ResultSet sessionRs = db.validateSession(sessionId);
        if (!sessionRs.next()) {
            sessionRs.close();
            return "{\"error\": \"Invalid session\"}";
        }
        
        int userId = sessionRs.getInt("user_id");
        sessionRs.close();
        
        // Parse request body
        String body = readRequestBody(exchange);
        JSONObject json = new JSONObject(body);
        String currentPassword = json.getString("currentPassword");
        String newPassword = json.getString("newPassword");
        
        // Verify current password
        ResultSet userRs = db.getConnection().createStatement().executeQuery(
            "SELECT username FROM users WHERE user_id = " + userId
        );
        
        if (!userRs.next()) {
            userRs.close();
            return "{\"error\": \"User not found\"}";
        }
        
        String username = userRs.getString("username");
        userRs.close();
        
        // Authenticate with current password
        String authResult = db.authenticateUser(username, currentPassword);
        if (authResult == null) {
            return "{\"error\": \"Current password is incorrect\"}";
        }
        
        // Change password
        db.changePassword(userId, newPassword);
        
        JSONObject response = new JSONObject();
        response.put("success", true);
        response.put("message", "Password changed successfully");
        return response.toString();
    }
    
    private String handleUsers(String method, HttpExchange exchange) throws SQLException, IOException {
        // Validate session and check admin role
        String sessionId = exchange.getRequestHeaders().getFirst("X-Session-ID");
        if (sessionId == null) {
            return "{\"error\": \"Unauthorized\"}";
        }
        
        ResultSet sessionRs = db.validateSession(sessionId);
        if (!sessionRs.next() || !sessionRs.getString("role").equals("admin")) {
            sessionRs.close();
            return "{\"error\": \"Unauthorized - Admin access required\"}";
        }
        sessionRs.close();
        
        switch (method) {
            case "GET":
                return getAllUsers();
            case "POST":
                return addUser(exchange);
            case "PUT":
                return updateUser(exchange);
            case "DELETE":
                return deleteUser(exchange);
            default:
                return "{\"error\": \"Method not allowed\"}";
        }
    }
    
    private String getAllUsers() throws SQLException {
        JSONArray users = new JSONArray();
        ResultSet rs = db.getAllUsers();
        while (rs.next()) {
            JSONObject user = new JSONObject();
            user.put("userId", rs.getInt("user_id"));
            user.put("username", rs.getString("username"));
            user.put("fullName", rs.getString("full_name"));
            user.put("email", rs.getString("email"));
            user.put("phone", rs.getString("phone"));
            user.put("teamId", rs.getObject("team_id"));
            user.put("role", rs.getString("role"));
            user.put("isActive", rs.getBoolean("is_active"));
            user.put("createdAt", rs.getString("created_at"));
            user.put("lastLogin", rs.getString("last_login"));
            user.put("teamName", rs.getString("team_name") != null ? rs.getString("team_name") : "-");
            users.put(user);
        }
        rs.close();
        return users.toString();
    }
    
    private String addUser(HttpExchange exchange) throws IOException, SQLException {
        String body = readRequestBody(exchange);
        JSONObject json = new JSONObject(body);
        String username = json.getString("username");
        String password = json.getString("password");
        String fullName = json.getString("fullName");
        String email = json.optString("email", "");
        String phone = json.optString("phone", "");
        int teamId = json.getInt("teamId");
        String role = json.optString("role", "user");
        
        int userId = db.addUser(username, password, fullName, email, phone, teamId, role);
        
        // Get team name for Slack notification
        String teamName = null;
        if (teamId > 0) {
            ResultSet teamRs = db.getConnection().prepareStatement(
                "SELECT team_name FROM teams WHERE team_id = " + teamId
            ).executeQuery();
            if (teamRs.next()) {
                teamName = teamRs.getString("team_name");
            }
            teamRs.close();
        }
        
        // Send Slack notification
        if (configManager.isUserCreatedNotificationEnabled()) {
            slackNotifier.notifyUserCreated(username, fullName, role, teamName);
        }
        
        JSONObject response = new JSONObject();
        response.put("success", true);
        response.put("userId", userId);
        response.put("message", "User and member created successfully");
        return response.toString();
    }
    
    private String updateUser(HttpExchange exchange) throws IOException, SQLException {
        String body = readRequestBody(exchange);
        JSONObject json = new JSONObject(body);
        int userId = json.getInt("userId");
        String username = json.getString("username");
        String fullName = json.getString("fullName");
        String email = json.optString("email", "");
        String phone = json.optString("phone", "");
        int teamId = json.getInt("teamId");
        String role = json.optString("role", "user");
        
        // Update user in users table (no team_id or phone here)
        String sql = "UPDATE users SET username = ?, full_name = ?, email = ?, role = ? WHERE user_id = ?";
        PreparedStatement stmt = db.getConnection().prepareStatement(sql);
        stmt.setString(1, username);
        stmt.setString(2, fullName);
        stmt.setString(3, email);
        stmt.setString(4, role);
        stmt.setInt(5, userId);
        stmt.executeUpdate();
        stmt.close();
        
        // Update the corresponding member record (team_id and phone are here)
        String memberSql = "UPDATE members SET member_name = ?, email = ?, phone = ?, team_id = ? WHERE user_id = ?";
        PreparedStatement memberStmt = db.getConnection().prepareStatement(memberSql);
        memberStmt.setString(1, fullName);
        memberStmt.setString(2, email);
        memberStmt.setString(3, phone);
        memberStmt.setInt(4, teamId);
        memberStmt.setInt(5, userId);
        memberStmt.executeUpdate();
        memberStmt.close();
        
        JSONObject response = new JSONObject();
        response.put("success", true);
        response.put("message", "User updated successfully");
        return response.toString();
    }
    
    private String deleteUser(HttpExchange exchange) throws SQLException {
        String query = exchange.getRequestURI().getQuery();
        if (query == null || !query.startsWith("id=")) {
            return "{\"error\": \"User ID required\"}";
        }
        
        int userId = Integer.parseInt(query.substring(3));
        
        // Prevent deleting the admin user
        if (userId == 1) {
            return "{\"error\": \"Cannot delete the default admin user\"}";
        }
        
        db.deleteUser(userId);
        JSONObject response = new JSONObject();
        response.put("success", true);
        response.put("message", "User deleted successfully");
        return response.toString();
    }
    
    // Team Handlers
    private String handleTeams(String method, HttpExchange exchange) throws SQLException, IOException {
        switch (method) {
            case "GET":
                return getTeams();
            case "POST":
                return addTeam(exchange);
            case "PUT":
                return updateTeam(exchange);
            case "DELETE":
                return deleteTeam(exchange);
            default:
                return "{\"error\": \"Method not allowed\"}";
        }
    }
    
    private String getTeams() throws SQLException {
        JSONArray teams = new JSONArray();
        ResultSet rs = db.getAllTeams();
        while (rs.next()) {
            JSONObject team = new JSONObject();
            team.put("teamId", rs.getInt("team_id"));
            team.put("teamName", rs.getString("team_name"));
            team.put("description", rs.getString("description"));
            team.put("createdAt", rs.getString("created_at"));
            teams.put(team);
        }
        rs.close();
        return teams.toString();
    }
    
    private String addTeam(HttpExchange exchange) throws IOException, SQLException {
        String body = readRequestBody(exchange);
        JSONObject json = new JSONObject(body);
        String teamName = json.getString("teamName");
        String description = json.optString("description", "");
        
        System.out.println("📝 Adding team: " + teamName);
        int teamId = db.addTeam(teamName, description);
        System.out.println("✅ Team added with ID: " + teamId);
        
        // Send Slack notification
        System.out.println("🔍 Checking Slack notification settings...");
        System.out.println("   - Team notification enabled: " + configManager.isTeamCreatedNotificationEnabled());
        if (configManager.isTeamCreatedNotificationEnabled()) {
            System.out.println("   - Calling slackNotifier.notifyTeamCreated()...");
            slackNotifier.notifyTeamCreated(teamName, description);
        } else {
            System.out.println("   - Team notification is DISABLED");
        }
        
        JSONObject response = new JSONObject();
        response.put("success", true);
        response.put("teamId", teamId);
        response.put("message", "Team added successfully");
        return response.toString();
    }
    
    private String updateTeam(HttpExchange exchange) throws IOException, SQLException {
        String body = readRequestBody(exchange);
        JSONObject json = new JSONObject(body);
        int teamId = json.getInt("teamId");
        String teamName = json.getString("teamName");
        String description = json.optString("description", "");
        
        System.out.println("✏️ Updating team ID " + teamId + ": " + teamName);
        db.updateTeam(teamId, teamName, description);
        System.out.println("✅ Team updated successfully");
        
        JSONObject response = new JSONObject();
        response.put("success", true);
        response.put("message", "Team updated successfully");
        return response.toString();
    }
    
    private String deleteTeam(HttpExchange exchange) throws IOException, SQLException {
        String query = exchange.getRequestURI().getQuery();
        int teamId = Integer.parseInt(getQueryParam(query, "id"));
        
        db.deleteTeam(teamId);
        JSONObject response = new JSONObject();
        response.put("success", true);
        response.put("message", "Team deleted successfully");
        return response.toString();
    }
    
    // Member Handlers
    private String handleMembers(String method, HttpExchange exchange) throws SQLException, IOException {
        switch (method) {
            case "GET":
                return getMembers(exchange);
            case "POST":
                return addMember(exchange);
            case "DELETE":
                return deleteMember(exchange);
            default:
                return "{\"error\": \"Method not allowed\"}";
        }
    }
    
    private String getMembers(HttpExchange exchange) throws SQLException {
        String query = exchange.getRequestURI().getQuery();
        JSONArray members = new JSONArray();
        
        ResultSet rs;
        if (query != null && query.contains("teamId=")) {
            int teamId = Integer.parseInt(getQueryParam(query, "teamId"));
            rs = db.getMembersByTeam(teamId);
        } else {
            rs = db.getAllMembers();
        }
        
        while (rs.next()) {
            JSONObject member = new JSONObject();
            member.put("memberId", rs.getInt("member_id"));
            member.put("teamId", rs.getInt("team_id"));
            member.put("memberName", rs.getString("member_name"));
            member.put("email", rs.getString("email"));
            member.put("phone", rs.getString("phone"));
            member.put("teamName", rs.getString("team_name"));
            member.put("userId", rs.getObject("user_id")); // Can be null
            members.put(member);
        }
        rs.close();
        return members.toString();
    }
    
    private String addMember(HttpExchange exchange) throws IOException, SQLException {
        String body = readRequestBody(exchange);
        JSONObject json = new JSONObject(body);
        int teamId = json.getInt("teamId");
        String memberName = json.getString("memberName");
        String email = json.optString("email", "");
        String phone = json.optString("phone", "");
        
        int memberId = db.addMember(teamId, memberName, email, phone);
        JSONObject response = new JSONObject();
        response.put("success", true);
        response.put("memberId", memberId);
        response.put("message", "Member added successfully");
        return response.toString();
    }
    
    private String deleteMember(HttpExchange exchange) throws IOException, SQLException {
        String query = exchange.getRequestURI().getQuery();
        int memberId = Integer.parseInt(getQueryParam(query, "id"));
        
        db.deleteMember(memberId);
        JSONObject response = new JSONObject();
        response.put("success", true);
        response.put("message", "Member deleted successfully");
        return response.toString();
    }
    
    private String handleLinkMember(String method, HttpExchange exchange) throws SQLException, IOException {
        if (!method.equals("POST")) {
            return "{\"error\": \"Method not allowed\"}";
        }
        
        // Validate session
        String sessionId = exchange.getRequestHeaders().getFirst("X-Session-ID");
        if (sessionId == null) {
            return "{\"error\": \"Unauthorized\"}";
        }
        
        ResultSet sessionRs = db.validateSession(sessionId);
        if (!sessionRs.next()) {
            sessionRs.close();
            return "{\"error\": \"Invalid session\"}";
        }
        sessionRs.close();
        
        String body = readRequestBody(exchange);
        JSONObject json = new JSONObject(body);
        int memberId = json.getInt("memberId");
        int userId = json.getInt("userId");
        
        db.linkMemberToUser(memberId, userId);
        JSONObject response = new JSONObject();
        response.put("success", true);
        response.put("message", "Member linked to user successfully");
        return response.toString();
    }
    
    // Shift Type Handlers
    private String handleShifts(String method, HttpExchange exchange) throws SQLException {
        if (method.equals("GET")) {
            return getShiftTypes();
        }
        return "{\"error\": \"Method not allowed\"}";
    }
    
    private String getShiftTypes() throws SQLException {
        JSONArray shifts = new JSONArray();
        ResultSet rs = db.getAllShiftTypes();
        while (rs.next()) {
            JSONObject shift = new JSONObject();
            shift.put("shiftId", rs.getInt("shift_id"));
            shift.put("shiftCode", rs.getString("shift_code"));
            shift.put("shiftName", rs.getString("shift_name"));
            shift.put("shiftColor", rs.getString("shift_color"));
            shift.put("startTime", rs.getString("start_time"));
            shift.put("endTime", rs.getString("end_time"));
            shift.put("description", rs.getString("description"));
            shifts.put(shift);
        }
        rs.close();
        return shifts.toString();
    }
    
    // Roster Handlers
    private String handleRoster(String method, HttpExchange exchange) throws SQLException, IOException {
        switch (method) {
            case "GET":
                return getRoster(exchange);
            case "POST":
                return assignShift(exchange);
            case "DELETE":
                return deleteRosterEntry(exchange);
            default:
                return "{\"error\": \"Method not allowed\"}";
        }
    }
    
    private String getRoster(HttpExchange exchange) throws SQLException {
        String query = exchange.getRequestURI().getQuery();
        String startDate = getQueryParam(query, "startDate");
        String endDate = getQueryParam(query, "endDate");
        
        JSONArray roster = new JSONArray();
        ResultSet rs = db.getRosterByDateRange(startDate, endDate);
        while (rs.next()) {
            JSONObject entry = new JSONObject();
            entry.put("rosterId", rs.getInt("roster_id"));
            entry.put("memberId", rs.getInt("member_id"));
            entry.put("memberName", rs.getString("member_name"));
            entry.put("teamName", rs.getString("team_name"));
            entry.put("shiftDate", rs.getString("shift_date"));
            entry.put("shiftId", rs.getInt("shift_id"));
            entry.put("shiftCode", rs.getString("shift_code"));
            entry.put("shiftName", rs.getString("shift_name"));
            entry.put("shiftColor", rs.getString("shift_color"));
            entry.put("isManual", rs.getBoolean("is_manual"));
            entry.put("notes", rs.getString("notes"));
            roster.put(entry);
        }
        rs.close();
        return roster.toString();
    }
    
    private String assignShift(HttpExchange exchange) throws IOException, SQLException {
        String body = readRequestBody(exchange);
        JSONObject json = new JSONObject(body);
        int memberId = json.getInt("memberId");
        String date = json.getString("date");
        int shiftId = json.getInt("shiftId");
        boolean isManual = json.optBoolean("isManual", true);
        String notes = json.optString("notes", "");
        
        db.assignShift(memberId, date, shiftId, isManual, notes);
        JSONObject response = new JSONObject();
        response.put("success", true);
        response.put("message", "Shift assigned successfully");
        return response.toString();
    }
    
    private String deleteRosterEntry(HttpExchange exchange) throws IOException, SQLException {
        String query = exchange.getRequestURI().getQuery();
        int memberId = Integer.parseInt(getQueryParam(query, "memberId"));
        String date = getQueryParam(query, "date");
        
        db.deleteRosterEntry(memberId, date);
        JSONObject response = new JSONObject();
        response.put("success", true);
        response.put("message", "Roster entry deleted successfully");
        return response.toString();
    }
    
    // Leave Handlers
    private String handleLeaves(String method, HttpExchange exchange) throws SQLException, IOException {
        switch (method) {
            case "GET":
                return getLeaves(exchange);
            case "POST":
                return addLeave(exchange);
            case "PUT":
                return updateLeave(exchange);
            case "DELETE":
                return deleteLeave(exchange);
            default:
                return "{\"error\": \"Method not allowed\"}";
        }
    }
    
    private String getLeaves(HttpExchange exchange) throws SQLException {
        String query = exchange.getRequestURI().getQuery();
        JSONArray leaves = new JSONArray();
        
        ResultSet rs;
        if (query != null && query.contains("memberId=")) {
            int memberId = Integer.parseInt(getQueryParam(query, "memberId"));
            rs = db.getLeavesByMember(memberId);
        } else {
            rs = db.getAllLeaves();
        }
        
        while (rs.next()) {
            JSONObject leave = new JSONObject();
            leave.put("leaveId", rs.getInt("leave_id"));
            leave.put("memberId", rs.getInt("member_id"));
            leave.put("userId", rs.getObject("user_id")); // Can be null
            leave.put("memberName", rs.getString("member_name"));
            leave.put("teamName", rs.getString("team_name"));
            leave.put("leaveType", rs.getString("leave_type"));
            leave.put("startDate", rs.getString("start_date"));
            leave.put("endDate", rs.getString("end_date"));
            leave.put("status", rs.getString("status"));
            leave.put("reason", rs.getString("reason"));
            leave.put("requestedAt", rs.getString("requested_at"));
            leave.put("approvedBy", rs.getString("approved_by"));
            leave.put("approvedAt", rs.getString("approved_at"));
            leaves.put(leave);
        }
        rs.close();
        return leaves.toString();
    }
    
    private String addLeave(HttpExchange exchange) throws IOException, SQLException {
        // Get session and validate
        String sessionId = exchange.getRequestHeaders().getFirst("X-Session-ID");
        if (sessionId == null) {
            return "{\"success\": false, \"message\": \"Unauthorized - Session required\"}";
        }
        
        ResultSet sessionRs = db.validateSession(sessionId);
        if (!sessionRs.next()) {
            sessionRs.close();
            return "{\"success\": false, \"message\": \"Unauthorized - Invalid session\"}";
        }
        
        String role = sessionRs.getString("role");
        int currentUserId = sessionRs.getInt("user_id");
        sessionRs.close();
        
        String body = readRequestBody(exchange);
        JSONObject json = new JSONObject(body);
        int memberId = json.getInt("memberId");
        String leaveType = json.getString("leaveType");
        String startDate = json.getString("startDate");
        String endDate = json.getString("endDate");
        String reason = json.optString("reason", "");
        
        // Authorization check: Regular users can only create leaves for their own member profile
        if (!role.equals("admin")) {
            // Get the member's userId to verify ownership
            String checkSql = "SELECT user_id FROM members WHERE member_id = ?";
            PreparedStatement checkStmt = db.getConnection().prepareStatement(checkSql);
            checkStmt.setInt(1, memberId);
            ResultSet memberRs = checkStmt.executeQuery();
            
            if (!memberRs.next()) {
                memberRs.close();
                checkStmt.close();
                return "{\"success\": false, \"message\": \"Member not found\"}";
            }
            
            Integer memberUserId = memberRs.getInt("user_id");
            if (memberRs.wasNull()) {
                memberUserId = null;
            }
            memberRs.close();
            checkStmt.close();
            
            // Check if this member belongs to the current user
            if (memberUserId == null || memberUserId != currentUserId) {
                return "{\"success\": false, \"message\": \"Unauthorized - You can only create leave plans for yourself\"}";
            }
        }
        
        try {
            int leaveId = db.addLeave(memberId, leaveType, startDate, endDate, reason);
            
            // Get member name for Slack notification
            String memberName = null;
            ResultSet memberRs = db.getConnection().prepareStatement(
                "SELECT member_name FROM members WHERE member_id = " + memberId
            ).executeQuery();
            if (memberRs.next()) {
                memberName = memberRs.getString("member_name");
            }
            memberRs.close();
            
            // Send Slack notification
            if (configManager.isLeaveRequestNotificationEnabled() && memberName != null) {
                slackNotifier.notifyLeaveRequest(memberName, leaveType, startDate, endDate);
            }
            
            JSONObject response = new JSONObject();
            response.put("success", true);
            response.put("leaveId", leaveId);
            response.put("message", "Leave request submitted successfully");
            return response.toString();
        } catch (SQLException e) {
            // Handle overlap error
            JSONObject response = new JSONObject();
            response.put("success", false);
            response.put("message", e.getMessage());
            return response.toString();
        }
    }
    
    private String updateLeave(HttpExchange exchange) throws IOException, SQLException {
        String body = readRequestBody(exchange);
        JSONObject json = new JSONObject(body);
        int leaveId = json.getInt("leaveId");
        
        // Get session and validate user
        String sessionId = exchange.getRequestHeaders().getFirst("X-Session-ID");
        if (sessionId == null) {
            JSONObject response = new JSONObject();
            response.put("success", false);
            response.put("message", "Unauthorized");
            return response.toString();
        }
        
        ResultSet sessionRs = db.validateSession(sessionId);
        if (!sessionRs.next()) {
            sessionRs.close();
            JSONObject response = new JSONObject();
            response.put("success", false);
            response.put("message", "Invalid session");
            return response.toString();
        }
        
        int currentUserId = sessionRs.getInt("user_id");
        String currentRole = sessionRs.getString("role");
        sessionRs.close();
        
        // Check if this is a status update or a leave edit
        if (json.has("status")) {
            // Only admins can update leave status
            if (!currentRole.equals("admin")) {
                JSONObject response = new JSONObject();
                response.put("success", false);
                response.put("message", "Only admins can approve/reject leaves");
                return response.toString();
            }
            
            String status = json.getString("status");
            String approvedBy = json.optString("approvedBy", "Admin");
            db.updateLeaveStatus(leaveId, status, approvedBy);
            JSONObject response = new JSONObject();
            response.put("success", true);
            response.put("message", "Leave status updated successfully");
            return response.toString();
        } else {
            // This is a leave edit - check ownership
            if (!currentRole.equals("admin")) {
                // Verify the leave belongs to this user
                String checkSql = "SELECT m.user_id FROM leaves l JOIN members m ON l.member_id = m.member_id WHERE l.leave_id = ?";
                PreparedStatement checkStmt = db.getConnection().prepareStatement(checkSql);
                checkStmt.setInt(1, leaveId);
                ResultSet checkRs = checkStmt.executeQuery();
                
                if (!checkRs.next() || checkRs.getInt("user_id") != currentUserId) {
                    checkRs.close();
                    checkStmt.close();
                    JSONObject response = new JSONObject();
                    response.put("success", false);
                    response.put("message", "You can only edit your own leave plans");
                    return response.toString();
                }
                checkRs.close();
                checkStmt.close();
            }
            
            String leaveType = json.getString("leaveType");
            String startDate = json.getString("startDate");
            String endDate = json.getString("endDate");
            String reason = json.optString("reason", "");
            
            try {
                db.updateLeave(leaveId, leaveType, startDate, endDate, reason);
                JSONObject response = new JSONObject();
                response.put("success", true);
                response.put("message", "Leave plan updated successfully");
                return response.toString();
            } catch (SQLException e) {
                // Handle overlap error
                JSONObject response = new JSONObject();
                response.put("success", false);
                response.put("message", e.getMessage());
                return response.toString();
            }
        }
    }
    
    private String deleteLeave(HttpExchange exchange) throws IOException, SQLException {
        String query = exchange.getRequestURI().getQuery();
        int leaveId = Integer.parseInt(getQueryParam(query, "id"));
        
        // Get session and validate user
        String sessionId = exchange.getRequestHeaders().getFirst("X-Session-ID");
        if (sessionId == null) {
            JSONObject response = new JSONObject();
            response.put("success", false);
            response.put("message", "Unauthorized");
            return response.toString();
        }
        
        ResultSet sessionRs = db.validateSession(sessionId);
        if (!sessionRs.next()) {
            sessionRs.close();
            JSONObject response = new JSONObject();
            response.put("success", false);
            response.put("message", "Invalid session");
            return response.toString();
        }
        
        int currentUserId = sessionRs.getInt("user_id");
        String currentRole = sessionRs.getString("role");
        sessionRs.close();
        
        // Check ownership unless admin
        if (!currentRole.equals("admin")) {
            // Verify the leave belongs to this user
            String checkSql = "SELECT m.user_id FROM leaves l JOIN members m ON l.member_id = m.member_id WHERE l.leave_id = ?";
            PreparedStatement checkStmt = db.getConnection().prepareStatement(checkSql);
            checkStmt.setInt(1, leaveId);
            ResultSet checkRs = checkStmt.executeQuery();
            
            if (!checkRs.next() || checkRs.getInt("user_id") != currentUserId) {
                checkRs.close();
                checkStmt.close();
                JSONObject response = new JSONObject();
                response.put("success", false);
                response.put("message", "You can only delete your own leave plans");
                return response.toString();
            }
            checkRs.close();
            checkStmt.close();
        }
        
        db.deleteLeave(leaveId);
        JSONObject response = new JSONObject();
        response.put("success", true);
        response.put("message", "Leave plan deleted successfully");
        return response.toString();
    }
    
    // Availability Handlers
    private String handleAvailability(String method, HttpExchange exchange) throws SQLException, IOException {
        switch (method) {
            case "GET":
                return getAvailability(exchange);
            case "POST":
                return setAvailability(exchange);
            default:
                return "{\"error\": \"Method not allowed\"}";
        }
    }
    
    private String getAvailability(HttpExchange exchange) throws SQLException {
        String query = exchange.getRequestURI().getQuery();
        int memberId = Integer.parseInt(getQueryParam(query, "memberId"));
        String date = getQueryParam(query, "date");
        
        ResultSet rs = db.getAvailability(memberId, date);
        JSONObject availability = new JSONObject();
        if (rs.next()) {
            availability.put("availabilityId", rs.getInt("availability_id"));
            availability.put("memberId", rs.getInt("member_id"));
            availability.put("date", rs.getString("date"));
            availability.put("isAvailable", rs.getBoolean("is_available"));
            availability.put("preferredShiftId", rs.getInt("preferred_shift_id"));
            availability.put("notes", rs.getString("notes"));
        }
        rs.close();
        return availability.toString();
    }
    
    private String setAvailability(HttpExchange exchange) throws IOException, SQLException {
        String body = readRequestBody(exchange);
        JSONObject json = new JSONObject(body);
        int memberId = json.getInt("memberId");
        String date = json.getString("date");
        boolean isAvailable = json.getBoolean("isAvailable");
        Integer preferredShiftId = json.has("preferredShiftId") ? json.getInt("preferredShiftId") : null;
        String notes = json.optString("notes", "");
        
        db.setAvailability(memberId, date, isAvailable, preferredShiftId, notes);
        JSONObject response = new JSONObject();
        response.put("success", true);
        response.put("message", "Availability updated successfully");
        return response.toString();
    }
    
    // Generate Roster Handler
    private String handleGenerate(String method, HttpExchange exchange) throws IOException, SQLException {
        if (!method.equals("POST")) {
            return "{\"error\": \"Method not allowed\"}";
        }
        
        String body = readRequestBody(exchange);
        JSONObject json = new JSONObject(body);
        String month = json.getString("month"); // Format: YYYY-MM
        
        // Parse month
        YearMonth yearMonth = YearMonth.parse(month);
        int daysInMonth = yearMonth.lengthOfMonth();
        
        // Get all active members
        ResultSet membersRs = db.getAllMembers();
        List<Integer> memberIds = new ArrayList<>();
        while (membersRs.next()) {
            memberIds.add(membersRs.getInt("member_id"));
        }
        membersRs.close();
        
        // Get all shift types
        ResultSet shiftsRs = db.getAllShiftTypes();
        List<Integer> shiftIds = new ArrayList<>();
        while (shiftsRs.next()) {
            shiftIds.add(shiftsRs.getInt("shift_id"));
        }
        shiftsRs.close();
        
        // Generate random roster
        Random random = new Random();
        int assignedCount = 0;
        
        for (int memberId : memberIds) {
            for (int day = 1; day <= daysInMonth; day++) {
                LocalDate date = yearMonth.atDay(day);
                int randomShiftIndex = random.nextInt(shiftIds.size());
                int shiftId = shiftIds.get(randomShiftIndex);
                
                db.assignShift(memberId, date.toString(), shiftId, false, "Auto-generated");
                assignedCount++;
            }
        }
        
        // Send Slack notification
        if (configManager.isRosterGeneratedNotificationEnabled()) {
            System.out.println("📬 Sending roster generation notification to Slack...");
            slackNotifier.notifyRosterGenerated(month, assignedCount);
        }
        
        JSONObject response = new JSONObject();
        response.put("success", true);
        response.put("message", "Roster generated successfully");
        response.put("assignedCount", assignedCount);
        response.put("members", memberIds.size());
        response.put("days", daysInMonth);
        return response.toString();
    }
    // Delete Roster Handler
    private String handleDeleteRoster(String method, HttpExchange exchange) throws IOException, SQLException {
        if (!method.equals("DELETE")) {
            return "{\"error\": \"Method not allowed\"}";
        }
        
        // Check admin authorization
        String sessionId = exchange.getRequestHeaders().getFirst("X-Session-ID");
        if (sessionId == null) {
            return "{\"error\": \"Unauthorized - Session required\"}";
        }
        
        ResultSet sessionRs = db.validateSession(sessionId);
        if (!sessionRs.next() || !sessionRs.getString("role").equals("admin")) {
            sessionRs.close();
            return "{\"error\": \"Unauthorized - Admin access required\"}";
        }
        sessionRs.close();
        
        String body = readRequestBody(exchange);
        JSONObject json = new JSONObject(body);
        String month = json.getString("month"); // Format: YYYY-MM
        
        // Parse month to get start and end dates
        YearMonth yearMonth = YearMonth.parse(month);
        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.atEndOfMonth();
        
        // Delete all roster entries for the month
        String sql = "DELETE FROM rosters WHERE shift_date >= ? AND shift_date <= ?";
        PreparedStatement stmt = db.getConnection().prepareStatement(sql);
        
        // Use proper date types for PostgreSQL compatibility
        if (DatabaseConfig.isPostgreSQLConfigured()) {
            stmt.setDate(1, java.sql.Date.valueOf(startDate));
            stmt.setDate(2, java.sql.Date.valueOf(endDate));
        } else {
            stmt.setString(1, startDate.toString());
            stmt.setString(2, endDate.toString());
        }
        
        int deletedCount = stmt.executeUpdate();
        stmt.close();
        
        System.out.println("🗑️ Deleted " + deletedCount + " roster entries for " + month);
        
        // Send Slack notification
        if (configManager.isRosterGeneratedNotificationEnabled()) {
            System.out.println("📬 Sending roster deletion notification to Slack...");
            slackNotifier.sendMessage("🗑️ *Roster Deleted*\n" +
                "Month: " + month + "\n" +
                "Entries Removed: " + deletedCount);
        }
        
        JSONObject response = new JSONObject();
        response.put("success", true);
        response.put("message", "Roster deleted successfully");
        response.put("deletedCount", deletedCount);
        response.put("month", month);
        return response.toString();
    }
    
    
    // Utility Methods
    private String readRequestBody(HttpExchange exchange) throws IOException {
        InputStream is = exchange.getRequestBody();
        BufferedReader reader = new BufferedReader(new InputStreamReader(is));
        StringBuilder body = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            body.append(line);
        }
        return body.toString();
    }
    
    private String getQueryParam(String query, String param) {
        if (query == null) return null;
        String[] pairs = query.split("&");
        for (String pair : pairs) {
            String[] keyValue = pair.split("=");
            if (keyValue.length == 2 && keyValue[0].equals(param)) {
                return keyValue[1];
            }
        }
        return null;
    }
}

// Made with Bob
