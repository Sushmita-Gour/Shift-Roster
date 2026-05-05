import java.security.MessageDigest;

public class TestHash {
    public static void main(String[] args) throws Exception {
        String[] passwords = {"admin123", "user123"};
        for (String password : passwords) {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            System.out.println(password + " -> " + hexString.toString());
        }
    }
}
