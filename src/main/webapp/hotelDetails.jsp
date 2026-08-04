<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="common.HotelDTO" %>
<%@ page import="common.RoomTypeDTO" %>
<%@ page import="common.HtmlUtils" %>
<%@ page import="common.ImageUtils" %>
<%@ page import="common.UserDTO" %>
<%@ page import="common.RatingDTO" %>
<%@ page import="java.util.List" %>
<%@ page import="java.net.URLEncoder" %>
<%@ page import="java.nio.charset.StandardCharsets" %>
<%
    // ------------------------------------------------------------------
    // UserServlet.handleDetail() ဟာ request attribute "hotel"/"myRating"/
    // "ratings" ကို set ပြီး ဒီ Page ဆီ forward() လုပ်ပေးမှာ ဖြစ်ပါတယ်။
    // Direct URL Access (Attribute မရှိ) ဆို Home ဆီ ပြန်ပို့ပါမည်။
    // ------------------------------------------------------------------
    HotelDTO hotel = (HotelDTO) request.getAttribute("hotel");

    if (hotel == null) {
        response.sendRedirect(request.getContextPath() + "/index.jsp");
        return;
    }

    Integer myRating = (Integer) request.getAttribute("myRating");
    List<RatingDTO> ratings = (List<RatingDTO>) request.getAttribute("ratings");
    List<RoomTypeDTO> roomTypes = hotel.getRoomTypes();

    List<String> images = hotel.getImagePaths();
    boolean hasImages = images != null && !images.isEmpty();
    double ratingPercent = (hotel.getAverageRating() / 5.0) * 100;
    String ctx = request.getContextPath();

    String safeName = HtmlUtils.escape(hotel.getName());
    String safeType = HtmlUtils.escape(hotel.getType());
    String safeAddress = HtmlUtils.escape(hotel.getAddress());
    String safePhone = HtmlUtils.escape(hotel.getPhone());
    String safeEmail = HtmlUtils.escape(hotel.getEmail());

    // ImageUtils.resolve() ဖြင့် Local Upload Path ("images/xxx.jpg") /
    // External URL ("https://...") နှစ်မျိုးလုံးကို မှန်ကန်စွာ ကိုင်တွယ်
    String mainImageUrl = HtmlUtils.escape(
            ImageUtils.resolve(ctx, hasImages ? images.get(0) : null));

    boolean hasMapUrl = hotel.getGoogleMapsUrl() != null && !hotel.getGoogleMapsUrl().trim().isEmpty();
    String safeMapUrl = hasMapUrl ? HtmlUtils.escape(hotel.getGoogleMapsUrl()) : "";

    // Map Embed URL — google_maps_url (Share Link) ကို iframe ထဲ Embed လို့
    // မရပါ (Google Security Policy) — Address Text ကနေ output=embed Query
    // သီးသန့် ဆောက်ပြီး Embed အတွက်သာ သုံးမည်
    String embedMapUrl = "https://maps.google.com/maps?q=" +
            URLEncoder.encode(hotel.getAddress() + ", Pathein, Myanmar", StandardCharsets.UTF_8) +
            "&z=15&output=embed";

    // "Get Directions" Button ရဲ့ href နှင့် data-fallback-url နှစ်ခုစလုံးမှာ
    // တူညီတဲ့ Fallback URL ကို သုံးမှာဖြစ်လို့ တစ်ခါတည်း တွက်ချက်ပြီး
    // Local Variable ထဲ သိမ်းထားမယ် (ယခင်က Attribute ၂ ခုစီမှာ ထပ်တူ
    // ထပ်တွက်နေခဲ့ — Google Maps URL မရှိတဲ့ Hotel များအတွက် Search Query
    // Fallback)
    String directionsFallbackUrl = hasMapUrl
            ? safeMapUrl
            : "https://www.google.com/maps/search/?api=1&query="
                    + URLEncoder.encode(hotel.getAddress() + ", Pathein, Myanmar", StandardCharsets.UTF_8);

    Object loggedInObj = session.getAttribute("loggedInUser");
    UserDTO loggedInUser = (loggedInObj instanceof UserDTO) ? (UserDTO) loggedInObj : null;
%>
<!DOCTYPE html>
<html lang="my">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><%= safeName %> – Pathein Hotel</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600;700;800;900&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body class="details-page">

<!-- ===== HEADER (Modern) ===== -->
<header class="header">
    <div class="container">
        <a href="${pageContext.request.contextPath}/index.jsp" class="logo">
            <span class="logo-icon">✦</span>
            Pathein<span>Hotel</span>
        </a>
        <nav class="nav">
            <a href="${pageContext.request.contextPath}/index.jsp" class="nav-link">Home</a>
            <% if (loggedInUser != null) { %>
                <a href="${pageContext.request.contextPath}/AuthServlet?action=logout" class="nav-link">Logout</a>
                <span class="nav-user">👋 <%= HtmlUtils.escape(loggedInUser.getUsername()) %></span>
            <% } else { %>
                <a href="${pageContext.request.contextPath}/AuthServlet" class="nav-link nav-login">Sign In</a>
            <% } %>
        </nav>
    </div>
</header>

<!-- ===== HERO / GALLERY ===== -->
<section class="detail-hero">
    <div class="detail-hero-image" style="background-image: url('<%= mainImageUrl %>');">
        <div class="detail-hero-overlay"></div>
        <div class="detail-hero-content">
            <span class="detail-hero-badge"><%= safeType %></span>
            <h1 class="detail-hero-title"><%= safeName %></h1>
            <div class="detail-hero-rating">
                <span class="stars">
                    <span class="stars-empty">★★★★★</span>
                    <span class="stars-filled" style="width: <%= ratingPercent %>%">★★★★★</span>
                </span>
                <span class="rating-count"><%= hotel.getTotalRatings() %> reviews</span>
            </div>
            <div class="detail-hero-meta">
                <span>📍 <%= safeAddress %></span>
                <span>💰 <%= hotel.getMinPrice() %> – <%= hotel.getMaxPrice() %> Ks</span>
            </div>
        </div>
    </div>

    <% if (hasImages && images.size() > 1) { %>
        <div class="detail-thumbnails">
            <% for (int i = 0; i < images.size(); i++) {
                String thumbUrl = HtmlUtils.escape(ImageUtils.resolve(ctx, images.get(i)));
            %>
                <img class="detail-thumb<%= i == 0 ? " active" : "" %>"
                     src="<%= thumbUrl %>"
                     alt="<%= safeName %> thumbnail <%= i + 1 %>"
                     data-main="<%= thumbUrl %>">
            <% } %>
        </div>
    <% } %>
</section>

<!-- ===== QUICK INFO BAR ===== -->
<div class="detail-quick-info">
    <div class="container">
        <div class="quick-grid">
            <div class="quick-item">
                <span class="quick-icon">🕐</span>
                <div>
                    <span class="quick-label">Check‑in</span>
                    <span class="quick-value"><%= hotel.getCheckInTime() %></span>
                </div>
            </div>
            <div class="quick-item">
                <span class="quick-icon">🕐</span>
                <div>
                    <span class="quick-label">Check‑out</span>
                    <span class="quick-value"><%= hotel.getCheckOutTime() %></span>
                </div>
            </div>
            <div class="quick-item">
                <span class="quick-icon">📞</span>
                <div>
                    <span class="quick-label">Phone</span>
                    <span class="quick-value"><%= safePhone %></span>
                </div>
            </div>
            <div class="quick-item">
                <span class="quick-icon">✉️</span>
                <div>
                    <span class="quick-label">Email</span>
                    <span class="quick-value"><%= safeEmail %></span>
                </div>
            </div>
        </div>
    </div>
</div>

<!-- ===== MAIN CONTENT ===== -->
<main class="detail-main">
    <div class="container">
        <div class="detail-grid">

            <!-- ===== LEFT COLUMN ===== -->
            <div class="detail-content">

                <!-- Room Types -->
                <section class="detail-section">
                    <h2>Rooms & Suites</h2>
                    <div class="room-list">
                        <% if (roomTypes == null || roomTypes.isEmpty()) { %>
                            <p class="empty-state">No room types available yet.</p>
                        <% } else {
                            for (RoomTypeDTO rt : roomTypes) {
                                String featuresText = (rt.getFeatures() != null && !rt.getFeatures().trim().isEmpty())
                                        ? HtmlUtils.escape(rt.getFeatures()) : null;
                                boolean isShortTime = rt.isShortTime();
                        %>
                            <div class="room-card">
                                <div class="room-card-header">
                                    <span class="room-name">👤 <%= HtmlUtils.escape(rt.getName()) %></span>
                                    <span class="room-capacity"><%= rt.getCapacity() %> guests</span>
                                    <span class="room-duration<%= isShortTime ? " short" : "" %>">
                                        <%= isShortTime ? "⏱ Hourly" : "🌙 Overnight" %>
                                    </span>
                                </div>
                                <% if (featuresText != null) { %>
                                    <p class="room-desc">ℹ️ <%= featuresText %></p>
                                <% } %>
                                <div class="room-footer">
                                    <span class="room-price"><%= rt.getPricePerNight() %> Ks</span>
                                </div>
                            </div>
                        <%  }
                        } %>
                    </div>
                </section>

                <!-- Amenities -->
                <section class="detail-section">
                    <h2>Amenities</h2>
                    <div class="amenity-grid">
                        <% if (hotel.isHasWifi()) { %><span class="amenity-pill">📶 WiFi</span><% } %>
                        <% if (hotel.isHasParking()) { %><span class="amenity-pill">🅿️ Parking</span><% } %>
                        <% if (hotel.isHasPool()) { %><span class="amenity-pill">🏊 Pool</span><% } %>
                        <% if (hotel.isHasGym()) { %><span class="amenity-pill">🏋️ Gym</span><% } %>
                        <% if (hotel.isHasBreakfast()) { %><span class="amenity-pill">🍳 Breakfast</span><% } %>
                    </div>
                </section>

                <!-- Map -->
                <section class="detail-section">
                    <h2>Location</h2>
                    <div class="map-wrap">
                        <iframe
                            src="<%= embedMapUrl %>"
                            loading="lazy"
                            title="<%= safeName %> location map">
                        </iframe>
                    </div>
                    <% if (hasMapUrl) { %>
                        <a class="map-link" href="<%= safeMapUrl %>" target="_blank" rel="noopener">
                            🗺️ Open in Google Maps
                        </a>
                    <% } %>
                </section>

                <!-- Feedback -->
                <section class="detail-section">
                    <h2>Guest Reviews</h2>
                    <div class="feedback-list">
                        <% if (ratings == null || ratings.isEmpty()) { %>
                            <p class="empty-state">No reviews yet. Be the first!</p>
                        <% } else {
                            for (RatingDTO r : ratings) {
                                StringBuilder starsStr = new StringBuilder();
                                for (int i = 0; i < r.getStarRating(); i++) { starsStr.append("★"); }
                                for (int i = r.getStarRating(); i < 5; i++) { starsStr.append("☆"); }
                        %>
                            <div class="feedback-item">
                                <div>
                                    <div class="feedback-user"><%= HtmlUtils.escape(r.getUsername()) %></div>
                                    <div class="feedback-date"><%= r.getCreatedAt() %></div>
                                </div>
                                <div class="feedback-stars"><%= starsStr.toString() %></div>
                            </div>
                        <%  }
                        } %>
                    </div>
                </section>

            </div>

            <!-- ===== RIGHT COLUMN – Sidebar ===== -->
            <aside class="detail-sidebar">

                <!-- Contact Card -->
                <div class="sidebar-card">
                    <h3>Contact</h3>
                    <a class="sidebar-btn" href="tel:<%= safePhone %>">📞 Call</a>
                    <a class="sidebar-btn" href="mailto:<%= safeEmail %>">✉️ Email</a>
                    <a class="sidebar-btn" id="directionsBtn"
                       target="_blank" rel="noopener"
                       href="<%= directionsFallbackUrl %>"
                       data-dest-address="<%= HtmlUtils.escape(hotel.getAddress()) %>"
                       data-fallback-url="<%= directionsFallbackUrl %>">
                        📍 Directions
                    </a>
                </div>

                <!-- Rating Widget -->
                <div class="sidebar-card rating-widget" id="ratingWidget"
                     data-context-path="<%= ctx %>"
                     data-hotel-id="<%= hotel.getHotelId() %>"
                     data-my-rating="<%= myRating != null ? myRating : 0 %>">
                    <h3>Rate this Stay</h3>

                    <div class="star-row" id="starRatingInput">
                        <button type="button" class="star-btn" data-value="1" aria-label="1 star">★</button>
                        <button type="button" class="star-btn" data-value="2" aria-label="2 stars">★</button>
                        <button type="button" class="star-btn" data-value="3" aria-label="3 stars">★</button>
                        <button type="button" class="star-btn" data-value="4" aria-label="4 stars">★</button>
                        <button type="button" class="star-btn" data-value="5" aria-label="5 stars">★</button>
                    </div>

                    <p class="rating-status" id="ratingStatus">
                        <% if (myRating != null) { %>
                            ✓ You rated <%= myRating %> stars.
                        <% } else { %>
                            Tap a star, then Confirm.
                        <% } %>
                    </p>

                    <button type="button" class="btn-confirm" id="confirmRatingBtn" style="display:none;">✓ Confirm</button>
                    <button type="button" class="btn-reset" id="cancelRatingBtn" style="display:none;">✕ Reset</button>
                </div>

            </aside>

        </div>
    </div>
</main>

<!-- ===== FOOTER ===== -->
<footer class="footer">
    <div class="container">
        <p>&copy; 2026 Pathein Hotel &amp; Guest House Information System</p>
        <p class="footer-tagline">Discover Pathein — Stay with Us</p>
    </div>
</footer>

<script src="${pageContext.request.contextPath}/js/script.js"></script>
</body>
</html>