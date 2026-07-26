package server;

import java.sql.Connection;
import java.sql.PreparedStatement;
import org.mindrot.jbcrypt.BCrypt;

/**
 * AdminCreator
 * -----------------------------------------------------------------
 * Admin Account ပထမဆုံးတစ်ခုကို users table ထဲ (role='admin' ဖြင့်)
 * Manual ထည့်ချင်ရင် ဒီ Class ကို Run As → Java Application လုပ်ပါ။
 */
public class AdminCreator {
    public static void main(String[] args) {
        String username = "admin";
        String password = "1234qwer"; // သင်အသုံးပြုချင်တဲ့ password

        String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt(10));

        try (Connection conn = DBConnection.getConnection()) {
            // အရင်ရှိပြီးသား admin username ကို ဖျက်ခြင်း
            String deleteSQL = "DELETE FROM users WHERE username = ?";
            PreparedStatement deleteStmt = conn.prepareStatement(deleteSQL);
            deleteStmt.setString(1, username);
            deleteStmt.executeUpdate();

            // Admin အသစ် ထည့်သွင်းခြင်း (role='admin')
            String insertSQL = "INSERT INTO users (username, email, password, role) VALUES (?, NULL, ?, 'admin')";
            PreparedStatement insertStmt = conn.prepareStatement(insertSQL);
            insertStmt.setString(1, username);
            insertStmt.setString(2, hashedPassword);

            int rows = insertStmt.executeUpdate();
            if (rows > 0) {
                System.out.println("Admin account created successfully!");
                System.out.println("Username: " + username);
                System.out.println("Password: " + password);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}