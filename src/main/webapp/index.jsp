<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.ArrayList" %>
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
                // ---!!! QUAN TRỌNG !!!---
                // Giả sử bạn lưu tên người dùng trong session với key là "username"
                // Nếu key của bạn là "user" hay "account", hãy sửa lại dòng dưới
                String username = (String) session.getAttribute("user");

                // Nếu có username (đã đăng nhập)
                if (username != null && !username.isEmpty()) {
            %>
                    <div style="
                        position: absolute;
                        top: 30px;
                        right: 30px;
                        z-index: 100;
                        display: flex;
                        align-items: center;
                        gap: 15px;
                    ">
                        <span style="
                            color: white;
                            background: rgba(255, 255, 255, 0.1);
                            border: 1px solid rgba(255, 255, 0.2);
                            padding: 10px 18px;
                            border-radius: 10px;
                            font-weight: 600;
                            backdrop-filter: blur(5px);
                        ">
                            👋 Chào, <%= username %>
                        </span>

                        <a href="logout" style="
                            text-decoration: none;
                            color: white;
                            background: rgba(247, 37, 133, 0.5); /* Màu đỏ/hồng cho logout */
                            border: 1px solid rgba(247, 37, 133, 0.7);
                            padding: 10px 18px;
                            border-radius: 10px;
                            font-weight: 600;
                            backdrop-filter: blur(5px);
                            transition: all 0.2s ease;
                        " onmouseover="this.style.background='rgba(247, 37, 133, 0.8)'"
                          onmouseout="this.style.background='rgba(247, 37, 133, 0.5)'">
                            Đăng xuất
                        </a>
                    </div>
            <%
                // Nếu CHƯA đăng nhập
                } else {
            %>
                    <a href="login.jsp" style="
                        position: absolute;
                        top: 30px;
                        right: 30px;
                        text-decoration: none;
                        color: white;
                        background: rgba(255, 255, 255, 0.1);
                        border: 1px solid rgba(255, 255, 0.2);
                        padding: 10px 18px;
                        border-radius: 10px;
                        font-weight: 600;
                        backdrop-filter: blur(5px);
                        transition: all 0.2s ease;
                        z-index: 100;
                    " onmouseover="this.style.background='rgba(255, 255, 255, 0.2)'"
                      onmouseout="this.style.background='rgba(255, 255, 255, 0.1)'">
                        Đăng nhập
                    </a>
            <%
                } // Đóng thẻ else
                %>
        <div class="header">
            <h1>✨ Web Translate</h1>
            <p>Created By Trần Minh Khánh - 23133035 && Nguyễn Đức Thịnh - 23133073</p>
        </div>

        <%-- Form gửi request POST tới TranslateServlet (/translate) --%>
        <%-- LƯU Ý: Đổi action thành ${pageContext.request.contextPath}/translate để an toàn hơn --%>
        <form action="translate" method="post" class="translate-card">

            <%-- Lấy lại giá trị ngôn ngữ và danh sách ngôn ngữ từ Servlet --%>
            <%
                String srcLang = (String) request.getAttribute("sourceLang");
                String trgLang = (String) request.getAttribute("targetLang");
                if (srcLang == null) srcLang = "en";
                if (trgLang == null) trgLang = "vi";

                // Lấy danh sách ngôn ngữ từ servlet
                List<Language> languages = (List<Language>) request.getAttribute("supportedLanguages");
                if (languages == null) {
                    languages = new ArrayList<>(); // Khởi tạo rỗng nếu có lỗi
                }

                // Kiểm tra nếu có lỗi tải ngôn ngữ
                String langError = (String) request.getAttribute("langError");
            %>

            <%-- Hiển thị lỗi nếu không tải được danh sách ngôn ngữ --%>
            <% if (langError != null) { %>
                <div style="color: red; text-align: center; margin-bottom: 15px;">
                    <%= langError %>
                </div>
            <% } %>

            <div class="language-selector">
                <div class="lang-dropdown">
                    <select name="sourceLang" id="sourceLang" aria-label="Ngôn ngữ nguồn">
                        <option value="auto" <%= "auto".equals(srcLang) ? "selected" : "" %>>🌐 Tự động phát hiện</option>

                        <%-- DÙNG VÒNG LẶP ĐỂ HIỂN THỊ NGÔN NGỮ --%>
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
                        <%-- DÙNG VÒNG LẶP ĐỂ HIỂN THỊ NGÔN NGỮ --%>
                        <%-- (Dropdown này không có "Tự động phát hiện") --%>
                        <% for (Language lang : languages) { %>
                            <option value="<%= lang.getCode() %>" <%= lang.getCode().equals(trgLang) ? "selected" : "" %>>
                                <%= lang.getName() %>
                            </option>
                        <% } %>
                    </select>
                </div>
            </div>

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

            <div class="translate-btn-wrapper">
                <button type="submit" class="translate-btn" id="translateBtn">
                    Dịch ngay
                </button>
            </div>
        </form>
    </div>

<script>
        // Biến toàn cục để lưu bản đồ giọng đọc
        let speechVoiceMap = {};

        /**
         * Lấy danh sách giọng đọc có sẵn trên trình duyệt
         * và tạo bản đồ map từ mã ngắn (vi) sang mã đầy đủ (vi-VN)
         */
        function loadSpeechVoices() {
            try {
                // Lấy danh sách giọng đọc
                const voices = window.speechSynthesis.getVoices();
                if (voices.length === 0) {
                    // Trình duyệt chưa tải xong, ta sẽ đợi sự kiện 'onvoiceschanged'
                    return;
                }

                speechVoiceMap = {}; // Xóa bản đồ cũ
                voices.forEach(voice => {
                    // Lấy mã ngôn ngữ ngắn (ví dụ: 'vi-VN' -> 'vi')
                    const langShort = voice.lang.split('-')[0];

                    // Chỉ thêm vào map nếu chưa có
                    if (!speechVoiceMap[langShort]) {
                        speechVoiceMap[langShort] = voice.lang;
                    }
                });
            } catch (e) {
                console.error("Error loading speech voices:", e);
            }
        }

        // Đăng ký sự kiện: Khi trình duyệt tải xong giọng đọc, gọi hàm loadSpeechVoices
        if ('speechSynthesis' in window) {
            window.speechSynthesis.onvoiceschanged = loadSpeechVoices;
        }

        // Update character count
        function updateCharCount() {
            const textarea = document.getElementById('sourceText');
            const count = document.getElementById('charCount');
            count.textContent = textarea.value.length;

            // Color change based on character count
            if (textarea.value.length > 4500) {
                count.style.color = '#f72585';
            } else if (textarea.value.length > 3000) {
                count.style.color = '#ffd60a';
            } else {
                count.style.color = 'rgba(255, 255, 255, 0.6)';
            }
        }

        // Clear text with animation
        function clearText() {
            const sourceText = document.getElementById('sourceText');
            const translatedText = document.getElementById('translatedText');

            sourceText.style.transition = 'opacity 0.3s';
            translatedText.style.transition = 'opacity 0.3s';

            sourceText.style.opacity = '0';
            translatedText.style.opacity = '0';

            setTimeout(() => {
                sourceText.value = '';
                translatedText.value = '';
                updateCharCount();
                sourceText.style.opacity = '1';
                translatedText.style.opacity = '1';
            }, 300);
        }

        // Copy text to clipboard with modern API
        function copyText() {
            const text = document.getElementById('translatedText').value;

            if (!text) {
                showNotification('⚠️ Không có văn bản để sao chép!', 'warning');
                return;
            }

            if (navigator.clipboard && navigator.clipboard.writeText) {
                navigator.clipboard.writeText(text).then(() => {
                    showNotification('✅ Đã sao chép văn bản!', 'success');
                }).catch(err => {
                    console.error('Clipboard API failed:', err);
                    fallbackCopyText(text);
                });
            } else {
                fallbackCopyText(text);
            }
        }

        // Fallback copy method
        function fallbackCopyText(text) {
            const textarea = document.getElementById('translatedText');
            textarea.select();
            textarea.setSelectionRange(0, 99999); // For mobile

            try {
                document.execCommand('copy');
                showNotification('✅ Đã sao chép văn bản!', 'success');
            } catch (err) {
                showNotification('❌ Không thể sao chép văn bản!', 'error');
            }
        }

        // Text-to-speech function (ĐÃ SỬA LỖI)
        function speakText(textareaId, langCode) {
            const text = document.getElementById(textareaId).value;

            if (!text) {
                showNotification('⚠️ Không có văn bản để đọc!', 'warning');
                return;
            }

            if (!('speechSynthesis' in window)) {
                showNotification('❌ Trình duyệt không hỗ trợ đọc văn bản!', 'error');
                return;
            }

            // Cancel any ongoing speech
            window.speechSynthesis.cancel();

            let speechLang = 'en-US'; // Ngôn ngữ mặc định

            if (langCode === 'auto') {
                speechLang = 'en-US'; // Mặc định đọc 'auto' là tiếng Anh
            } else {
                // Thử dùng bản đồ toàn cục (đã được load bởi onvoiceschanged)
                speechLang = speechVoiceMap[langCode];

                // NẾU KHÔNG TÌM THẤY (do map chưa load):
                // Lấy danh sách voices ngay lập tức và tìm thủ công.
                if (!speechLang) {
                    const voices = window.speechSynthesis.getVoices();
                    if (voices.length > 0) {
                        // Xây dựng 1 bản đồ tạm thời
                        const tempVoiceMap = {};
                        voices.forEach(voice => {
                            const langShort = voice.lang.split('-')[0];
                            if (!tempVoiceMap[langShort]) {
                                tempVoiceMap[langShort] = voice.lang;
                            }
                        });
                        speechLang = tempVoiceMap[langCode];
                    }
                }

                // Nếu vẫn không tìm thấy (không có giọng đọc cho ngôn ngữ đó),
                // chỉ cần gửi mã ngắn và hy vọng trình duyệt xử lý được.
                if (!speechLang) {
                    speechLang = langCode;
                }
            }

            const utterance = new SpeechSynthesisUtterance(text);
            utterance.lang = speechLang;
            utterance.rate = 0.9;
            utterance.pitch = 1.2;

            utterance.onstart = () => {
                showNotification('🔊 Đang đọc văn bản...', 'info');
            };

            utterance.onend = () => {
                showNotification('✅ Đã đọc xong!', 'success');
            };

            utterance.onerror = (event) => {
                console.error('Speech synthesis error:', event);
                // Ghi chú: Một số trình duyệt báo lỗi "language not supported"
                // nếu không tìm thấy giọng đọc, dù ta đã cố gắng hết sức.
                if (event.error === 'language-not-supported') {
                     showNotification('❌ Trình duyệt không hỗ trợ đọc ngôn ngữ này!', 'error');
                } else {
                     showNotification('❌ Lỗi khi đọc văn bản!', 'error');
                }
            };

            window.speechSynthesis.speak(utterance);
        }

        // Swap languages function
        function swapLanguages() {
            const sourceLangSelect = document.getElementById('sourceLang');
            const targetLangSelect = document.getElementById('targetLang');

            if (sourceLangSelect.value === 'auto') {
                showNotification('⚠️ Không thể hoán đổi khi ngôn ngữ nguồn là "Tự động phát hiện"!', 'warning');
                return;
            }

            // Add animation class
            sourceLangSelect.style.transform = 'scale(0.95)';
            targetLangSelect.style.transform = 'scale(0.95)';

            setTimeout(() => {
                // Swap language values
                const tempLang = sourceLangSelect.value;
                sourceLangSelect.value = targetLangSelect.value;
                targetLangSelect.value = tempLang;

                // Swap text content
                const sourceText = document.getElementById('sourceText');
                const translatedText = document.getElementById('translatedText');
                const tempText = sourceText.value;
                sourceText.value = translatedText.value;
                translatedText.value = tempText;

                updateCharCount();

                // Remove animation
                sourceLangSelect.style.transform = 'scale(1)';
                targetLangSelect.style.transform = 'scale(1)';
            }, 150);
        }

        // Modern notification system
        function showNotification(message, type = 'info') {
            // Remove existing notification
            const existingNotif = document.querySelector('.notification');
            if (existingNotif) {
                existingNotif.remove();
            }

            // Create notification element
            const notification = document.createElement('div');
            notification.className = `notification notification-${type}`;
            notification.textContent = message;

            // Style the notification
            Object.assign(notification.style, {
                position: 'fixed',
                top: '30px',
                right: '30px',
                padding: '16px 24px',
                background: type === 'success' ? 'linear-gradient(135deg, #00f5a0, #00d4ff)' :
                           type === 'error' ? 'linear-gradient(135deg, #f72585, #7c3aed)' :
                           type === 'warning' ? 'linear-gradient(135deg, #ffd60a, #ff9500)' :
                           'linear-gradient(135deg, #00d4ff, #7c3aed)',
                color: 'white',
                borderRadius: '12px',
                boxShadow: '0 10px 40px rgba(0, 0, 0, 0.3)',
                fontWeight: '600',
                fontSize: '15px',
                zIndex: '10000',
                backdropFilter: 'blur(10px)',
                animation: 'slideInRight 0.4s cubic-bezier(0.68, -0.55, 0.265, 1.55)',
                maxWidth: '400px',
                wordWrap: 'break-word'
            });

            // Add CSS animation
            if (!document.getElementById('notification-styles')) {
                const style = document.createElement('style');
                style.id = 'notification-styles';
                style.textContent = `
                    @keyframes slideInRight {
                        from {
                            transform: translateX(400px);
                            opacity: 0;
                        }
                        to {
                            transform: translateX(0);
                            opacity: 1;
                        }
                    }
                    @keyframes slideOutRight {
                        from {
                            transform: translateX(0);
                            opacity: 1;
                        }
                        to {
                            transform: translateX(400px);
                            opacity: 0;
                        }
                    }
                `;
                document.head.appendChild(style);
            }

            document.body.appendChild(notification);

            // Auto remove after 3 seconds
            setTimeout(() => {
                notification.style.animation = 'slideOutRight 0.4s cubic-bezier(0.68, -0.55, 0.265, 1.55)';
                setTimeout(() => notification.remove(), 400);
            }, 3000);
        }

        // Form submission with loading state
        document.querySelector('.translate-card').addEventListener('submit', function(e) {
            const btn = document.getElementById('translateBtn');
            const sourceText = document.getElementById('sourceText').value;

            if (!sourceText.trim()) {
                e.preventDefault();
                showNotification('⚠️ Vui lòng nhập văn bản cần dịch!', 'warning');
                return;
            }

            // Show loading state
            btn.disabled = true;
            btn.innerHTML = '⏳ Đang dịch...';
            btn.style.opacity = '0.7';
        });

        // Initialize character count on page load (ĐÃ CẬP NHẬT)
        window.addEventListener('DOMContentLoaded', function() {
            updateCharCount();

            // Add smooth transitions to textareas
            const textareas = document.querySelectorAll('textarea');
            textareas.forEach(textarea => {
                textarea.style.transition = 'all 0.3s ease';
            });

            // Chủ động tải giọng đọc ngay khi trang sẵn sàng
            loadSpeechVoices();

            // Thêm một mẹo nhỏ: "khởi động" API để trình duyệt tải voices nhanh hơn
            if ('speechSynthesis' in window) {
                // Một số trình duyệt cần 1 lần gọi .speak() để bắt đầu tải voices
                window.speechSynthesis.speak(new SpeechSynthesisUtterance(''));
                window.speechSynthesis.cancel(); // Hủy ngay lập tức
            }
        });

        // Keyboard shortcuts
        document.addEventListener('keydown', function(e) {
            // Ctrl/Cmd + Enter to translate
            if ((e.ctrlKey || e.metaKey) && e.key === 'Enter') {
                e.preventDefault();
                document.querySelector('.translate-btn').click();
            }

            // Ctrl/Cmd + K to clear
            if ((e.ctrlKey || e.metaKey) && e.key === 'k') {
                e.preventDefault();
                clearText();
            }

            // Ctrl/Cmd + D to copy
            if ((e.ctrlKey || e.metaKey) && e.key === 'd') {
                e.preventDefault();
                copyText();
            }
        });
    </script>
</body>
</html>