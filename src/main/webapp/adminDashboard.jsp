<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="common.HotelDTO" %>
<%@ page import="common.UserDTO" %>
<%@ page import="common.HtmlUtils" %>
<%@ page import="common.ImageUtils" %>
<%
    Object loggedInObj = session.getAttribute("loggedInUser");
    if (!(loggedInObj instanceof UserDTO) || !((UserDTO) loggedInObj).isAdmin()) {
        response.sendRedirect(request.getContextPath() + "/AuthServlet");
        return;
    }

    List<HotelDTO> hotels = (List<HotelDTO>) request.getAttribute("hotels");
    String message = (String) request.getAttribute("message");
    String ctx = request.getContextPath();

    // ------------------------------------------------------------------
    // Dashboard Stat Card ၄ ခု (Total Properties / Avg. Rating /
    // Total Reviews / Hotel-vs-GuestHouse) အတွက် တွက်ချက်မှုများကို
    // Loop တစ်ခုတည်းအောက် ပေါင်းစည်းထားသည် — Card တစ်ခုချင်းစီအတွက်
    // သီးခြား Loop မလှည့်တော့ပါ
    // ------------------------------------------------------------------
    double avgRating = 0;
    int totalRatings = 0;
    int hotelCount = 0;
    int guestHouseCount = 0;

    if (hotels != null && !hotels.isEmpty()) {
        for (HotelDTO h : hotels) {
            avgRating += h.getAverageRating();
            totalRatings += h.getTotalRatings();
            if ("Hotel".equals(h.getType())) {
                hotelCount++;
            } else {
                guestHouseCount++;
            }
        }
        avgRating = avgRating / hotels.size();
    }
%>
<!DOCTYPE html>
<html lang="my">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Admin Dashboard - Pathein Hotel</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600;700;800;900&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body class="admin-dashboard-page">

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

<main class="dashboard-main">

    <div class="dashboard-header">
        <div>
            <h1>Dashboard</h1>
            <p class="dashboard-subtitle">Manage your hotel and guest house listings</p>
        </div>
        <a class="btn-add" href="${pageContext.request.contextPath}/adminAddHotel.jsp">
            <span class="btn-add-icon">+</span> Add New Property
        </a>
    </div>

    <% if (message != null) { %>
        <div class="flash-message"><%= message %></div>
    <% } %>

    <div class="stats-grid">
        <div class="stat-card">
            <span class="stat-icon">🏨</span>
            <div>
                <span class="stat-number"><%= (hotels != null) ? hotels.size() : 0 %></span>
                <span class="stat-label">Total Properties</span>
            </div>
        </div>
        <div class="stat-card">
            <span class="stat-icon">⭐</span>
            <div>
                <span class="stat-number"><%= String.format("%.1f", avgRating) %></span>
                <span class="stat-label">Avg. Rating</span>
            </div>
        </div>
        <div class="stat-card">
            <span class="stat-icon">📊</span>
            <div>
                <span class="stat-number"><%= totalRatings %></span>
                <span class="stat-label">Total Reviews</span>
            </div>
        </div>
        <div class="stat-card">
            <span class="stat-icon">🏷️</span>
            <div>
                <span class="stat-number"><%= hotelCount %> / <%= guestHouseCount %></span>
                <span class="stat-label">Hotels / Guest Houses</span>
            </div>
        </div>
    </div>

    <div class="table-container">
        <div class="table-header">
    		<h2>All Properties</h2>
    			<div style="display:flex; align-items:center; gap:12px;">
        			<select id="adminTypeFilter" class="type-filter-select">
            			<option value="">All Types</option>
            			<option value="Hotel">Hotel</option>
           				<option value="Guest House">Guest House</option>
        		</select>
        <span class="table-count" id="tableCount"><%= (hotels != null) ? hotels.size() : 0 %> items</span>
    </div>
</div>

        <div class="table-wrap">
            <table class="dashboard-table">
                <thead>
                    <tr>
                        <th>Image</th>
                        <th>Name</th>
                        <th>Type</th>
                        <th>Price Range</th>
                        <th>Rating</th>
                        <th class="actions-col">Actions</th>
                    </tr>
                </thead>
                <tbody id="hotelTableBody">
                    <% if (hotels == null || hotels.isEmpty()) { %>
                        <tr>
                            <td colspan="6" class="empty-row">
                                <span class="empty-icon">🏨</span>
                                <p>No properties found.</p>
                                <a class="empty-link" href="${pageContext.request.contextPath}/adminAddHotel.jsp">Add your first property →</a>
                            </td>
                        </tr>
                    <% } else {
                        for (HotelDTO hotel : hotels) {
                            String firstImagePath = (hotel.getImagePaths() != null && !hotel.getImagePaths().isEmpty())
                                    ? hotel.getImagePaths().get(0) : null;
                            String imageUrl = HtmlUtils.escape(ImageUtils.resolve(ctx, firstImagePath));
                    %>
                        <tr data-type="<%= HtmlUtils.escape(hotel.getType()) %>">
                            <td class="image-cell">
                                <img class="row-thumb" src="<%= imageUrl %>" alt="<%= HtmlUtils.escape(hotel.getName()) %>">
                            </td>
                            <td class="name-cell" data-label="Name">
                                <strong><%= HtmlUtils.escape(hotel.getName()) %></strong>
                            </td>
                            <td data-label="Type">
                                <span class="type-badge <%= "Hotel".equals(hotel.getType()) ? "hotel" : "guesthouse" %>">
                                    <%= hotel.getType() %>
                                </span>
                            </td>
                            <td class="price-cell" data-label="Price">
                                <%= hotel.getMinPrice() %> – <%= hotel.getMaxPrice() %> Ks
                            </td>
                            <td class="rating-cell" data-label="Rating">
                                <span class="rating-stars">
                                    <%
                                        double rowAvg = hotel.getAverageRating();
                                        int fullStars = (int) Math.floor(rowAvg);
                                        for (int i = 0; i < fullStars; i++) { out.print("★"); }
                                        for (int i = fullStars; i < 5; i++) { out.print("☆"); }
                                    %>
                                </span>
                                <span class="rating-number"><%= String.format("%.1f", rowAvg) %></span>
                                <span class="rating-count">(<%= hotel.getTotalRatings() %>)</span>
                            </td>
                            <td class="actions-cell" data-label="Actions">
                                <a class="btn-edit" href="${pageContext.request.contextPath}/AdminServlet?action=edit&amp;hotelId=<%= hotel.getHotelId() %>">
                                    Edit
                                </a>
                                <form class="delete-form" action="${pageContext.request.contextPath}/AdminServlet" method="post">
                                    <input type="hidden" name="action" value="delete">
                                    <input type="hidden" name="hotelId" value="<%= hotel.getHotelId() %>">
                                    <button type="submit" class="btn-delete">Delete</button>
                                </form>
                            </td>
                        </tr>
                    <%  }
                    %>
                        <tr id="adminEmptyFilterRow" style="display:none;">
                            <td colspan="6" class="empty-row">
                                <span class="empty-icon">🏨</span>
                                <p>ဒီ Type နဲ့ ကိုက်ညီတဲ့ Property မရှိပါ။</p>
                            </td>
                        </tr>
                    <% } %>
                </tbody>
            </table>
        </div>
    </div>

</main>

<script src="${pageContext.request.contextPath}/js/script.js"></script>
</body>
</html>