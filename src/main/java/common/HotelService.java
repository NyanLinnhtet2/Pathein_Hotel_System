package common;

import java.math.BigDecimal;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

/**
 * HotelService (RMI Remote Interface)
 * -----------------------------------------------------------------
 * ဒီ Interface ကို "common" Package ထဲမှာ ထားရတဲ့ အကြောင်းရင်းက
 * Client Project (Servlet) နဲ့ Server Project (RMI Implementation)
 * နှစ်ဖက်စလုံးက ဒီ Interface ကို "သိ" ထားဖို့ လိုအပ်လို့ ဖြစ်ပါတယ်။
 *
 * Client ဘက်က ဒီ Interface Type အနေနဲ့ Remote Object ကို ခေါ်သုံးမှာ
 * ဖြစ်ပြီး၊ Server ဘက်က HotelServiceImpl ဆိုတဲ့ Class မှာ ဒီ Method
 * တွေကို အသေးစိတ် Implement လုပ်မှာ ဖြစ်ပါတယ်။
 *
 * RMI Remote Interface ရဲ့ စည်းမျဉ်း (Rule) အရ:
 * 1. java.rmi.Remote ကို Extend လုပ်ရမယ်။
 * 2. Method တိုင်းက java.rmi.RemoteException ကို Throw လုပ်ရမယ်
 *    (Network ပြတ်တောက်ခြင်း/RMI Connection Error များအတွက်)။
 */
public interface HotelService extends Remote {

    // ---------- User-side Methods ----------

    // ဟိုတယ်/တည်းခိုခန်း အားလုံးကို ပြန်ပေးမယ် (Home Page List အတွက်)
    List<HotelDTO> getAllHotels() throws RemoteException;

    // Hotel ID တစ်ခုတည်းနဲ့ အသေးစိတ် Data ရှာမယ် (Detail Page အတွက်)
    HotelDTO getHotelById(int hotelId) throws RemoteException;

    // အမည်၊ အမျိုးအစား၊ ဈေးနှုန်း Range အလိုက် ရှာဖွေခြင်း (Search & Filter)
    List<HotelDTO> searchHotels(String name, String type, BigDecimal minPrice, BigDecimal maxPrice)
            throws RemoteException;

    // Rating အသစ် ထည့်ခြင်း (User က Star ပေးတဲ့အခါ)
    boolean addRating(int hotelId, int starRating) throws RemoteException;

    // ---------- Admin-side Methods ----------

    // Admin Login စစ်ဆေးခြင်း (BCrypt ဖြင့် Password တိုက်စစ်မှုကို
    // Server ဘက် HotelServiceImpl အတွင်းမှာ လုပ်ဆောင်မယ်)
    boolean adminLogin(String username, String password) throws RemoteException;

    // ဟိုတယ်/တည်းခိုခန်းအသစ် ထည့်သွင်းခြင်း
    boolean addHotel(HotelDTO hotel) throws RemoteException;

    // ဟိုတယ်အချက်အလက် ပြင်ဆင်ခြင်း
    boolean updateHotel(HotelDTO hotel) throws RemoteException;

    // ဟိုတယ်ကို ဖျက်ခြင်း
    boolean deleteHotel(int hotelId) throws RemoteException;
}