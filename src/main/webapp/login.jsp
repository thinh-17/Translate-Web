<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta name="description" content="Đăng nhập Web Translate">
    <title>Đăng nhập - Web Translate</title>
    <link rel="stylesheet" href="main.css">
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
</head>
<body>
    <div class="login-container">
        <div class="login-card">
            <h2>✨ Đăng nhập</h2>
            <p>Đăng nhập với tài khoản Google của bạn</p>

            <% if (request.getAttribute("error") != null) { %>
                <div class="error-message" style="margin-bottom: 30px;">
                    <%= request.getAttribute("error") %>
                </div>
            <% } %>

            <a href="auth/google" class="google-btn">
                <img src="https://developers.google.com/identity/images/btn_google_signin_dark_normal_web.png"
                     alt="Sign in with Google"/>
            </a>

            <div class="back-home">
                <form action="translate" method="get">
                    <button type="submit" class="translate-btn">← Quay lại trang chủ</button>
                </form>
            </div>
        </div>
    </div>
</body>
</html>