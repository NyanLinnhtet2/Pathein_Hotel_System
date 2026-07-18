package client;

import common.HotelDTO;
import common.HotelService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.math.BigDecimal;
import java.rmi.RemoteException;
import java.sql.Time;
import java.util.ArrayList;
import java.util.List;

/**
 * AdminServlet
 * -----------------------------------------------------------------
 * Admin ဘက်က Request (Login, Dashboard, Add/Edit-Form/Update/Delete,
 * Logout) များကို လက်ခံပြီး RMIConnector ကနေတဆင့် Server ဆီကို
 * ပို့ဆောင်ပေးတဲ့ Servlet ပါ။ Database ကို ဒီ Class က တိုက်ရိုက် မထိပါ —
 * အလုပ်အားလုံးကို RMI Interface ကနေတဆင့်ပဲ လုပ်ဆောင်ပါတယ်။
 *
 * URL: http://localhost:8080/Pathein_Hotel_System/AdminServlet
 * ?action=login / dashboard / edit / add / update / delete / logout
 */
@WebServlet("/AdminServlet")
public class AdminServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String action = req.getParameter("action");
        if (action == null) {
            action = "";
        }

        try {
            switch (action) {
                case "login":
                    handleLogin(req, resp);
                    break;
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
                    resp.sendRedirect(req.getContextPath() + "/adminLogin.jsp");
            }
        } catch (RemoteException e) {
            // RMI/Database ချိတ်ဆက်မှု ပြတ်တောက်ခြင်း — Error Handling Requirement
            e.printStackTrace();
            req.setAttribute("errorMessage", "စနစ်ခေတ္တချို့ယွင်းနေပါသည်။ ခဏနေမှ ပြန်ကြိုးစားပါ။");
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
                case "logout":
                    handleLogout(req, resp);
                    break;
                case "edit":
                    handleEditForm(req, resp);
                    break;
                case "dashboard":
                    handleDashboard(req, resp);
                    break;
                default:
                    resp.sendRedirect(req.getContextPath() + "/adminLogin.jsp");
            }
        } catch (RemoteException e) {
            e.printStackTrace();
            req.setAttribute("errorMessage", "စနစ်ခေတ္တချို့ယွင်းနေပါသည်။ ခဏနေမှ ပြန်ကြိုးစားပါ။");
            req.getRequestDispatcher("error.jsp").forward(req, resp);
        }
    }

    // ================================================================
    // Login: Username/Password ကို RMI ကနေတဆင့် Server ဆီ ပို့ပြီး BCrypt တိုက်စစ်စေမယ်
    // ================================================================
    private void handleLogin(HttpServletRequest req, HttpServletResponse resp)
            throws RemoteException, ServletException, IOException {

        String username = req.getParameter("username");
        String password = req.getParameter("password");

        HotelService service = RMIConnector.getHotelService();
        boolean success = service.adminLogin(username, password);

        if (success) {
            // Session Management: Login အောင်မြင်မှသာ Session ဖန်တီးပေးမယ်
            HttpSession session = req.getSession();
            session.setAttribute("adminUsername", username);
            session.setMaxInactiveInterval(30 * 60); // 30 minutes အလိုအလျောက် Timeout
            resp.sendRedirect(req.getContextPath() + "/AdminServlet?action=dashboard");
        } else {
            req.setAttribute("loginError", "Username သို့မဟုတ် Password မှားနေပါသည်။");
            req.getRequestDispatcher("adminLogin.jsp").forward(req, resp);
        }
    }

    // ================================================================
    // Logout: Session ကို ဖျက်သိမ်းပြီး Login Page ဆီ ပြန်ပို့မယ်
    // ================================================================
    private void handleLogout(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        if (session != null) {
            session.invalidate(); // Unauthorized access ကို ကာကွယ်ရန်
        }
        resp.sendRedirect(req.getContextPath() + "/adminLogin.jsp");
    }

    // ================================================================
    // Dashboard: Login ဝင်ထားသူအတွက် Hotel အားလုံးကို ဆွဲထုတ်ပြီး adminDashboard.jsp ဆီ ပို့မယ်
    // (adminDashboard.jsp မှာ Hotel List Table ကို ပြသဖို့ ဒီ Data လိုအပ်ပါတယ်)
    // ================================================================
    private void handleDashboard(HttpServletRequest req, HttpServletResponse resp)
            throws RemoteException, ServletException, IOException {

        if (!isLoggedIn(req)) {
            resp.sendRedirect(req.getContextPath() + "/adminLogin.jsp");
            return;
        }

        HotelService service = RMIConnector.getHotelService();
        List<HotelDTO> hotels = service.getAllHotels();
        req.setAttribute("hotels", hotels);

        // Add/Update/Delete ကနေ Redirect ဖြင့် ရောက်လာတဲ့ Flash Message ရှိလားစစ်ပြီး
        // Session ထဲကနေ တစ်ကြိမ်တည်း ဖတ်ပြီး ရှင်းလိုက်မယ် (Post/Redirect/Get pattern)
        HttpSession session = req.getSession(false);
        if (session != null && session.getAttribute("flashMessage") != null) {
            req.setAttribute("message", session.getAttribute("flashMessage"));
            session.removeAttribute("flashMessage");
        }

        req.getRequestDispatcher("adminDashboard.jsp").forward(req, resp);
    }

    // ================================================================
    // Edit Form: Edit လုပ်မယ့် Hotel ရဲ့ လက်ရှိ Data ကို ရှာပြီး adminEditHotel.jsp
    // ဆီ ပို့မယ် (Form ထဲမှာ လက်ရှိ Value တွေကို Pre-fill လုပ်ဖို့ လိုအပ်ပါတယ်)
    // ================================================================
    private void handleEditForm(HttpServletRequest req, HttpServletResponse resp)
            throws RemoteException, ServletException, IOException {

        if (!isLoggedIn(req)) {
            resp.sendRedirect(req.getContextPath() + "/adminLogin.jsp");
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

    // ================================================================
    // Add Hotel: Login ဝင်ထားသူသာ ပြုလုပ်ခွင့်ရှိမယ် (Session Check)
    // ================================================================
    private void handleAdd(HttpServletRequest req, HttpServletResponse resp)
            throws RemoteException, ServletException, IOException {

        if (!isLoggedIn(req)) {
            resp.sendRedirect(req.getContextPath() + "/adminLogin.jsp");
            return;
        }

        HotelDTO hotel = buildHotelFromRequest(req);
        HotelService service = RMIConnector.getHotelService();
        boolean success = service.addHotel(hotel);

        setFlashMessage(req, success
                ? "Hotel/Guest House အသစ် ထည့်သွင်းပြီးပါပြီ။"
                : "ထည့်သွင်းခြင်း မအောင်မြင်ပါ။ ထပ်မံ ကြိုးစားပါ။");

        // Post/Redirect/Get: Browser Refresh နှိပ်ရင် Hotel ထပ်ကာထပ်ကာ မထည့်မိစေရန် Redirect ပြန်လုပ်မယ်
        resp.sendRedirect(req.getContextPath() + "/AdminServlet?action=dashboard");
    }

    // ================================================================
    // Update Hotel
    // ================================================================
    private void handleUpdate(HttpServletRequest req, HttpServletResponse resp)
            throws RemoteException, ServletException, IOException {

        if (!isLoggedIn(req)) {
            resp.sendRedirect(req.getContextPath() + "/adminLogin.jsp");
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

    // ================================================================
    // Delete Hotel
    // ================================================================
    private void handleDelete(HttpServletRequest req, HttpServletResponse resp)
            throws RemoteException, ServletException, IOException {

        if (!isLoggedIn(req)) {
            resp.sendRedirect(req.getContextPath() + "/adminLogin.jsp");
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
    // Helper: Login ဝင်ထားခြင်း ရှိ/မရှိ Session ထဲက စစ်ဆေးမယ်
    // ================================================================
    private boolean isLoggedIn(HttpServletRequest req) {
        HttpSession session = req.getSession(false); // Session အသစ် ဖန်တီးမနေဘဲ ရှိမှသာ ယူမယ်
        return session != null && session.getAttribute("adminUsername") != null;
    }

    // ================================================================
    // Helper: Redirect ပြီးနောက် တစ်ကြိမ်တည်း ပြသဖို့ Message ကို Session ထဲ ခဏသိမ်းမယ်
    // (Redirect လုပ်တဲ့အခါ request Attribute တွေ ပျောက်သွားမှာမို့ Session ကို အသုံးပြုရတာပါ)
    // ================================================================
    private void setFlashMessage(HttpServletRequest req, String message) {
        req.getSession().setAttribute("flashMessage", message);
    }

    // ================================================================
    // Helper: Form ကနေ ရလာတဲ့ Parameter တွေကို HotelDTO object အဖြစ် ပြောင်းမယ်
    // ================================================================
    private HotelDTO buildHotelFromRequest(HttpServletRequest req) {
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

        // HTML <input type="time"> က "HH:mm" ပုံစံနဲ့ ပို့တာမို့ Time.valueOf() အတွက် ":00" ထပ်ပေါင်းပေးရမယ်
        String checkIn = req.getParameter("checkInTime");
        String checkOut = req.getParameter("checkOutTime");
        if (checkIn != null && !checkIn.trim().isEmpty()) {
            hotel.setCheckInTime(Time.valueOf(checkIn + ":00"));
        }
        if (checkOut != null && !checkOut.trim().isEmpty()) {
            hotel.setCheckOutTime(Time.valueOf(checkOut + ":00"));
        }

        hotel.setMinPrice(new BigDecimal(req.getParameter("minPrice")));
        hotel.setMaxPrice(new BigDecimal(req.getParameter("maxPrice")));
        hotel.setLatitude(Double.parseDouble(req.getParameter("latitude")));
        hotel.setLongitude(Double.parseDouble(req.getParameter("longitude")));

        // Checkbox တွေက ကလစ်ထားရင်သာ Parameter ပို့လာမှာမို့ null-check ဖြင့် boolean ပြောင်းမယ်
        hotel.setHasWifi(req.getParameter("hasWifi") != null);
        hotel.setHasParking(req.getParameter("hasParking") != null);
        hotel.setHasPool(req.getParameter("hasPool") != null);
        hotel.setHasGym(req.getParameter("hasGym") != null);
        hotel.setHasBreakfast(req.getParameter("hasBreakfast") != null);

        // Gallery: <textarea name="imagePaths"> ထဲက Comma-separated Path များကို List အဖြစ် ခွဲမယ်
        // (Real File Upload/ImageServlet ကို ဒီ Project Scope အတွက် ရိုးရှင်းအောင် မလုပ်သေးဘဲ
        //  Admin က Path/URL ကို Text အနေနဲ့ ရိုက်ထည့်ရတဲ့ ပုံစံဖြင့် ခဏတာ အစားထိုးထားပါတယ်)
        String imagePathsRaw = req.getParameter("imagePaths");
        List<String> imagePaths = new ArrayList<>();
        if (imagePathsRaw != null && !imagePathsRaw.trim().isEmpty()) {
            for (String path : imagePathsRaw.split(",")) {
                if (!path.trim().isEmpty()) {
                    imagePaths.add(path.trim());
                }
            }
        }
        hotel.setImagePaths(imagePaths);

        return hotel;
    }
}