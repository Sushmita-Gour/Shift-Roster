package server;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import database.DatabaseManager;
import utils.ShiftReminderScheduler;
import utils.DailyMorningSummaryScheduler;
import utils.SlackNotifier;
import utils.ConfigManager;

import java.io.*;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * Simple HTTP Web Server for Shift Roster Application
 */
public class WebServer {
    private static final int PORT = 8080;
    private HttpServer server;
    private DatabaseManager db;
    private ShiftReminderScheduler shiftReminderScheduler;
    private DailyMorningSummaryScheduler dailyMorningSummaryScheduler;
    
    public WebServer() {
        try {
            db = DatabaseManager.getInstance();
            server = HttpServer.create(new InetSocketAddress(PORT), 0);
            
            // Static file handlers
            server.createContext("/", new StaticFileHandler());
            server.createContext("/css/", new StaticFileHandler());
            server.createContext("/js/", new StaticFileHandler());
            
            // API endpoints
            // Authentication endpoints
            server.createContext("/api/login", new APIHandler(db, "login"));
            server.createContext("/api/logout", new APIHandler(db, "logout"));
            server.createContext("/api/validate-session", new APIHandler(db, "validate-session"));
            server.createContext("/api/change-password", new APIHandler(db, "change-password"));
            server.createContext("/api/users", new APIHandler(db, "users"));
            
            // Other endpoints
            server.createContext("/api/teams", new APIHandler(db, "teams"));
            server.createContext("/api/members", new APIHandler(db, "members"));
            server.createContext("/api/members/link", new APIHandler(db, "members/link"));
            server.createContext("/api/shifts", new APIHandler(db, "shifts"));
            server.createContext("/api/roster/delete", new APIHandler(db, "roster/delete"));
            server.createContext("/api/roster", new APIHandler(db, "roster"));
            server.createContext("/api/leaves", new APIHandler(db, "leaves"));
            server.createContext("/api/availability", new APIHandler(db, "availability"));
            server.createContext("/api/generate", new APIHandler(db, "generate"));
            
            // Test endpoint for morning summary
            server.createContext("/api/test-morning-summary", new HttpHandler() {
                @Override
                public void handle(HttpExchange exchange) throws IOException {
                    if (dailyMorningSummaryScheduler != null) {
                        dailyMorningSummaryScheduler.triggerNow();
                        String response = "{\"success\": true, \"message\": \"Morning summary triggered\"}";
                        exchange.getResponseHeaders().set("Content-Type", "application/json");
                        exchange.sendResponseHeaders(200, response.length());
                        OutputStream os = exchange.getResponseBody();
                        os.write(response.getBytes());
                        os.close();
                    } else {
                        String response = "{\"success\": false, \"message\": \"Scheduler not initialized\"}";
                        exchange.sendResponseHeaders(500, response.length());
                        OutputStream os = exchange.getResponseBody();
                        os.write(response.getBytes());
                        os.close();
                    }
                }
            });
            
            server.setExecutor(null);
            System.out.println("✅ Web Server initialized on port " + PORT);
            
            // Initialize schedulers
            ConfigManager configManager = ConfigManager.getInstance();
            SlackNotifier slackNotifier = new SlackNotifier(
                configManager.getSlackWebhookUrl(),
                configManager.isSlackEnabled()
            );
            shiftReminderScheduler = new ShiftReminderScheduler(db, slackNotifier, configManager);
            dailyMorningSummaryScheduler = new DailyMorningSummaryScheduler(db, slackNotifier);
            
        } catch (IOException e) {
            System.err.println("❌ Failed to start server: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    public void start() {
        server.start();
        System.out.println("🚀 Server started successfully!");
        System.out.println("📱 Open your browser and navigate to: http://localhost:" + PORT);
        System.out.println("⏹️  Press Ctrl+C to stop the server");
        
        // Start schedulers
        shiftReminderScheduler.start();
        dailyMorningSummaryScheduler.start();
    }
    
    public void stop() {
        server.stop(0);
        if (shiftReminderScheduler != null) {
            shiftReminderScheduler.stop();
        }
        if (dailyMorningSummaryScheduler != null) {
            dailyMorningSummaryScheduler.stop();
        }
        db.close();
        System.out.println("✅ Server stopped");
    }
    
    /**
     * Handler for static files (HTML, CSS, JS)
     */
    static class StaticFileHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String path = exchange.getRequestURI().getPath();
            
            // Default to index.html
            if (path.equals("/")) {
                path = "/index.html";
            }
            
            // Map to public directory
            String filePath = "public" + path;
            File file = new File(filePath);
            
            if (file.exists() && !file.isDirectory()) {
                // Determine content type
                String contentType = getContentType(filePath);
                
                // Read file
                byte[] fileContent = Files.readAllBytes(Paths.get(filePath));
                
                // Send response with no-cache headers
                exchange.getResponseHeaders().set("Content-Type", contentType);
                exchange.getResponseHeaders().set("Cache-Control", "no-cache, no-store, must-revalidate");
                exchange.getResponseHeaders().set("Pragma", "no-cache");
                exchange.getResponseHeaders().set("Expires", "0");
                exchange.sendResponseHeaders(200, fileContent.length);
                OutputStream os = exchange.getResponseBody();
                os.write(fileContent);
                os.close();
            } else {
                // 404 Not Found
                String response = "404 - File Not Found: " + path;
                exchange.sendResponseHeaders(404, response.length());
                OutputStream os = exchange.getResponseBody();
                os.write(response.getBytes());
                os.close();
            }
        }
        
        private String getContentType(String filePath) {
            if (filePath.endsWith(".html")) return "text/html";
            if (filePath.endsWith(".css")) return "text/css";
            if (filePath.endsWith(".js")) return "application/javascript";
            if (filePath.endsWith(".json")) return "application/json";
            if (filePath.endsWith(".png")) return "image/png";
            if (filePath.endsWith(".jpg") || filePath.endsWith(".jpeg")) return "image/jpeg";
            if (filePath.endsWith(".gif")) return "image/gif";
            if (filePath.endsWith(".svg")) return "image/svg+xml";
            return "text/plain";
        }
    }
}

// Made with Bob
