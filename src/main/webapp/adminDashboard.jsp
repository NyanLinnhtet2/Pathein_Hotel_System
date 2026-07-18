<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="common.HotelDTO" %>
<%
    // Session စစ်ဆေးခြင်း: Login ဝင်မထားသူ ဒီ Page ကို URL တိုက်ရိုက်ရိုက်ပြီး
    // မဝင်နိုင်စေရန် ကာကွယ်ပေးမယ် (Unauthorized Access Protection)
    if (session.getAttribute("adminUsername") == null) {
        response.sendRedirect(request.getContextPath() + "/adminLogin.jsp");
        return;
    }

    // AdminServlet ရဲ့ handleDashboard() method က ဒီ Attribute ၂ ခုကို ပို့ပေးမှာ ဖြစ်ပါတယ်
    List<HotelDTO> hotels = (List<HotelDTO>) request.getAttribute("hotels");
    String message = (String) request.getAttribute("message");
%>
<!DOCTYPE html>
<html lang="my">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Admin Dashboard - Pathein Hotel &amp; Guest House</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@300;400;500;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body class="admin-dashboard-page">

<header class="site-header">
    <div class="container">
        <h1>Pathein <span>Hotel &amp; Guest House</span></h1>
        <nav>
            <a href="${pageContext.request.contextPath}/index.jsp">View Site</a>
            <a href="${pageContext.request.contextPath}/AdminServlet?action=logout">Logout</a>
        </nav>
    </div>
</header>

<main class="dashboard-main">

    <div class="dashboard-toolbar">
        <h2>Hotel &amp; Guest House Management</h2>
        <a class="btn-primary" href="${pageContext.request.contextPath}/adminAddHotel.jsp">+ Add New Hotel</a>
    </div>

    <% if (message != null) { %>
        <p class="flash-message"><%= message %></p>
    <% } %>

    <div class="dashboard-table-wrap">
        <table class="dashboard-table">
            <thead>
                <tr>
                    <th>Image</th>
                    <th>Name</th>
                    <th>Type</th>
                    <th>Price (Ks)</th>
                    <th>Rating</th>
                    <th>Actions</th>
                </tr>
            </thead>
            <tbody>
                <% if (hotels == null || hotels.isEmpty()) { %>
                    <tr><td colspan="6" class="empty-row">Hotel/Guest House မရှိသေးပါ။ "Add New Hotel" ကို နှိပ်ပြီး ထည့်ပါ။</td></tr>
                <% } else {
                    for (HotelDTO hotel : hotels) {
                %>
                    <tr>
                        <td>
                            <% if (hotel.getImagePaths() != null && !hotel.getImagePaths().isEmpty()) { %>
                                <img class="row-thumb" src="${pageContext.request.contextPath}/<%= hotel.getImagePaths().get(0) %>" alt="<%= hotel.getName() %>">
                            <% } else { %>
                                <img class="row-thumb" src="${pageContext.request.contextPath}/images/no-image.png" alt="No Image">
                            <% } %>
                        </td>
                        <td><%= hotel.getName() %></td>
                        <td><span class="type-badge"><%= hotel.getType() %></span></td>
                        <td><%= hotel.getMinPrice() %> - <%= hotel.getMaxPrice() %></td>
                        <td>⭐ <%= String.format("%.1f", hotel.getAverageRating()) %> (<%= hotel.getTotalRatings() %>)</td>
                        <td class="action-cell">
                            <a class="btn-edit" href="${pageContext.request.contextPath}/AdminServlet?action=edit&amp;hotelId=<%= hotel.getHotelId() %>">Edit</a>

                            <form class="delete-form" action="${pageContext.request.contextPath}/AdminServlet" method="post">
                                <input type="hidden" name="action" value="delete">
                                <input type="hidden" name="hotelId" value="<%= hotel.getHotelId() %>">
                                <button type="submit" class="btn-delete">Delete</button>
                            </form>
                        </td>
                    </tr>
                <%  }
                } %>
            </tbody>
        </table>
    </div>

</main>

<footer>
    <p>&copy; 2026 Pathein Hotel &amp; Guest House Information System</p>
</footer>

<script src="${pageContext.request.contextPath}/js/script.js"></script>
</body>
</html>