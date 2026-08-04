<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="common.HotelDTO" %>
<%@ page import="common.RoomTypeDTO" %>
<%@ page import="common.RatingDTO" %>
<%@ page import="common.UserDTO" %>
<%@ page import="common.HtmlUtils" %>
<%@ page import="common.ImageUtils" %>
<%
    Object loggedInObj = session.getAttribute("loggedInUser");
    if (!(loggedInObj instanceof UserDTO) || !((UserDTO) loggedInObj).isAdmin()) {
        response.sendRedirect(request.getContextPath() + "/AuthServlet");
        return;
    }

    HotelDTO hotel = (HotelDTO) request.getAttribute("hotel");
    List<RatingDTO> ratings = (List<RatingDTO>) request.getAttribute("ratings");
    String ctx = request.getContextPath();

    if (hotel == null) {
        response.sendRedirect(ctx + "/AdminServlet?action=dashboard");
        return;
    }
%>
<!DOCTYPE html>
<html lang="my">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><%= HtmlUtils.escape(hotel.getName()) %> — View | Pathein Hotel Admin</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600;700;800;900&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body class="admin-form-page">

<header class="header">
    <div class="container">
        <a href="${pageContext.request.contextPath}/index.jsp" class="logo">
            <span class="logo-icon">✦</span>
            Pathein<span>Hotel</span>
        </a>
        <nav class="nav">
            <a href="${pageContext.request.contextPath}/AuthServlet?action=logout" class="nav-link nav-login">Logout</a>
        </nav>
    </div>
</header>

<main class="form-main">

    <a class="back-link" href="${pageContext.request.contextPath}/AdminServlet?action=dashboard">Dashboard သို့ ပြန်သွားရန်</a>

    <div style="display:flex; align-items:center; justify-content:space-between; flex-wrap:wrap; gap:12px; margin-bottom:28px;">
        <h2 style="margin-bottom:0;"><%= HtmlUtils.escape(hotel.getName()) %></h2>
        <div style="display:flex; gap:10px;">
            <a class="btn-edit" style="padding:10px 22px; border-radius:50px;"
               href="${pageContext.request.contextPath}/AdminServlet?action=edit&amp;hotelId=<%= hotel.getHotelId() %>">
                Edit
            </a>
        </div>
    </div>

    <!-- ===================== Basic Info ===================== -->
    <div class="form-panel">
        <h3>အခြေခံအချက်အလက်</h3>
        <div class="form-row">
            <div class="form-field">
                <label>Type</label>
                <span class="type-badge <%= "Hotel".equals(hotel.getType()) ? "hotel" : "guesthouse" %>" style="width:fit-content;">
                    <%= HtmlUtils.escape(hotel.getType()) %>
                </span>
            </div>
            <div class="form-field">
                <label>Rating</label>
                <span class="rating-stars">
                    <%
                        double avg = hotel.getAverageRating();
                        int fullStars = (int) Math.floor(avg);
                        for (int i = 0; i < fullStars; i++) { out.print("★"); }
                        for (int i = fullStars; i < 5; i++) { out.print("☆"); }
                    %>
                </span>
                <span class="rating-number"><%= String.format("%.1f", avg) %></span>
                <span class="rating-count">(<%= hotel.getTotalRatings() %> reviews)</span>
            </div>
        </div>
        <div class="form-row">
            <div class="form-field">
                <label>Phone</label>
                <span><%= hotel.getPhone() != null ? HtmlUtils.escape(hotel.getPhone()) : "-" %></span>
            </div>
            <div class="form-field">
                <label>Email</label>
                <span><%= hotel.getEmail() != null ? HtmlUtils.escape(hotel.getEmail()) : "-" %></span>
            </div>
        </div>
        <div class="form-field">
            <label>Address</label>
            <span><%= hotel.getAddress() != null ? HtmlUtils.escape(hotel.getAddress()) : "-" %></span>
        </div>
        <div class="form-row">
            <div class="form-field">
                <label>Check-in Time</label>
                <span><%= hotel.getCheckInTime() != null ? hotel.getCheckInTime().toString() : "-" %></span>
            </div>
            <div class="form-field">
                <label>Check-out Time</label>
                <span><%= hotel.getCheckOutTime() != null ? hotel.getCheckOutTime().toString() : "-" %></span>
            </div>
        </div>
        <div class="form-row">
            <div class="form-field">
                <label>Price Range (Auto-synced)</label>
                <span><%= hotel.getMinPrice() %> – <%= hotel.getMaxPrice() %> Ks</span>
            </div>
            <div class="form-field">
                <label>Google Maps</label>
                <% if (hotel.getGoogleMapsUrl() != null && !hotel.getGoogleMapsUrl().trim().isEmpty()) { %>
                    <a class="map-link" href="<%= HtmlUtils.escape(hotel.getGoogleMapsUrl()) %>" target="_blank" rel="noopener">Map link ကြည့်ရန် →</a>
                <% } else { %>
                    <span>-</span>
                <% } %>
            </div>
        </div>
    </div>

    <!-- ===================== Amenities ===================== -->
    <div class="form-panel">
        <h3>Amenities</h3>
        <div class="amenity-checkbox-group">
            <span class="checkbox-label"><%= hotel.isHasWifi() ? "✅" : "❌" %> Wifi</span>
            <span class="checkbox-label"><%= hotel.isHasParking() ? "✅" : "❌" %> Parking</span>
            <span class="checkbox-label"><%= hotel.isHasPool() ? "✅" : "❌" %> Pool</span>
            <span class="checkbox-label"><%= hotel.isHasGym() ? "✅" : "❌" %> Gym</span>
            <span class="checkbox-label"><%= hotel.isHasBreakfast() ? "✅" : "❌" %> Breakfast</span>
        </div>
    </div>

    <!-- ===================== Room Types ===================== -->
    <div class="form-panel">
        <h3>Room Types</h3>
        <% List<RoomTypeDTO> roomTypes = hotel.getRoomTypes();
           if (roomTypes == null || roomTypes.isEmpty()) { %>
                <p class="form-hint">Room Type မထည့်ရသေးပါ။</p>
        <% } else {
               for (RoomTypeDTO rt : roomTypes) { %>
            <div class="room-type-row" style="margin-bottom:12px;">
                <div class="form-field room-field-name">
                    <label>Room Name</label>
                    <span><%= HtmlUtils.escape(rt.getName()) %></span>
                </div>
                <div class="form-field room-field-capacity">
                    <label>Capacity</label>
                    <span><%= rt.getCapacity() %> ဦး</span>
                </div>
                <div class="form-field room-field-duration">
                    <label>Duration Type</label>
                    <span><%= rt.getDurationType() %></span>
                </div>
                <div class="form-field room-field-price">
                    <label>Price / Night</label>
                    <span><%= rt.getPricePerNight() %> Ks</span>
                </div>
                <div class="form-field room-field-features">
                    <label>Features</label>
                    <span><%= rt.getFeatures() != null ? HtmlUtils.escape(rt.getFeatures()) : "-" %></span>
                </div>
            </div>
        <%     }
           } %>
    </div>

    <!-- ===================== Images ===================== -->
    <div class="form-panel">
        <h3>Gallery Images</h3>
        <% List<String> images = hotel.getImagePaths();
           if (images == null || images.isEmpty()) { %>
                <p class="form-hint">Image မထည့်ရသေးပါ။</p>
        <% } else { %>
            <div class="current-gallery-preview">
                <% for (String imgPath : images) { %>
                    <img src="<%= HtmlUtils.escape(ImageUtils.resolve(ctx, imgPath)) %>" alt="<%= HtmlUtils.escape(hotel.getName()) %>">
                <% } %>
            </div>
        <% } %>
    </div>

    <!-- ===================== Feedback / Ratings ===================== -->
    <div class="form-panel">
        <h3>Guest Feedback</h3>
        <% if (ratings == null || ratings.isEmpty()) { %>
            <p class="form-hint">Feedback မရှိသေးပါ။</p>
        <% } else { %>
            <div class="feedback-list">
                <% for (RatingDTO r : ratings) { %>
                    <div class="feedback-item">
                        <div>
                            <div class="feedback-user"><%= HtmlUtils.escape(r.getUsername()) %></div>
                            <div class="feedback-date"><%= r.getCreatedAt() != null ? r.getCreatedAt().toString() : "" %></div>
                        </div>
                        <div class="feedback-stars">
                            <% for (int i = 0; i < r.getStarRating(); i++) { out.print("★"); }
                               for (int i = r.getStarRating(); i < 5; i++) { out.print("☆"); } %>
                        </div>
                    </div>
                <% } %>
            </div>
        <% } %>
    </div>

</main>

</body>
</html>