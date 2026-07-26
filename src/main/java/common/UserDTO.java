package common;

import java.io.Serializable;

/**
 * UserDTO (Data Transfer Object)
 * -----------------------------------------------------------------
 * users table ကို ကိုယ်စားပြုတဲ့ Object ။ Admin/Customer နှစ်မျိုးလုံး
 * ဒီ Class တစ်ခုတည်းကိုပဲ သုံးပါတယ် — role field ("admin" / "customer")
 * ကနေတဆင့် ခွဲခြားပါတယ်။ Password Hash ကို RMI ကနေတဆင့် Client ဆီ
 * ဘယ်တော့မှ ပြန်မပို့ပါ (Security) — ဒီ Object ထဲမှာ password field
 * လုံးဝ မထည့်ထားပါ။
 */
public class UserDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private int userId;
    private String username;
    private String email;
    private String role; // "admin" or "customer"

    public UserDTO() {
    }

    public UserDTO(int userId, String username, String email, String role) {
        this.userId = userId;
        this.username = username;
        this.email = email;
        this.role = role;
    }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    // Helper: role စစ်ဆေးခြင်းကို JSP/Servlet ထဲမှာ တိုတိုရေးလို့ရအောင်
    public boolean isAdmin() { return "admin".equals(role); }
    public boolean isCustomer() { return "customer".equals(role); }
}