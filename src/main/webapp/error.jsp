<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="false" %>
<%
    // AdminServlet/UserServlet က RemoteException (RMI/Database ချို့ယွင်းချက်) ဖမ်းမိတဲ့အခါ
    // setAttribute("errorMessage", ...) လုပ်ပြီး forward() ဖြင့် ဒီ Page ဆီ ပို့ပေးမှာ ဖြစ်ပါတယ်
    String errorMessage = (String) request.getAttribute("errorMessage");
    if (errorMessage == null) {
        errorMessage = "မမျှော်လင့်ထားသော အမှားတစ်ခု ဖြစ်ပွားခဲ့ပါသည်။";
    }
%>
<!DOCTYPE html>
<html lang="my">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Error - Pathein Hotel</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600;700;800;900&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body class="error-page">

<!-- ===== HEADER (Modern) ===== -->
<header class="header">
    <div class="container">
        <a href="${pageContext.request.contextPath}/index.jsp" class="logo">
            <span class="logo-icon">✦</span>
            Pathein<span>Hotel</span>
        </a>
        <nav class="nav">
            <a href="${pageContext.request.contextPath}/index.jsp" class="nav-link">Home</a>
        </nav>
    </div>
</header>

<!-- ===== MAIN CONTENT ===== -->
<main class="error-wrap">
    <div class="error-card">
        <div class="error-icon">⚠️</div>
        <h2>Something Went Wrong</h2>
        <p class="error-detail"><%= errorMessage %></p>
        <p class="error-hint">
            Please check that the RMI Server and MySQL Database are running, then try again.
        </p>
        <a class="btn-home" href="${pageContext.request.contextPath}/index.jsp">
            ← Back to Home
        </a>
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