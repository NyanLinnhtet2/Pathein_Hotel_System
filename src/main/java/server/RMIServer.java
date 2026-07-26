package server;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

/**
 * RMIServer
 * -----------------------------------------------------------------
 * ဒါက RMI Server ကို Start လုပ်ဖို့ "main()" Method ပါတဲ့ Class ပါ
 * (ဒါကို Servlet အနေနဲ့ Tomcat ကနေ Run တာ မဟုတ်ပါဘူး — ဒီ Class ကို
 * သီးခြား Java Application အနေနဲ့ (Eclipse ထဲက Run As > Java Application)
 * သီးသန့် Run ပေးရပါမယ်၊ Tomcat စမလုပ်ခင် ဒါကို အရင် Run ထားရပါမယ်)။
 *
 * v2 — LAN Deployment Changes:
 *   - java.rmi.server.hostname Property ကို Registry ဖန်တီးခင် အရင်ဆုံး
 *     သတ်မှတ်ထားသည် — ဒါမရှိရင် RMI Stub ထဲမှာ "127.0.0.1" (localhost)
 *     ပါသွားပြီး တခြား PC ကနေ ချိတ်ဆက်ဖို့ ကြိုးစားရင် ချိတ်လို့ မရနိုင်ပါ
 *     (Client ဘက်က သူ့ကိုယ်သူ localhost ဆီ ပြန်ချိတ်ဖို့ ကြိုးစားနေမည်
 *     ဖြစ်ပါသည်)
 *   - SERVER_IP constant ကို ခင်ဗျားရဲ့ Local Network IP (ipconfig ကနေ
 *     ရလာတဲ့ IPv4 Address) အတိုင်း ပြောင်းထားပေးရပါမည်
 *
 * လုပ်ဆောင်ချက် ၂ ခု:
 * 1. RMI Registry ကို Port 1099 (RMI default port) မှာ ဖန်တီးမယ်
 *    (Registry က တစ်မျိုးအားဖြင့် "Phone Book" လိုမျိုးပါ — Client တွေ
 *    Service ကို နာမည်နဲ့ ရှာနိုင်ဖို့ မှတ်ပုံတင်ပေးတဲ့ နေရာ)။
 * 2. HotelServiceImpl object ကို ဖန်တီးပြီး "HotelService" ဆိုတဲ့
 *    နာမည်နဲ့ Registry ထဲ Bind (မှတ်ပုံတင်) လုပ်ပေးမယ်။
 */
public class RMIServer {

    // TODO: ipconfig ကနေ ရလာတဲ့ ခင်ဗျားရဲ့ Local IPv4 Address ကို ဒီနေရာမှာ ပြောင်းထည့်ပါ
    private static final String SERVER_IP = "10.143.147.69";

    public static void main(String[] args) {
        try {
            // === STEP 1: RMI Stub ထဲမှာ ဒီ IP ကို ထည့်ပေးဖို့ Registry
            //             ဖန်တီးခင် အရင်ဆုံး System Property သတ်မှတ်ရမည် ===
            System.setProperty("java.rmi.server.hostname", SERVER_IP);

            // Port 1099 မှာ RMI Registry အသစ် ဖန်တီးမယ်
            Registry registry = LocateRegistry.createRegistry(1099);

            // HotelServiceImpl object တစ်ခု ဖန်တီးမယ် (Constructor ထဲမှာ HotelDAO auto ဖန်တီးမှာပါ)
            HotelServiceImpl hotelService = new HotelServiceImpl();

            // "HotelService" ဆိုတဲ့ အမည်နဲ့ Registry ထဲ Bind လုပ်မယ်
            // (rebind သုံးထားတာက Server ကို ထပ်ခါထပ်ခါ Restart လုပ်ရင်တောင် Error မတက်စေရန်)
            registry.rebind("HotelService", hotelService);

            System.out.println("=================================================");
            System.out.println(" Pathein Hotel RMI Server started successfully!");
            System.out.println(" Hostname bound to stub : " + SERVER_IP);
            System.out.println(" Listening on port      : 1099 as 'HotelService'");
            System.out.println("=================================================");
        } catch (Exception e) {
            System.err.println("RMI Server startup ပျက်ကွက်ပါသည်: " + e.getMessage());
            e.printStackTrace();
        }
    }
}