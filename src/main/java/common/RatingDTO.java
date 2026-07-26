package common;

import java.io.Serializable;
import java.sql.Timestamp;

/**
 * RatingDTO (Data Transfer Object)
 * -----------------------------------------------------------------
 * hotelDetails.jsp မှာ "အခြားသူများ၏ Feedback" List ကို ပြသဖို့ ratings
 * table ကို users table နှင့် JOIN လုပ်ပြီး ရလာတဲ့ Row တစ်ခုချင်းစီကို
 * ကိုယ်စားပြုတဲ့ Object ။
 */
public class RatingDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private int ratingId;
    private int hotelId;
    private int userId;
    private String username;   // Feedback ပေးသူ (Reviewer) ရဲ့ Username
    private int starRating;
    private Timestamp createdAt;

    public RatingDTO() {
    }

    public RatingDTO(int ratingId, int hotelId, int userId, String username, int starRating, Timestamp createdAt) {
        this.ratingId = ratingId;
        this.hotelId = hotelId;
        this.userId = userId;
        this.username = username;
        this.starRating = starRating;
        this.createdAt = createdAt;
    }

    public int getRatingId() { return ratingId; }
    public void setRatingId(int ratingId) { this.ratingId = ratingId; }

    public int getHotelId() { return hotelId; }
    public void setHotelId(int hotelId) { this.hotelId = hotelId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public int getStarRating() { return starRating; }
    public void setStarRating(int starRating) { this.starRating = starRating; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}