package client;

import common.HotelDTO;
import common.HotelService;
import common.RoomTypeDTO;
import common.UserDTO;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.rmi.RemoteException;
import java.sql.Time;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import common.RatingDTO;

/**
 * AdminServlet
 * -----------------------------------------------------------------
 * Admin ဘက်ရဲ့ Dashboard/CRUD Request များကို ကိုင်တွယ်တဲ့ Servlet ။
 * Login/Signup/Logout ကတော့ AuthServlet (Unified Login Form) ကနေပဲ
 * လုပ်ဆောင်ပါတယ် — ဒီ Class မှာ "login"/"logout" action မရှိတော့ပါ။
 *
 * URL: http://localhost:8080/Pathein_Hotel_System/AdminServlet
 * ?action=dashboard (default) / edit / add / update / delete
 *
 * v2 Changes:
 *   - latitude/longitude parameter ဖတ်ခြင်း ဖျက်ခဲ့ — googleMapsUrl
 *     parameter ကို အစားထိုးဖတ်သည်
 *   - minPrice/maxPrice ကို admin form ကနေ တိုက်ရိုက် မဖတ်တော့ပါ — ဒါတွေက
 *     room_types data အပေါ် DB Trigger က auto-sync လုပ်ပေးသော cache
 *     column များဖြစ်သည်
 *   - roomTypeName[], roomCapacity[], roomPrice[], roomQty[],
 *     roomDescription[] array parameters များကို ဖတ်ပြီး
 *     List<RoomTypeDTO> အဖြစ် ပြောင်းသည်
 */
@WebServlet("/AdminServlet")
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024,
        maxFileSize = 1024 * 1024 * 5,
        maxRequestSize = 1024 * 1024 * 25
)
public class AdminServlet extends HttpServlet {

    private static final long serialVersionUID = 2L;

    private static final String UPLOAD_DIR = "images";

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String action = req.getParameter("action");
        if (action == null) {
            action = "";
        }

        try {
            switch (action) {
                case "add":
                    handleAdd(req, resp);
                    break;
                case "update":
                    handleUpdate(req, resp);
                    break;
                case "delete":
                    handleDelete(req, resp);
                    break;
                default:
                    resp.sendRedirect(req.getContextPath() + "/AuthServlet");
            }
        } catch (RemoteException e) {
            e.printStackTrace();
            req.setAttribute("errorMessage", "စနစ်ခေတ္တချို့ယွင်းနေပါသည်။ ခဏနေမှ ပြန်ကြိုးစားပါ။");
            req.getRequestDispatcher("error.jsp").forward(req, resp);
        } catch (NumberFormatException e) {
            e.printStackTrace();
            req.setAttribute("errorMessage", "ဂဏန်းများ ရိုက်ထည့်ရမည့် Field (Room Type ၏ Capacity/ဈေးနှုန်း/"
                    + "အခန်းအရေအတွက်) ကို မှန်ကန်စွာ ဖြည့်ထားခြင်း ရှိ/မရှိ ပြန်စစ်ပါ။");
            req.getRequestDispatcher("error.jsp").forward(req, resp);
        } catch (Exception e) {
            e.printStackTrace();
            req.setAttribute("errorMessage", "မမျှော်လင့်ထားသော အမှားတစ်ခု ဖြစ်ပွားခဲ့ပါသည်။");
            req.getRequestDispatcher("error.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String action = req.getParameter("action");
        if (action == null) {
            action = "dashboard";
        }

        try {
            switch (action) {
            	case "view":
            		handleViewHotel(req, resp);
            		break;
                case "edit":
                    handleEditForm(req, resp);
                    break;
                case "dashboard":
                    handleDashboard(req, resp);
                    break;
                default:
                    resp.sendRedirect(req.getContextPath() + "/AuthServlet");
            }
        } catch (RemoteException e) {
            e.printStackTrace();
            req.setAttribute("errorMessage", "စနစ်ခေတ္တချို့ယွင်းနေပါသည်။ ခဏနေမှ ပြန်ကြိုးစားပါ။");
            req.getRequestDispatcher("error.jsp").forward(req, resp);
        } catch (NumberFormatException e) {
            e.printStackTrace();
            req.setAttribute("errorMessage", "hotelId Parameter မှားယွင်းနေပါသည်။");
            req.getRequestDispatcher("error.jsp").forward(req, resp);
        }
    }

    private void handleDashboard(HttpServletRequest req, HttpServletResponse resp)
            throws RemoteException, ServletException, IOException {

        if (!isLoggedInAsAdmin(req)) {
            resp.sendRedirect(req.getContextPath() + "/AuthServlet");
            return;
        }

        HotelService service = RMIConnector.getHotelService();
        List<HotelDTO> hotels = service.getAllHotels();
        req.setAttribute("hotels", hotels);

        HttpSession session = req.getSession(false);
        if (session != null && session.getAttribute("flashMessage") != null) {
            req.setAttribute("message", session.getAttribute("flashMessage"));
            session.removeAttribute("flashMessage");
        }

        req.getRequestDispatcher("adminDashboard.jsp").forward(req, resp);
    }
    
    private void handleViewHotel(HttpServletRequest req, HttpServletResponse resp)
            throws RemoteException, ServletException, IOException {

        if (!isLoggedInAsAdmin(req)) {
            resp.sendRedirect(req.getContextPath() + "/AuthServlet");
            return;
        }

        int hotelId = Integer.parseInt(req.getParameter("hotelId"));
        HotelService service = RMIConnector.getHotelService();
        HotelDTO hotel = service.getHotelById(hotelId);

        if (hotel == null) {
            resp.sendRedirect(req.getContextPath() + "/AdminServlet?action=dashboard");
            return;
        }

        // NOTE: HotelService interface ထဲက Rating fetch method name
        // မတူရင် (ဥပမာ getRatingsForHotel / findRatingsByHotelId စသည်)
        // ဒီနေရာကို အလိုက်သင့် ပြောင်းပေးပါ
        List<RatingDTO> ratings = service.getRatingsForHotel(hotelId);

        req.setAttribute("hotel", hotel);
        req.setAttribute("ratings", ratings);
        req.getRequestDispatcher("adminViewHotel.jsp").forward(req, resp);
    }
    private void handleEditForm(HttpServletRequest req, HttpServletResponse resp)
            throws RemoteException, ServletException, IOException {

        if (!isLoggedInAsAdmin(req)) {
            resp.sendRedirect(req.getContextPath() + "/AuthServlet");
            return;
        }

        int hotelId = Integer.parseInt(req.getParameter("hotelId"));
        HotelService service = RMIConnector.getHotelService();
        HotelDTO hotel = service.getHotelById(hotelId);

        if (hotel == null) {
            resp.sendRedirect(req.getContextPath() + "/AdminServlet?action=dashboard");
            return;
        }

        req.setAttribute("hotel", hotel);
        req.getRequestDispatcher("adminEditHotel.jsp").forward(req, resp);
    }

    private void handleAdd(HttpServletRequest req, HttpServletResponse resp)
            throws RemoteException, ServletException, IOException {

        if (!isLoggedInAsAdmin(req)) {
            resp.sendRedirect(req.getContextPath() + "/AuthServlet");
            return;
        }

        HotelDTO hotel = buildHotelFromRequest(req);
        HotelService service = RMIConnector.getHotelService();
        boolean success = service.addHotel(hotel);

        setFlashMessage(req, success
                ? "Hotel/Guest House အသစ် ထည့်သွင်းပြီးပါပြီ။"
                : "ထည့်သွင်းခြင်း မအောင်မြင်ပါ။ ထပ်မံ ကြိုးစားပါ။");

        resp.sendRedirect(req.getContextPath() + "/AdminServlet?action=dashboard");
    }

    private void handleUpdate(HttpServletRequest req, HttpServletResponse resp)
            throws RemoteException, ServletException, IOException {

        if (!isLoggedInAsAdmin(req)) {
            resp.sendRedirect(req.getContextPath() + "/AuthServlet");
            return;
        }

        HotelDTO hotel = buildHotelFromRequest(req);
        HotelService service = RMIConnector.getHotelService();
        boolean success = service.updateHotel(hotel);

        setFlashMessage(req, success
                ? "အချက်အလက်များ ပြင်ဆင်ပြီးပါပြီ။"
                : "ပြင်ဆင်ခြင်း မအောင်မြင်ပါ။");

        resp.sendRedirect(req.getContextPath() + "/AdminServlet?action=dashboard");
    }

    private void handleDelete(HttpServletRequest req, HttpServletResponse resp)
            throws RemoteException, ServletException, IOException {

        if (!isLoggedInAsAdmin(req)) {
            resp.sendRedirect(req.getContextPath() + "/AuthServlet");
            return;
        }

        int hotelId = Integer.parseInt(req.getParameter("hotelId"));
        HotelService service = RMIConnector.getHotelService();
        boolean success = service.deleteHotel(hotelId);

        setFlashMessage(req, success
                ? "ဖျက်သိမ်းပြီးပါပြီ။"
                : "ဖျက်သိမ်းခြင်း မအောင်မြင်ပါ။");

        resp.sendRedirect(req.getContextPath() + "/AdminServlet?action=dashboard");
    }

    // ================================================================
    // Helper: Session ထဲက loggedInUser သည် Admin Role ဟုတ်မဟုတ် စစ်ဆေးမည်
    // ================================================================
    private boolean isLoggedInAsAdmin(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null) {
            return false;
        }
        Object userObj = session.getAttribute("loggedInUser");
        return (userObj instanceof UserDTO) && ((UserDTO) userObj).isAdmin();
    }

    private void setFlashMessage(HttpServletRequest req, String message) {
        req.getSession().setAttribute("flashMessage", message);
    }

    private HotelDTO buildHotelFromRequest(HttpServletRequest req) throws IOException, ServletException {
        HotelDTO hotel = new HotelDTO();

        String hotelIdParam = req.getParameter("hotelId");
        if (hotelIdParam != null && !hotelIdParam.trim().isEmpty()) {
            hotel.setHotelId(Integer.parseInt(hotelIdParam));
        }

        hotel.setName(req.getParameter("name"));
        hotel.setType(req.getParameter("type"));
        hotel.setPhone(req.getParameter("phone"));
        hotel.setEmail(req.getParameter("email"));
        hotel.setAddress(req.getParameter("address"));

        String checkIn = req.getParameter("checkInTime");
        String checkOut = req.getParameter("checkOutTime");
        if (checkIn != null && !checkIn.trim().isEmpty()) {
            hotel.setCheckInTime(Time.valueOf(checkIn + ":00"));
        }
        if (checkOut != null && !checkOut.trim().isEmpty()) {
            hotel.setCheckOutTime(Time.valueOf(checkOut + ":00"));
        }

        // Google Maps share URL — Map embed/Directions link နှစ်ခုစလုံး
        // ဒီ URL ကို တိုက်ရိုက် သုံးမည် (latitude/longitude parameter မရှိတော့ပါ)
        String googleMapsUrl = req.getParameter("googleMapsUrl");
        hotel.setGoogleMapsUrl((googleMapsUrl != null && !googleMapsUrl.trim().isEmpty())
                ? googleMapsUrl.trim() : null);

        // NOTE: minPrice/maxPrice ကို ဒီနေရာမှာ လုံးဝ မဖတ်တော့ပါ —
        // room_types data ကနေ DB Trigger က auto-sync လုပ်ပေးပါလိမ့်မည်။

        hotel.setHasWifi(req.getParameter("hasWifi") != null);
        hotel.setHasParking(req.getParameter("hasParking") != null);
        hotel.setHasPool(req.getParameter("hasPool") != null);
        hotel.setHasGym(req.getParameter("hasGym") != null);
        hotel.setHasBreakfast(req.getParameter("hasBreakfast") != null);

        List<String> imagePaths = new ArrayList<>();
        String imageUrlsRaw = req.getParameter("imageUrls");
        if (imageUrlsRaw != null && !imageUrlsRaw.trim().isEmpty()) {
            for (String path : imageUrlsRaw.split(",")) {
                if (!path.trim().isEmpty()) {
                    imagePaths.add(path.trim());
                }
            }
        }

        imagePaths.addAll(saveUploadedImages(req));

        hotel.setImagePaths(imagePaths);

        hotel.setRoomTypes(buildRoomTypesFromRequest(req));

        return hotel;
    }

 // ================================================================
    // Helper: Room Type dynamic-row array parameters (roomTypeName[],
    // roomCapacity[], roomDurationType[], roomPrice[], roomFeatures[])
    // ကို ဖတ်ပြီး List<RoomTypeDTO> အဖြစ် ပြောင်းခြင်း
    // ================================================================
    private List<RoomTypeDTO> buildRoomTypesFromRequest(HttpServletRequest req) {
        List<RoomTypeDTO> roomTypes = new ArrayList<>();

        String[] names = req.getParameterValues("roomTypeName[]");
        String[] capacities = req.getParameterValues("roomCapacity[]");
        String[] durationTypes = req.getParameterValues("roomDurationType[]");
        String[] prices = req.getParameterValues("roomPrice[]");
        String[] featuresArr = req.getParameterValues("roomFeatures[]");

        if (names == null) {
            return roomTypes;
        }

        for (int i = 0; i < names.length; i++) {
            String name = names[i] != null ? names[i].trim() : "";
            if (name.isEmpty()) {
                continue; // ဗလာ row ဆိုရင် ကျော်လိုက်မည် (JS ဘက်က row ဖျက်ရာတွင် ကျန်ခဲ့နိုင်သည်)
            }

            int capacity = (capacities != null && i < capacities.length && !capacities[i].trim().isEmpty())
                    ? Integer.parseInt(capacities[i].trim()) : 1;

            String durationType = (durationTypes != null && i < durationTypes.length && !durationTypes[i].trim().isEmpty())
                    ? durationTypes[i].trim() : RoomTypeDTO.DURATION_OVERNIGHT;

            BigDecimal price = (prices != null && i < prices.length && !prices[i].trim().isEmpty())
                    ? new BigDecimal(prices[i].trim()) : BigDecimal.ZERO;

            String features = (featuresArr != null && i < featuresArr.length && !featuresArr[i].trim().isEmpty())
                    ? featuresArr[i].trim() : null;

            roomTypes.add(new RoomTypeDTO(name, capacity, durationType, price, features));
        }

        return roomTypes;
    }

    private List<String> saveUploadedImages(HttpServletRequest req) throws IOException, ServletException {
        List<String> savedPaths = new ArrayList<>();

        String uploadRealPath = getServletContext().getRealPath("/" + UPLOAD_DIR);
        if (uploadRealPath == null) {
            return savedPaths;
        }

        Path uploadDirPath = Paths.get(uploadRealPath);
        if (!Files.exists(uploadDirPath)) {
            Files.createDirectories(uploadDirPath);
        }

        for (Part part : req.getParts()) {
            if (!"imageFiles".equals(part.getName())) {
                continue;
            }

            String submittedFileName = part.getSubmittedFileName();
            if (submittedFileName == null || submittedFileName.trim().isEmpty() || part.getSize() == 0) {
                continue;
            }

            String contentType = part.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                continue;
            }

            String extension = "";
            int dotIndex = submittedFileName.lastIndexOf('.');
            if (dotIndex >= 0) {
                extension = submittedFileName.substring(dotIndex);
            }
            String newFileName = UUID.randomUUID().toString() + extension;

            Path targetPath = uploadDirPath.resolve(newFileName);
            try (InputStream input = part.getInputStream()) {
                Files.copy(input, targetPath);
            }

            savedPaths.add(UPLOAD_DIR + "/" + newFileName);
        }

        return savedPaths;
    }
}