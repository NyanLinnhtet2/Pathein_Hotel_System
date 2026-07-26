package server;

import common.HotelDTO;
import common.RatingDTO;
import common.RoomTypeDTO;
import common.UserDTO;
import org.mindrot.jbcrypt.BCrypt;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * HotelDAO (Data Access Object)
 * -----------------------------------------------------------------
 * MySQL Database ကို တိုက်ရိုက် ချိတ်ဆက်ပြီး SQL Query များ run တဲ့ Class ပါ။
 *
 * v2 Changes:
 *   - latitude/longitude ဖယ်ရှားခဲ့၊ google_maps_url အသစ်ထည့်
 *   - room_types table အတွက် CRUD logic အသစ်ထည့် (amenities/hotel_images
 *     pattern အတိုင်း — update လုပ်တိုင်း အဟောင်း Delete ပြီး အသစ် Insert)
 *   - min_price/max_price ကို ဒီ Class ကနေ manual sync လုပ်စရာ မလိုတော့ပါ —
 *     `pathein_hotel_db_v2.sql` ထဲက DB Trigger (trg_room_types_after_insert/
 *     update/delete) များက room_types INSERT/UPDATE/DELETE တိုင်း
 *     database level မှာ auto-sync လုပ်ပေးပါသည်။ addHotel()/updateHotel()
 *     တွင် hotels.min_price/max_price ကို NULL ဖြင့်သာ Insert လုပ်ပြီး၊
 *     room_types Insert ပြီးချိန်တွင် trigger က ချက်ချင်း ဖြည့်ပေးသွားပါမည်။
 */
public class HotelDAO {

    private static final String BASE_SELECT_SQL =
            "SELECT h.hotel_id, h.name, h.type, h.phone, h.email, h.address, " +
            "h.check_in_time, h.check_out_time, h.min_price, h.max_price, h.google_maps_url, " +
            "a.has_wifi, a.has_parking, a.has_pool, a.has_gym, a.has_breakfast, " +
            "(SELECT AVG(star_rating) FROM ratings r WHERE r.hotel_id = h.hotel_id) AS avg_rating, " +
            "(SELECT COUNT(*) FROM ratings r WHERE r.hotel_id = h.hotel_id) AS total_ratings " +
            "FROM hotels h LEFT JOIN amenities a ON h.hotel_id = a.hotel_id ";

    // ================================================================
    // 1. getAllHotels()
    // ================================================================
    public List<HotelDTO> getAllHotels() throws SQLException {
        List<HotelDTO> hotels = new ArrayList<>();
        String sql = BASE_SELECT_SQL + "ORDER BY h.name ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                hotels.add(mapRowToHotelDTO(rs, conn));
            }
        }
        return hotels;
    }

    // ================================================================
    // 2. getHotelById()
    // ================================================================
    public HotelDTO getHotelById(int hotelId) throws SQLException {
        String sql = BASE_SELECT_SQL + "WHERE h.hotel_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, hotelId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToHotelDTO(rs, conn);
                }
            }
        }
        return null;
    }

    // ================================================================
    // 3. searchHotels()
    // ================================================================
    public List<HotelDTO> searchHotels(String name, String type, BigDecimal minPrice, BigDecimal maxPrice)
            throws SQLException {

        List<HotelDTO> hotels = new ArrayList<>();
        StringBuilder sql = new StringBuilder(BASE_SELECT_SQL + "WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (name != null && !name.trim().isEmpty()) {
            sql.append("AND h.name LIKE ? ");
            params.add("%" + name.trim() + "%");
        }
        if (type != null && !type.trim().isEmpty()) {
            sql.append("AND h.type = ? ");
            params.add(type.trim());
        }
        if (minPrice != null) {
            sql.append("AND h.max_price >= ? ");
            params.add(minPrice);
        }
        if (maxPrice != null) {
            sql.append("AND h.min_price <= ? ");
            params.add(maxPrice);
        }
        sql.append("ORDER BY h.name ASC");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hotels.add(mapRowToHotelDTO(rs, conn));
                }
            }
        }
        return hotels;
    }

    // ================================================================
    // 4. registerCustomer() — Customer အသစ် Sign Up
    //    (username/email ထပ်နေရင် null ပြန်ပေးမည်)
    // ================================================================
    public UserDTO registerCustomer(String username, String email, String password) throws SQLException {
        String checkSql = "SELECT user_id FROM users WHERE username = ? OR (email IS NOT NULL AND email = ?)";

        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement check = conn.prepareStatement(checkSql)) {
                check.setString(1, username);
                check.setString(2, (email != null && !email.trim().isEmpty()) ? email.trim() : "__NO_EMAIL__");
                try (ResultSet rs = check.executeQuery()) {
                    if (rs.next()) {
                        return null; // Username/Email ထပ်နေပြီ
                    }
                }
            }

            String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt(10));
            String insertSql = "INSERT INTO users (username, email, password, role) VALUES (?, ?, ?, 'customer')";

            try (PreparedStatement ps = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, username);
                ps.setString(2, (email != null && !email.trim().isEmpty()) ? email.trim() : null);
                ps.setString(3, hashedPassword);
                ps.executeUpdate();

                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        int newUserId = keys.getInt(1);
                        return new UserDTO(newUserId, username, email, "customer");
                    }
                }
            }
        }
        return null;
    }

    // ================================================================
    // 5. loginUser() — Admin/Customer နှစ်မျိုးလုံးအတွက် Login (Username ဖြင့် ရှာ)
    // ================================================================
    public UserDTO loginUser(String username, String password) throws SQLException {
        String sql = "SELECT user_id, username, email, password, role FROM users WHERE username = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String hashedPassword = rs.getString("password");
                    if (BCrypt.checkpw(password, hashedPassword)) {
                        return new UserDTO(
                                rs.getInt("user_id"),
                                rs.getString("username"),
                                rs.getString("email"),
                                rs.getString("role")
                        );
                    }
                }
            }
        }
        return null; // Username ရှာမတွေ့ (သို့) Password မကိုက်ညီ
    }

    // ================================================================
    // 6. getUserRatingForHotel() — Login ဝင်ထားသူက ဒီ Hotel ကို ယခင်က
    //    Rate ပေးပြီးလား စစ်မယ် (မပေးရသေးရင် null)
    // ================================================================
    public Integer getUserRatingForHotel(int userId, int hotelId) throws SQLException {
        String sql = "SELECT star_rating FROM ratings WHERE user_id = ? AND hotel_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setInt(2, hotelId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("star_rating");
                }
            }
        }
        return null;
    }

    // ================================================================
    // 7. addOrUpdateRating() — Upsert (uniq_user_hotel Unique Key ကို အသုံးပြု)
    // ================================================================
    public boolean addOrUpdateRating(int hotelId, int userId, int starRating) throws SQLException {
        String sql = "INSERT INTO ratings (hotel_id, user_id, star_rating) VALUES (?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE star_rating = VALUES(star_rating), created_at = CURRENT_TIMESTAMP";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, hotelId);
            ps.setInt(2, userId);
            ps.setInt(3, starRating);
            return ps.executeUpdate() > 0;
        }
    }

    // ================================================================
    // 8. cancelRating() — User ကိုယ်တိုင် ပေးထားတဲ့ Rating ကို ပြန်ဖျက်ခြင်း
    // ================================================================
    public boolean cancelRating(int hotelId, int userId) throws SQLException {
        String sql = "DELETE FROM ratings WHERE hotel_id = ? AND user_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, hotelId);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        }
    }

    // ================================================================
    // 9. getRatingsForHotel() — Hotel Details Page ထဲက "Feedback List" အတွက်
    // ================================================================
    public List<RatingDTO> getRatingsForHotel(int hotelId) throws SQLException {
        List<RatingDTO> ratings = new ArrayList<>();
        String sql = "SELECT r.rating_id, r.hotel_id, r.user_id, u.username, r.star_rating, r.created_at " +
                "FROM ratings r JOIN users u ON r.user_id = u.user_id " +
                "WHERE r.hotel_id = ? ORDER BY r.created_at DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, hotelId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Timestamp createdAt = rs.getTimestamp("created_at");
                    ratings.add(new RatingDTO(
                            rs.getInt("rating_id"),
                            rs.getInt("hotel_id"),
                            rs.getInt("user_id"),
                            rs.getString("username"),
                            rs.getInt("star_rating"),
                            createdAt
                    ));
                }
            }
        }
        return ratings;
    }

    // ================================================================
    // 10. addHotel()
    //     min_price/max_price ကို NULL ဖြင့်သာ Insert လုပ်သည် — room_types
    //     Insert ပြီးသည်နှင့် DB Trigger က auto-sync လုပ်ပေးမည်။
    // ================================================================
    public boolean addHotel(HotelDTO hotel) throws SQLException {
        String insertHotelSql = "INSERT INTO hotels " +
                "(name, type, phone, email, address, check_in_time, check_out_time, min_price, max_price, google_maps_url) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, NULL, NULL, ?)";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            int newHotelId;
            try (PreparedStatement ps = conn.prepareStatement(insertHotelSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, hotel.getName());
                ps.setString(2, hotel.getType());
                ps.setString(3, hotel.getPhone());
                ps.setString(4, hotel.getEmail());
                ps.setString(5, hotel.getAddress());
                ps.setTime(6, hotel.getCheckInTime());
                ps.setTime(7, hotel.getCheckOutTime());
                ps.setString(8, hotel.getGoogleMapsUrl());

                ps.executeUpdate();

                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        newHotelId = keys.getInt(1);
                    } else {
                        conn.rollback();
                        return false;
                    }
                }
            }

            insertAmenities(conn, newHotelId, hotel);
            insertImages(conn, newHotelId, hotel.getImagePaths());
            insertRoomTypes(conn, newHotelId, hotel.getRoomTypes());

            conn.commit();
            return true;

        } catch (SQLException e) {
            throw e;
        }
    }

    // ================================================================
    // 11. updateHotel()
    //     room_types ကို amenities/hotel_images pattern အတိုင်း Delete
    //     ပြီး အသစ် Insert ပြန်လုပ်သည် — DB Trigger က Delete/Insert
    //     နှစ်ခုစလုံးအပေါ် min_price/max_price ကို auto-sync ပြန်လုပ်ပေးမည်။
    // ================================================================
    public boolean updateHotel(HotelDTO hotel) throws SQLException {
        String updateHotelSql = "UPDATE hotels SET name=?, type=?, phone=?, email=?, address=?, " +
                "check_in_time=?, check_out_time=?, google_maps_url=? " +
                "WHERE hotel_id=?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(updateHotelSql)) {
                ps.setString(1, hotel.getName());
                ps.setString(2, hotel.getType());
                ps.setString(3, hotel.getPhone());
                ps.setString(4, hotel.getEmail());
                ps.setString(5, hotel.getAddress());
                ps.setTime(6, hotel.getCheckInTime());
                ps.setTime(7, hotel.getCheckOutTime());
                ps.setString(8, hotel.getGoogleMapsUrl());
                ps.setInt(9, hotel.getHotelId());

                int rowsAffected = ps.executeUpdate();
                if (rowsAffected == 0) {
                    conn.rollback();
                    return false;
                }
            }

            try (PreparedStatement del = conn.prepareStatement("DELETE FROM amenities WHERE hotel_id = ?")) {
                del.setInt(1, hotel.getHotelId());
                del.executeUpdate();
            }
            insertAmenities(conn, hotel.getHotelId(), hotel);

            try (PreparedStatement delImg = conn.prepareStatement("DELETE FROM hotel_images WHERE hotel_id = ?")) {
                delImg.setInt(1, hotel.getHotelId());
                delImg.executeUpdate();
            }
            insertImages(conn, hotel.getHotelId(), hotel.getImagePaths());

            try (PreparedStatement delRoom = conn.prepareStatement("DELETE FROM room_types WHERE hotel_id = ?")) {
                delRoom.setInt(1, hotel.getHotelId());
                delRoom.executeUpdate();
            }
            insertRoomTypes(conn, hotel.getHotelId(), hotel.getRoomTypes());

            conn.commit();
            return true;

        } catch (SQLException e) {
            throw e;
        }
    }

    // ================================================================
    // 12. deleteHotel()
    // ================================================================
    public boolean deleteHotel(int hotelId) throws SQLException {
        String sql = "DELETE FROM hotels WHERE hotel_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, hotelId);
            return ps.executeUpdate() > 0;
        }
    }

    // ================================================================
    // Helper: amenities Insert
    // ================================================================
    private void insertAmenities(Connection conn, int hotelId, HotelDTO hotel) throws SQLException {
        String sql = "INSERT INTO amenities (hotel_id, has_wifi, has_parking, has_pool, has_gym, has_breakfast) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, hotelId);
            ps.setBoolean(2, hotel.isHasWifi());
            ps.setBoolean(3, hotel.isHasParking());
            ps.setBoolean(4, hotel.isHasPool());
            ps.setBoolean(5, hotel.isHasGym());
            ps.setBoolean(6, hotel.isHasBreakfast());
            ps.executeUpdate();
        }
    }

    // ================================================================
    // Helper: hotel_images Insert
    // ================================================================
    private void insertImages(Connection conn, int hotelId, List<String> imagePaths) throws SQLException {
        if (imagePaths == null || imagePaths.isEmpty()) {
            return;
        }

        String sql = "INSERT INTO hotel_images (hotel_id, image_path) VALUES (?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (String path : imagePaths) {
                if (path == null || path.trim().isEmpty()) {
                    continue;
                }
                ps.setInt(1, hotelId);
                ps.setString(2, path.trim());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

 // ================================================================
    // Helper: room_types Insert
    //     (Insert ပြီးတိုင်း trg_room_types_after_insert Trigger က
    //     hotels.min_price/max_price ကို auto-sync လုပ်ပေးပါမည်)
    // ================================================================
    private void insertRoomTypes(Connection conn, int hotelId, List<RoomTypeDTO> roomTypes) throws SQLException {
        if (roomTypes == null || roomTypes.isEmpty()) {
            return;
        }

        String sql = "INSERT INTO room_types (hotel_id, name, capacity, duration_type, price_per_night, features) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (RoomTypeDTO rt : roomTypes) {
                if (rt.getName() == null || rt.getName().trim().isEmpty() || rt.getPricePerNight() == null) {
                    continue;
                }
                ps.setInt(1, hotelId);
                ps.setString(2, rt.getName().trim());
                ps.setInt(3, rt.getCapacity());
                ps.setString(4, rt.isShortTime() ? RoomTypeDTO.DURATION_SHORT_TIME : RoomTypeDTO.DURATION_OVERNIGHT);
                ps.setBigDecimal(5, rt.getPricePerNight());

                String features = rt.getFeatures();
                if (features != null && !features.trim().isEmpty()) {
                    ps.setString(6, features.trim());
                } else {
                    ps.setNull(6, java.sql.Types.VARCHAR);
                }

                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    // ================================================================
    // Helper: hotel_images ရယူခြင်း
    // ================================================================
    private List<String> getImagesForHotel(Connection conn, int hotelId) throws SQLException {
        List<String> imagePaths = new ArrayList<>();
        String sql = "SELECT image_path FROM hotel_images WHERE hotel_id = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, hotelId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    imagePaths.add(rs.getString("image_path"));
                }
            }
        }
        return imagePaths;
    }

 // ================================================================
    // Helper: room_types ရယူခြင်း — Hotel Details Page ရဲ့ Room Types
    //     panel နှင့် Admin Edit Form pre-fill အတွက်
    // ================================================================
    private List<RoomTypeDTO> getRoomTypesForHotel(Connection conn, int hotelId) throws SQLException {
        List<RoomTypeDTO> roomTypes = new ArrayList<>();
        String sql = "SELECT room_type_id, hotel_id, name, capacity, duration_type, price_per_night, features " +
                "FROM room_types WHERE hotel_id = ? ORDER BY price_per_night ASC";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, hotelId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    roomTypes.add(new RoomTypeDTO(
                            rs.getInt("room_type_id"),
                            rs.getInt("hotel_id"),
                            rs.getString("name"),
                            rs.getInt("capacity"),
                            rs.getString("duration_type"),
                            rs.getBigDecimal("price_per_night"),
                            rs.getString("features"),
                            1
                    ));
                }
            }
        }
        return roomTypes;
    }

    // ================================================================
    // Helper: ResultSet row → HotelDTO
    // ================================================================
    private HotelDTO mapRowToHotelDTO(ResultSet rs, Connection conn) throws SQLException {
        HotelDTO hotel = new HotelDTO();

        hotel.setHotelId(rs.getInt("hotel_id"));
        hotel.setName(rs.getString("name"));
        hotel.setType(rs.getString("type"));
        hotel.setPhone(rs.getString("phone"));
        hotel.setEmail(rs.getString("email"));
        hotel.setAddress(rs.getString("address"));
        hotel.setCheckInTime(rs.getTime("check_in_time"));
        hotel.setCheckOutTime(rs.getTime("check_out_time"));
        hotel.setMinPrice(rs.getBigDecimal("min_price"));
        hotel.setMaxPrice(rs.getBigDecimal("max_price"));
        hotel.setGoogleMapsUrl(rs.getString("google_maps_url"));

        hotel.setHasWifi(rs.getBoolean("has_wifi"));
        hotel.setHasParking(rs.getBoolean("has_parking"));
        hotel.setHasPool(rs.getBoolean("has_pool"));
        hotel.setHasGym(rs.getBoolean("has_gym"));
        hotel.setHasBreakfast(rs.getBoolean("has_breakfast"));

        hotel.setAverageRating(rs.getDouble("avg_rating"));
        hotel.setTotalRatings(rs.getInt("total_ratings"));

        hotel.setImagePaths(getImagesForHotel(conn, hotel.getHotelId()));
        hotel.setRoomTypes(getRoomTypesForHotel(conn, hotel.getHotelId()));

        return hotel;
    }
}