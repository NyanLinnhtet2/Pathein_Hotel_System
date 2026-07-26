<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="common.UserDTO" %>
<%
    // Session စစ်ဆေးခြင်း (Unauthorized Access Protection)
    Object loggedInObj = session.getAttribute("loggedInUser");
    if (!(loggedInObj instanceof UserDTO) || !((UserDTO) loggedInObj).isAdmin()) {
        response.sendRedirect(request.getContextPath() + "/AuthServlet");
        return;
    }
%>
<!DOCTYPE html>
<html lang="my">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Add New Property - Pathein Hotel</title>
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

    
    <h2 id="pageHeading" class="form-heading" 
        data-label-hotel="Add New Hotel" 
        data-label-guesthouse="Add New Guest House">
        Add New Property
    </h2>

    <form class="hotel-form" action="${pageContext.request.contextPath}/AdminServlet" method="post" enctype="multipart/form-data">
        <input type="hidden" name="action" value="add">

        <!-- ===== Basic Information ===== -->
        <div class="form-panel">
            <h3>Basic Information</h3>

            <div class="form-row">
                <div class="form-field">
                    <label for="name">Property Name *</label>
                    <input type="text" id="name" name="name" placeholder="e.g. Naung Yoe Hotel" required>
                </div>
                <div class="form-field">
                    <label for="type">Property Type *</label>
                    <select id="type" name="type" required>
                        <option value="">Select Type</option>
                        <option value="Hotel">Hotel</option>
                        <option value="Guest House">Guest House</option>
                    </select>
                </div>
            </div>

            <div class="form-row">
                <div class="form-field">
                    <label for="phone">Phone Number *</label>
                    <input type="text" id="phone" name="phone" placeholder="e.g. +95 942 251 79" required>
                </div>
                <div class="form-field">
                    <label for="email">Email</label>
                    <input type="email" id="email" name="email" placeholder="info@example.com">
                </div>
            </div>

            <div class="form-field">
                <label for="address">Address *</label>
                <textarea id="address" name="address" rows="2" placeholder="Street, Ward, Pathein" required></textarea>
            </div>
        </div>

        <!-- ===== Check-in / Check-out ===== -->
        <div class="form-panel">
            <h3>Check-in / Check-out</h3>

            <div class="form-row">
                <div class="form-field">
                    <label for="checkInTime">Check-in Time *</label>
                    <input type="time" id="checkInTime" name="checkInTime" required>
                </div>
                <div class="form-field">
                    <label for="checkOutTime">Check-out Time *</label>
                    <input type="time" id="checkOutTime" name="checkOutTime" required>
                </div>
            </div>
        </div>

        <!-- ===== Google Maps ===== -->
        <div class="form-panel">
            <h3>📍 Location (Google Maps)</h3>
            <div class="form-field">
                <label for="googleMapsUrl">Google Maps Link *</label>
                <input type="url" id="googleMapsUrl" name="googleMapsUrl"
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
                <div class="room-type-row">
                    <div class="form-field room-field-name">
                        <label>Room Name *</label>
                        <input type="text" name="roomTypeName[]" placeholder="e.g. Single Room" required>
                    </div>
                    <div class="form-field room-field-capacity">
                        <label>Capacity</label>
                        <select name="roomCapacity[]">
                            <option value="1">1 guest</option>
                            <option value="2" selected>2 guests</option>
                            <option value="3">3 guests</option>
                            <option value="4">4+ guests</option>
                        </select>
                    </div>
                    <div class="form-field room-field-duration">
                        <label>Duration Type</label>
                        <select name="roomDurationType[]">
                            <option value="Overnight" selected>🌙 Overnight</option>
                            <option value="Short-time">⏱ Short-time</option>
                        </select>
                    </div>
                    <div class="form-field room-field-price">
                        <label>Price (Ks) *</label>
                        <input type="number" step="0.01" min="0" name="roomPrice[]" placeholder="e.g. 30000" required>
                    </div>
                    <div class="form-field room-field-features">
                        <label>Features (Optional)</label>
                        <input type="text" name="roomFeatures[]" placeholder="e.g. Extra bed available">
                    </div>
                    <div class="room-field-remove">
                        <button type="button" class="btn-remove-room" onclick="removeRoomTypeRow(this)">✕ Remove</button>
                    </div>
                </div>
            </div>

            <button type="button" class="btn-add-room" onclick="addRoomTypeRow()">
                + Add Room Type
            </button>
        </div>

        <!-- ===== Amenities ===== -->
        <div class="form-panel">
            <h3>Amenities</h3>
            <div class="amenity-checkbox-group">
                <label class="checkbox-label">
                    <input type="checkbox" name="hasWifi"> 📶 WiFi
                </label>
                <label class="checkbox-label">
                    <input type="checkbox" name="hasParking"> 🅿️ Parking
                </label>
                <label class="checkbox-label hotel-only-amenity">
                    <input type="checkbox" name="hasPool"> 🏊 Swimming Pool
                </label>
                <label class="checkbox-label hotel-only-amenity">
                    <input type="checkbox" name="hasGym"> 🏋️ Gym
                </label>
                <label class="checkbox-label">
                    <input type="checkbox" name="hasBreakfast"> 🍳 Breakfast
                </label>
            </div>
        </div>

        <!-- ===== Gallery ===== -->
        <div class="form-panel">
            <h3>🖼️ Gallery</h3>
            <div class="form-field">
                <label for="imageFiles">Upload Images (Select multiple)</label>
                <input type="file" id="imageFiles" name="imageFiles" accept="image/*" multiple>
                <p class="form-hint">Hold Ctrl (or Cmd) to select multiple files.</p>
            </div>
            <div class="form-field">
                <label for="imageUrls">External Image URLs (comma separated)</label>
                <textarea id="imageUrls" name="imageUrls" rows="2" 
                          placeholder="https://example.com/photo1.jpg, https://example.com/photo2.jpg"></textarea>
                <p class="form-hint">Paste image URLs from the web, separated by commas.</p>
            </div>
        </div>

        <!-- ===== Submit ===== -->
        <button type="submit" class="btn-submit" id="hotelSubmitBtn"
                data-label-hotel="Add Hotel"
                data-label-guesthouse="Add Guest House">
            Add Property
        </button>
    </form>

</main>


<script src="${pageContext.request.contextPath}/js/script.js"></script>
</body>
</html>