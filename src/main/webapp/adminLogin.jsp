<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%
    // AdminServlet ရဲ့ handleLogin() method က Login မအောင်မြင်ရင် ဒီ Attribute ကို
    // setAttribute() လုပ်ပြီး forward() ဖြင့် ဒီ Page ဆီ ပြန်ပို့ပေးမှာ ဖြစ်ပါတယ်
    String loginError = (String) request.getAttribute("loginError");

    // Admin Login ကို AuthServlet (Unified Login Form) ကနေ တစ်ခုတည်း
    // သွားအောင် ပြောင်းလိုက်ပြီမို့ ဒီ URL ကို ဟောင်းကျန်နေခဲ့ရင်တောင်
    // AuthServlet ဆီ ပြန်ညွှန်းပေးလိုက်ပါတယ်
    response.sendRedirect(request.getContextPath() + "/AuthServlet");
%>
<!DOCTYPE html>
<html lang="my">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Admin Login - Pathein Hotel &amp; Guest House</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@300;400;500;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body class="admin-login-page">

<header class="site-header">
    <div class="container">
        <h1>Pathein <span>Hotel &amp; Guest House</span></h1>
        <nav>
            <a href="${pageContext.request.contextPath}/index.jsp">Home</a>
        </nav>
    </div>
</header>

<main class="login-wrap">
    <div class="login-card">
        <h2>Admin Login</h2>
        <p class="login-subtitle">စနစ်ကို စီမံခန့်ခွဲရန် Login ဝင်ပါ</p>

        <% if (loginError != null) { %>
            <p class="error-text"><%= loginError %></p>
        <% } %>

        <form action="${pageContext.request.contextPath}/AdminServlet" method="post">
            <input type="hidden" name="action" value="login">

            <label for="username">Username</label>
            <input type="text" id="username" name="username" required autofocus>

            <label for="password">Password</label>
            <input type="password" id="password" name="password" required>

            <button type="submit">Login</button>
        </form>
    </div>
</main>

<footer>
    <p>&copy; 2026 Pathein Hotel &amp; Guest House Information System</p>
</footer>

<script src="${pageContext.request.contextPath}/js/script.js"></script>
</body>
</html>