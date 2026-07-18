package client;

import common.HotelDTO;
import common.HotelService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.rmi.RemoteException;
import java.util.List;

/**
 * UserServlet
 * -----------------------------------------------------------------
 * User ဘက်က Browse/Search/Detail View/Rating Request များကို လက်ခံပြီး
 * RMIConnector ကနေတဆင့် Server ဆီကို ပို့ဆောင်ပေးတဲ့ Servlet ပါ။
 *
 * URL: http://localhost:8080/Pathein_Hotel_System/UserServlet
 * ?action=list (default) / search / detail / rate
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
            // Section ၅ ရဲ့ Error Handling Requirement: RMI Connection ပြတ်တောက်ရင်
            // System Crash မဖြစ်စေဘဲ Error Page ကိုသာ ပြသမယ်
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
                handleRate(req, resp);
            } else {
                // Search Form တွေက POST နဲ့ Submit လုပ်တဲ့ Case ကိုလည်း ကိုင်တွယ်မယ်
                doGet(req, resp);
            }
        } catch (RemoteException e) {
            e.printStackTrace();
            req.setAttribute("errorMessage", "စနစ်ခေတ္တချို့ယွင်းနေပါသည်။ ခဏနေမှ ပြန်ကြိုးစားပါ။");
            req.getRequestDispatcher("error.jsp").forward(req, resp);
        }
    }

    // ================================================================
    // Browse: Hotel/Guest House အားလုံးကို ပြသမယ် (index.jsp Default View)
    // ================================================================
    private void handleList(HttpServletRequest req, HttpServletResponse resp)
            throws RemoteException, ServletException, IOException {

        HotelService service = RMIConnector.getHotelService();
        List<HotelDTO> hotels = service.getAllHotels();

        req.setAttribute("hotels", hotels);
        req.getRequestDispatcher("index.jsp").forward(req, resp);
    }

    // ================================================================
    // Search & Filter: Budget/Type ဖြင့် ရှာဖွေမယ်
    // Backend Validation: Budget ကို ဂဏန်းမဟုတ်တဲ့ စာသား ရိုက်ထည့်ရင်
    // Error Message ပြပြီး Frontend Validation ကို လွန်ဆွဲခဲ့လည်း ဒီနေရာမှာ ဖမ်းမိအောင် စစ်ဆေးပေးမယ်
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
            // JavaScript (Frontend) validation ကို ကျော်ဖြတ်ပြီး ဂဏန်းမဟုတ်တဲ့ Value
            // ရောက်လာခဲ့လျှင် Java (Backend) ဘက်က ဒီနေရာမှာ ဖမ်းမိစေမယ်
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
    // Detail Page: Hotel တစ်ခုတည်းရဲ့ အသေးစိတ်ကို ပြသမယ်
    // ================================================================
    private void handleDetail(HttpServletRequest req, HttpServletResponse resp)
            throws RemoteException, ServletException, IOException {

        int hotelId = Integer.parseInt(req.getParameter("hotelId"));
        HotelService service = RMIConnector.getHotelService();
        HotelDTO hotel = service.getHotelById(hotelId);

        if (hotel == null) {
            req.setAttribute("errorMessage", "ရှာဖွေနေသော Hotel/Guest House ကို ရှာမတွေ့ပါ။");
            req.getRequestDispatcher("error.jsp").forward(req, resp);
            return;
        }

        req.setAttribute("hotel", hotel);
        req.getRequestDispatcher("hotelDetails.jsp").forward(req, resp);
    }

    // ================================================================
    // Rating: User က Star ပေးလိုက်ရင် Database ထဲ Insert လုပ်ပြီး Detail Page ကို ပြန်ပို့မယ်
    // ================================================================
    private void handleRate(HttpServletRequest req, HttpServletResponse resp)
            throws RemoteException, IOException {

        int hotelId = Integer.parseInt(req.getParameter("hotelId"));
        int starRating = Integer.parseInt(req.getParameter("starRating"));

        HotelService service = RMIConnector.getHotelService();
        service.addRating(hotelId, starRating);

        // Redirect ပြန်လုပ်ခြင်းဖြင့် Browser Refresh လုပ်ရင် Rating ထပ်ကာထပ်ကာ
        // မတက်စေရန် ကာကွယ်ပေးမယ် (Post/Redirect/Get Pattern)
        resp.sendRedirect("UserServlet?action=detail&hotelId=" + hotelId);
    }
}