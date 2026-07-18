package server;

import common.HotelDTO;
import org.mindrot.jbcrypt.BCrypt;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * HotelDAO (Data Access Object)
 * -----------------------------------------------------------------
 * MySQL Database ကို တိုက်ရိုက် ချိတ်ဆက်ပြီး SQL Query (SELECT, INSERT,
 * UPDATE, DELETE) များ run တဲ့ Class ပါ။ HotelServiceImpl.java (Step 3)
 * က ဒီ Class ကို ခေါ်သုံးပြီး RMI Method တွေကို အလုပ်လုပ်စေမှာ ဖြစ်ပါတယ်။
 *
 * hotels + amenities table နှစ်ခုကို LEFT JOIN လုပ်ပြီး၊ ratings table ကို
 * Subquery ဖြင့် AVG/COUNT တွက်ကာ HotelDTO တစ်ခုတည်းထဲ ပေါင်းစည်းပါတယ်။
 * hotel_images table ကတော့ one-to-many ဆက်စပ်မှုမို့ Hotel တစ်ခုချင်းစီအတွက်
 * သီးခြား Query ခေါ်ပြီး List<String> ဖြည့်ပါတယ်။
 */
public class HotelDAO {

    // Hotel ရဲ့ အခြေခံ+amenities+rating aggregate အချက်အလက်များကို ရယူတဲ့ Base SELECT Query
    private static final String BASE_SELECT_SQL =
            "SELECT h.hotel_id, h.name, h.type, h.phone, h.email, h.address, " +
            "h.check_in_time, h.check_out_time, h.min_price, h.max_price, h.latitude, h.longitude, " +
            "a.has_wifi, a.has_parking, a.has_pool, a.has_gym, a.has_breakfast, " +
            "(SELECT AVG(star_rating) FROM ratings r WHERE r.hotel_id = h.hotel_id) AS avg_rating, " +
            "(SELECT COUNT(*) FROM ratings r WHERE r.hotel_id = h.hotel_id) AS total_ratings " +
            "FROM hotels h LEFT JOIN amenities a ON h.hotel_id = a.hotel_id ";

    // ================================================================
    // 1. getAllHotels() — Hotel/Guest House အားလုံးကို List ပြန်ပေးမယ်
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
    // 2. getHotelById() — Hotel ID တစ်ခုတည်းရဲ့ အသေးစိတ်ကို ပြန်ပေးမယ်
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
        return null; // ID နှင့်ကိုက်ညီသော Hotel မတွေ့ပါက null ပြန်ပေးမယ်
    }

    // ================================================================
    // 3. searchHotels() — အမည်/အမျိုးအစား/ဈေးနှုန်း Range ဖြင့် ရှာဖွေမယ်
    //    (Parameter ၄ ခုစလုံး Optional — null ဖြစ်ရင် ဒီ Filter ကို ကျော်သွားမယ်)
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
    // 4. addRating() — User က Star Rating ပေးတဲ့အခါ ratings table ထဲ Insert
    // ================================================================
    public boolean addRating(int hotelId, int starRating) throws SQLException {
        String sql = "INSERT INTO ratings (hotel_id, star_rating) VALUES (?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, hotelId);
            ps.setInt(2, starRating);
            return ps.executeUpdate() > 0;
        }
    }

    // ================================================================
    // 5. adminLogin() — Username ဖြင့် Password Hash ကို ရှာပြီး BCrypt နှင့် တိုက်စစ်မယ်
    // ================================================================
    public boolean adminLogin(String username, String password) throws SQLException {
        String sql = "SELECT password FROM admins WHERE username = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String hashedPassword = rs.getString("password");
                    // BCrypt.checkpw: User ရိုက်ထည့်တဲ့ Plain Password ကို DB ထဲက Hash နှင့် တိုက်စစ်တယ်
                    return BCrypt.checkpw(password, hashedPassword);
                }
            }
        }
        return false; // Username ရှာမတွေ့ရင် Login မအောင်မြင်ပါ
    }

    // ================================================================
    // 6. addHotel() — Hotel အသစ်တစ်ခု ထည့်သွင်းမယ် (hotels + amenities)
    // ================================================================
    public boolean addHotel(HotelDTO hotel) throws SQLException {
        String insertHotelSql = "INSERT INTO hotels " +
                "(name, type, phone, email, address, check_in_time, check_out_time, min_price, max_price, latitude, longitude) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false); // Transaction: hotels + amenities နှစ်ခုစလုံး အောင်မြင်မှသာ Save လုပ်မယ်

            int newHotelId;
            try (PreparedStatement ps = conn.prepareStatement(insertHotelSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, hotel.getName());
                ps.setString(2, hotel.getType());
                ps.setString(3, hotel.getPhone());
                ps.setString(4, hotel.getEmail());
                ps.setString(5, hotel.getAddress());
                ps.setTime(6, hotel.getCheckInTime());
                ps.setTime(7, hotel.getCheckOutTime());
                ps.setBigDecimal(8, hotel.getMinPrice());
                ps.setBigDecimal(9, hotel.getMaxPrice());
                ps.setDouble(10, hotel.getLatitude());
                ps.setDouble(11, hotel.getLongitude());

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

            conn.commit();
            return true;

        } catch (SQLException e) {
            throw e; // HotelServiceImpl ဘက်က catch လုပ်ပြီး RemoteException အဖြစ် ပြောင်းပေးမယ်
        }
    }

    // ================================================================
    // 7. updateHotel() — Hotel ရှိပြီးသား data ကို ပြင်ဆင်မယ်
    // ================================================================
    public boolean updateHotel(HotelDTO hotel) throws SQLException {
        String updateHotelSql = "UPDATE hotels SET name=?, type=?, phone=?, email=?, address=?, " +
                "check_in_time=?, check_out_time=?, min_price=?, max_price=?, latitude=?, longitude=? " +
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
                ps.setBigDecimal(8, hotel.getMinPrice());
                ps.setBigDecimal(9, hotel.getMaxPrice());
                ps.setDouble(10, hotel.getLatitude());
                ps.setDouble(11, hotel.getLongitude());
                ps.setInt(12, hotel.getHotelId());

                int rowsAffected = ps.executeUpdate();
                if (rowsAffected == 0) {
                    conn.rollback();
                    return false;
                }
            }

            // Amenities ကို ရိုးရှင်းအောင် Delete + Re-Insert ဖြင့် Update လုပ်မယ်
            try (PreparedStatement del = conn.prepareStatement("DELETE FROM amenities WHERE hotel_id = ?")) {
                del.setInt(1, hotel.getHotelId());
                del.executeUpdate();
            }
            insertAmenities(conn, hotel.getHotelId(), hotel);

            // hotel_images ကိုလည်း amenities အတိုင်း Delete + Re-Insert ဖြင့် Update လုပ်မယ်
            try (PreparedStatement delImg = conn.prepareStatement("DELETE FROM hotel_images WHERE hotel_id = ?")) {
                delImg.setInt(1, hotel.getHotelId());
                delImg.executeUpdate();
            }
            insertImages(conn, hotel.getHotelId(), hotel.getImagePaths());

            conn.commit();
            return true;

        } catch (SQLException e) {
            throw e;
        }
    }

    // ================================================================
    // 8. deleteHotel() — Hotel ကို ဖျက်မယ် (amenities/images/ratings auto-cascade)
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
    // Helper: amenities table ထဲကို Insert လုပ်ပေးတဲ့ Private Method
    // (addHotel/updateHotel နှစ်ခုစလုံးက ဒီ Method ကို Share သုံးမယ်)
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
    // Helper: hotel_images table ထဲကို Image Path စာရင်းကို Insert လုပ်ပေးတဲ့
    // Private Method (addHotel/updateHotel နှစ်ခုစလုံးက Share သုံးမယ်)
    // ================================================================
    private void insertImages(Connection conn, int hotelId, List<String> imagePaths) throws SQLException {
        if (imagePaths == null || imagePaths.isEmpty()) {
            return; // ပုံ တစ်ပုံမှ မထည့်ရင် ဘာမှ မလုပ်ဘဲ ထွက်မယ်
        }

        String sql = "INSERT INTO hotel_images (hotel_id, image_path) VALUES (?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (String path : imagePaths) {
                if (path == null || path.trim().isEmpty()) {
                    continue; // ဗလာ Path များကို ကျော်သွားမယ်
                }
                ps.setInt(1, hotelId);
                ps.setString(2, path.trim());
                ps.addBatch();
            }
            ps.executeBatch(); // Path အားလုံးကို တစ်ကြိမ်တည်း Batch Insert လုပ်မယ် (Performance ပိုကောင်း)
        }
    }

    // ================================================================
    // Helper: hotel_images table ကနေ Hotel တစ်ခုရဲ့ ဓာတ်ပုံလမ်းကြောင်းများ ရယူမယ်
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
    // Helper: ResultSet row တစ်ခုကို HotelDTO object အဖြစ် ပြောင်းပေးမယ်
    // (BASE_SELECT_SQL ကို သုံးတဲ့ Method အားလုံးက ဒီ Helper ကို Share သုံးမယ်)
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
        hotel.setLatitude(rs.getDouble("latitude"));
        hotel.setLongitude(rs.getDouble("longitude"));

        hotel.setHasWifi(rs.getBoolean("has_wifi"));
        hotel.setHasParking(rs.getBoolean("has_parking"));
        hotel.setHasPool(rs.getBoolean("has_pool"));
        hotel.setHasGym(rs.getBoolean("has_gym"));
        hotel.setHasBreakfast(rs.getBoolean("has_breakfast"));

        hotel.setAverageRating(rs.getDouble("avg_rating")); // rating မရှိသေးရင် 0.0 ပြန်ပေးမယ်
        hotel.setTotalRatings(rs.getInt("total_ratings"));

        // hotel_images ကို သီးခြား Query ခေါ်ပြီး ဖြည့်ပေးမယ်
        hotel.setImagePaths(getImagesForHotel(conn, hotel.getHotelId()));

        return hotel;
    }
}