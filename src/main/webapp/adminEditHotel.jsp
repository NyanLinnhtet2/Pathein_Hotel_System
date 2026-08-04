<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="common.HotelDTO" %>
<%@ page import="common.RoomTypeDTO" %>
<%@ page import="common.UserDTO" %>
<%@ page import="common.HtmlUtils" %>
<%@ page import="java.util.List" %>
<%
    Object loggedInObj = session.getAttribute("loggedInUser");
    if (!(loggedInObj instanceof UserDTO) || !((UserDTO) loggedInObj).isAdmin()) {
        response.sendRedirect(request.getContextPath() + "/AuthServlet");
        return;
    }

    HotelDTO hotel = (HotelDTO) request.getAttribute("hotel");
    if (hotel == null) {
        response.sendRedirect(request.getContextPath() + "/AdminServlet?action=dashboard");
        return;
    }

    String checkInValue = (hotel.getCheckInTime() != null)
            ? hotel.getCheckInTime().toString().substring(0, 5)
            : "";
    String checkOutValue = (hotel.getCheckOutTime() != null)
            ? hotel.getCheckOutTime().toString().substring(0, 5)
            : "";

    List<String> images = hotel.getImagePaths();

    String imagePathsValue = "";
    if (images != null && !images.isEmpty()) {
        imagePathsValue = String.join(",", images);
    }

    List<RoomTypeDTO> roomTypes = hotel.getRoomTypes();

    String googleMapsUrlValue = (hotel.getGoogleMapsUrl() != null)
            ? HtmlUtils.escape(hotel.getGoogleMapsUrl()) : "";
%>
<!DOCTYPE html>
<html lang="my">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Edit Property - Pathein Hotel</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600;700;800;900&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body class="admin-form-page">

<!-- ===== HEADER ===== -->
<header class="header">
    <div class="container">
        <a href="${pageContext.request.contextPath}/index.jsp" class="logo">
            <span class="logo-icon">✦</span>
            Pathein<span>Hotel</span>
        </a>
        <nav class="nav">
            <a href="${pageContext.request.contextPath}/AdminServlet?action=dashboard" class="nav-link">Dashboard</a>
            <a href="${pageContext.request.contextPath}/AuthServlet?action=logout" class="nav-link nav-login">Logout</a>
        </nav>
    </div>
</header>

<!-- ===== MAIN CONTENT ===== -->
<main class="form-main">

    <h2>Edit: <%= HtmlUtils.escape(hotel.getName()) %></h2>

    <form class="hotel-form" action="${pageContext.request.contextPath}/AdminServlet" method="post" enctype="multipart/form-data">
        <input type="hidden" name="action" value="update">
        <input type="hidden" name="hotelId" value="<%= hotel.getHotelId() %>">

        <!-- ===== Basic Information ===== -->
        <div class="form-panel">
            <h3>📋 Basic Information</h3>

            <div class="form-row">
                <div class="form-field">
                    <label for="name">Property Name *</label>
                    <input type="text" id="name" name="name" value="<%= HtmlUtils.escape(hotel.getName()) %>" required>
                </div>
                <div class="form-field">
                    <label for="type">Property Type *</label>
                    <select id="type" name="type" required>
                        <option value="Hotel" <%= "Hotel".equals(hotel.getType()) ? "selected" : "" %>>🏨 Hotel</option>
                        <option value="Guest House" <%= "Guest House".equals(hotel.getType()) ? "selected" : "" %>>🏠 Guest House</option>
                    </select>
                </div>
            </div>

            <div class="form-row">
                <div class="form-field">
                    <label for="phone">Phone Number *</label>
                    <input type="text" id="phone" name="phone" value="<%= HtmlUtils.escape(hotel.getPhone()) %>" required>
                </div>
                <div class="form-field">
                    <label for="email">Email</label>
                    <input type="email" id="email" name="email" value="<%= hotel.getEmail() != null ? HtmlUtils.escape(hotel.getEmail()) : "" %>">
                </div>
            </div>

            <div class="form-field">
                <label for="address">Address *</label>
                <textarea id="address" name="address" rows="2" required><%= HtmlUtils.escape(hotel.getAddress()) %></textarea>
            </div>
        </div>

        <!-- ===== Check-in / Check-out ===== -->
        <div class="form-panel">
            <h3>🕐 Check-in / Check-out</h3>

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
        </div>

        <!-- ===== Location ===== -->
        <div class="form-panel">
            <h3>📍 Location (Google Maps)</h3>
            <div class="form-field">
                <label for="googleMapsUrl">Google Maps Link *</label>
                <input type="url" id="googleMapsUrl" name="googleMapsUrl" value="<%= googleMapsUrlValue %>"
                       placeholder="https://maps.app.goo.gl/xxxxx"
                       pattern="https://(www\.)?(google\.[a-z.]+/maps|maps\.app\.goo\.gl|goo\.gl/maps).*"
                       required>
                <p class="form-hint">
                    Find the property on Google Maps → Tap <strong>"Share"</strong> → <strong>"Copy link"</strong> → Paste here.
                </p>
            </div>
        </div>

        <!-- ===== Room Types ===== -->
        <div class="form-panel">
            <h3>🛏️ Room Types *</h3>
            <p class="form-hint">
                At least one room type is required — otherwise the property won't appear in price filters.
            </p>

            <div id="roomTypesContainer">
                <%
                    if (roomTypes != null && !roomTypes.isEmpty()) {
                        for (RoomTypeDTO rt : roomTypes) {
                            boolean isShort = rt.isShortTime();
                            String featuresVal = (rt.getFeatures() != null) ? HtmlUtils.escape(rt.getFeatures()) : "";
                %>
                    <div class="room-type-row">
                        <div class="form-field">
                            <label>Room Name *</label>
                            <input type="text" name="roomTypeName[]" value="<%= HtmlUtils.escape(rt.getName()) %>" required>
                        </div>
                        <div class="form-field">
                            <label>Capacity</label>
                            <select name="roomCapacity[]">
                                <option value="1" <%= rt.getCapacity() == 1 ? "selected" : "" %>>1 guest</option>
                                <option value="2" <%= rt.getCapacity() == 2 ? "selected" : "" %>>2 guests</option>
                                <option value="3" <%= rt.getCapacity() == 3 ? "selected" : "" %>>3 guests</option>
                                <option value="4" <%= rt.getCapacity() >= 4 ? "selected" : "" %>>4+ guests</option>
                            </select>
                        </div>
                        <div class="form-field">
                            <label>Duration Type</label>
                            <select name="roomDurationType[]">
                                <option value="Overnight" <%= !isShort ? "selected" : "" %>>🌙 Overnight</option>
                                <option value="Short-time" <%= isShort ? "selected" : "" %>>⏱ Short-time</option>
                            </select>
                        </div>
                        <div class="form-field">
                            <label>Price (Ks) *</label>
                            <input type="number" step="0.01" min="0" name="roomPrice[]" value="<%= rt.getPricePerNight() %>" required>
                        </div>
                        <div class="form-field room-type-note-field">
                            <label>Features (Optional)</label>
                            <input type="text" name="roomFeatures[]" value="<%= featuresVal %>" placeholder="e.g. Extra bed available">
                        </div>
                        <div class="room-field-remove">
                            <button type="button" class="btn-remove-room" onclick="removeRoomTypeRow(this)">✕ Remove</button>
                        </div>
                    </div>
                <%
                        }
                    } else {
                %>
                    <div class="room-type-row">
                        <div class="form-field">
                            <label>Room Name *</label>
                            <input type="text" name="roomTypeName[]" placeholder="e.g. Single Room" required>
                        </div>
                        <div class="form-field">
                            <label>Capacity</label>
                            <select name="roomCapacity[]">
                                <option value="1">1 guest</option>
                                <option value="2" selected>2 guests</option>
                                <option value="3">3 guests</option>
                                <option value="4">4+ guests</option>
                            </select>
                        </div>
                        <div class="form-field">
                            <label>Duration Type</label>
                            <select name="roomDurationType[]">
                                <option value="Overnight" selected>🌙 Overnight</option>
                                <option value="Short-time">⏱ Short-time</option>
                            </select>
                        </div>
                        <div class="form-field">
                            <label>Price (Ks) *</label>
                            <input type="number" step="0.01" min="0" name="roomPrice[]" placeholder="e.g. 30000" required>
                        </div>
                        <div class="form-field room-type-note-field">
                            <label>Features (Optional)</label>
                            <input type="text" name="roomFeatures[]" placeholder="e.g. Extra bed available">
                        </div>
                        <button type="button" class="btn-remove-room" onclick="removeRoomTypeRow(this)">✕ Remove</button>
                    </div>
                <%
                    }
                %>
            </div>

            <button type="button" class="btn-add-room" onclick="addRoomTypeRow()">
                + Add Room Type
            </button>
        </div>

        <!-- ===== Amenities ===== -->
        <div class="form-panel">
            <h3>✨ Amenities</h3>
            <div class="amenity-checkbox-group">
                <label class="checkbox-label">
                    <input type="checkbox" name="hasWifi" <%= hotel.isHasWifi() ? "checked" : "" %>> 📶 WiFi
                </label>
                <label class="checkbox-label">
                    <input type="checkbox" name="hasParking" <%= hotel.isHasParking() ? "checked" : "" %>> 🅿️ Parking
                </label>
                <label class="checkbox-label hotel-only-amenity">
                    <input type="checkbox" name="hasPool" <%= hotel.isHasPool() ? "checked" : "" %>> 🏊 Swimming Pool
                </label>
                <label class="checkbox-label hotel-only-amenity">
                    <input type="checkbox" name="hasGym" <%= hotel.isHasGym() ? "checked" : "" %>> 🏋️ Gym
                </label>
                <label class="checkbox-label">
                    <input type="checkbox" name="hasBreakfast" <%= hotel.isHasBreakfast() ? "checked" : "" %>> 🍳 Breakfast
                </label>
            </div>
        </div>

        <!-- ===== Gallery ===== -->
        <div class="form-panel">
            <h3>🖼️ Gallery</h3>

            <% if (images != null && !images.isEmpty()) { %>
                <div class="form-field">
                    <label>Current Images</label>
                    <div class="current-gallery-preview">
                        <% for (String path : images) { %>
                            <img src="<%= request.getContextPath() %>/<%= HtmlUtils.escape(path) %>" alt="Current image">
                        <% } %>
                    </div>
                </div>
            <% } %>

            <div class="form-field">
                <label for="imageFiles">Upload New Images (Select multiple)</label>
                <input type="file" id="imageFiles" name="imageFiles" accept="image/*" multiple>
                <p class="form-hint">New images will be added to the existing gallery.</p>
            </div>

            <div class="form-field">
                <label for="imageUrls">Image URL/Path List (comma separated)</label>
                <textarea id="imageUrls" name="imageUrls" rows="2"><%= imagePathsValue %></textarea>
                <p class="form-hint">Remove any URL from the list to delete that image.</p>
            </div>
        </div>

        <!-- ===== Submit ===== -->
        <button type="submit" class="btn-submit">💾 Save Changes</button>
    </form>

</main>


<script src="${pageContext.request.contextPath}/js/script.js"></script>
</body>
</html>