package Servlet;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
// import java.io.FileReader; // Đã xóa
import java.io.IOException;
import java.net.URLEncoder;

@WebServlet("/auth/google")
public class GoogleAuthServlet extends HttpServlet {

    private final String GOOGLE_OAUTH_CLIENT_ID;
    private final String GOOGLE_OAUTH_REDIRECT_URI;

    public GoogleAuthServlet() {
        GOOGLE_OAUTH_CLIENT_ID = System.getenv("GOOGLE_OAUTH_CLIENT_ID");
        GOOGLE_OAUTH_REDIRECT_URI = System.getenv("GOOGLE_OAUTH_REDIRECT_URI");

        if (GOOGLE_OAUTH_CLIENT_ID == null || GOOGLE_OAUTH_CLIENT_ID.isEmpty()) {
            throw new RuntimeException("LỖI CẤU HÌNH: Biến môi trường 'GOOGLE_OAUTH_CLIENT_ID' chưa được set.");
        }
        System.out.println("GoogleAuthServlet đã khởi tạo thành công (constructor).");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String state = "";

        String redirect = GOOGLE_OAUTH_REDIRECT_URI;

        if (redirect == null) {

            String base = req.getRequestURL().toString();
            redirect = base.replaceAll("/auth/google$", "/auth/google/callback");
        }

        String client = GOOGLE_OAUTH_CLIENT_ID;

        String authUrl = "https://accounts.google.com/o/oauth2/v2/auth" +
                "?client_id=" + URLEncoder.encode(client, "UTF-8") +
                "&response_type=code" +
                "&scope=" + URLEncoder.encode("openid email profile", "UTF-8") +
                "&redirect_uri=" + URLEncoder.encode(redirect, "UTF-8") +
                "&access_type=online" +
                "&state=" + URLEncoder.encode(state, "UTF-8");

        resp.sendRedirect(authUrl);
    }
}