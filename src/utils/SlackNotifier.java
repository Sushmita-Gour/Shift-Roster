package utils;

import org.json.JSONObject;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import java.security.cert.X509Certificate;

/**
 * Slack Notifier - Sends notifications to Slack via Incoming Webhooks
 */
public class SlackNotifier {
    private String webhookUrl;
    private boolean enabled;
    
    public SlackNotifier(String webhookUrl, boolean enabled) {
        this.webhookUrl = webhookUrl;
        this.enabled = enabled;
    }
    
    /**
     * Send a simple text message to Slack
     */
    public boolean sendMessage(String message) {
        if (!enabled || webhookUrl == null || webhookUrl.isEmpty()) {
            return false;
        }
        
        try {
            JSONObject payload = new JSONObject();
            payload.put("text", message);
            
            return sendToSlack(payload.toString());
        } catch (Exception e) {
            System.err.println("Failed to send Slack message: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Send a formatted message with attachments
     */
    public boolean sendFormattedMessage(String title, String message, String color) {
        if (!enabled || webhookUrl == null || webhookUrl.isEmpty()) {
            return false;
        }
        
        try {
            JSONObject attachment = new JSONObject();
            attachment.put("title", title);
            attachment.put("text", message);
            attachment.put("color", color);
            attachment.put("footer", "Roster Management System");
            attachment.put("ts", System.currentTimeMillis() / 1000);
            
            JSONObject payload = new JSONObject();
            payload.put("attachments", new org.json.JSONArray().put(attachment));
            
            return sendToSlack(payload.toString());
        } catch (Exception e) {
            System.err.println("Failed to send formatted Slack message: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Notify about roster generation
     */
    public boolean notifyRosterGenerated(String month, int totalShifts) {
        String message = String.format(
            "📅 *Roster Generated Successfully!* Month: %s",
            month
        );
        return sendFormattedMessage("Roster Generated", message, "good");
    }
    
    /**
     * Notify about leave request
     */
    public boolean notifyLeaveRequest(String memberName, String leaveType, String startDate, String endDate) {
        String message = String.format(
            "🏖️ *New Leave Request*\n" +
            "Employee: %s\n" +
            "From: %s\n" +
            "To: %s\n" +
            "Time: %s",
            memberName,
            startDate,
            endDate,
            getCurrentTime()
        );
        return sendFormattedMessage("Leave Request", message, "warning");
    }
    
    /**
     * Notify about leave approval/rejection
     */
    public boolean notifyLeaveStatus(String memberName, String leaveType, String status, String approvedBy) {
        String emoji = status.equals("Approved") ? "✅" : "❌";
        String color = status.equals("Approved") ? "good" : "danger";
        
        String message = String.format(
            "%s *Leave %s*\n" +
            "Employee: %s\n" +
            "Status: %s\n" +
            "By: %s\n" +
            "Time: %s",
            emoji,
            status,
            memberName,
            leaveType,
            status,
            approvedBy,
            getCurrentTime()
        );
        return sendFormattedMessage("Leave " + status, message, color);
    }
    
    /**
     * Notify about new user creation
     */
    public boolean notifyUserCreated(String username, String fullName, String role, String teamName) {
        String message = String.format(
            "👤 *New User Created*\n" +
            "Username: %s\n" +
            "Name: %s\n" +
            "Role: %s\n" +
            "Team: %s\n" +
            "Time: %s",
            username,
            fullName,
            role,
            teamName != null ? teamName : "Not assigned",
            getCurrentTime()
        );
        return sendFormattedMessage("User Created", message, "#36a64f");
    }
    
    /**
     * Notify about team creation
     */
    public boolean notifyTeamCreated(String teamName, String description) {
        System.out.println("🔔 SlackNotifier.notifyTeamCreated() called");
        System.out.println("   - Team: " + teamName);
        System.out.println("   - Enabled: " + enabled);
        System.out.println("   - Webhook URL: " + (webhookUrl != null && !webhookUrl.isEmpty() ? "SET" : "NOT SET"));
        
        String message = String.format(
            "👥 *New Team Created*\n" +
            "Team Name: %s\n" +
            "Description: %s\n" +
            "Time: %s",
            teamName,
            description != null ? description : "No description",
            getCurrentTime()
        );
        boolean result = sendFormattedMessage("Team Created", message, "#2196F3");
        System.out.println("   - Result: " + result);
        return result;
    }
    
    /**
     * Send daily roster summary
     */
    public boolean sendDailySummary(String date, int totalMembers, int onLeave, int scheduled) {
        String message = String.format(
            "📊 *Daily Roster Summary - %s*\n" +
            "Total Members: %d\n" +
            "On Leave: %d\n" +
            "Scheduled: %d\n" +
            "Available: %d",
            date,
            totalMembers,
            onLeave,
            scheduled,
            totalMembers - onLeave - scheduled
        );
        return sendFormattedMessage("Daily Summary", message, "#9C27B0");
    }
    
    /**
     * Test Slack connection
     */
    public boolean testConnection() {
        String message = "🎉 *Slack Integration Test*\n" +
                        "Connection successful! Roster Management System is now connected to Slack.\n" +
                        "Time: " + getCurrentTime();
        return sendFormattedMessage("Test Message", message, "good");
    }
    
    /**
     * Send payload to Slack webhook
     */
    private boolean sendToSlack(String jsonPayload) {
        try {
            // Disable SSL certificate verification for Slack webhook
            disableSSLVerification();
            
            URL url = new URL(webhookUrl);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);
            
            try (OutputStream os = conn.getOutputStream()) {
                byte[] input = jsonPayload.getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);
            }
            
            int responseCode = conn.getResponseCode();
            
            // Read response for debugging
            if (responseCode != 200) {
                BufferedReader br = new BufferedReader(new InputStreamReader(conn.getErrorStream()));
                String line;
                StringBuilder response = new StringBuilder();
                while ((line = br.readLine()) != null) {
                    response.append(line);
                }
                br.close();
                System.err.println("Slack API error response: " + response.toString());
            }
            
            conn.disconnect();
            
            return responseCode == 200;
        } catch (Exception e) {
            System.err.println("Error sending to Slack: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Disable SSL certificate verification
     * WARNING: This is for development/testing only. In production, use proper SSL certificates.
     */
    private void disableSSLVerification() {
        try {
            TrustManager[] trustAllCerts = new TrustManager[]{
                new X509TrustManager() {
                    public X509Certificate[] getAcceptedIssuers() {
                        return null;
                    }
                    public void checkClientTrusted(X509Certificate[] certs, String authType) {
                    }
                    public void checkServerTrusted(X509Certificate[] certs, String authType) {
                    }
                }
            };
            
            SSLContext sc = SSLContext.getInstance("SSL");
            sc.init(null, trustAllCerts, new java.security.SecureRandom());
            HttpsURLConnection.setDefaultSSLSocketFactory(sc.getSocketFactory());
            HttpsURLConnection.setDefaultHostnameVerifier((hostname, session) -> true);
        } catch (Exception e) {
            System.err.println("Failed to disable SSL verification: " + e.getMessage());
        }
    }
    
    /**
     * Get current time formatted
     */
    private String getCurrentTime() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return LocalDateTime.now().format(formatter);
    }
    
    // Getters and setters
    public void setWebhookUrl(String webhookUrl) {
        this.webhookUrl = webhookUrl;
    }
    
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
    
    public boolean isEnabled() {
        return enabled;
    }
    
    public String getWebhookUrl() {
        return webhookUrl;
    }
}

// Made with Bob
