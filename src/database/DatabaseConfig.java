package database;

/**
 * Database Configuration
 * Supports both PostgreSQL and DB2
 * Priority: DB2 > PostgreSQL
 */
public class DatabaseConfig {
    
    // PostgreSQL configuration from environment variables
    private static final String DATABASE_URL = System.getenv("DATABASE_URL");
    private static final String PG_HOST = System.getenv("PG_HOST");
    private static final String PG_PORT = System.getenv("PG_PORT") != null ?
        System.getenv("PG_PORT") : "5432";
    private static final String PG_DATABASE = System.getenv("PG_DATABASE");
    private static final String PG_USER = System.getenv("PG_USER");
    private static final String PG_PASSWORD = System.getenv("PG_PASSWORD");
    
    /**
     * Check if PostgreSQL configuration is available
     */
    public static boolean isPostgreSQLConfigured() {
        return (DATABASE_URL != null && !DATABASE_URL.isEmpty()) ||
               (PG_HOST != null && PG_DATABASE != null);
    }
    
    /**
     * Get database type - checks DB2 first, then PostgreSQL
     */
    public static String getDatabaseType() {
        if (DB2Config.isDB2Configured()) {
            return "DB2";
        }
        return "PostgreSQL";
    }
    
    /**
     * Check if any database is configured
     */
    public static boolean isDatabaseConfigured() {
        return DB2Config.isDB2Configured() || isPostgreSQLConfigured();
    }
    
    public static String getJdbcUrl() {
        // Check DB2 first
        if (DB2Config.isDB2Configured()) {
            return DB2Config.getJdbcUrl();
        }
        
        // Then PostgreSQL
        if (DATABASE_URL != null && !DATABASE_URL.isEmpty()) {
            String jdbcUrl = DATABASE_URL;
            
            // Extract components from URL
            String host = "localhost";
            String port = "5432";
            String database = "";
            String params = "";
            
            try {
                // Remove protocol prefix
                String withoutProtocol = jdbcUrl;
                if (withoutProtocol.contains("://")) {
                    withoutProtocol = withoutProtocol.split("://", 2)[1];
                }
                
                // Split user@host/database?params
                String[] atSplit = withoutProtocol.split("@", 2);
                if (atSplit.length == 2) {
                    // Has user part, use the host part
                    String hostPart = atSplit[1];
                    
                    // Extract host:port
                    if (hostPart.contains("/")) {
                        String[] slashSplit = hostPart.split("/", 2);
                        String hostPort = slashSplit[0];
                        
                        if (hostPort.contains(":")) {
                            String[] portSplit = hostPort.split(":", 2);
                            host = portSplit[0];
                            port = portSplit[1];
                        } else {
                            host = hostPort;
                        }
                        
                        // Extract database and params
                        if (slashSplit.length > 1) {
                            if (slashSplit[1].contains("?")) {
                                String[] paramSplit = slashSplit[1].split("\\?", 2);
                                database = paramSplit[0];
                                params = paramSplit.length > 1 ? paramSplit[1] : "";
                            } else {
                                database = slashSplit[1];
                            }
                        }
                    }
                }
                
                // Build proper JDBC URL
                String sslMode = host.equals("localhost") || host.equals("127.0.0.1") ? "disable" : "require";
                if (!params.contains("sslmode=")) {
                    params = params.isEmpty() ? "sslmode=" + sslMode : params + "&sslmode=" + sslMode;
                }
                
                jdbcUrl = String.format("jdbc:postgresql://%s:%s/%s?%s", host, port, database, params);
                return jdbcUrl;
                
            } catch (Exception e) {
                System.err.println("Error parsing DATABASE_URL: " + e.getMessage());
                // Fallback to simple conversion
                if (jdbcUrl.startsWith("postgres://")) {
                    jdbcUrl = "jdbc:postgresql://" + jdbcUrl.substring("postgres://".length());
                } else if (jdbcUrl.startsWith("postgresql://")) {
                    jdbcUrl = "jdbc:postgresql://" + jdbcUrl.substring("postgresql://".length());
                }
                return jdbcUrl;
            }
        }
        
        if (PG_HOST != null && PG_DATABASE != null) {
            // Use sslmode=disable for local connections, require for remote
            String sslMode = PG_HOST.equals("localhost") || PG_HOST.equals("127.0.0.1")
                ? "disable" : "require";
            return String.format("jdbc:postgresql://%s:%s/%s?sslmode=%s",
                PG_HOST, PG_PORT, PG_DATABASE, sslMode);
        }
        
        // No database configuration found
        throw new RuntimeException("Database configuration not found. Please set DB2 or PostgreSQL environment variables.");
    }
    
    public static String getUsername() {
        // Check DB2 first
        if (DB2Config.isDB2Configured()) {
            return DB2Config.getUsername();
        }
        
        // Then PostgreSQL
        if (DATABASE_URL != null && !DATABASE_URL.isEmpty()) {
            try {
                // Handle postgresql://user@host or postgresql://user:pass@host
                String withoutProtocol = DATABASE_URL;
                if (withoutProtocol.contains("://")) {
                    withoutProtocol = withoutProtocol.split("://")[1];
                }
                
                if (withoutProtocol.contains("@")) {
                    String userInfo = withoutProtocol.split("@")[0];
                    if (userInfo.contains(":")) {
                        return userInfo.split(":")[0];
                    }
                    return userInfo; // No password, just username
                }
            } catch (Exception e) {
                System.err.println("Error parsing username from DATABASE_URL: " + e.getMessage());
                return null;
            }
        }
        return PG_USER;
    }
    
    public static String getPassword() {
        // Check DB2 first
        if (DB2Config.isDB2Configured()) {
            return DB2Config.getPassword();
        }
        
        // Then PostgreSQL
        if (DATABASE_URL != null && !DATABASE_URL.isEmpty()) {
            try {
                // Handle postgresql://user@host or postgresql://user:pass@host
                String withoutProtocol = DATABASE_URL;
                if (withoutProtocol.contains("://")) {
                    withoutProtocol = withoutProtocol.split("://")[1];
                }
                
                if (withoutProtocol.contains("@")) {
                    String userInfo = withoutProtocol.split("@")[0];
                    if (userInfo.contains(":")) {
                        return userInfo.split(":")[1];
                    }
                    return null; // No password in URL
                }
            } catch (Exception e) {
                System.err.println("Error parsing password from DATABASE_URL: " + e.getMessage());
                return null;
            }
        }
        return PG_PASSWORD;
    }
    
    public static String getDriverClass() {
        if (DB2Config.isDB2Configured()) {
            return DB2Config.getDriverClass();
        }
        return "org.postgresql.Driver";
    }
    
    public static void printConfig() {
        if (DB2Config.isDB2Configured()) {
            DB2Config.printConfig();
        } else {
            System.out.println("📊 Database Configuration:");
            System.out.println("   Type: PostgreSQL");
            System.out.println("   JDBC URL: " + maskPassword(getJdbcUrl()));
            System.out.println("   User: " + getUsername());
            System.out.println("   Database: " + PG_DATABASE);
            System.out.println("   Host: " + PG_HOST);
        }
    }
    
    private static String maskPassword(String url) {
        if (url.contains("@")) {
            String[] parts = url.split("@");
            String credentials = parts[0];
            if (credentials.contains(":")) {
                String[] credParts = credentials.split(":");
                return credParts[0] + ":****@" + parts[1];
            }
        }
        return url;
    }
}

// Made with Bob
