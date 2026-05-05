# 🚀 Deploy Shift Roster to Render.com - FREE

## ✅ What You Get (100% FREE)
- ✅ Free hosting forever (no credit card)
- ✅ Automatic HTTPS
- ✅ 750 hours/month free
- ✅ Works with your IBM DB2 database
- ✅ Custom domain support

---

## 📋 Step-by-Step Deployment Guide

### Step 1: Create Render Account (2 minutes)

1. Go to: **https://render.com**
2. Click **"Get Started"**
3. Sign up with:
   - GitHub account (recommended), OR
   - Email address
4. Verify your email
5. **No credit card required!**

---

### Step 2: Prepare Your Code (Already Done! ✅)

Your app is ready with:
- ✅ `render.yaml` - Render configuration
- ✅ `build.sh` - Build script
- ✅ All dependencies in `lib/` folder
- ✅ DB2 credentials configured

---

### Step 3: Deploy via GitHub (Recommended)

#### Option A: Deploy from GitHub

1. **Create GitHub Repository:**
   ```bash
   cd /Users/sushmitagour/Desktop/workspace/ShiftRosterWeb
   git init
   git add .
   git commit -m "Initial commit - Shift Roster App"
   ```

2. **Push to GitHub:**
   - Go to https://github.com/new
   - Create new repository: `shift-roster-app`
   - Follow instructions to push:
   ```bash
   git remote add origin https://github.com/YOUR_USERNAME/shift-roster-app.git
   git branch -M main
   git push -u origin main
   ```

3. **Connect to Render:**
   - Go to Render Dashboard
   - Click **"New +"** → **"Web Service"**
   - Click **"Connect GitHub"**
   - Select your repository: `shift-roster-app`
   - Click **"Connect"**

4. **Configure Service:**
   - **Name:** `shift-roster-app`
   - **Environment:** `Java`
   - **Build Command:** `./build.sh`
   - **Start Command:** `java -cp "bin:lib/*" Main`
   - **Plan:** Select **"Free"**

5. **Add Environment Variables:**
   Click "Advanced" → "Add Environment Variable":
   - `DB2_HOSTNAME` = `37ce34cb-6ab9-40ad-ac74-34329e841b97-jptok.bt1ibm.db2.ibmappdomain.cloud`
   - `DB2_PORT` = `32640`
   - `DB2_DATABASE` = `bludb`
   - `DB2_USERNAME` = `ee247a53`
   - `DB2_PASSWORD` = `hkkrTSp2JYAzkGJh`
   - `PORT` = `8080`

6. **Deploy:**
   - Click **"Create Web Service"**
   - Wait 3-5 minutes for deployment
   - Your app will be live!

---

#### Option B: Deploy without GitHub (Manual Upload)

1. **Create ZIP file:**
   ```bash
   cd /Users/sushmitagour/Desktop/workspace/ShiftRosterWeb
   zip -r shift-roster-app.zip . -x "*.git*" -x "bin/*" -x "*.DS_Store"
   ```

2. **Upload to Render:**
   - Go to Render Dashboard
   - Click **"New +"** → **"Web Service"**
   - Select **"Deploy from Git"** → **"Public Git repository"**
   - Enter: `https://github.com/YOUR_USERNAME/shift-roster-app` (after pushing)

---

### Step 4: Verify Deployment

1. **Check Build Logs:**
   - In Render dashboard, click on your service
   - View "Logs" tab
   - Look for: `✅ Compilation successful!`

2. **Get Your App URL:**
   - In service dashboard, find your URL
   - Example: `https://shift-roster-app.onrender.com`

3. **Test Your App:**
   - Open the URL in browser
   - Login with:
     - Username: `admin`
     - Password: `admin123`

---

## 🔧 Troubleshooting

### Build Fails

**Error:** "javac: command not found"
**Solution:** Render will auto-detect Java. If not, add to `render.yaml`:
```yaml
buildCommand: |
  apt-get update
  apt-get install -y openjdk-11-jdk
  ./build.sh
```

### App Won't Start

**Check logs for:**
- Database connection errors
- Port binding issues
- Missing dependencies

**Solution:** Verify environment variables are set correctly

### Database Connection Failed

**Error:** "Connection refused to DB2"
**Solution:** 
1. Verify DB2 credentials in environment variables
2. Check if DB2 instance is running in IBM Cloud
3. Verify firewall allows connections from Render IPs

---

## 📊 Monitor Your App

### View Logs
- Go to Render Dashboard
- Click your service
- Click "Logs" tab
- See real-time logs

### Check Metrics
- CPU usage
- Memory usage
- Request count
- Response times

---

## 🔄 Update Your App

### Automatic Updates (with GitHub)
1. Make code changes locally
2. Commit and push:
   ```bash
   git add .
   git commit -m "Update feature"
   git push
   ```
3. Render auto-deploys! (takes 2-3 minutes)

### Manual Updates
1. Make changes
2. Re-upload ZIP or push to Git
3. Render rebuilds automatically

---

## 💰 Cost Breakdown

### Free Tier Includes:
- ✅ 750 hours/month (enough for 24/7 operation)
- ✅ Automatic HTTPS/SSL
- ✅ Custom domains
- ✅ Automatic deployments
- ✅ Build minutes included

### Limitations:
- ⚠️ App sleeps after 15 min of inactivity (wakes on first request)
- ⚠️ 512MB RAM limit
- ⚠️ Shared CPU

**Total Cost: $0/month** 🎉

---

## 🎯 Next Steps

1. ✅ Deploy to Render (follow steps above)
2. ✅ Test your application
3. ✅ Share the URL with your team
4. ✅ Set up custom domain (optional)
5. ✅ Configure Slack notifications (optional)

---

## 📞 Support

### Render Support:
- Docs: https://render.com/docs
- Community: https://community.render.com
- Status: https://status.render.com

### Your App:
- DB2 Dashboard: https://cloud.ibm.com/resources
- Render Dashboard: https://dashboard.render.com

---

## ✅ Deployment Checklist

- [ ] Render account created
- [ ] Code pushed to GitHub (or ZIP ready)
- [ ] Web Service created on Render
- [ ] Environment variables configured
- [ ] Build successful
- [ ] App accessible via URL
- [ ] Can login with admin credentials
- [ ] Database connection working
- [ ] Can create teams and members

---

**🎉 Your app will be live at: `https://shift-roster-app.onrender.com`**

**Made with ❤️ by Bob**