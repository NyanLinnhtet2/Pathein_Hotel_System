<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="common.HotelDTO" %>
<%
    // UserServlet (action=list သို့မဟုတ် action=search) က ဒီ Attribute နှစ်ခုကို
    // setAttribute() လုပ်ပြီး forward() ဖြင့် ဒီ Page ဆီ ပို့ပေးမှာ ဖြစ်ပါတယ်
    List<HotelDTO> hotels = (List<HotelDTO>) request.getAttribute("hotels");
    String searchError = (String) request.getAttribute("searchError");
%>
<!DOCTYPE html>
<html lang="my">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Pathein Hotel &amp; Guest House Information System</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@300;400;500;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body class="index-page">

<header class="site-header">
    <div class="container">
        <h1>Pathein <span>Hotel &amp; Guest House</span></h1>
        <nav>
            <a href="${pageContext.request.contextPath}/index.jsp">Home</a>
            <a href="${pageContext.request.contextPath}/adminLogin.jsp">Admin Login</a>
        </nav>
    </div>
</header>

<!-- ============ Hero Section ============ -->
<section class="hero">
    <div class="hero-content">
        <span class="hero-eyebrow">Pathein &middot; Ayeyarwady Region</span>
        <h1 class="hero-title">Find Your Perfect Stay in Pathein</h1>
        <p class="hero-subtitle">
            ကျောက်ဆူးဗျုံးမြေ၊ လက်ရေးဆွဲထီးများနှင့် ကိုလိုနီခေတ် အနုပညာများ ရင်းနှီးရာမြို့တွင်
            သင့်အတွက် အသင့်လျော်ဆုံး တည်းခိုရာနေရာကို ရှာဖွေပါ။
        </p>
    </div>
    <div class="hero-scallop"></div>
</section>

<!-- ============ Search Card (overlaps hero) ============ -->
<form action="${pageContext.request.contextPath}/UserServlet" method="get" id="searchForm" onsubmit="return validateBudgetForm();">
    <input type="hidden" name="action" value="search">

    <div class="search-card">
        <div class="search-row">
            <input type="text" name="name" placeholder="ဟိုတယ်/တည်းခိုခန်း အမည်ဖြင့် ရှာဖွေရန်"
                   value="<%= request.getParameter("name") != null ? request.getParameter("name") : "" %>">

            <select name="type">
                <option value="">အမျိုးအစား အားလုံး</option>
                <option value="Hotel">Hotel</option>
                <option value="Guest House">Guest House</option>
            </select>

            <input type="text" inputmode="decimal" id="minPrice" name="minPrice" placeholder="Min (Ks)"
                   value="<%= request.getParameter("minPrice") != null ? request.getParameter("minPrice") : "" %>">

            <input type="text" inputmode="decimal" id="maxPrice" name="maxPrice" placeholder="Max (Ks)"
                   value="<%= request.getParameter("maxPrice") != null ? request.getParameter("maxPrice") : "" %>">

            <button type="submit">ရှာဖွေမည်</button>
        </div>

        <!-- Frontend Validation (script.js) က ဖမ်းမိတဲ့ Error ကို ဒီနေရာမှာ ပြသမယ် -->
        <span id="budgetErrorMsg" class="error-text"></span>

        <% if (searchError != null) { %>
            <!-- Backend Validation (UserServlet) က ဖမ်းမိတဲ့ Error (JS ကို ကျော်ဖြတ်ခဲ့ရင်) -->
            <span class="error-text"><%= searchError %></span>
        <% } %>
    </div>
</form>

<!-- ============ Amenity Filter Pills (Client-side instant filter — no server round-trip) ============ -->
<div class="filter-bar">
    <span class="filter-label">Amenities:</span>

    <div class="amenity-pill">
        <input type="checkbox" id="filterWifi" value="wifi">
        <label for="filterWifi">📶 WiFi</label>
    </div>
    <div class="amenity-pill">
        <input type="checkbox" id="filterParking" value="parking">
        <label for="filterParking">🅿️ Parking</label>
    </div>
    <div class="amenity-pill">
        <input type="checkbox" id="filterPool" value="pool">
        <label for="filterPool">🏊 Pool</label>
    </div>
    <div class="amenity-pill">
        <input type="checkbox" id="filterGym" value="gym">
        <label for="filterGym">🏋️ Gym</label>
    </div>
    <div class="amenity-pill">
        <input type="checkbox" id="filterBreakfast" value="breakfast">
        <label for="filterBreakfast">🍳 Breakfast</label>
    </div>
</div>

<!-- ============ Hotel List (Cards) ============ -->
<section class="hotel-list">
    <% if (hotels == null || hotels.isEmpty()) { %>
        <p>ရှာဖွေမှုနှင့် ကိုက်ညီသော Hotel/Guest House မတွေ့ရှိပါ။</p>
    <% } else {
        for (HotelDTO hotel : hotels) {
            double ratingPercent = (hotel.getAverageRating() / 5.0) * 100;
    %>
        <div class="hotel-card"
             data-wifi="<%= hotel.isHasWifi() %>"
             data-parking="<%= hotel.isHasParking() %>"
             data-pool="<%= hotel.isHasPool() %>"
             data-gym="<%= hotel.isHasGym() %>"
             data-breakfast="<%= hotel.isHasBreakfast() %>">

            <div class="hotel-card-image">
                <% if (hotel.getImagePaths() != null && !hotel.getImagePaths().isEmpty()) { %>
                    <img src="${pageContext.request.contextPath}/<%= hotel.getImagePaths().get(0) %>" alt="<%= hotel.getName() %>">
                <% } else { %>
                    <img src="${pageContext.request.contextPath}/images/no-image.png" alt="No Image">
                <% } %>
            </div>

            <div class="hotel-card-info">
                <span class="hotel-type"><%= hotel.getType() %></span>
                <h3><%= hotel.getName() %></h3>

                <div>
                    <span class="star-rating-display">
                        <span class="stars-empty">★★★★★</span>
                        <span class="stars-filled" style="width: <%= ratingPercent %>%">★★★★★</span>
                    </span>
                    <span class="rating-count">(<%= hotel.getTotalRatings() %>)</span>
                </div>

                <p class="hotel-price"><%= hotel.getMinPrice() %> - <%= hotel.getMaxPrice() %> Ks</p>

                <a class="btn-view" href="${pageContext.request.contextPath}/UserServlet?action=detail&amp;hotelId=<%= hotel.getHotelId() %>">
                    အသေးစိတ် ကြည့်ရှုမည်
                </a>
            </div>
        </div>
    <%  }
    } %>
</section>

<footer>
    <p>&copy; 2026 Pathein Hotel &amp; Guest House Information System</p>
</footer>

<script src="${pageContext.request.contextPath}/js/script.js"></script>
</body>
</html>