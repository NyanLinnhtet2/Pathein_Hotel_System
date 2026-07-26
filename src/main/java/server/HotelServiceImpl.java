package server;

import common.HotelDTO;
import common.HotelService;
import common.RatingDTO;
import common.UserDTO;

import java.math.BigDecimal;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.sql.SQLException;
import java.util.List;

public class HotelServiceImpl extends UnicastRemoteObject implements HotelService {

    private static final long serialVersionUID = 1L;

    // RMI Object Export အတွက် Fixed Port — Firewall Rule ရေးလွယ်အောင်
    // (Random Port ဆိုရင် Server Run တိုင်း Port ကွဲသွားမှာမို့ Firewall
    // Rule ကို အမြဲ ပြင်ရလိမ့်မယ်)
    private static final int RMI_OBJECT_PORT = 1100;

    private HotelDAO hotelDAO;

    public HotelServiceImpl() throws RemoteException {
        super(RMI_OBJECT_PORT);
        hotelDAO = new HotelDAO();
    }

    @Override
    public List<HotelDTO> getAllHotels() throws RemoteException {
        try {
            return hotelDAO.getAllHotels();
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RemoteException("Database Error (getAllHotels): " + e.getMessage(), e);
        }
    }

    @Override
    public HotelDTO getHotelById(int hotelId) throws RemoteException {
        try {
            return hotelDAO.getHotelById(hotelId);
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RemoteException("Database Error (getHotelById): " + e.getMessage(), e);
        }
    }

    @Override
    public List<HotelDTO> searchHotels(String name, String type, BigDecimal minPrice, BigDecimal maxPrice)
            throws RemoteException {
        try {
            return hotelDAO.searchHotels(name, type, minPrice, maxPrice);
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RemoteException("Database Error (searchHotels): " + e.getMessage(), e);
        }
    }

    @Override
    public UserDTO registerCustomer(String username, String email, String password) throws RemoteException {
        try {
            return hotelDAO.registerCustomer(username, email, password);
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RemoteException("Database Error (registerCustomer): " + e.getMessage(), e);
        }
    }

    @Override
    public UserDTO loginUser(String username, String password) throws RemoteException {
        try {
            return hotelDAO.loginUser(username, password);
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RemoteException("Database Error (loginUser): " + e.getMessage(), e);
        }
    }

    @Override
    public Integer getUserRatingForHotel(int userId, int hotelId) throws RemoteException {
        try {
            return hotelDAO.getUserRatingForHotel(userId, hotelId);
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RemoteException("Database Error (getUserRatingForHotel): " + e.getMessage(), e);
        }
    }

    @Override
    public boolean addOrUpdateRating(int hotelId, int userId, int starRating) throws RemoteException {
        try {
            return hotelDAO.addOrUpdateRating(hotelId, userId, starRating);
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RemoteException("Database Error (addOrUpdateRating): " + e.getMessage(), e);
        }
    }

    @Override
    public boolean cancelRating(int hotelId, int userId) throws RemoteException {
        try {
            return hotelDAO.cancelRating(hotelId, userId);
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RemoteException("Database Error (cancelRating): " + e.getMessage(), e);
        }
    }

    @Override
    public List<RatingDTO> getRatingsForHotel(int hotelId) throws RemoteException {
        try {
            return hotelDAO.getRatingsForHotel(hotelId);
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RemoteException("Database Error (getRatingsForHotel): " + e.getMessage(), e);
        }
    }

    @Override
    public boolean addHotel(HotelDTO hotel) throws RemoteException {
        try {
            return hotelDAO.addHotel(hotel);
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RemoteException("Database Error (addHotel): " + e.getMessage(), e);
        }
    }

    @Override
    public boolean updateHotel(HotelDTO hotel) throws RemoteException {
        try {
            return hotelDAO.updateHotel(hotel);
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RemoteException("Database Error (updateHotel): " + e.getMessage(), e);
        }
    }

    @Override
    public boolean deleteHotel(int hotelId) throws RemoteException {
        try {
            return hotelDAO.deleteHotel(hotelId);
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RemoteException("Database Error (deleteHotel): " + e.getMessage(), e);
        }
    }
}