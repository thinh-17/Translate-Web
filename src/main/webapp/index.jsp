<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.ArrayList" %>
<%@ page import="java.text.SimpleDateFormat" %>
<%@ page import="Model.Language" %>

<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta name="description" content="Web Translate - Công cụ dịch thuật chuyên nghiệp với giao diện hiện đại">
    <title>Web Translate - Dịch Văn Bản Chuyên Nghiệp</title>
    <link rel="stylesheet" href="main.css">
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
</head>
<body>
    <div class="container" style="position: relative;">
        <%
            String username = (String) session.getAttribute("user");
            String srcLang = (String) request.getAttribute("sourceLang");
            String trgLang = (String) request.getAttribute("targetLang");
            if (srcLang == null) srcLang = "en";
            if (trgLang == null) trgLang = "vi";

            List<Language> languages = (List<Language>) request.getAttribute("supportedLanguages");
            if (languages == null) {
                languages = new ArrayList<>();
            }

            String langError = (String) request.getAttribute("langError");
        %>

        <!-- User Info Section -->
        <% if (username != null && !username.isEmpty()) { %>
            <div class="user-info">
                <span class="username-badge"><%= username %></span>
            </div>
        <% } else { %>
            <a href="login.jsp" class="login-btn" style="position: absolute; top: 30px; right: 30px; z-index: 100;">
                Đăng nhập
            </a>
        <% } %>

        <!-- Header -->
        <div class="header">
            <h1>✨ Web Translate</h1>
            <p>Created By Trần Minh Khánh - 23133035 && Nguyễn Đức Thịnh - 23133073</p>
        </div>

        <!-- Error Message -->
        <% if (langError != null) { %>
            <div class="error-message"><%= langError %></div>
        <% } %>

        <!-- Translation Form -->
        <form action="translate" method="post" class="translate-card">
            <!-- Language Selector -->
            <div class="language-selector">
                <div class="lang-dropdown">
                    <select name="sourceLang" id="sourceLang" aria-label="Ngôn ngữ nguồn">
                        <option value="auto" <%= "auto".equals(srcLang) ? "selected" : "" %>>Tự động phát hiện</option>
                        <% for (Language lang : languages) { %>
                            <option value="<%= lang.getCode() %>" <%= lang.getCode().equals(srcLang) ? "selected" : "" %>>
                                <%= lang.getName() %>
                            </option>
                        <% } %>
                    </select>
                </div>

                <button type="button" class="swap-btn" onclick="swapLanguages()" aria-label="Hoán đổi ngôn ngữ">
                    <svg viewBox="0 0 24 24">
                        <path d="M7 16V4M7 4L3 8M7 4L11 8M17 8V20M17 20L21 16M17 20L13 16"/>
                    </svg>
                </button>

                <div class="lang-dropdown">
                    <select name="targetLang" id="targetLang" aria-label="Ngôn ngữ đích">
                        <option value="vi" <%= "vi".equals(srcLang) ? "selected" : "" %>>Việt</option>
                        <% for (Language lang : languages) { %>
                            <option value="<%= lang.getCode() %>" <%= lang.getCode().equals(trgLang) ? "selected" : "" %>>
                                <%= lang.getName() %>
                            </option>
                        <% } %>
                    </select>
                </div>
            </div>

            <!-- Text Areas -->
            <div class="text-areas">
                <div class="text-area-wrapper">
                    <textarea
                        name="sourceText"
                        id="sourceText"
                        placeholder="Nhập văn bản cần dịch... (Tối đa 5000 ký tự)"
                        oninput="updateCharCount()"
                        maxlength="5000"
                        aria-label="Văn bản nguồn"
                    ><%= request.getAttribute("sourceText") != null ? request.getAttribute("sourceText") : "" %></textarea>
                    <div class="char-count">
                        <span id="charCount">0</span> / 5000
                    </div>
                    <div class="action-buttons">
                        <button type="button" class="icon-btn" onclick="clearText()" title="Xóa văn bản">
                            <svg viewBox="0 0 24 24">
                                <path d="M18 6L6 18M6 6L18 18"/>
                            </svg>
                        </button>
                        <button type="button" class="icon-btn" onclick="speakText('sourceText', document.getElementById('sourceLang').value)" title="Đọc văn bản">
                            <svg viewBox="0 0 24 24">
                                <path d="M11 5L6 9H2V15H6L11 19V5Z"/>
                                <path d="M15.54 8.46C16.4774 9.39764 17.0039 10.6692 17.0039 11.995C17.0039 13.3208 16.4774 14.5924 15.54 15.53"/>
                            </svg>
                        </button>
                    </div>
                </div>

                <div class="text-area-wrapper">
                    <textarea
                        id="translatedText"
                        placeholder="Bản dịch sẽ xuất hiện ở đây..."
                        readonly
                        aria-label="Văn bản đã dịch"
                    ><%= request.getAttribute("translatedText") != null ? request.getAttribute("translatedText") : "" %></textarea>
                    <div class="action-buttons">
                        <button type="button" class="icon-btn" onclick="copyText()" title="Sao chép bản dịch">
                            <svg viewBox="0 0 24 24">
                                <rect x="9" y="9" width="13" height="13" rx="2" ry="2"/>
                                <path d="M5 15H4C3.46957 15 2.96086 14.7893 2.58579 14.4142C2.21071 14.0391 2 13.5304 2 13V4C2 3.46957 2.21071 2.96086 2.58579 2.58579C2.96086 2.21071 3.46957 2 4 2H13C13.5304 2 14.0391 2.21071 14.4142 2.58579C14.7893 2.96086 15 3.46957 15 4V5"/>
                            </svg>
                        </button>
                        <button type="button" class="icon-btn" onclick="speakText('translatedText', document.getElementById('targetLang').value)" title="Đọc bản dịch">
                            <svg viewBox="0 0 24 24">
                                <path d="M11 5L6 9H2V15H6L11 19V5Z"/>
                                <path d="M15.54 8.46C16.4774 9.39764 17.0039 10.6692 17.0039 11.995C17.0039 13.3208 16.4774 14.5924 15.54 15.53"/>
                            </svg>
                        </button>
                    </div>
                </div>
            </div>

            <!-- Translate Button -->
            <div class="translate-btn-wrapper">
                <button type="submit" class="translate-btn" id="translateBtn">Dịch ngay</button>
            </div>
        </form>
    </div>

    <script src="translate.js"></script>
</body>
</html>