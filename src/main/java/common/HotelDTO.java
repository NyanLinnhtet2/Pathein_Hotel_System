package common;

import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Time;
import java.util.List;

/**
 * HotelDTO (Data Transfer Object)
 * -----------------------------------------------------------------
 * Client (JSP/Servlet) နှင့် Server (RMI Implementation) နှစ်ဖက်စလုံးက
 * ဒေတာတစ်ခုတည်းကို ပုံစံတူ အသုံးပြုနိုင်ရန် ဒီ Class ကို "common" Package
 * ထဲမှာ ထားရပါတယ်။ RMI နှင့် Network ကနေတဆင့် ပို့လွှတ်ရမှာဖြစ်လို့
 * Serializable ကို မဖြစ်မနေ Implement လုပ်ရပါမယ်။
 *
 * hotels, room_types, amenities, hotel_images, ratings — Table 5 ခု
 * စလုံးရဲ့ Data တွေကို ဒီ Class တစ်ခုတည်းထဲမှာ စုစည်းထားပါတယ်
 * (Join လုပ်ထားသလိုမျိုး)။
 *
 * v2 Changes:
 *   - latitude/longitude ဖယ်ရှားခဲ့ (site က information-only ဖြစ်၍
 *     admin manual coordinate ထက် Google Maps share link က ပိုတိကျသည်)
 *   - googleMapsUrl အသစ်ထည့် — Map embed/Directions link နှစ်ခုစလုံး
 *     ဒီ URL ကို တိုက်ရိုက် သုံးမည်
 *   - roomTypes (List<RoomTypeDTO>) အသစ်ထည့် — Reality အတိုင်း
 *     Room capacity/price ကွဲပြားမှုကို ကိုင်တွယ်ရန်
 *   - minPrice/maxPrice တို့သည် admin manual input မဟုတ်တော့ဘဲ
 *     room_types table အပေါ် database trigger များက auto-sync
 *     လုပ်ပေးသော cache column များအဖြစ်သာ ကျန်ရှိသည် (Budget filter
 *     fast query အတွက်)
 */
public class HotelDTO implements Serializable {

    private static final long serialVersionUID = 2L;

    // ---------- hotels table ----------
    private int hotelId;
    private String name;          // "Hotel" or "Guest House"
    private String type;
    private String phone;
    private String email;
    private String address;
    private Time checkInTime;
    private Time checkOutTime;
    private BigDecimal minPrice;   // room_types trigger မှ auto-sync (read-only — admin မဖြည့်ရ)
    private BigDecimal maxPrice;   // room_types trigger မှ auto-sync (read-only — admin မဖြည့်ရ)
    private String googleMapsUrl;  // Google Maps share link — Map embed/Directions အတွက်

    // ---------- room_types table ----------
    private List<RoomTypeDTO> roomTypes;

    // ---------- amenities table ----------
    private boolean hasWifi;
    private boolean hasParking;
    private boolean hasPool;
    private boolean hasGym;
    private boolean hasBreakfast;

    // ---------- hotel_images table ----------
    private List<String> imagePaths;

    // ---------- ratings table (calculated fields) ----------
    private double averageRating;
    private int totalRatings;

    // ---------- Constructors ----------

    // No-argument constructor (RMI/Serialization အတွက် လိုအပ်ပါတယ်)
    public HotelDTO() {
    }

    // Full-argument constructor
    public HotelDTO(int hotelId, String name, String type, String phone, String email,
                     String address, Time checkInTime, Time checkOutTime,
                     BigDecimal minPrice, BigDecimal maxPrice, String googleMapsUrl,
                     List<RoomTypeDTO> roomTypes,
                     boolean hasWifi, boolean hasParking, boolean hasPool, boolean hasGym,
                     boolean hasBreakfast, List<String> imagePaths,
                     double averageRating, int totalRatings) {
        this.hotelId = hotelId;
        this.name = name;
        this.type = type;
        this.phone = phone;
        this.email = email;
        this.address = address;
        this.checkInTime = checkInTime;
        this.checkOutTime = checkOutTime;
        this.minPrice = minPrice;
        this.maxPrice = maxPrice;
        this.googleMapsUrl = googleMapsUrl;
        this.roomTypes = roomTypes;
        this.hasWifi = hasWifi;
        this.hasParking = hasParking;
        this.hasPool = hasPool;
        this.hasGym = hasGym;
        this.hasBreakfast = hasBreakfast;
        this.imagePaths = imagePaths;
        this.averageRating = averageRating;
        this.totalRatings = totalRatings;
    }

    // ---------- Getters & Setters ----------

    public int getHotelId() {
        return hotelId;
    }

    public void setHotelId(int hotelId) {
        this.hotelId = hotelId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Time getCheckInTime() {
        return checkInTime;
    }

    public void setCheckInTime(Time checkInTime) {
        this.checkInTime = checkInTime;
    }

    public Time getCheckOutTime() {
        return checkOutTime;
    }

    public void setCheckOutTime(Time checkOutTime) {
        this.checkOutTime = checkOutTime;
    }

    public BigDecimal getMinPrice() {
        return minPrice;
    }

    public void setMinPrice(BigDecimal minPrice) {
        this.minPrice = minPrice;
    }

    public BigDecimal getMaxPrice() {
        return maxPrice;
    }

    public void setMaxPrice(BigDecimal maxPrice) {
        this.maxPrice = maxPrice;
    }

    public String getGoogleMapsUrl() {
        return googleMapsUrl;
    }

    public void setGoogleMapsUrl(String googleMapsUrl) {
        this.googleMapsUrl = googleMapsUrl;
    }

    public List<RoomTypeDTO> getRoomTypes() {
        return roomTypes;
    }

    public void setRoomTypes(List<RoomTypeDTO> roomTypes) {
        this.roomTypes = roomTypes;
    }

    public boolean isHasWifi() {
        return hasWifi;
    }

    public void setHasWifi(boolean hasWifi) {
        this.hasWifi = hasWifi;
    }

    public boolean isHasParking() {
        return hasParking;
    }

    public void setHasParking(boolean hasParking) {
        this.hasParking = hasParking;
    }

    public boolean isHasPool() {
        return hasPool;
    }

    public void setHasPool(boolean hasPool) {
        this.hasPool = hasPool;
    }

    public boolean isHasGym() {
        return hasGym;
    }

    public void setHasGym(boolean hasGym) {
        this.hasGym = hasGym;
    }

    public boolean isHasBreakfast() {
        return hasBreakfast;
    }

    public void setHasBreakfast(boolean hasBreakfast) {
        this.hasBreakfast = hasBreakfast;
    }

    public List<String> getImagePaths() {
        return imagePaths;
    }

    public void setImagePaths(List<String> imagePaths) {
        this.imagePaths = imagePaths;
    }

    public double getAverageRating() {
        return averageRating;
    }

    public void setAverageRating(double averageRating) {
        this.averageRating = averageRating;
    }

    public int getTotalRatings() {
        return totalRatings;
    }

    public void setTotalRatings(int totalRatings) {
        this.totalRatings = totalRatings;
    }

    @Override
    public String toString() {
        return "HotelDTO{" +
                "hotelId=" + hotelId +
                ", name='" + name + '\'' +
                ", type='" + type + '\'' +
                ", minPrice=" + minPrice +
                ", maxPrice=" + maxPrice +
                ", roomTypes=" + (roomTypes != null ? roomTypes.size() : 0) +
                ", averageRating=" + averageRating +
                '}';
    }
}