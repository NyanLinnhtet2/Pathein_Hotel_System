package common;

import java.math.BigDecimal;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

/**
 * HotelService (RMI Remote Interface)
 * -----------------------------------------------------------------
 * ဒီ Interface ကို "common" Package ထဲမှာ ထားရတဲ့ အကြောင်းရင်းက
 * Client Project (Servlet) နှင့် Server Project (RMI Implementation)
 * နှစ်ဖက်စလုံးက ဒီ Interface ကို "သိ" ထားဖို့ လိုအပ်လို့ ဖြစ်ပါတယ်။
 */
public interface HotelService extends Remote {

    // ---------- User-side Methods (Login မလိုအပ် — အားလုံးက ကြည့်နိုင်) ----------

    List<HotelDTO> getAllHotels() throws RemoteException;

    HotelDTO getHotelById(int hotelId) throws RemoteException;

    List<HotelDTO> searchHotels(String name, String type, BigDecimal minPrice, BigDecimal maxPrice)
            throws RemoteException;

    // ---------- Authentication (Admin + Customer နှစ်မျိုးလုံး users table တစ်ခုတည်းသုံးသည်) ----------

    // Sign Up: Customer အသစ် Register (username/email ထပ်နေရင် null ပြန်ပေးမည်)
    UserDTO registerCustomer(String username, String email, String password) throws RemoteException;

    // Sign In: Admin/Customer နှစ်မျိုးလုံးအတွက် သုံးနိုင်သော Login (Password မကိုက်ရင် null)
    UserDTO loginUser(String username, String password) throws RemoteException;

    // ---------- Rating Methods (Login ဝင်ထားသော Customer သာ ခေါ်ရမည်) ----------

    // Login ဝင်ထားသူက ဒီ Hotel ကို ယခင်က Rate ပေးပြီးလား (မပေးရသေးရင် null)
    Integer getUserRatingForHotel(int userId, int hotelId) throws RemoteException;

    // Rating အသစ် ပေးခြင်း/ပြောင်းခြင်း (Upsert — User တစ်ယောက်၊ Hotel တစ်ခုကို တစ်ကြိမ်သာ)
    boolean addOrUpdateRating(int hotelId, int userId, int starRating) throws RemoteException;

    // User ကိုယ်တိုင် ပေးထားသော Rating ကို ပြန်ဖျက်ခြင်း (Cancel)
    boolean cancelRating(int hotelId, int userId) throws RemoteException;

    // Hotel တစ်ခုအတွက် User အားလုံးရဲ့ Rating/Feedback စာရင်း
    List<RatingDTO> getRatingsForHotel(int hotelId) throws RemoteException;

    // ---------- Admin-side Methods ----------

    boolean addHotel(HotelDTO hotel) throws RemoteException;

    boolean updateHotel(HotelDTO hotel) throws RemoteException;

    boolean deleteHotel(int hotelId) throws RemoteException;
}