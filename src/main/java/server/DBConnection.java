package server;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * DBConnection
 * -----------------------------------------------------------------
 * MySQL Database နှင့် ချိတ်ဆက်ရန်အတွက် JDBC Connection ကို
 * ဖန်တီးပေးတဲ့ Utility Class ပါ။ HotelDAO.java က ဒီ Class ကို
 * ခေါ်သုံးပြီး Connection object ရယူသွားမှာ ဖြစ်ပါတယ်။
 *
 * NOTE: DB_URL, DB_USER, DB_PASSWORD ကို ခင်ဗျားရဲ့ MySQL Server
 * setup အလိုက် ပြောင်းလဲပေးရပါမယ် (username/password/port)။
 */
public class DBConnection {

    private static final String DB_URL =
            "jdbc:mysql://localhost:3306/pathein_hotel_db?useSSL=false&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "your_mysql_password"; // <-- ခင်ဗျားရဲ့ MySQL password အစား ပြောင်းရေးပါ

    // Static block: JDBC Driver ကို Class Load ဖြစ်တဲ့အချိန်မှာ တစ်ကြိမ်ပဲ register လုပ်ပါတယ်
    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC Driver ရှာမတွေ့ပါ။ mysql-connector-j-9.7.0.jar ကို "
                    + "WEB-INF/lib ထဲမှာ ထားရှိခြင်း ရှိ/မရှိ စစ်ဆေးပါ။");
            e.printStackTrace();
        }
    }

    /**
     * Database ဆီကို Connection အသစ်တစ်ခု ဖွင့်ပေးမယ့် Method
     * (Method ခေါ်တိုင်း Connection အသစ် ပြန်ရမယ် — Connection Pool မသုံးသေးပါ)
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }
}