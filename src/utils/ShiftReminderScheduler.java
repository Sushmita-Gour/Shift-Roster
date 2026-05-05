package utils;

import database.DatabaseManager;
import org.json.JSONObject;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Timer;
import java.util.TimerTask;

/**
 * Scheduler for sending shift reminders to members
 * Sends reminders one day before morning shifts
 */
public class ShiftReminderScheduler {
    private Timer timer;
    private DatabaseManager db;
    private SlackNotifier slackNotifier;
    private ConfigManager configManager;
    private static final String MORNING_SHIFT_CODE = "MS";
    
    public ShiftReminderScheduler(DatabaseManager db, SlackNotifier slackNotifier, ConfigManager configManager) {
        this.db = db;
        this.slackNotifier = slackNotifier;
        this.configManager = configManager;
        this.timer = new Timer("ShiftReminderScheduler", true);
    }
    
    /**
     * Start the scheduler
     * Runs daily at the configured time
     */
    public void start() {
        if (!configManager.isShiftReminderEnabled()) {
            System.out.println("⏰ Shift reminder scheduler is DISABLED");
            return;
        }
        
        String reminderTime = configManager.getShiftReminderTime();
        System.out.println("⏰ Starting shift reminder scheduler at " + reminderTime);
        
        // Schedule the task to run daily
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                checkAndSendReminders();
            }
        }, getInitialDelay(reminderTime), 24 * 60 * 60 * 1000); // Run every 24 hours
    }
    
    /**
     * Stop the scheduler
     */
    public void stop() {
        if (timer != null) {
            timer.cancel();
            System.out.println("⏰ Shift reminder scheduler stopped");
        }
    }
    
    /**
     * Check tomorrow's morning shifts and send reminders
     */
    private void checkAndSendReminders() {
        try {
            LocalDate tomorrow = LocalDate.now().plusDays(1);
            String tomorrowDate = tomorrow.format(DateTimeFormatter.ISO_LOCAL_DATE);
            
            System.out.println("🔔 Checking morning shifts for " + tomorrowDate);
            
            // Query to get tomorrow's morning shifts
            String query = "SELECT m.member_name, m.email, s.shift_name, s.start_time, s.end_time, r.shift_date " +
                          "FROM rosters r " +
                          "JOIN members m ON r.member_id = m.member_id " +
                          "JOIN shift_types s ON r.shift_id = s.shift_id " +
                          "WHERE r.shift_date = ? AND s.shift_code = ?";
            
            ResultSet rs = db.executeQuery(query, tomorrowDate, MORNING_SHIFT_CODE);
            
            int reminderCount = 0;
            while (rs.next()) {
                String memberName = rs.getString("member_name");
                String email = rs.getString("email");
                String shiftName = rs.getString("shift_name");
                String startTime = rs.getString("start_time");
                String endTime = rs.getString("end_time");
                String shiftDate = rs.getString("shift_date");
                
                // Send reminder
                boolean sent = sendShiftReminder(memberName, email, shiftName, startTime, endTime, shiftDate);
                if (sent) {
                    reminderCount++;
                    System.out.println("   ✅ Reminder sent to " + memberName);
                }
            }
            rs.close();
            
            if (reminderCount > 0) {
                System.out.println("📬 Sent " + reminderCount + " shift reminder(s) for " + tomorrowDate);
            } else {
                System.out.println("📭 No morning shifts scheduled for " + tomorrowDate);
            }
            
        } catch (Exception e) {
            System.err.println("❌ Error checking shift reminders: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Send shift reminder to a member
     */
    private boolean sendShiftReminder(String memberName, String email, String shiftName, 
                                     String startTime, String endTime, String shiftDate) {
        try {
            String message = String.format(
                "⏰ *Shift Reminder*\n\n" +
                "Hello %s!\n\n" +
                "This is a reminder that you have a *%s* scheduled for tomorrow:\n\n" +
                "📅 Date: %s\n" +
                "🕐 Time: %s - %s\n\n" +
                "Please be on time. Have a great shift! 💪",
                memberName,
                shiftName,
                formatDate(shiftDate),
                startTime,
                endTime
            );
            
            return slackNotifier.sendFormattedMessage("Shift Reminder", message, "#2196F3");
            
        } catch (Exception e) {
            System.err.println("Failed to send reminder to " + memberName + ": " + e.getMessage());
            return false;
        }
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
     * Calculate initial delay to run at the configured time
     */
    private long getInitialDelay(String timeStr) {
        try {
            String[] parts = timeStr.split(":");
            int targetHour = Integer.parseInt(parts[0]);
            int targetMinute = Integer.parseInt(parts[1]);
            
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime target = LocalDateTime.now()
                .withHour(targetHour)
                .withMinute(targetMinute)
                .withSecond(0)
                .withNano(0);
            
            // If target time has passed today, schedule for tomorrow
            if (now.isAfter(target)) {
                target = target.plusDays(1);
            }
            
            long delayMillis = java.time.Duration.between(now, target).toMillis();
            
            // Ensure delay is never negative
            if (delayMillis < 0) {
                delayMillis = 24 * 60 * 60 * 1000; // Schedule for 24 hours from now
            }
            
            return delayMillis;
        } catch (Exception e) {
            System.err.println("Error calculating initial delay: " + e.getMessage());
            e.printStackTrace();
            return 24 * 60 * 60 * 1000; // Default to 24 hours if error
        }
    }
    
    /**
     * Manually trigger reminder check (for testing)
     */
    public void triggerNow() {
        System.out.println("🔔 Manually triggering shift reminder check...");
        checkAndSendReminders();
    }
}

// Made with Bob
