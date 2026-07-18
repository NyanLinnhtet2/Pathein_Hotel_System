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
    <title>Error - Pathein Hotel &amp; Guest House</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@300;400;500;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body class="error-page">

<header class="site-header">
    <div class="container">
        <h1>Pathein <span>Hotel &amp; Guest House</span></h1>
        <nav>
            <a href="${pageContext.request.contextPath}/index.jsp">Home</a>
        </nav>
    </div>
</header>

<main class="error-wrap">
    <div class="error-card">
        <div class="error-icon">⚠️</div>
        <h2>စနစ်ခေတ္တချို့ယွင်းနေပါသည်</h2>
        <p class="error-detail"><%= errorMessage %></p>
        <p class="error-hint">RMI Server နှင့် MySQL Database များ Run ထားခြင်း ရှိ/မရှိ စစ်ဆေးပြီး ခဏနေမှ ပြန်ကြိုးစားပါ။</p>
        <a class="btn-home" href="${pageContext.request.contextPath}/index.jsp">Home သို့ ပြန်သွားရန်</a>
    </div>
</main>

<footer>
    <p>&copy; 2026 Pathein Hotel &amp; Guest House Information System</p>
</footer>

<script src="${pageContext.request.contextPath}/js/script.js"></script>
</body>
</html>