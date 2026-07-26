package common;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * RoomTypeDTO (Data Transfer Object)
 * -----------------------------------------------------------------
 * `room_types` table ရဲ့ Data တစ်ခုတည်းကို ကိုယ်စားပြုတဲ့ Class ပါ။
 * Hotel/Guest House တစ်ခုတည်းမှာ Room Type အမျိုးမျိုး (Single, Double,
 * Twin, Family, ...) ၊ capacity (ဦးရေ) အလိုက်၊ ဈေးနှုန်းကွဲပြားမှုကို
 * Reality အတိုင်း ကိုင်တွယ်ရန် ဒီ Class ကို သုံးပါတယ်။
 *
 * v3 Changes:
 *   - durationType ("Overnight" / "Short-time") အသစ်ထည့် — Hotel/Guest
 *     House အမျိုးအစားပေါ်မူတည်၍ Fixed မလုပ်ဘဲ Room Type တစ်ခုချင်းစီ
 *     အလိုက် Admin ကိုယ်တိုင် ရွေးချယ်နိုင်အောင် Flexible ဖြစ်အောင်
 *     Design လုပ်ထားသည် (Reality တွင် Hotel/Guest House နှစ်မျိုးစလုံး
 *     Overnight နှင့် Short-time ကို Owner Policy အလိုက် ကွဲပြားစွာ
 *     ပေးနိုင်သောကြောင့်)
 *   - description field ကို features အဖြစ် ရှင်းလင်းစွာ ပြောင်းလဲ
 *     ("Extra bed available for 15,000 MMK.", "Balcony ပါသည်" ကဲ့သို့
 *     Room Type ရဲ့ အထူးအချက်များကို Free-text ဖြင့် ဖော်ပြရန်)
 *
 * RMI နှင့် Network ကနေတဆင့် ပို့လွှတ်ရမှာဖြစ်လို့ Serializable ကို
 * မဖြစ်မနေ Implement လုပ်ရပါမယ်။
 */
public class RoomTypeDTO implements Serializable {

    private static final long serialVersionUID = 3L;

    public static final String DURATION_OVERNIGHT = "Overnight";
    public static final String DURATION_SHORT_TIME = "Short-time";

    private int roomTypeId;
    private int hotelId;
    private String name;             // ဥပမာ: "Single Room", "Double Room", "Family Room"
    private int capacity;            // ဇနစ် ဧည့်သည် ဦးရေ (1, 2, 3, 4...)
    private String durationType;     // "Overnight" (default) or "Short-time"
    private BigDecimal pricePerNight;
    private String features;         // Optional — ဥပမာ "Extra bed available for 15,000 MMK."
    private int quantity;            // ဒီ Room Type အခန်း ဘယ်နှစ်ခန်း ရှိသလဲ (Legacy — UI မှာ မသုံးသေးပါ)

    // ---------- Constructors ----------

    // No-argument constructor (RMI/Serialization အတွက် လိုအပ်ပါတယ်)
    public RoomTypeDTO() {
    }

    // Full-argument constructor
    public RoomTypeDTO(int roomTypeId, int hotelId, String name, int capacity, String durationType,
                        BigDecimal pricePerNight, String features, int quantity) {
        this.roomTypeId = roomTypeId;
        this.hotelId = hotelId;
        this.name = name;
        this.capacity = capacity;
        this.durationType = (durationType != null && !durationType.trim().isEmpty())
                ? durationType : DURATION_OVERNIGHT;
        this.pricePerNight = pricePerNight;
        this.features = features;
        this.quantity = quantity;
    }

    // Convenience constructor — Admin form ကနေ အသစ် Add လုပ်တဲ့အခါ
    // hotelId/roomTypeId မသိသေးလို့ ချန်ထားနိုင်ရန် (0 default), quantity=1 default
    public RoomTypeDTO(String name, int capacity, String durationType,
                        BigDecimal pricePerNight, String features) {
        this(0, 0, name, capacity, durationType, pricePerNight, features, 1);
    }

    // ---------- Getters & Setters ----------

    public int getRoomTypeId() {
        return roomTypeId;
    }

    public void setRoomTypeId(int roomTypeId) {
        this.roomTypeId = roomTypeId;
    }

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

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public String getDurationType() {
        return durationType;
    }

    public void setDurationType(String durationType) {
        this.durationType = durationType;
    }

    public boolean isShortTime() {
        return DURATION_SHORT_TIME.equals(durationType);
    }

    public BigDecimal getPricePerNight() {
        return pricePerNight;
    }

    public void setPricePerNight(BigDecimal pricePerNight) {
        this.pricePerNight = pricePerNight;
    }

    public String getFeatures() {
        return features;
    }

    public void setFeatures(String features) {
        this.features = features;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    @Override
    public String toString() {
        return "RoomTypeDTO{" +
                "roomTypeId=" + roomTypeId +
                ", hotelId=" + hotelId +
                ", name='" + name + '\'' +
                ", capacity=" + capacity +
                ", durationType='" + durationType + '\'' +
                ", pricePerNight=" + pricePerNight +
                ", features='" + features + '\'' +
                '}';
    }
}