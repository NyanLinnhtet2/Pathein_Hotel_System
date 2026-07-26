package server;

import org.mindrot.jbcrypt.BCrypt;

import java.util.Scanner;

/**
 * PasswordHashGenerator
 * -----------------------------------------------------------------
 * Admin Account ပထမဆုံး တစ်ခု Database ထဲ Manual ထည့်ဖို့ လိုအပ်တဲ့
 * "BCrypt Hash" ကို ထုတ်ပေးမယ့် တစ်ကြိမ်တည်း သုံးရန် Utility Class ပါ။
 *
 * အသုံးပြုနည်း (Eclipse ထဲမှာ):
 * 1. ဒီ Class ကို Right-click → Run As → Java Application
 * 2. Console ထဲမှာ Password ရိုက်ထည့်ပါ
 * 3. ရလာတဲ့ Hash String ကို Copy ကူးပြီး အောက်ပါ SQL ကို Run ပါ:
 *
 *    INSERT INTO users (username, email, password, role)
 *    VALUES ('admin', NULL, '<ရလာသော Hash ကို ဒီနေရာတွင် ထည့်ပါ>', 'admin');
 */
public class PasswordHashGenerator {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("=================================================");
        System.out.println(" Pathein Hotel — Admin Password Hash Generator");
        System.out.println("=================================================");
        System.out.print("Hash လုပ်ချင်သော Plain Password ကို ရိုက်ထည့်ပါ: ");

        String plainPassword = scanner.nextLine();

        String hashedPassword = BCrypt.hashpw(plainPassword, BCrypt.gensalt());

        System.out.println("\nBCrypt Hash ရလဒ်:");
        System.out.println(hashedPassword);

        System.out.println("\nအောက်ပါ SQL ကို Database ထဲ Run ပါ:");
        System.out.println("INSERT INTO users (username, email, password, role) VALUES ('admin', NULL, '"
                + hashedPassword + "', 'admin');");

        scanner.close();
    }
}