# Slack Integration - Quick Start Guide

## 🚀 Get Started in 5 Minutes!

### Step 1: Get Webhook URL (2 minutes)

1. Open https://api.slack.com/apps
2. Click "Create New App" → "From scratch"
3. Name: `Roster Manager`, select your workspace
4. Click "Incoming Webhooks" → Toggle ON
5. Click "Add New Webhook to Workspace"
6. Select channel (e.g., #general)
7. Copy the webhook URL

### Step 2: Configure (1 minute)

**Option A: Quick File Edit**
```bash
# Edit the config file
nano config/slack.properties

# Paste your webhook URL and enable:
slack.webhook.url=https://hooks.slack.com/services/YOUR/WEBHOOK/URL
slack.enabled=true

# Save and restart server
```

**Option B: Use Admin UI** (No restart needed!)
1. Login as admin
2. Go to Settings tab
3. Paste webhook URL
4. Enable Slack
5. Click "Test Connection"
6. Save!

### Step 3: Test (30 seconds)

Click "Test Connection" button - you should see a message in your Slack channel!

## ✅ Done!

Your roster system will now send notifications to Slack for:
- 📅 Roster generation
- 🏖️ Leave requests
- ✅ Leave approvals
- 👤 New users
- 👥 New teams

## 📝 Notes

- Works on localhost (no ngrok needed!)
- Change webhook URL anytime
- Enable/disable specific notifications
- Webhook URL is git-ignored (secure)

## 🆘 Need Help?

See full guide: [SLACK_INTEGRATION_GUIDE.md](SLACK_INTEGRATION_GUIDE.md)