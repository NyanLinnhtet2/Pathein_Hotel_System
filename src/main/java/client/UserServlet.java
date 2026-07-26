package client;

import common.HotelDTO;
import common.HotelService;
import common.RatingDTO;
import common.UserDTO;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.rmi.RemoteException;
import java.util.List;

/**
 * UserServlet
 * -----------------------------------------------------------------
 * URL: http://localhost:8081/Pathein_Hotel_System/UserServlet
 * ?action=list (default) / search / detail (Login လိုအပ်) / rate (AJAX) /
 *  cancelRating (AJAX)
 */
@WebServlet("/UserServlet")
public class UserServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String action = req.getParameter("action");
        if (action == null) {
            action = "list";
        }

        try {
            switch (action) {
                case "search":
                    handleSearch(req, resp);
                    break;
                case "detail":
                    handleDetail(req, resp);
                    break;
                case "list":
                default:
                    handleList(req, resp);
            }
        } catch (RemoteException e) {
            e.printStackTrace();
            req.setAttribute("errorMessage", "စနစ်ခေတ္တချို့ယွင်းနေပါသည်။ ခဏနေမှ ပြန်ကြိုးစားပါ။");
            req.getRequestDispatcher("error.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String action = req.getParameter("action");

        try {
            if ("rate".equals(action)) {
                handleRateAjax(req, resp);
            } else if ("cancelRating".equals(action)) {
                handleCancelRatingAjax(req, resp);
            } else {
                doGet(req, resp);
            }
        } catch (RemoteException e) {
            e.printStackTrace();
            req.setAttribute("errorMessage", "စနစ်ခေတ္တချို့ယွင်းနေပါသည်။ ခဏနေမှ ပြန်ကြိုးစားပါ။");
            req.getRequestDispatcher("error.jsp").forward(req, resp);
        }
    }

    // ================================================================
    // Browse: Login မလိုအပ်ဘဲ Hotel/Guest House အားလုံးကို ပြသမယ်
    // ================================================================
    private void handleList(HttpServletRequest req, HttpServletResponse resp)
            throws RemoteException, ServletException, IOException {

        HotelService service = RMIConnector.getHotelService();
        List<HotelDTO> hotels = service.getAllHotels();

        req.setAttribute("hotels", hotels);
        req.getRequestDispatcher("index.jsp").forward(req, resp);
    }

    // ================================================================
    // Search & Filter: Login မလိုအပ်ဘဲ Name/Type/Budget ဖြင့် ရှာဖွေမယ်
    // ================================================================
    private void handleSearch(HttpServletRequest req, HttpServletResponse resp)
            throws RemoteException, ServletException, IOException {

        String name = req.getParameter("name");
        String type = req.getParameter("type");
        String minPriceStr = req.getParameter("minPrice");
        String maxPriceStr = req.getParameter("maxPrice");

        BigDecimal minPrice = null;
        BigDecimal maxPrice = null;

        try {
            if (minPriceStr != null && !minPriceStr.trim().isEmpty()) {
                minPrice = new BigDecimal(minPriceStr.trim());
            }
            if (maxPriceStr != null && !maxPriceStr.trim().isEmpty()) {
                maxPrice = new BigDecimal(maxPriceStr.trim());
            }
        } catch (NumberFormatException e) {
            req.setAttribute("searchError", "Budget တွင် ဂဏန်းများသာ ရိုက်ထည့်ပါ။");
            req.setAttribute("hotels", RMIConnector.getHotelService().getAllHotels());
            req.getRequestDispatcher("index.jsp").forward(req, resp);
            return;
        }

        HotelService service = RMIConnector.getHotelService();
        List<HotelDTO> hotels = service.searchHotels(name, type, minPrice, maxPrice);

        req.setAttribute("hotels", hotels);
        req.getRequestDispatcher("index.jsp").forward(req, resp);
    }

    // ================================================================
    // Detail Page: Login ဝင်ထားသော Customer သာ ကြည့်ခွင့်ရှိမယ်
    // Login မဝင်ရသေးရင် AuthServlet (Sign In/Sign Up) ဆီ returnUrl နှင့် ပို့မယ်
    // ================================================================
    private void handleDetail(HttpServletRequest req, HttpServletResponse resp)
            throws RemoteException, ServletException, IOException {

        HttpSession session = req.getSession(false);
        Object userObj = (session != null) ? session.getAttribute("loggedInUser") : null;

        if (!(userObj instanceof UserDTO)) {
            String currentUrl = "UserServlet?" + req.getQueryString();
            String encodedReturnUrl = URLEncoder.encode(currentUrl, StandardCharsets.UTF_8);
            resp.sendRedirect(req.getContextPath() + "/AuthServlet?action=login&returnUrl=" + encodedReturnUrl);
            return;
        }

        int hotelId = Integer.parseInt(req.getParameter("hotelId"));
        HotelService service = RMIConnector.getHotelService();
        HotelDTO hotel = service.getHotelById(hotelId);

        if (hotel == null) {
            req.setAttribute("errorMessage", "ရှာဖွေနေသော Hotel/Guest House ကို ရှာမတွေ့ပါ။");
            req.getRequestDispatcher("error.jsp").forward(req, resp);
            return;
        }

        UserDTO user = (UserDTO) userObj;
        Integer myRating = service.getUserRatingForHotel(user.getUserId(), hotelId);
        List<RatingDTO> ratings = service.getRatingsForHotel(hotelId);

        req.setAttribute("hotel", hotel);
        req.setAttribute("myRating", myRating);
        req.setAttribute("ratings", ratings);
        req.getRequestDispatcher("hotelDetails.jsp").forward(req, resp);
    }

    // ================================================================
    // Rating (AJAX): Star ကို နှိပ်လိုက်တာနှင့် ချက်ချင်း Save လုပ်မယ် (Upsert)
    // ================================================================
    private void handleRateAjax(HttpServletRequest req, HttpServletResponse resp)
            throws RemoteException, IOException {

        resp.setContentType("application/json; charset=UTF-8");
        HttpSession session = req.getSession(false);
        Object userObj = (session != null) ? session.getAttribute("loggedInUser") : null;

        if (!(userObj instanceof UserDTO)) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            writeJson(resp, "{\"success\":false,\"message\":\"login-required\"}");
            return;
        }

        try {
            int hotelId = Integer.parseInt(req.getParameter("hotelId"));
            int starRating = Integer.parseInt(req.getParameter("starRating"));

            if (starRating < 1 || starRating > 5) {
                writeJson(resp, "{\"success\":false,\"message\":\"invalid-rating\"}");
                return;
            }

            UserDTO user = (UserDTO) userObj;
            HotelService service = RMIConnector.getHotelService();
            boolean success = service.addOrUpdateRating(hotelId, user.getUserId(), starRating);
            writeJson(resp, "{\"success\":" + success + "}");

        } catch (NumberFormatException e) {
            writeJson(resp, "{\"success\":false,\"message\":\"invalid-parameters\"}");
        }
    }

    // ================================================================
    // Cancel Rating (AJAX): "Confirm" မလုပ်ရသေးခင် User ကိုယ်တိုင် ပြန်ဖျက်ခြင်း
    // ================================================================
    private void handleCancelRatingAjax(HttpServletRequest req, HttpServletResponse resp)
            throws RemoteException, IOException {

        resp.setContentType("application/json; charset=UTF-8");
        HttpSession session = req.getSession(false);
        Object userObj = (session != null) ? session.getAttribute("loggedInUser") : null;

        if (!(userObj instanceof UserDTO)) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            writeJson(resp, "{\"success\":false,\"message\":\"login-required\"}");
            return;
        }

        try {
            int hotelId = Integer.parseInt(req.getParameter("hotelId"));
            UserDTO user = (UserDTO) userObj;

            HotelService service = RMIConnector.getHotelService();
            boolean success = service.cancelRating(hotelId, user.getUserId());
            writeJson(resp, "{\"success\":" + success + "}");

        } catch (NumberFormatException e) {
            writeJson(resp, "{\"success\":false,\"message\":\"invalid-parameters\"}");
        }
    }

    private void writeJson(HttpServletResponse resp, String json) throws IOException {
        PrintWriter writer = resp.getWriter();
        writer.write(json);
        writer.flush();
    }
}