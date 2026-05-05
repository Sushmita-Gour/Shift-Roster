import database.DatabaseManager;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Test program to verify date query fix for PostgreSQL
 */
public class TestDateQuery {
    public static void main(String[] args) {
        System.out.println("🧪 Testing Date Query Fix for PostgreSQL\n");
        
        try {
            DatabaseManager db = DatabaseManager.getInstance();
            
            // Test 1: Query with date parameter (like ShiftReminderScheduler does)
            System.out.println("Test 1: Querying rosters with date parameter");
            LocalDate tomorrow = LocalDate.now().plusDays(1);
            String tomorrowDate = tomorrow.format(DateTimeFormatter.ISO_LOCAL_DATE);
            
            String query1 = "SELECT COUNT(*) as count FROM rosters WHERE shift_date = ?";
            ResultSet rs1 = db.executeQuery(query1, tomorrowDate);
            if (rs1.next()) {
                System.out.println("✅ Query executed successfully! Count: " + rs1.getInt("count"));
            }
            rs1.close();
            
            // Test 2: Query with BETWEEN dates (like DailyMorningSummaryScheduler does)
            System.out.println("\nTest 2: Querying leaves with date range");
            String todayDate = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);
            
            String query2 = "SELECT COUNT(*) as count FROM leaves WHERE ? BETWEEN start_date AND end_date";
            ResultSet rs2 = db.executeQuery(query2, todayDate);
            if (rs2.next()) {
                System.out.println("✅ Query executed successfully! Count: " + rs2.getInt("count"));
            }
            rs2.close();
            
            // Test 3: Complex query like in ShiftReminderScheduler
            System.out.println("\nTest 3: Complex join query with date parameter");
            String query3 = "SELECT m.member_name, s.shift_name " +
                           "FROM rosters r " +
                           "JOIN members m ON r.member_id = m.member_id " +
                           "JOIN shift_types s ON r.shift_id = s.shift_id " +
                           "WHERE r.shift_date = ? LIMIT 5";
            ResultSet rs3 = db.executeQuery(query3, tomorrowDate);
            int count = 0;
            while (rs3.next()) {
                count++;
                System.out.println("   - " + rs3.getString("member_name") + ": " + rs3.getString("shift_name"));
            }
            System.out.println("✅ Query executed successfully! Found " + count + " records");
            rs3.close();
            
            System.out.println("\n🎉 All tests passed! Date query fix is working correctly.");
            
            db.close();
            
        } catch (Exception e) {
            System.err.println("❌ Test failed: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}

// Made with Bob
