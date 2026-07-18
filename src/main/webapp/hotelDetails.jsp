<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="common.HotelDTO" %>
<%@ page import="common.HtmlUtils" %>
<%@ page import="java.util.List" %>
<%
    // UserServlet ရဲ့ handleDetail() method က setAttribute("hotel", ...) လုပ်ပြီး
    // ဒီ Page ဆီ forward() ဖြင့် ပို့ပေးမှာ ဖြစ်ပါတယ်
    HotelDTO hotel = (HotelDTO) request.getAttribute("hotel");

    if (hotel == null) {
        response.sendRedirect(request.getContextPath() + "/index.jsp");
        return;
    }

    List<String> images = hotel.getImagePaths();
    boolean hasImages = images != null && !images.isEmpty();
    double ratingPercent = (hotel.getAverageRating() / 5.0) * 100;
    String ctx = request.getContextPath();

    // XSS ကာကွယ်ရန်: Database ကနေ လာတဲ့ Text အားလုံးကို HTML ထဲ Print မလုပ်ခင်
    // HtmlUtils.escape() ဖြင့် Escape လုပ်ထားမယ် (Admin က Hotel Name/Address ထဲမှာ
    // <script> Tag ရေးထည့်ခဲ့ရင်တောင် Browser ဘက်မှာ Run မဖြစ်တော့အောင် ကာကွယ်ပေးတယ်)
    String safeName = HtmlUtils.escape(hotel.getName());
    String safeType = HtmlUtils.escape(hotel.getType());
    String safeAddress = HtmlUtils.escape(hotel.getAddress());
    String safePhone = HtmlUtils.escape(hotel.getPhone());
    String safeEmail = HtmlUtils.escape(hotel.getEmail());
%>
<!DOCTYPE html>
<html lang="my">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><%= safeName %> - Pathein Hotel &amp; Guest House</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@300;400;500;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body class="details-page">

<header class="site-header">
    <div class="container">
        <h1>Pathein <span>Hotel &amp; Guest House</span></h1>
        <nav>
            <a href="${pageContext.request.contextPath}/index.jsp">Home</a>
            <a href="${pageContext.request.contextPath}/adminLogin.jsp">Admin Login</a>
        </nav>
    </div>
</header>

<main class="detail-main">

    <a href="${pageContext.request.contextPath}/index.jsp" class="back-link">&larr; ရှာဖွေမှု စာရင်းသို့ ပြန်သွားရန်</a>

    <div class="detail-title-row">
        <h2><%= safeName %></h2>
        <span class="hotel-type-badge"><%= safeType %></span>
        <span class="star-rating-display">
            <span class="stars-empty">★★★★★</span>
            <span class="stars-filled" style="width: <%= ratingPercent %>%">★★★★★</span>
        </span>
        <span class="rating-count">(<%= hotel.getTotalRatings() %> Ratings)</span>
    </div>

    <!-- ============ Image Gallery: Main + Clickable Thumbnails ============ -->
    <div class="gallery-main-wrap">
        <% if (hasImages) { %>
            <img id="galleryMainImage" src="<%= ctx %>/<%= HtmlUtils.escape(images.get(0)) %>" alt="<%= safeName %>">
        <% } else { %>
            <img id="galleryMainImage" src="<%= ctx %>/images/no-image.png" alt="No Image">
        <% } %>
    </div>

    <% if (hasImages && images.size() > 1) { %>
        <div class="gallery-thumbs">
            <% for (int i = 0; i < images.size(); i++) { %>
                <img class="gallery-thumb<%= i == 0 ? " active" : "" %>"
                     src="<%= ctx %>/<%= HtmlUtils.escape(images.get(i)) %>" alt="<%= safeName %> thumbnail <%= i + 1 %>">
            <% } %>
        </div>
    <% } %>

    <!-- ============ Two-Column Layout: Info (left) + Contact/Rating (right, sticky) ============ -->
    <div class="detail-grid">

        <div class="detail-info-col">

            <div class="detail-panel">
                <h3>အခြေခံ အချက်အလက်</h3>
                <div class="info-row"><span>လိပ်စာ</span><span><%= safeAddress %></span></div>
                <div class="info-row"><span>Check-in</span><span><%= hotel.getCheckInTime() %></span></div>
                <div class="info-row"><span>Check-out</span><span><%= hotel.getCheckOutTime() %></span></div>
                <div class="info-row"><span>အခန်းဈေးနှုန်း</span><span><%= hotel.getMinPrice() %> - <%= hotel.getMaxPrice() %> Ks</span></div>
            </div>

            <div class="detail-panel">
                <h3>Amenities</h3>
                <div class="amenity-chips">
                    <% if (hotel.isHasWifi()) { %><span class="amenity-chip">📶 WiFi</span><% } %>
                    <% if (hotel.isHasParking()) { %><span class="amenity-chip">🅿️ Parking</span><% } %>
                    <% if (hotel.isHasPool()) { %><span class="amenity-chip">🏊 Swimming Pool</span><% } %>
                    <% if (hotel.isHasGym()) { %><span class="amenity-chip">🏋️ Gym</span><% } %>
                    <% if (hotel.isHasBreakfast()) { %><span class="amenity-chip">🍳 Breakfast</span><% } %>
                </div>
            </div>

            <div class="detail-panel">
                <h3>တည်နေရာ</h3>
                <div class="map-frame">
                    <iframe
                        src="https://maps.google.com/maps?q=<%= hotel.getLatitude() %>,<%= hotel.getLongitude() %>&z=15&output=embed"
                        width="100%" height="100%" style="border:0;" loading="lazy"
                        title="<%= safeName %> Location Map">
                    </iframe>
                </div>
            </div>

        </div>

        <aside class="detail-sidebar">

            <div class="detail-panel">
                <h3>ဆက်သွယ်ရန်</h3>
                <a class="btn-contact" href="tel:<%= safePhone %>">📞 <%= safePhone %></a>
                <a class="btn-contact" href="mailto:<%= safeEmail %>">✉️ Email ပို့မည်</a>

                <!-- Google Maps ရဲ့ တရားဝင် Directions URL (api=1&destination=lat,lng) —
                     API Key မလိုအပ်ဘဲ User ရဲ့ လက်ရှိတည်နေရာကနေ Hotel ဆီ Route ကို
                     Google Maps App/Website ဖွင့်ပြီး အလိုအလျောက် တွက်ပေးမယ် -->
                <a class="btn-contact" target="_blank" rel="noopener"
                   href="https://www.google.com/maps/dir/?api=1&amp;destination=<%= hotel.getLatitude() %>,<%= hotel.getLongitude() %>">
                   📍 လမ်းကြောင်း ရှာဖွေမည် (Get Directions)
                </a>
            </div>

            <div class="detail-panel rating-form">
                <h3>Rating ပေးမည်</h3>
                <form action="${pageContext.request.contextPath}/UserServlet" method="post">
                    <input type="hidden" name="action" value="rate">
                    <input type="hidden" name="hotelId" value="<%= hotel.getHotelId() %>">

                    <div class="star-rating-input">
                        <input type="radio" id="star5" name="starRating" value="5"><label for="star5" title="5 stars">★</label>
                        <input type="radio" id="star4" name="starRating" value="4"><label for="star4" title="4 stars">★</label>
                        <input type="radio" id="star3" name="starRating" value="3"><label for="star3" title="3 stars">★</label>
                        <input type="radio" id="star2" name="starRating" value="2"><label for="star2" title="2 stars">★</label>
                        <input type="radio" id="star1" name="starRating" value="1"><label for="star1" title="1 star">★</label>
                    </div>

                    <button type="submit">Rating တင်မည်</button>
                </form>
            </div>

        </aside>

    </div>

</main>

<footer>
    <p>&copy; 2026 Pathein Hotel &amp; Guest House Information System</p>
</footer>

<script src="${pageContext.request.contextPath}/js/script.js"></script>
</body>
</html>