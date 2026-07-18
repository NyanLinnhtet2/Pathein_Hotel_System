package server;

import org.mindrot.jbcrypt.BCrypt;

import java.util.Scanner;

/**
 * PasswordHashGenerator
 * -----------------------------------------------------------------
 * ဒါက Production Code မဟုတ်ပါဘူး — Admin Account ပထမဆုံး တစ်ခု
 * Database ထဲ Manual ထည့်ဖို့ လိုအပ်တဲ့ "BCrypt Hash" ကို ထုတ်ပေးမယ့်
 * တစ်ကြိမ်တည်း သုံးရန် (One-time Use) Utility Class ပါ။
 *
 * အကြောင်းရင်း: adminLogin() (HotelDAO.java) က admins Table ထဲက
 * password column ကို BCrypt Hash ဖြစ်တယ်လို့ ယူဆပြီး Compare လုပ်ပါတယ်
 * (Plain Text နဲ့ တိုက်ရိုက် ယှဉ်လို့ မရပါ) — ဒါကြောင့် Admin User
 * ပထမဆုံးတစ်ယောက် Database ထဲ ထည့်ချင်ရင် Password ကို BCrypt နဲ့
 * Hash လုပ်ပြီးမှ INSERT လုပ်ရပါမယ်။
 *
 * အသုံးပြုနည်း (Eclipse ထဲမှာ):
 * 1. ဒီ Class ကို Right-click → Run As → Java Application
 * 2. Console ထဲမှာ Password ရိုက်ထည့်ပါ (ဥပမာ: admin123)
 * 3. ရလာတဲ့ Hash String ကို Copy ကူးပြီး အောက်ပါ SQL ကို phpMyAdmin/
 *    MySQL Workbench ထဲမှာ Run ပါ:
 *
 *    INSERT INTO admins (username, password) VALUES ('admin', '<ရလာသော Hash ကို ဒီနေရာတွင် ထည့်ပါ>');
 */
public class PasswordHashGenerator {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("=================================================");
        System.out.println(" Pathein Hotel — Admin Password Hash Generator");
        System.out.println("=================================================");
        System.out.print("Hash လုပ်ချင်သော Plain Password ကို ရိုက်ထည့်ပါ: ");

        String plainPassword = scanner.nextLine();

        // BCrypt.gensalt(): Hash တစ်ခုချင်းစီအတွက် Random Salt အသစ် ထုတ်ပေးတယ်
        // (ဒါကြောင့် Password တူတူ ထည့်ပေမယ့် Hash Output က ခြားနားတတ်ပါတယ် — ပုံမှန် အားသာချက်ပါ)
        String hashedPassword = BCrypt.hashpw(plainPassword, BCrypt.gensalt());

        System.out.println("\nBCrypt Hash ရလဒ်:");
        System.out.println(hashedPassword);

        System.out.println("\nအောက်ပါ SQL ကို Database ထဲ Run ပါ:");
        System.out.println("INSERT INTO admins (username, password) VALUES ('admin', '" + hashedPassword + "');");

        scanner.close();
    }
}