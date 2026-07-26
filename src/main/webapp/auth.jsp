<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="common.HtmlUtils" %>
<%
    String loginError = (String) request.getAttribute("loginError");
    String signupError = (String) request.getAttribute("signupError");
    String activeTab = (String) request.getAttribute("activeTab");
    if (activeTab == null) {
        activeTab = (signupError != null) ? "signup" : "login";
    }
    String returnUrlAttr = (String) request.getAttribute("returnUrl");
    String returnUrl = (returnUrlAttr != null) ? returnUrlAttr : request.getParameter("returnUrl");
    String safeReturnUrl = HtmlUtils.escape(returnUrl);
%>
<!DOCTYPE html>
<html lang="my">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Sign In — Pathein Hotel</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600;700;800;900&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body class="auth-lucy">

<header class="auth-header-bar">
    <div class="container">
        <a href="${pageContext.request.contextPath}/index.jsp" class="logo">
            <span class="logo-icon">✦</span>
            Pathein<span>Hotel</span>
        </a>
        <nav>
            <a href="${pageContext.request.contextPath}/index.jsp">Home</a>
        </nav>
    </div>
</header>

<main class="auth-main">
    <div class="auth-container">

        <!-- ===== Login Panel ===== -->
        <div class="auth-card" id="loginPanel">
            <div class="auth-brand">
                <span class="brand-icon">🏨</span>
                <h2>Welcome Back</h2>
                <p class="auth-subtitle">Sign in to continue exploring Pathein.</p>
            </div>

            <% if (loginError != null) { %>
                <p class="error-text"><%= loginError %></p>
            <% } %>

            <form action="${pageContext.request.contextPath}/AuthServlet" method="post">
                <input type="hidden" name="action" value="login">
                <input type="hidden" name="returnUrl" value="<%= safeReturnUrl %>">

                <div class="form-group">
                    <label>Username or Email</label>
                    <div class="input-wrap">
                        <span class="input-icon">👤</span>
                        <input type="text" name="username" placeholder="Enter your username" required autofocus>
                    </div>
                </div>

                <div class="form-group">
                    <label>Password</label>
                    <div class="input-wrap">
                        <span class="input-icon">🔒</span>
                        <input type="password" id="loginPassword" name="password" placeholder="Enter your password" required>
                        <button type="button" class="toggle-eye" data-target="loginPassword" aria-label="Show password">
                            <svg class="eye-open" viewBox="0 0 24 24" width="18" height="18"><path fill="currentColor" d="M12 5c-5.5 0-9.5 4.5-10 7 0.5 2.5 4.5 7 10 7s9.5-4.5 10-7c-0.5-2.5-4.5-7-10-7zm0 11.5A4.5 4.5 0 1 1 12 7.5a4.5 4.5 0 0 1 0 9zm0-7A2.5 2.5 0 1 0 12 14a2.5 2.5 0 0 0 0-5z"/></svg>
                            <svg class="eye-closed" viewBox="0 0 24 24" width="18" height="18" style="display:none"><path fill="currentColor" d="M2 4.3 3.3 3l18 18-1.3 1.3-3.1-3.1c-1.5.6-3.1 1-4.9 1-5.5 0-9.5-4.5-10-7 .3-1.4 1.6-3.5 3.7-5.2L2 4.3zM12 7.5c.6 0 1.2.1 1.7.3l-1.6 1.6a2.5 2.5 0 0 0-2.6 2.6L7.9 13.6A4.5 4.5 0 0 1 12 7.5zm0 9c-.6 0-1.2-.1-1.7-.3l1.6-1.6a2.5 2.5 0 0 0 2.6-2.6l1.6-1.6c.3.5.5 1.1.5 1.7a4.5 4.5 0 0 1-4.6 4.4zm9.7-4.8c-.4 1-1.4 2.5-2.9 3.8l-1.2-1.2c1.1-1 1.9-2 2.2-2.8-.7-1.7-3.3-4.8-7.3-5.2l-1.4-1.4C15.9 4.5 20 8.7 21.7 11.7z"/></svg>
                        </button>
                    </div>
                </div>
                <button type="submit" class="btn-primary">Sign In</button>
            </form>

            <p class="auth-switch">
                Don't have an account? <a href="#" class="switch-link" data-tab="signup">Sign Up</a>
            </p>
        </div>

        <!-- ===== Sign Up Panel (Hidden by default) ===== -->
        <div class="auth-card" id="signupPanel" style="display: none;">
            <div class="auth-brand">
                <span class="brand-icon">✨</span>
                <h2>Create Account</h2>
                <p class="auth-subtitle">Join the Pathein Hotel community.</p>
            </div>

            <% if (signupError != null) { %>
                <p class="error-text"><%= signupError %></p>
            <% } %>

            <form action="${pageContext.request.contextPath}/AuthServlet" method="post">
                <input type="hidden" name="action" value="signup">
                <input type="hidden" name="returnUrl" value="<%= safeReturnUrl %>">

                <div class="form-group">
                    <label>Username</label>
                    <div class="input-wrap">
                        <span class="input-icon">👤</span>
                        <input type="text" name="username" placeholder="Choose a username" required>
                    </div>
                </div>

                <div class="form-group">
                    <label>Email (Optional)</label>
                    <div class="input-wrap">
                        <span class="input-icon">✉️</span>
                        <input type="email" name="email" placeholder="you@example.com">
                    </div>
                </div>

                <div class="form-group">
                    <label>Password</label>
                    <div class="input-wrap">
                        <span class="input-icon">🔒</span>
                        <input type="password" id="signupPassword" name="password" placeholder="Min 6 characters" required minlength="6">
                        <button type="button" class="toggle-eye" data-target="signupPassword" aria-label="Show password">
                            <svg class="eye-open" viewBox="0 0 24 24" width="18" height="18"><path fill="currentColor" d="M12 5c-5.5 0-9.5 4.5-10 7 0.5 2.5 4.5 7 10 7s9.5-4.5 10-7c-0.5-2.5-4.5-7-10-7zm0 11.5A4.5 4.5 0 1 1 12 7.5a4.5 4.5 0 0 1 0 9zm0-7A2.5 2.5 0 1 0 12 14a2.5 2.5 0 0 0 0-5z"/></svg>
                            <svg class="eye-closed" viewBox="0 0 24 24" width="18" height="18" style="display:none"><path fill="currentColor" d="M2 4.3 3.3 3l18 18-1.3 1.3-3.1-3.1c-1.5.6-3.1 1-4.9 1-5.5 0-9.5-4.5-10-7 .3-1.4 1.6-3.5 3.7-5.2L2 4.3zM12 7.5c.6 0 1.2.1 1.7.3l-1.6 1.6a2.5 2.5 0 0 0-2.6 2.6L7.9 13.6A4.5 4.5 0 0 1 12 7.5zm0 9c-.6 0-1.2-.1-1.7-.3l1.6-1.6a2.5 2.5 0 0 0 2.6-2.6l1.6-1.6c.3.5.5 1.1.5 1.7a4.5 4.5 0 0 1-4.6 4.4zm9.7-4.8c-.4 1-1.4 2.5-2.9 3.8l-1.2-1.2c1.1-1 1.9-2 2.2-2.8-.7-1.7-3.3-4.8-7.3-5.2l-1.4-1.4C15.9 4.5 20 8.7 21.7 11.7z"/></svg>
                        </button>
                    </div>
                </div>

                <div class="form-group">
                    <label>Confirm Password</label>
                    <div class="input-wrap">
                        <span class="input-icon">🔒</span>
                        <input type="password" id="signupConfirmPassword" name="confirmPassword" placeholder="Confirm your password" required minlength="6">
                        <button type="button" class="toggle-eye" data-target="signupConfirmPassword" aria-label="Show password">
                            <svg class="eye-open" viewBox="0 0 24 24" width="18" height="18"><path fill="currentColor" d="M12 5c-5.5 0-9.5 4.5-10 7 0.5 2.5 4.5 7 10 7s9.5-4.5 10-7c-0.5-2.5-4.5-7-10-7zm0 11.5A4.5 4.5 0 1 1 12 7.5a4.5 4.5 0 0 1 0 9zm0-7A2.5 2.5 0 1 0 12 14a2.5 2.5 0 0 0 0-5z"/></svg>
                            <svg class="eye-closed" viewBox="0 0 24 24" width="18" height="18" style="display:none"><path fill="currentColor" d="M2 4.3 3.3 3l18 18-1.3 1.3-3.1-3.1c-1.5.6-3.1 1-4.9 1-5.5 0-9.5-4.5-10-7 .3-1.4 1.6-3.5 3.7-5.2L2 4.3zM12 7.5c.6 0 1.2.1 1.7.3l-1.6 1.6a2.5 2.5 0 0 0-2.6 2.6L7.9 13.6A4.5 4.5 0 0 1 12 7.5zm0 9c-.6 0-1.2-.1-1.7-.3l1.6-1.6a2.5 2.5 0 0 0 2.6-2.6l1.6-1.6c.3.5.5 1.1.5 1.7a4.5 4.5 0 0 1-4.6 4.4zm9.7-4.8c-.4 1-1.4 2.5-2.9 3.8l-1.2-1.2c1.1-1 1.9-2 2.2-2.8-.7-1.7-3.3-4.8-7.3-5.2l-1.4-1.4C15.9 4.5 20 8.7 21.7 11.7z"/></svg>
                        </button>
                    </div>
                </div>

                <button type="submit" class="btn-primary btn-gold">Sign Up</button>
            </form>

            <p class="auth-switch">
                Already have an account? <a href="#" class="switch-link" data-tab="login">Sign In</a>
            </p>
        </div>

    </div>
</main>

<footer class="auth-footer">
    <p>&copy; 2026 Pathein Hotel &amp; Guest House Information System</p>
    <p class="footer-tagline">Discover Pathein — Stay with Us</p>
</footer>
<script src="${pageContext.request.contextPath}/js/script.js"></script>

</body>
</html>