# Use OpenJDK 11 as base image
FROM openjdk:11-jre-slim

# Set working directory
WORKDIR /app

# Copy all files
COPY . .

# Compile Java application
RUN apt-get update && \
    apt-get install -y openjdk-11-jdk && \
    javac -cp "lib/*" -d bin src/Main.java src/database/*.java src/models/*.java src/server/*.java src/utils/*.java && \
    apt-get remove -y openjdk-11-jdk && \
    apt-get autoremove -y && \
    rm -rf /var/lib/apt/lists/*

# Expose port
EXPOSE 8080

# Set environment variable for port
ENV PORT=8080

# Run the application
CMD ["java", "-cp", "bin:lib/*", "Main"]