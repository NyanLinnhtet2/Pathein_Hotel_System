package server;

import common.HotelDTO;
import common.HotelService;

import java.math.BigDecimal;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.sql.SQLException;
import java.util.List;

/**
 * HotelServiceImpl
 * -----------------------------------------------------------------
 * common.HotelService Interface ရဲ့ Method အားလုံးကို "တကယ်" Implement
 * လုပ်တဲ့ Class ပါ။ ဒါက RMI Remote Object ဖြစ်တဲ့အတွက်
 * UnicastRemoteObject ကို Extend လုပ်ရပါတယ် (RMI Runtime က ဒီ Object ကို
 * Network ကနေတဆင့် Client ဆီ ခေါ်သုံးနိုင်ဖို့ Stub ကို Auto ဖန်တီးပေးမှာပါ)။
 *
 * Business Logic (SQL) ကို ဒီ Class ထဲမှာ တိုက်ရိုက်မရေးဘဲ HotelDAO ဆီကို
 * လွှဲပေးထားပါတယ် — Section ၅ ရဲ့ "Error Handling" Requirement အတိုင်း
 * SQLException တွေကို ဒီနေရာမှာ catch လုပ်ပြီး RemoteException အဖြစ်
 * ပြန်ပြောင်း Throw လုပ်ပါတယ် (Client ဘက်က "စနစ်ခေတ္တချို့ယွင်းနေပါသည်"
 * ဟု ဖမ်းယူပြသနိုင်ဖို့)။
 */
public class HotelServiceImpl extends UnicastRemoteObject implements HotelService {

    private static final long serialVersionUID = 1L;

    private HotelDAO hotelDAO;

    // Constructor: UnicastRemoteObject ကြောင့် RemoteException ကို Throw လုပ်ရပါမယ်
    public HotelServiceImpl() throws RemoteException {
        super();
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
    public boolean addRating(int hotelId, int starRating) throws RemoteException {
        try {
            return hotelDAO.addRating(hotelId, starRating);
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RemoteException("Database Error (addRating): " + e.getMessage(), e);
        }
    }

    @Override
    public boolean adminLogin(String username, String password) throws RemoteException {
        try {
            return hotelDAO.adminLogin(username, password);
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RemoteException("Database Error (adminLogin): " + e.getMessage(), e);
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