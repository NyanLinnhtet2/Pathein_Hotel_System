package client;

import common.HotelService;
import common.UserDTO;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.rmi.RemoteException;

/**
 * AuthServlet
 * -----------------------------------------------------------------
 * Admin/Customer နှစ်မျိုးလုံးအတွက် **တစ်ခုတည်းသော** Sign In / Sign Up /
 * Logout Servlet ။ Login Form တစ်ခုတည်းကနေ Username/Password ရိုက်ထည့်
 * လိုက်ရင်, users table ထဲက role ကို စစ်ပြီး automatically:
 *   - role = admin    → AdminServlet Dashboard ဆီ
 *   - role = customer → returnUrl (ရှိရင်) / Home Page ဆီ
 * ပို့ပေးပါမည် — Admin/Customer အတွက် Login Page သီးခြား မလိုတော့ပါ။
 *
 * URL: http://localhost:8080/Pathein_Hotel_System/AuthServlet
 * ?action=login (default, Sign In/Sign Up Toggle Page) / signup / logout
 */
@WebServlet("/AuthServlet")
public class AuthServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String action = req.getParameter("action");
        if ("logout".equals(action)) {
            handleLogout(req, resp);
            return;
        }

        // Login ဝင်ပြီးသားဖြစ်နေရင် auth.jsp ကို ထပ်မပြဘဲ Role အလိုက် ပြန်ပို့မယ်
        HttpSession session = req.getSession(false);
        Object userObj = (session != null) ? session.getAttribute("loggedInUser") : null;
        if (userObj instanceof UserDTO) {
            redirectByRole(req, resp, (UserDTO) userObj, null);
            return;
        }

        req.getRequestDispatcher("auth.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String action = req.getParameter("action");

        try {
            if ("signup".equals(action)) {
                handleSignup(req, resp);
            } else if ("login".equals(action)) {
                handleLogin(req, resp);
            } else {
                resp.sendRedirect(req.getContextPath() + "/AuthServlet");
            }
        } catch (RemoteException e) {
            e.printStackTrace();
            req.setAttribute("errorMessage", "စနစ်ခေတ္တချို့ယွင်းနေပါသည်။ ခဏနေမှ ပြန်ကြိုးစားပါ။");
            req.getRequestDispatcher("error.jsp").forward(req, resp);
        }
    }

    // ================================================================
    // Sign Up: Customer အသစ် Register (Admin Account ကို Sign Up ဖြင့်
    // ဖန်တီးလို့ မရပါ — Admin ကို AdminCreator.java ဖြင့်သာ ဖန်တီးရပါမည်)
    // Success ဖြစ်ပြီး Sign In တစ်ခါတည်း ဝင်ပေးမည်
    // ================================================================
    private void handleSignup(HttpServletRequest req, HttpServletResponse resp)
            throws RemoteException, ServletException, IOException {

        String username = req.getParameter("username");
        String email = req.getParameter("email");
        String password = req.getParameter("password");
        String confirmPassword = req.getParameter("confirmPassword");
        String returnUrl = req.getParameter("returnUrl");

        if (username == null || username.trim().isEmpty() || password == null || password.isEmpty()) {
            showSignupError(req, resp, "Username နှင့် Password ကို ဖြည့်ပါ။", returnUrl);
            return;
        }

        if (password.length() < 6) {
            showSignupError(req, resp, "Password သည် အနည်းဆုံး ၆ လုံး ရှိရပါမည်။", returnUrl);
            return;
        }

        if (!password.equals(confirmPassword)) {
            showSignupError(req, resp, "Password နှစ်ခု တူညီမှု မရှိပါ။", returnUrl);
            return;
        }

        HotelService service = RMIConnector.getHotelService();
        UserDTO newUser = service.registerCustomer(username.trim(), email, password);

        if (newUser == null) {
            showSignupError(req, resp, "ဒီ Username/Email ကို အခြားသူက အသုံးပြုပြီးသားဖြစ်ပါသည်။", returnUrl);
            return;
        }

        loginSession(req, newUser);
        redirectByRole(req, resp, newUser, returnUrl);
    }

    // ================================================================
    // Sign In: Admin/Customer နှစ်မျိုးလုံး ဒီ Method တစ်ခုတည်းကနေပဲ Login ဝင်မည်
    // ================================================================
    private void handleLogin(HttpServletRequest req, HttpServletResponse resp)
            throws RemoteException, ServletException, IOException {

        String username = req.getParameter("username");
        String password = req.getParameter("password");
        String returnUrl = req.getParameter("returnUrl");

        HotelService service = RMIConnector.getHotelService();
        UserDTO user = service.loginUser(username, password);

        if (user == null) {
            req.setAttribute("loginError", "Username သို့မဟုတ် Password မှားနေပါသည်။");
            req.setAttribute("activeTab", "login");
            req.setAttribute("returnUrl", returnUrl);
            req.getRequestDispatcher("auth.jsp").forward(req, resp);
            return;
        }

        loginSession(req, user);
        redirectByRole(req, resp, user, returnUrl);
    }

    // ================================================================
    // Logout: Admin/Customer နှစ်မျိုးလုံးအတွက် တစ်ခုတည်းသော Logout
    // ================================================================
    private void handleLogout(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        resp.sendRedirect(req.getContextPath() + "/index.jsp");
    }

    private void showSignupError(HttpServletRequest req, HttpServletResponse resp, String message, String returnUrl)
            throws ServletException, IOException {
        req.setAttribute("signupError", message);
        req.setAttribute("activeTab", "signup");
        req.setAttribute("returnUrl", returnUrl);
        req.getRequestDispatcher("auth.jsp").forward(req, resp);
    }

    private void loginSession(HttpServletRequest req, UserDTO user) {
        HttpSession session = req.getSession();
        session.setAttribute("loggedInUser", user);
        session.setMaxInactiveInterval(30 * 60);
    }

    // ================================================================
    // Login/Sign Up အောင်မြင်ပြီးနောက် Role အလိုက် ပို့ရာနေရာ ရွေးချယ်ခြင်း:
    //   - Admin    → AdminServlet Dashboard (returnUrl ကို လျစ်လျူရှု)
    //   - Customer → returnUrl (ရှိရင်) / Home Page
    // ================================================================
    private void redirectByRole(HttpServletRequest req, HttpServletResponse resp, UserDTO user, String returnUrl)
            throws IOException {

        if (user.isAdmin()) {
            resp.sendRedirect(req.getContextPath() + "/AdminServlet?action=dashboard");
            return;
        }

        if (returnUrl != null && !returnUrl.trim().isEmpty()) {
            resp.sendRedirect(req.getContextPath() + "/" + returnUrl);
            return;
        }
        resp.sendRedirect(req.getContextPath() + "/index.jsp");
    }
}