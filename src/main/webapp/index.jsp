<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="common.HotelDTO" %>
<%@ page import="common.UserDTO" %>
<%@ page import="common.HtmlUtils" %>
<%@ page import="common.ImageUtils" %>
<%
    // ------------------------------------------------------------------
    // Home Page — UserServlet.handleList()/handleSearch() ကနေ Forward
    // ဖြင့် "hotels" Attribute ကို ရရှိမည်။ Tomcat ရဲ့ welcome-file-list
    // ကြောင့် ဒီ Page ကို Direct URL (/index.jsp) ဖြင့်လည်း ဝင်ရောက်နိုင်
    // သေးလို့ (Servlet ကနေ Forward မဟုတ်ဘဲ) hotels Attribute Null ဖြစ်
    // တတ်ပါသည် — အောက်ပါ Auto-redirect Script က ဒီ Case ကို ကိုင်တွယ်မည်
    // ------------------------------------------------------------------
    List<HotelDTO> hotels = (List<HotelDTO>) request.getAttribute("hotels");
    String searchError = (String) request.getAttribute("searchError");
    String ctx = request.getContextPath();

    Object loggedInObj = session.getAttribute("loggedInUser");
    UserDTO loggedInUser = (loggedInObj instanceof UserDTO) ? (UserDTO) loggedInObj : null;
%>
<!DOCTYPE html>
<html lang="my">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Pathein Hotel &amp; Guest House</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600;700;800;900&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>

<!-- ============ HEADER ============ -->
<header class="header">
    <div class="container">
        <a href="${pageContext.request.contextPath}/index.jsp" class="logo">
            <span class="logo-icon">✦</span>
            Pathein<span>Hotel</span>
        </a>
        <nav class="nav">
            <a href="${pageContext.request.contextPath}/index.jsp" class="nav-link active">Home</a>
            <% if (loggedInUser != null) { %>
                <a href="${pageContext.request.contextPath}/AuthServlet?action=logout" class="nav-link">Logout</a>
                <span class="nav-user">👋 <%= HtmlUtils.escape(loggedInUser.getUsername()) %></span>
            <% } else { %>
                <a href="${pageContext.request.contextPath}/AuthServlet" class="nav-link nav-login">Sign In</a>
            <% } %>
        </nav>
    </div>
</header>

<!-- ============ HERO (Premium Animated) ============ -->
<section class="hero">
    <div class="hero-shapes">
        <div class="shape shape-1"></div>
        <div class="shape shape-2"></div>
        <div class="shape shape-3"></div>
        <div class="shape shape-4"></div>
    </div>
    <div class="hero-content">
        <span class="hero-tag">✦ Pathein, Ayeyarwady</span>
        <h1 class="hero-title">
            Discover Your<br>
            <span class="highlight">Perfect Stay</span>
        </h1>
        <div class="hero-divider"></div>
        <p class="hero-subtitle">
            Explore the finest hotels and guest houses in Pathein — 
            where colonial charm meets modern comfort.
        </p>
        <a href="#hotelGrid" class="hero-cta">Explore Stays →</a>
    </div>
</section>

<!-- ============ SEARCH CARD ============ -->
<div class="search-wrapper">
<button type="button" id="searchToggleBtn" class="search-toggle-btn" aria-label="Search ဖွင့်ရန်" aria-expanded="false">
        <span class="search-toggle-icon">🔍</span>
    </button>
    <form action="${pageContext.request.contextPath}/UserServlet" method="get" id="searchForm" class="search-form">
        <input type="hidden" name="action" value="search">
        <div class="search-grid">
            <div class="search-field">
                <label>📍 Hotel Name</label>
                <input type="text" name="name" id="searchName" 
                       placeholder="Search by name..." 
                       value="<%= request.getParameter("name") != null ? request.getParameter("name") : "" %>">
            </div>
            <div class="search-field">
                <label>🏷️ Property Type</label>
                <select id="filterType">
                    <option value="">All Types</option>
                    <option value="Hotel">Hotel</option>
                    <option value="Guest House">Guest House</option>
                </select>
            </div>
            <div class="search-field">
                <label>💰 Min Price (Ks)</label>
                <input type="text" inputmode="decimal" id="minPrice" placeholder="Min">
            </div>
            <div class="search-field">
                <label>💰 Max Price (Ks)</label>
                <input type="text" inputmode="decimal" id="maxPrice" placeholder="Max">
            </div>
            <div class="search-field search-action">
                <button type="submit" class="btn-search">Search</button>
            </div>
        </div>
        <span id="budgetErrorMsg" class="error-text"></span>
        <% if (searchError != null) { %>
            <span class="error-text"><%= searchError %></span>
        <% } %>
    </form>
</div>

<!-- ============ HOTEL GRID ============ -->
<section class="hotel-grid" id="hotelGrid">
    <div class="container">
        <div class="grid-header">
            <h2>Available Stays</h2>
            <span class="grid-count"><%= (hotels != null) ? hotels.size() : 0 %> properties</span>
        </div>
        <div class="grid" id="hotelList">
            <% if (hotels == null || hotels.isEmpty()) { %>
                <p class="empty-state">No hotels or guest houses found.</p>
            <% } else {
                int cardIndex = 0;
                for (HotelDTO hotel : hotels) {
                    cardIndex++;
                    double ratingPercent = (hotel.getAverageRating() / 5.0) * 100;
                    String minPriceAttr = (hotel.getMinPrice() != null) ? hotel.getMinPrice().toString() : "";
                    String maxPriceAttr = (hotel.getMaxPrice() != null) ? hotel.getMaxPrice().toString() : "";
                    String firstImagePath = (hotel.getImagePaths() != null && !hotel.getImagePaths().isEmpty())
                            ? hotel.getImagePaths().get(0) : null;
                    String cardImageUrl = HtmlUtils.escape(ImageUtils.resolve(ctx, firstImagePath));
            %>
                <div class="hotel-card"
                     data-type="<%= HtmlUtils.escape(hotel.getType()) %>"
                     data-min-price="<%= minPriceAttr %>"
                     data-max-price="<%= maxPriceAttr %>"
                     data-wifi="<%= hotel.isHasWifi() %>"
                     data-parking="<%= hotel.isHasParking() %>"
                     data-pool="<%= hotel.isHasPool() %>"
                     data-gym="<%= hotel.isHasGym() %>"
                     data-breakfast="<%= hotel.isHasBreakfast() %>"
                     style="--card-index: <%= cardIndex %>;">
                    <div class="card-image">
                        <img src="<%= cardImageUrl %>" alt="<%= HtmlUtils.escape(hotel.getName()) %>" loading="lazy">
                        <span class="card-type"><%= hotel.getType() %></span>
                        <div class="card-image-overlay"></div>
                    </div>
                    <div class="card-body">
                        <h3 class="card-title"><%= hotel.getName() %></h3>
                        <div class="card-rating">
                            <span class="stars">
                                <span class="stars-empty">★★★★★</span>
                                <span class="stars-filled" style="width: <%= ratingPercent %>%">★★★★★</span>
                            </span>
                            <span class="rating-count">(<%= hotel.getTotalRatings() %>)</span>
                        </div>
                        <div class="card-price">
    						<span class="price-amount"><%= HtmlUtils.escape(hotel.getAddress()) %></span>
						</div>
                        <a href="${pageContext.request.contextPath}/UserServlet?action=detail&amp;hotelId=<%= hotel.getHotelId() %>" 
                           class="btn-detail">View Details →</a>
                    </div>
                </div>
            <%  }
            } %>
            <p id="clientEmptyMsg" style="display:none; grid-column: 1 / -1; text-align: center; padding: 40px 0; color: var(--text-muted);">
                No properties match your filters.
            </p>
        </div>
    </div>
</section>

<!-- ============ FOOTER ============ -->
<footer class="footer">
    <div class="container">
        <p>&copy; 2026 Pathein Hotel &amp; Guest House Information System</p>
        <p class="footer-tagline">Discover Pathein — Stay with Us</p>
    </div>
</footer>

<!-- ============ SCROLL TO TOP ============ -->
<button type="button" id="scrollTopBtn" class="scroll-top-btn" aria-label="အပေါ်ဆုံးသို့ ပြန်သွားရန်">
    <svg viewBox="0 0 24 24" width="22" height="22" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round">
        <line x1="12" y1="19" x2="12" y2="5"></line>
        <polyline points="5 12 12 5 19 12"></polyline>
    </svg>
</button>

<script src="${pageContext.request.contextPath}/js/script.js"></script>

<!--
    ============ Direct-visit Fallback ============
    welcome-file-list ကြောင့် ဒီ Page ကို UserServlet ကနေ Forward
    မဟုတ်ဘဲ တိုက်ရိုက် ဝင်လာနိုင်တာမို့ (ဥပမာ Bookmark, Browser History)
    ဒီလို Case မှာ "hotels" Attribute Null ဖြစ်နေမည် — ဒီအခါ
    UserServlet?action=search ဆီ တစ်ခါတည်း Redirect ပြန်လွှဲပေးပြီး
    Hotel List ကို Server-side ကနေ ပုံမှန် ရယူပေးမည်
-->
<script>
    document.addEventListener('DOMContentLoaded', function() {
        var hotelsExist = <%= hotels != null && !hotels.isEmpty() %>;
        if (!hotelsExist) {
            window.location.href = '${pageContext.request.contextPath}/UserServlet?action=search';
        }
    });
</script>

</body>
</html>