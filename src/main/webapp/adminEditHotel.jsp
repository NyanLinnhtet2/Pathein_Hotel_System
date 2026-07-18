<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="common.HotelDTO" %>
<%@ page import="java.util.List" %>
<%
    // Session စစ်ဆေးခြင်း (Unauthorized Access Protection)
    if (session.getAttribute("adminUsername") == null) {
        response.sendRedirect(request.getContextPath() + "/adminLogin.jsp");
        return;
    }

    // AdminServlet ရဲ့ handleEditForm() method က setAttribute("hotel", ...) လုပ်ပြီး
    // ဒီ Page ဆီ forward() ဖြင့် ပို့ပေးမှာ ဖြစ်ပါတယ်
    HotelDTO hotel = (HotelDTO) request.getAttribute("hotel");
    if (hotel == null) {
        response.sendRedirect(request.getContextPath() + "/AdminServlet?action=dashboard");
        return;
    }

    // <input type="time"> ဟာ "HH:mm" ပုံစံသာ လက်ခံလို့ java.sql.Time ရဲ့ "HH:mm:ss"
    // ကနေ ပထမ ၅ လုံးပဲ ဖြတ်ယူမယ်
    String checkInValue = hotel.getCheckInTime() != null ? hotel.getCheckInTime().toString().substring(0, 5) : "";
    String checkOutValue = hotel.getCheckOutTime() != null ? hotel.getCheckOutTime().toString().substring(0, 5) : "";

    // imagePaths List ကို Textarea ထဲ Pre-fill လုပ်ဖို့ Comma-separated String အဖြစ် ပြန်ပေါင်းမယ်
    List<String> images = hotel.getImagePaths();
    String imagePathsValue = "";
    if (images != null && !images.isEmpty()) {
        imagePathsValue = String.join(", ", images);
    }
%>
<!DOCTYPE html>
<html lang="my">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Edit Hotel - Pathein Hotel &amp; Guest House</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@300;400;500;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body class="admin-form-page">

<header class="site-header">
    <div class="container">
        <h1>Pathein <span>Hotel &amp; Guest House</span></h1>
        <nav>
            <a href="${pageContext.request.contextPath}/AdminServlet?action=dashboard">Dashboard</a>
            <a href="${pageContext.request.contextPath}/AdminServlet?action=logout">Logout</a>
        </nav>
    </div>
</header>

<main class="form-main">

    <a href="${pageContext.request.contextPath}/AdminServlet?action=dashboard" class="back-link">&larr; Dashboard သို့ ပြန်သွားရန်</a>
    <h2>Edit: <%= hotel.getName() %></h2>

    <form class="hotel-form" action="${pageContext.request.contextPath}/AdminServlet" method="post">
        <input type="hidden" name="action" value="update">
        <input type="hidden" name="hotelId" value="<%= hotel.getHotelId() %>">

        <div class="form-panel">
            <h3>အခြေခံ အချက်အလက်</h3>

            <div class="form-row">
                <div class="form-field">
                    <label for="name">အမည် *</label>
                    <input type="text" id="name" name="name" value="<%= hotel.getName() %>" required>
                </div>
                <div class="form-field">
                    <label for="type">အမျိုးအစား *</label>
                    <select id="type" name="type" required>
                        <option value="Hotel" <%= "Hotel".equals(hotel.getType()) ? "selected" : "" %>>Hotel</option>
                        <option value="Guest House" <%= "Guest House".equals(hotel.getType()) ? "selected" : "" %>>Guest House</option>
                    </select>
                </div>
            </div>

            <div class="form-row">
                <div class="form-field">
                    <label for="phone">ဖုန်းနံပါတ် *</label>
                    <input type="text" id="phone" name="phone" value="<%= hotel.getPhone() %>" required>
                </div>
                <div class="form-field">
                    <label for="email">Email</label>
                    <input type="email" id="email" name="email" value="<%= hotel.getEmail() != null ? hotel.getEmail() : "" %>">
                </div>
            </div>

            <div class="form-field">
                <label for="address">လိပ်စာ *</label>
                <textarea id="address" name="address" rows="2" required><%= hotel.getAddress() %></textarea>
            </div>
        </div>

        <div class="form-panel">
            <h3>အချိန်နှင့် ဈေးနှုန်း</h3>

            <div class="form-row">
                <div class="form-field">
                    <label for="checkInTime">Check-in Time *</label>
                    <input type="time" id="checkInTime" name="checkInTime" value="<%= checkInValue %>" required>
                </div>
                <div class="form-field">
                    <label for="checkOutTime">Check-out Time *</label>
                    <input type="time" id="checkOutTime" name="checkOutTime" value="<%= checkOutValue %>" required>
                </div>
            </div>

            <div class="form-row">
                <div class="form-field">
                    <label for="minPrice">အနည်းဆုံးဈေး (Ks) *</label>
                    <input type="number" step="0.01" id="minPrice" name="minPrice" value="<%= hotel.getMinPrice() %>" required>
                </div>
                <div class="form-field">
                    <label for="maxPrice">အများဆုံးဈေး (Ks) *</label>
                    <input type="number" step="0.01" id="maxPrice" name="maxPrice" value="<%= hotel.getMaxPrice() %>" required>
                </div>
            </div>
        </div>

        <div class="form-panel">
            <h3>တည်နေရာ (Google Maps Coordinates)</h3>
            <div class="form-row">
                <div class="form-field">
                    <label for="latitude">Latitude *</label>
                    <input type="number" step="0.00000001" id="latitude" name="latitude" value="<%= hotel.getLatitude() %>" required>
                </div>
                <div class="form-field">
                    <label for="longitude">Longitude *</label>
                    <input type="number" step="0.00000001" id="longitude" name="longitude" value="<%= hotel.getLongitude() %>" required>
                </div>
            </div>
        </div>

        <div class="form-panel">
            <h3>Amenities</h3>
            <div class="amenity-checkbox-group">
                <label class="checkbox-label"><input type="checkbox" name="hasWifi" <%= hotel.isHasWifi() ? "checked" : "" %>> WiFi</label>
                <label class="checkbox-label"><input type="checkbox" name="hasParking" <%= hotel.isHasParking() ? "checked" : "" %>> Parking</label>
                <label class="checkbox-label"><input type="checkbox" name="hasPool" <%= hotel.isHasPool() ? "checked" : "" %>> Swimming Pool</label>
                <label class="checkbox-label"><input type="checkbox" name="hasGym" <%= hotel.isHasGym() ? "checked" : "" %>> Gym</label>
                <label class="checkbox-label"><input type="checkbox" name="hasBreakfast" <%= hotel.isHasBreakfast() ? "checked" : "" %>> Breakfast</label>
            </div>
        </div>

        <div class="form-panel">
            <h3>Gallery</h3>
            <div class="form-field">
                <label for="imagePaths">ပုံ Path/URL များ (Comma ဖြင့် ခွဲပါ)</label>
                <textarea id="imagePaths" name="imagePaths" rows="2"><%= imagePathsValue %></textarea>
            </div>
        </div>

        <button type="submit" class="btn-submit">ပြင်ဆင်မှု သိမ်းဆည်းမည်</button>
    </form>

</main>

<footer>
    <p>&copy; 2026 Pathein Hotel &amp; Guest House Information System</p>
</footer>

<script src="${pageContext.request.contextPath}/js/script.js"></script>
</body>
</html>