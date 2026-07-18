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

/**
 * AdminServlet
 * -----------------------------------------------------------------
 * Admin ဘက်က Request (Login, Add/Update/Delete Hotel, Logout) များကို
 * လက်ခံပြီး RMIConnector ကနေတဆင့် Server (HotelServiceImpl) ဆီကို
 * ပို့ဆောင်ပေးတဲ့ Servlet ပါ။ Database ကို ဒီ Class က တိုက်ရိုက် မထိပါ —
 * အလုပ်အားလုံးကို RMI Interface ကနေတဆင့်ပဲ လုပ်ဆောင်ပါတယ်။
 *
 * URL: http://localhost:8080/Pathein_Hotel_System/AdminServlet
 * ?action=login / add / update / delete / logout ဆိုပြီး Parameter နဲ့
 * ခွဲခြားပါတယ်။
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
                    resp.sendRedirect("adminLogin.jsp");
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

        if ("logout".equals(action)) {
            handleLogout(req, resp);
            return;
        }

        // GET request ဖြင့် တိုက်ရိုက် ဝင်လာရင် Login Page ကိုပဲ ပြန်ပို့မယ်
        resp.sendRedirect("adminLogin.jsp");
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
            resp.sendRedirect("adminDashboard.jsp");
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
        resp.sendRedirect("adminLogin.jsp");
    }

    // ================================================================
    // Add Hotel: Login ဝင်ထားသူသာ ပြုလုပ်ခွင့်ရှိမယ် (Session Check)
    // ================================================================
    private void handleAdd(HttpServletRequest req, HttpServletResponse resp)
            throws RemoteException, ServletException, IOException {

        if (!isLoggedIn(req)) {
            resp.sendRedirect("adminLogin.jsp");
            return;
        }

        HotelDTO hotel = buildHotelFromRequest(req);
        HotelService service = RMIConnector.getHotelService();
        boolean success = service.addHotel(hotel);

        req.setAttribute("message", success
                ? "Hotel/Guest House အသစ် ထည့်သွင်းပြီးပါပြီ။"
                : "ထည့်သွင်းခြင်း မအောင်မြင်ပါ။ ထပ်မံ ကြိုးစားပါ။");
        req.getRequestDispatcher("adminDashboard.jsp").forward(req, resp);
    }

    // ================================================================
    // Update Hotel
    // ================================================================
    private void handleUpdate(HttpServletRequest req, HttpServletResponse resp)
            throws RemoteException, ServletException, IOException {

        if (!isLoggedIn(req)) {
            resp.sendRedirect("adminLogin.jsp");
            return;
        }

        HotelDTO hotel = buildHotelFromRequest(req);
        HotelService service = RMIConnector.getHotelService();
        boolean success = service.updateHotel(hotel);

        req.setAttribute("message", success
                ? "အချက်အလက်များ ပြင်ဆင်ပြီးပါပြီ။"
                : "ပြင်ဆင်ခြင်း မအောင်မြင်ပါ။");
        req.getRequestDispatcher("adminDashboard.jsp").forward(req, resp);
    }

    // ================================================================
    // Delete Hotel
    // ================================================================
    private void handleDelete(HttpServletRequest req, HttpServletResponse resp)
            throws RemoteException, ServletException, IOException {

        if (!isLoggedIn(req)) {
            resp.sendRedirect("adminLogin.jsp");
            return;
        }

        int hotelId = Integer.parseInt(req.getParameter("hotelId"));
        HotelService service = RMIConnector.getHotelService();
        boolean success = service.deleteHotel(hotelId);

        req.setAttribute("message", success
                ? "ဖျက်သိမ်းပြီးပါပြီ။"
                : "ဖျက်သိမ်းခြင်း မအောင်မြင်ပါ။");
        req.getRequestDispatcher("adminDashboard.jsp").forward(req, resp);
    }

    // ================================================================
    // Helper: Login ဝင်ထားခြင်း ရှိ/မရှိ Session ထဲက စစ်ဆေးမယ်
    // ================================================================
    private boolean isLoggedIn(HttpServletRequest req) {
        HttpSession session = req.getSession(false); // Session အသစ် ဖန်တီးမနေဘဲ ရှိမှသာ ယူမယ်
        return session != null && session.getAttribute("adminUsername") != null;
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

        return hotel;
    }
}