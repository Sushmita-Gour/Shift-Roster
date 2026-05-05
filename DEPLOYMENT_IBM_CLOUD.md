# Deployment Guide: Shift Roster Web Application to IBM Cloud

## Prerequisites

1. **IBM Cloud Account**: Sign up at [cloud.ibm.com](https://cloud.ibm.com)
2. **IBM Cloud CLI**: Install from [IBM Cloud CLI](https://cloud.ibm.com/docs/cli)
3. **Java Runtime**: Java 11 or higher
4. **Git**: For version control

## Deployment Options

### Option 1: Deploy as Cloud Foundry Application

#### Step 1: Prepare Your Application

1. Create a `manifest.yml` file in your project root:

```yaml
applications:
- name: shift-roster-app
  memory: 512M
  instances: 1
  buildpack: java_buildpack
  path: .
  command: java -jar ShiftRosterWeb.jar
  env:
    JBP_CONFIG_OPEN_JDK_JRE: '{ jre: { version: 11.+ } }'
```

2. Create a startup script `start.sh`:

```bash
#!/bin/bash
java -cp ".:lib/*:bin" Main
```

#### Step 2: Package Your Application

```bash
# Compile the application
javac -cp "lib/*" -d bin src/**/*.java

# Create a JAR file (optional)
jar cvf ShiftRosterWeb.jar -C bin . -C lib .
```

#### Step 3: Login to IBM Cloud

```bash
# Login to IBM Cloud
ibmcloud login

# Target Cloud Foundry
ibmcloud target --cf

# Select your organization and space
ibmcloud target -o YOUR_ORG -s YOUR_SPACE
```

#### Step 4: Deploy the Application

```bash
# Push the application
ibmcloud cf push shift-roster-app

# Check application status
ibmcloud cf apps
```

---

### Option 2: Deploy as Container on IBM Cloud Kubernetes Service

#### Step 1: Create a Dockerfile

Create `Dockerfile` in your project root:

```dockerfile
FROM openjdk:11-jre-slim

# Set working directory
WORKDIR /app

# Copy application files
COPY bin/ /app/bin/
COPY lib/ /app/lib/
COPY database/ /app/database/
COPY public/ /app/public/
COPY src/ /app/src/

# Expose port
EXPOSE 8080

# Run the application
CMD ["java", "-cp", ".:lib/*:bin", "Main"]
```

#### Step 2: Build and Push Docker Image

```bash
# Login to IBM Cloud Container Registry
ibmcloud cr login

# Create a namespace (if not exists)
ibmcloud cr namespace-add shift-roster

# Build Docker image
docker build -t us.icr.io/shift-roster/shift-roster-app:v1 .

# Push to IBM Cloud Container Registry
docker push us.icr.io/shift-roster/shift-roster-app:v1
```

#### Step 3: Deploy to Kubernetes

Create `deployment.yaml`:

```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: shift-roster-deployment
spec:
  replicas: 1
  selector:
    matchLabels:
      app: shift-roster
  template:
    metadata:
      labels:
        app: shift-roster
    spec:
      containers:
      - name: shift-roster
        image: us.icr.io/shift-roster/shift-roster-app:v1
        ports:
        - containerPort: 8080
        volumeMounts:
        - name: database-storage
          mountPath: /app/database
      volumes:
      - name: database-storage
        persistentVolumeClaim:
          claimName: database-pvc
---
apiVersion: v1
kind: Service
metadata:
  name: shift-roster-service
spec:
  type: LoadBalancer
  selector:
    app: shift-roster
  ports:
  - protocol: TCP
    port: 80
    targetPort: 8080
---
apiVersion: v1
kind: PersistentVolumeClaim
metadata:
  name: database-pvc
spec:
  accessModes:
    - ReadWriteOnce
  resources:
    requests:
      storage: 1Gi
```

Deploy to Kubernetes:

```bash
# Connect to your Kubernetes cluster
ibmcloud ks cluster config --cluster YOUR_CLUSTER_NAME

# Apply the deployment
kubectl apply -f deployment.yaml

# Check deployment status
kubectl get deployments
kubectl get services
kubectl get pods
```

---

### Option 3: Deploy on IBM Cloud Code Engine

#### Step 1: Create Code Engine Project

```bash
# Install Code Engine plugin
ibmcloud plugin install code-engine

# Create a project
ibmcloud ce project create --name shift-roster-project

# Select the project
ibmcloud ce project select --name shift-roster-project
```

#### Step 2: Build and Deploy

```bash
# Build from source
ibmcloud ce application create \
  --name shift-roster-app \
  --build-source . \
  --strategy dockerfile \
  --port 8080 \
  --min-scale 1 \
  --max-scale 3 \
  --cpu 0.5 \
  --memory 1G

# Check application status
ibmcloud ce application get --name shift-roster-app
```

---

## Database Considerations

### Option A: Use IBM Cloud Databases for PostgreSQL

1. Create a PostgreSQL instance:
```bash
ibmcloud resource service-instance-create shift-roster-db \
  databases-for-postgresql standard us-south
```

2. Modify your application to use PostgreSQL instead of SQLite
3. Update connection strings with IBM Cloud credentials

### Option B: Use Persistent Storage (for SQLite)

- For Cloud Foundry: Use volume services
- For Kubernetes: Use PersistentVolumeClaim (shown above)
- For Code Engine: Mount a volume

---

## Environment Variables

Set these environment variables in IBM Cloud:

```bash
# For Cloud Foundry
ibmcloud cf set-env shift-roster-app PORT 8080
ibmcloud cf set-env shift-roster-app DB_PATH /app/database/roster.db

# For Kubernetes (in deployment.yaml)
env:
  - name: PORT
    value: "8080"
  - name: DB_PATH
    value: "/app/database/roster.db"

# For Code Engine
ibmcloud ce application update --name shift-roster-app \
  --env PORT=8080 \
  --env DB_PATH=/app/database/roster.db
```

---

## Post-Deployment Steps

1. **Get Application URL**:
```bash
# Cloud Foundry
ibmcloud cf apps

# Kubernetes
kubectl get service shift-roster-service

# Code Engine
ibmcloud ce application get --name shift-roster-app
```

2. **Test the Application**:
```bash
curl https://your-app-url.mybluemix.net
```

3. **View Logs**:
```bash
# Cloud Foundry
ibmcloud cf logs shift-roster-app --recent

# Kubernetes
kubectl logs -l app=shift-roster

# Code Engine
ibmcloud ce application logs --name shift-roster-app
```

4. **Scale the Application**:
```bash
# Cloud Foundry
ibmcloud cf scale shift-roster-app -i 2

# Kubernetes
kubectl scale deployment shift-roster-deployment --replicas=2

# Code Engine
ibmcloud ce application update --name shift-roster-app --max-scale 5
```

---

## Monitoring and Maintenance

1. **Enable Monitoring**:
   - Use IBM Cloud Monitoring with Sysdig
   - Set up alerts for application health

2. **Backup Database**:
```bash
# For SQLite, schedule regular backups
kubectl exec -it POD_NAME -- sqlite3 /app/database/roster.db .dump > backup.sql
```

3. **Update Application**:
```bash
# Cloud Foundry
ibmcloud cf push shift-roster-app

# Kubernetes
kubectl set image deployment/shift-roster-deployment \
  shift-roster=us.icr.io/shift-roster/shift-roster-app:v2

# Code Engine
ibmcloud ce application update --name shift-roster-app --image NEW_IMAGE
```

---

## Troubleshooting

1. **Application won't start**:
   - Check logs: `ibmcloud cf logs shift-roster-app --recent`
   - Verify Java version compatibility
   - Check memory allocation

2. **Database connection issues**:
   - Verify database path is writable
   - Check persistent storage is mounted correctly
   - Ensure database file permissions

3. **Port binding issues**:
   - Ensure application listens on PORT environment variable
   - Default Cloud Foundry port is assigned dynamically

---

## Security Best Practices

1. **Use HTTPS**: Enable SSL/TLS certificates
2. **Secure Database**: Use IBM Cloud Databases with encryption
3. **Access Control**: Implement IBM Cloud IAM policies
4. **Secrets Management**: Use IBM Cloud Secrets Manager for sensitive data

---

## Cost Optimization

1. **Use Lite/Free Tier**: Start with free tier services
2. **Auto-scaling**: Configure based on actual usage
3. **Resource Limits**: Set appropriate CPU and memory limits
4. **Monitoring**: Track usage to optimize costs

---

## Support and Resources

- IBM Cloud Documentation: https://cloud.ibm.com/docs
- IBM Cloud Support: https://cloud.ibm.com/unifiedsupport
- Community Forums: https://community.ibm.com/community/user/cloud/home

---

**Recommended Approach**: Start with **Code Engine** for simplest deployment with automatic scaling and minimal configuration.
