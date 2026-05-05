package utils;

import database.DatabaseManager;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

/**
 * Scheduler for sending daily morning summary at 7:30 AM
 * Shows morning shift employees and leave count
 */
public class DailyMorningSummaryScheduler {
    private Timer timer;
    private DatabaseManager db;
    private SlackNotifier slackNotifier;
    private static final String MORNING_SHIFT_CODE = "MS";
    private static final String SCHEDULE_TIME = "07:30";
    
    public DailyMorningSummaryScheduler(DatabaseManager db, SlackNotifier slackNotifier) {
        this.db = db;
        this.slackNotifier = slackNotifier;
        this.timer = new Timer("DailyMorningSummaryScheduler", true);
    }
    
    /**
     * Start the scheduler - runs daily at 7:30 AM
     */
    public void start() {
        System.out.println("☀️ Starting daily morning summary scheduler at " + SCHEDULE_TIME);
        
        // Schedule the task to run daily at 7:30 AM
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                sendMorningSummary();
            }
        }, getInitialDelay(), 24 * 60 * 60 * 1000); // Run every 24 hours
    }
    
    /**
     * Stop the scheduler
     */
    public void stop() {
        if (timer != null) {
            timer.cancel();
            System.out.println("☀️ Daily morning summary scheduler stopped");
        }
    }
    
    /**
     * Send morning summary to Slack
     */
    private void sendMorningSummary() {
        try {
            LocalDate today = LocalDate.now();
            String todayDate = today.format(DateTimeFormatter.ISO_LOCAL_DATE);
            
            System.out.println("☀️ Sending morning summary for " + todayDate);
            
            // Get morning shift employees
            List<String> morningShiftEmployees = getMorningShiftEmployees(todayDate);
            
            // Get employees on leave
            List<String> employeesOnLeave = getEmployeesOnLeave(todayDate);
            
            // Build message
            StringBuilder message = new StringBuilder();
            message.append("☀️ *Good Morning! Daily Summary for ").append(formatDate(todayDate)).append("*\n\n");
            
            // Morning shift section
            message.append("🌅 *Morning Shift:*\n");
            if (morningShiftEmployees.isEmpty()) {
                message.append("   No one scheduled\n");
            } else {
                for (String employee : morningShiftEmployees) {
                    message.append("   • ").append(employee).append("\n");
                }
            }
            
            // Leave section
            message.append("\n🏖️ *Employees on Leave:* ").append(employeesOnLeave.size()).append("\n");
            if (!employeesOnLeave.isEmpty()) {
                for (String employee : employeesOnLeave) {
                    message.append("   • ").append(employee).append("\n");
                }
            }
            
            // Send to Slack
            boolean sent = slackNotifier.sendFormattedMessage("Daily Morning Summary", message.toString(), "#FF9800");
            
            if (sent) {
                System.out.println("   ✅ Morning summary sent successfully");
            } else {
                System.out.println("   ❌ Failed to send morning summary");
            }
            
        } catch (Exception e) {
            System.err.println("❌ Error sending morning summary: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Get list of employees on morning shift today
     */
    private List<String> getMorningShiftEmployees(String date) {
        List<String> employees = new ArrayList<>();
        try {
            String query = "SELECT m.member_name " +
                          "FROM rosters r " +
                          "JOIN members m ON r.member_id = m.member_id " +
                          "JOIN shift_types s ON r.shift_id = s.shift_id " +
                          "WHERE r.shift_date = ? AND s.shift_code = ? " +
                          "ORDER BY m.member_name";
            
            ResultSet rs = db.executeQuery(query, date, MORNING_SHIFT_CODE);
            
            while (rs.next()) {
                employees.add(rs.getString("member_name"));
            }
            rs.close();
            
        } catch (Exception e) {
            System.err.println("Error getting morning shift employees: " + e.getMessage());
        }
        return employees;
    }
    
    /**
     * Get list of employees on leave today
     */
    private List<String> getEmployeesOnLeave(String date) {
        List<String> employees = new ArrayList<>();
        try {
            String query = "SELECT m.member_name " +
                          "FROM leaves l " +
                          "JOIN members m ON l.member_id = m.member_id " +
                          "WHERE l.status = 'Approved' " +
                          "AND ? BETWEEN l.start_date AND l.end_date " +
                          "ORDER BY m.member_name";
            
            ResultSet rs = db.executeQuery(query, date);
            
            while (rs.next()) {
                employees.add(rs.getString("member_name"));
            }
            rs.close();
            
        } catch (Exception e) {
            System.err.println("Error getting employees on leave: " + e.getMessage());
        }
        return employees;
    }
    
    /**
     * Format date for display
     */
    private String formatDate(String isoDate) {
        try {
            LocalDate date = LocalDate.parse(isoDate);
            return date.format(DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy"));
        } catch (Exception e) {
            return isoDate;
        }
    }
    
    /**
     * Calculate initial delay to run at 7:30 AM
     */
    private long getInitialDelay() {
        try {
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime target = LocalDateTime.now()
                .withHour(7)
                .withMinute(30)
                .withSecond(0)
                .withNano(0);
            
            // If 7:30 AM has passed today, schedule for tomorrow
            if (now.isAfter(target)) {
                target = target.plusDays(1);
            }
            
            long delayMillis = java.time.Duration.between(now, target).toMillis();
            
            // Ensure delay is never negative
            if (delayMillis < 0) {
                delayMillis = 24 * 60 * 60 * 1000; // Schedule for 24 hours from now
            }
            
            System.out.println("   Next summary will be sent at: " + target.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            
            return delayMillis;
        } catch (Exception e) {
            System.err.println("Error calculating initial delay: " + e.getMessage());
            return 24 * 60 * 60 * 1000; // Default to 24 hours if error
        }
    }
    
    /**
     * Manually trigger summary (for testing)
     */
    public void triggerNow() {
        System.out.println("☀️ Manually triggering morning summary...");
        sendMorningSummary();
    }
}

// Made with Bob