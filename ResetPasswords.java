import database.DatabaseManager;
import java.security.MessageDigest;

/**
 * Reset user passwords to default values
 */
public class ResetPasswords {
    
    private static String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            throw new RuntimeException("SHA-256 algorithm not found", e);
        }
    }
    
    public static void main(String[] args) {
        System.out.println("🔐 Password Reset Utility\n");
        
        try {
            DatabaseManager db = DatabaseManager.getInstance();
            
            // Reset admin password to "admin123"
            String adminHash = hashPassword("admin123");
            System.out.println("Admin password hash: " + adminHash);
            db.changePassword(4, "admin123"); // Assuming admin user_id is 4
            System.out.println("✅ Admin password reset to: admin123");
            
            // Reset user password to "user123"
            String userHash = hashPassword("user123");
            System.out.println("User password hash: " + userHash);
            db.changePassword(1, "user123"); // Assuming user user_id is 1
            System.out.println("✅ User password reset to: user123");
            
            System.out.println("\n🎉 Passwords reset successfully!");
            System.out.println("\nYou can now login with:");
            System.out.println("  Admin: username=admin, password=admin123");
            System.out.println("  User:  username=user, password=user123");
            
            db.close();
            
        } catch (Exception e) {
            System.err.println("❌ Failed to reset passwords: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}

// Made with Bob
