package database;

/**
 * DB2 Configuration for IBM Cloud DB2 on Cloud
 * Handles DB2 database connection configuration
 */
public class DB2Config {
    
    // DB2 configuration from environment variables
    private static final String DB2_HOSTNAME = System.getenv("DB2_HOSTNAME");
    private static final String DB2_PORT = System.getenv("DB2_PORT") != null ? 
        System.getenv("DB2_PORT") : "32640";
    private static final String DB2_DATABASE = System.getenv("DB2_DATABASE");
    private static final String DB2_USERNAME = System.getenv("DB2_USERNAME");
    private static final String DB2_PASSWORD = System.getenv("DB2_PASSWORD");
    
    /**
     * Check if DB2 configuration is available
     */
    public static boolean isDB2Configured() {
        return DB2_HOSTNAME != null && DB2_DATABASE != null && 
               DB2_USERNAME != null && DB2_PASSWORD != null;
    }
    
    /**
     * Get JDBC URL for DB2 connection with SSL
     */
    public static String getJdbcUrl() {
        if (!isDB2Configured()) {
            throw new RuntimeException("DB2 configuration not found. Please set DB2_HOSTNAME, DB2_DATABASE, DB2_USERNAME, and DB2_PASSWORD environment variables.");
        }
        
        // DB2 JDBC URL format with SSL connection
        return String.format(
            "jdbc:db2://%s:%s/%s:sslConnection=true;",
            DB2_HOSTNAME, DB2_PORT, DB2_DATABASE
        );
    }
    
    /**
     * Get DB2 username
     */
    public static String getUsername() {
        return DB2_USERNAME;
    }
    
    /**
     * Get DB2 password
     */
    public static String getPassword() {
        return DB2_PASSWORD;
    }
    
    /**
     * Get DB2 JDBC driver class name
     */
    public static String getDriverClass() {
        return "com.ibm.db2.jcc.DB2Driver";
    }
    
    /**
     * Get database type
     */
    public static String getDatabaseType() {
        return "DB2";
    }
    
    /**
     * Print configuration (with masked password)
     */
    public static void printConfig() {
        System.out.println("📊 Database Configuration:");
        System.out.println("   Type: DB2 on Cloud");
        System.out.println("   Host: " + DB2_HOSTNAME);
        System.out.println("   Port: " + DB2_PORT);
        System.out.println("   Database: " + DB2_DATABASE);
        System.out.println("   Username: " + DB2_USERNAME);
        System.out.println("   JDBC URL: " + maskPassword(getJdbcUrl()));
    }
    
    /**
     * Mask password in URL for logging
     */
    private static String maskPassword(String url) {
        return url.replaceAll("password=[^;]+", "password=****");
    }
}

// Made with Bob