package common;

/**
 * ImageUtils
 * -----------------------------------------------------------------
 * Hotel ရဲ့ Image Path ကို JSP ထဲမှာ <img src="..."> အဖြစ် ထုတ်ပြခင် ဒီ
 * Class ကို သုံးပါ။
 *
 * ဘာလို့ လိုအပ်လဲ: Admin က Image ကို ၂ မျိုး ထည့်နိုင်ပါတယ် —
 *   (1) "images/hotel1.jpg" လိုမျိုး Relative Path (Local File Upload)
 *   (2) "https://images.unsplash.com/xxxx" လိုမျိုး External URL
 * (1) အတွက်ကတော့ ရှေ့မှာ Context Path ကို ထည့်ပေးရပါမယ်, ဒါပေမယ့် (2)
 * အတွက် Context Path ကို ရှေ့က ထပ်ထည့်လိုက်ရင် Link ပျက်သွားပါလိမ့်မယ်
 * (ဥပမာ - "/Pathein_Hotel_System/https://..." ဆိုတာမျိုး ဖြစ်သွားမယ်)။
 * ဒီ Method က ဒီ ၂ မျိုးကို ခွဲခြားပြီး မှန်ကန်တဲ့ URL ကို ပြန်ပေးပါလိမ့်မယ်။
 */
public class ImageUtils {

    private ImageUtils() {
    }

    /**
     * Image Path တစ်ခုကို Browser ထဲမှာ တိုက်ရိုက် သုံးလို့ရမယ့် Full URL
     * အဖြစ် ပြောင်းပေးမယ့် Method။ Path မရှိရင် Placeholder Image ကို
     * ပြန်ပေးမယ်။
     */
    public static String resolve(String contextPath, String path) {
        if (path == null || path.trim().isEmpty()) {
            return contextPath + "/images/no-image.png";
        }

        String trimmed = path.trim();

        // External URL ဖြစ်ရင် (http/https စထားရင်) ဒီအတိုင်း တိုက်ရိုက် ပြန်ပေးမယ်
        if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            return trimmed;
        }

        // မဟုတ်ရင် Local Relative Path ဖြစ်လို့ Context Path ကို ရှေ့က ပေါင်းပေးမယ်
        return contextPath + "/" + trimmed;
    }
}