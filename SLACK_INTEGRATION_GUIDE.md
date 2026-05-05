# Slack Integration Guide

## Overview

The Roster Management System can send notifications to Slack channels for important events like roster generation, leave requests, user creation, and more.

## Features

✅ **Roster Notifications**
- New roster generated
- Daily roster summaries

✅ **Leave Management**
- New leave requests
- Leave approvals/rejections

✅ **User Management**
- New user created
- Team created

✅ **Flexible Configuration**
- Enable/disable notifications
- Configure via file or admin UI
- Test connection

## Setup Instructions

### Step 1: Get Slack Webhook URL

1. Go to [Slack API Apps](https://api.slack.com/apps)
2. Click **"Create New App"** → **"From scratch"**
3. Enter App Name: `Roster Manager` (or any name)
4. Select your Slack workspace
5. Click **"Create App"**

6. In the left sidebar, click **"Incoming Webhooks"**
7. Toggle the switch to **"On"**
8. Scroll down and click **"Add New Webhook to Workspace"**

9. Select the channel where you want notifications (e.g., `#roster-updates`)
10. Click **"Allow"**

11. Copy the Webhook URL (looks like):
   ```
   https://hooks.slack.com/services/T00000000/B00000000/XXXXXXXXXXXXXXXXXXXX
   ```

### Step 2: Configure the Application

#### Option A: Using Configuration File (Quick Setup)

1. Open `config/slack.properties`
2. Paste your webhook URL:
   ```properties
   slack.webhook.url=https://hooks.slack.com/services/YOUR/WEBHOOK/URL
   ```
3. Enable Slack notifications:
   ```properties
   slack.enabled=true
   ```
4. Save the file
5. Restart the server

#### Option B: Using Admin UI (Recommended)

1. Login as admin
2. Go to **Settings** tab
3. Click **"Slack Integration"**
4. Paste your webhook URL
5. Enable notifications
6. Click **"Test Connection"** to verify
7. Click **"Save Settings"**
8. No restart needed!

### Step 3: Test the Integration

1. In the admin UI, click **"Test Connection"**
2. Check your Slack channel for a test message
3. If successful, you'll see: ✅ "Connection successful!"

## Configuration Options

### Notification Settings

You can enable/disable specific notifications:

```properties
# Enable/Disable individual notifications
slack.notify.roster.generated=true    # Notify when roster is generated
slack.notify.leave.request=true       # Notify on new leave requests
slack.notify.leave.status=true        # Notify on leave approval/rejection
slack.notify.user.created=true        # Notify when new user is created
slack.notify.team.created=true        # Notify when new team is created
slack.notify.daily.summary=false      # Send daily roster summary
```

### Daily Summary

Enable daily roster summaries:

```properties
slack.notify.daily.summary=true
slack.daily.summary.time=09:00        # 24-hour format
```

## Notification Examples

### Roster Generated
```
📅 Roster Generated Successfully!
Month: 2024-01
Total Shifts Assigned: 150
Time: 2024-01-15 10:30:00
```

### Leave Request
```
🏖️ New Leave Request
Employee: John Doe
Type: Vacation
From: 2024-01-20
To: 2024-01-25
Time: 2024-01-15 14:20:00
```

### Leave Approved
```
✅ Leave Approved
Employee: John Doe
Type: Vacation
Status: Approved
By: Admin
Time: 2024-01-15 15:00:00
```

### User Created
```
👤 New User Created
Username: johndoe
Name: John Doe
Role: user
Team: Engineering
Time: 2024-01-15 09:00:00
```

### Team Created
```
👥 New Team Created
Team Name: Engineering
Description: Engineering Team
Time: 2024-01-15 08:30:00
```

### Daily Summary
```
📊 Daily Roster Summary - 2024-01-15
Total Members: 50
On Leave: 5
Scheduled: 40
Available: 5
```

## Troubleshooting

### Notifications Not Sending

1. **Check if Slack is enabled**
   - Verify `slack.enabled=true` in config
   - Or check "Enable Slack" in admin UI

2. **Verify Webhook URL**
   - Make sure URL is correct
   - Test with curl:
     ```bash
     curl -X POST -H 'Content-type: application/json' \
     --data '{"text":"Test"}' \
     YOUR_WEBHOOK_URL
     ```

3. **Check Permissions**
   - Ensure the app has permission to post in the channel
   - Re-authorize if needed

4. **Check Logs**
   - Look for error messages in server console
   - Check for network connectivity issues

### Webhook URL Changed

If you need to change the webhook URL:

1. **Via Config File**:
   - Edit `config/slack.properties`
   - Update `slack.webhook.url`
   - Restart server

2. **Via Admin UI**:
   - Go to Settings → Slack Integration
   - Paste new webhook URL
   - Click "Save Settings"
   - No restart needed!

### Testing on Localhost

Yes! Slack webhooks work on localhost because:
- Your app sends notifications TO Slack (outbound)
- No public URL needed
- No ngrok required
- Works behind firewall

## Security Best Practices

1. **Never commit webhook URL to git**
   - The `config/slack.properties` file is git-ignored
   - Use `slack.properties.template` for version control

2. **Protect webhook URL**
   - Treat it like a password
   - Don't share publicly
   - Regenerate if compromised

3. **Limit permissions**
   - Only give app access to necessary channels
   - Use dedicated channel for notifications

4. **Admin-only configuration**
   - Only admins can change Slack settings
   - Regular users cannot see webhook URL

## Switching Workspaces

To switch from test workspace to production:

1. Get new webhook URL from production workspace
2. Update in admin UI or config file
3. Test connection
4. Done! Same code works with new URL

## Advanced Usage

### Custom Notifications

You can add custom notifications by using the SlackNotifier class:

```java
SlackNotifier slack = new SlackNotifier(webhookUrl, true);
slack.sendMessage("Custom notification message");
slack.sendFormattedMessage("Title", "Message", "good");
```

### Notification Colors

- `good` - Green (success)
- `warning` - Yellow (warning)
- `danger` - Red (error)
- `#HEX` - Custom color

## Support

For issues or questions:
1. Check this guide
2. Test connection in admin UI
3. Check server logs
4. Verify Slack app permissions

## Changelog

- **v1.0** - Initial Slack integration
  - Incoming webhooks support
  - Configurable notifications
  - Admin UI for settings
  - Test connection feature