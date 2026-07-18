package common;

/**
 * HtmlUtils
 * -----------------------------------------------------------------
 * XSS (Cross-Site Scripting) ကာကွယ်ဖို့ JSP Page တွေထဲမှာ Database ကနေ
 * လာတဲ့ Text (Hotel Name, Address, Phone, Email, Image Path စသည်) ကို
 * HTML ထဲ Print မလုပ်ခင် ဒီ Class ကနေတဆင့် Escape လုပ်ရပါမယ်။
 *
 * Admin က Hotel Name ထဲမှာ "<script>alert('hacked')</script>" ဆိုပြီး
 * ရေးထည့်ခဲ့ရင်တောင်၊ ဒီ escape() Method ကို ဖြတ်ထားရင် Browser ဘက်မှာ
 * Script အဖြစ် Run မဖြစ်တော့ဘဲ ရိုးရိုး Text အဖြစ်ပဲ ပြပါတော့မယ်။
 *
 * အသုံးပြုပုံ (JSP ထဲမှာ):
 *   <%= HtmlUtils.escape(hotel.getName()) %>
 *
 * Common Package ထဲမှာ ထားရတဲ့ အကြောင်းရင်းက Client (JSP/Servlet) နှင့်
 * Server နှစ်ဖက်စလုံးက ဒီ Utility ကို Share သုံးနိုင်ဖို့ ဖြစ်ပါတယ်
 * (HotelDTO/HotelService ကဲ့သို့ Common ထဲမှာ ရှိပြီးသား Class များအတိုင်း)။
 */
public class HtmlUtils {

    // Utility Class ဖြစ်လို့ Object ဖန်တီးခွင့် ပိတ်ထားတယ်
    private HtmlUtils() {
    }

    /**
     * String တစ်ခုထဲက HTML-significant character များ (&, <, >, ", ')
     * ကို Safe HTML Entity အဖြစ် ပြောင်းပေးမယ့် Method။
     * null ဖြစ်ရင် Empty String ("") ပြန်ပေးမယ် (JSP ထဲမှာ "null" ဆိုပြီး
     * စာသားအဖြစ် ပေါ်မသွားစေရန်)။
     */
    public static String escape(String input) {
        if (input == null) {
            return "";
        }
        return input
                .replace("&", "&amp;")   // & ကို အရင်ဆုံး Escape လုပ်ရမယ် (မဟုတ်ရင် အောက်က Entity တွေကို ထပ် Escape ဖြစ်သွားမယ်)
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#x27;");
    }
}