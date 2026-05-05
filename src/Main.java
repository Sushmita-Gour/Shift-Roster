import server.WebServer;

/**
 * Main entry point for Shift Roster Web Application
 * 
 * Features:
 * - Team and Member Management
 * - Manual and Automatic Shift Assignment
 * - Leave Tracking
 * - Availability Management
 * - SQLite Database for Persistent Storage
 * - Browser-based Interface
 * 
 * @author Bob - AI Software Engineer
 * @version 1.0
 */
public class Main {
    public static void main(String[] args) {
        System.out.println("╔════════════════════════════════════════════════════════╗");
        System.out.println("║     Shift Roster Management System - Web Edition      ║");
        System.out.println("║                    Version 1.0                         ║");
        System.out.println("╚════════════════════════════════════════════════════════╝");
        System.out.println();
        
        try {
            // Initialize and start web server
            WebServer server = new WebServer();
            
            // Add shutdown hook
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                System.out.println("\n🛑 Shutting down server...");
                server.stop();
            }));
            
            // Start server
            server.start();
            
        } catch (Exception e) {
            System.err.println("❌ Failed to start application: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}

// Made with Bob
