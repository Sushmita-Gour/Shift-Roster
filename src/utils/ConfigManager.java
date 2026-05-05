package utils;

import java.io.*;
import java.util.Properties;

/**
 * Configuration Manager - Loads and manages application configuration
 */
public class ConfigManager {
    private static ConfigManager instance;
    private Properties slackProperties;
    private static final String SLACK_CONFIG_PATH = "config/slack.properties";
    
    private ConfigManager() {
        loadSlackConfig();
    }
    
    public static synchronized ConfigManager getInstance() {
        if (instance == null) {
            instance = new ConfigManager();
        }
        return instance;
    }
    
    /**
     * Load Slack configuration from properties file
     */
    private void loadSlackConfig() {
        slackProperties = new Properties();
        File configFile = new File(SLACK_CONFIG_PATH);
        
        if (!configFile.exists()) {
            System.out.println("⚠️  Slack config not found. Creating default config...");
            createDefaultSlackConfig();
            return;
        }
        
        try (FileInputStream fis = new FileInputStream(configFile)) {
            slackProperties.load(fis);
            System.out.println("✅ Slack configuration loaded");
            System.out.println("   - Webhook URL: " + (getSlackWebhookUrl().isEmpty() ? "NOT SET" : "SET"));
            System.out.println("   - Enabled: " + isSlackEnabled());
            System.out.println("   - Team notifications: " + isTeamCreatedNotificationEnabled());
        } catch (IOException e) {
            System.err.println("❌ Failed to load Slack config: " + e.getMessage());
        }
    }
    
    /**
     * Create default Slack configuration file
     */
    private void createDefaultSlackConfig() {
        try {
            File configDir = new File("config");
            if (!configDir.exists()) {
                configDir.mkdirs();
            }
            
            File configFile = new File(SLACK_CONFIG_PATH);
            try (FileWriter writer = new FileWriter(configFile)) {
                writer.write("# Slack Integration Configuration\n");
                writer.write("slack.webhook.url=\n");
                writer.write("slack.enabled=false\n");
                writer.write("slack.notify.roster.generated=true\n");
                writer.write("slack.notify.leave.request=true\n");
                writer.write("slack.notify.leave.status=true\n");
                writer.write("slack.notify.user.created=true\n");
                writer.write("slack.notify.team.created=true\n");
                writer.write("slack.notify.daily.summary=false\n");
                writer.write("slack.daily.summary.time=09:00\n");
                writer.write("slack.notify.shift.reminder=true\n");
                writer.write("slack.shift.reminder.time=18:00\n");
            }
            
            slackProperties.setProperty("slack.webhook.url", "");
            slackProperties.setProperty("slack.enabled", "false");
            slackProperties.setProperty("slack.notify.roster.generated", "true");
            slackProperties.setProperty("slack.notify.leave.request", "true");
            slackProperties.setProperty("slack.notify.leave.status", "true");
            slackProperties.setProperty("slack.notify.user.created", "true");
            slackProperties.setProperty("slack.notify.team.created", "true");
            slackProperties.setProperty("slack.notify.daily.summary", "false");
            slackProperties.setProperty("slack.daily.summary.time", "09:00");
            slackProperties.setProperty("slack.notify.shift.reminder", "true");
            slackProperties.setProperty("slack.shift.reminder.time", "18:00");
            
            System.out.println("✅ Default Slack config created at: " + SLACK_CONFIG_PATH);
        } catch (IOException e) {
            System.err.println("❌ Failed to create default Slack config: " + e.getMessage());
        }
    }
    
    /**
     * Reload Slack configuration
     */
    public void reloadSlackConfig() {
        loadSlackConfig();
    }
    
    /**
     * Save Slack configuration
     */
    public boolean saveSlackConfig() {
        try (FileOutputStream fos = new FileOutputStream(SLACK_CONFIG_PATH)) {
            slackProperties.store(fos, "Slack Integration Configuration");
            return true;
        } catch (IOException e) {
            System.err.println("Failed to save Slack config: " + e.getMessage());
            return false;
        }
    }
    
    // Slack configuration getters
    public String getSlackWebhookUrl() {
        return slackProperties.getProperty("slack.webhook.url", "");
    }
    
    public boolean isSlackEnabled() {
        return Boolean.parseBoolean(slackProperties.getProperty("slack.enabled", "false"));
    }
    
    public boolean isRosterGeneratedNotificationEnabled() {
        return Boolean.parseBoolean(slackProperties.getProperty("slack.notify.roster.generated", "true"));
    }
    
    public boolean isLeaveRequestNotificationEnabled() {
        return Boolean.parseBoolean(slackProperties.getProperty("slack.notify.leave.request", "true"));
    }
    
    public boolean isLeaveStatusNotificationEnabled() {
        return Boolean.parseBoolean(slackProperties.getProperty("slack.notify.leave.status", "true"));
    }
    
    public boolean isUserCreatedNotificationEnabled() {
        return Boolean.parseBoolean(slackProperties.getProperty("slack.notify.user.created", "true"));
    }
    
    public boolean isTeamCreatedNotificationEnabled() {
        return Boolean.parseBoolean(slackProperties.getProperty("slack.notify.team.created", "true"));
    }
    
    public boolean isDailySummaryEnabled() {
        return Boolean.parseBoolean(slackProperties.getProperty("slack.notify.daily.summary", "false"));
    }
    
    public String getDailySummaryTime() {
        return slackProperties.getProperty("slack.daily.summary.time", "09:00");
    }
    
    public boolean isShiftReminderEnabled() {
        return Boolean.parseBoolean(slackProperties.getProperty("slack.notify.shift.reminder", "true"));
    }
    
    public String getShiftReminderTime() {
        return slackProperties.getProperty("slack.shift.reminder.time", "18:00");
    }
    
    // Slack configuration setters
    public void setSlackWebhookUrl(String url) {
        slackProperties.setProperty("slack.webhook.url", url);
    }
    
    public void setSlackEnabled(boolean enabled) {
        slackProperties.setProperty("slack.enabled", String.valueOf(enabled));
    }
    
    public void setRosterGeneratedNotificationEnabled(boolean enabled) {
        slackProperties.setProperty("slack.notify.roster.generated", String.valueOf(enabled));
    }
    
    public void setLeaveRequestNotificationEnabled(boolean enabled) {
        slackProperties.setProperty("slack.notify.leave.request", String.valueOf(enabled));
    }
    
    public void setLeaveStatusNotificationEnabled(boolean enabled) {
        slackProperties.setProperty("slack.notify.leave.status", String.valueOf(enabled));
    }
    
    public void setUserCreatedNotificationEnabled(boolean enabled) {
        slackProperties.setProperty("slack.notify.user.created", String.valueOf(enabled));
    }
    
    public void setTeamCreatedNotificationEnabled(boolean enabled) {
        slackProperties.setProperty("slack.notify.team.created", String.valueOf(enabled));
    }
    
    public void setDailySummaryEnabled(boolean enabled) {
        slackProperties.setProperty("slack.notify.daily.summary", String.valueOf(enabled));
    }
    
    public void setDailySummaryTime(String time) {
        slackProperties.setProperty("slack.daily.summary.time", time);
    }
}

// Made with Bob
