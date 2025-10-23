package Servlet;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.BufferedReader;
import java.io.DataOutputStream;
// import java.io.FileReader; // Đã xóa
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import org.json.JSONObject;

@WebServlet("/auth/google/callback")
public class GoogleCallbackServlet extends HttpServlet {

    private final String GOOGLE_OAUTH_CLIENT_ID;
    private final String GOOGLE_OAUTH_CLIENT_SECRET;
    private final String GOOGLE_OAUTH_REDIRECT_URI;

    public GoogleCallbackServlet() {
        GOOGLE_OAUTH_CLIENT_ID = System.getenv("GOOGLE_OAUTH_CLIENT_ID");
        GOOGLE_OAUTH_CLIENT_SECRET = System.getenv("GOOGLE_OAUTH_CLIENT_SECRET");
        GOOGLE_OAUTH_REDIRECT_URI = System.getenv("GOOGLE_OAUTH_REDIRECT_URI"); // Có thể là null

        if (GOOGLE_OAUTH_CLIENT_ID == null || GOOGLE_OAUTH_CLIENT_ID.isEmpty()) {
            throw new RuntimeException("LỖI CẤU HÌNH: Biến môi trường 'GOOGLE_OAUTH_CLIENT_ID' chưa được set.");
        }
        if (GOOGLE_OAUTH_CLIENT_SECRET == null || GOOGLE_OAUTH_CLIENT_SECRET.isEmpty()) {
            throw new RuntimeException("LỖI CẤU HÌNH: Biến môi trường 'GOOGLE_OAUTH_CLIENT_SECRET' chưa được set.");
        }
        System.out.println("GoogleCallbackServlet đã khởi tạo thành công (constructor).");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String code = req.getParameter("code");
        if (code == null || code.isEmpty()) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing code");
            return;
        }

        String client = GOOGLE_OAUTH_CLIENT_ID;
        String secret = GOOGLE_OAUTH_CLIENT_SECRET;

        String redirect = GOOGLE_OAUTH_REDIRECT_URI;
        if (redirect == null) {
            String base = req.getRequestURL().toString();
            redirect = base.replaceAll("/auth/google/callback$", "/auth/google/callback");
        }

        URL url = new URL("https://oauth2.googleapis.com/token");
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setDoOutput(true);
        conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");

        String body = "code=" + URLEncoder.encode(code, "UTF-8") +
                "&client_id=" + URLEncoder.encode(client, "UTF-8") +
                "&client_secret=" + URLEncoder.encode(secret, "UTF-8") +
                "&redirect_uri=" + URLEncoder.encode(redirect, "UTF-8") +
                "&grant_type=authorization_code";

        try (DataOutputStream dos = new DataOutputStream(conn.getOutputStream())) {
            dos.writeBytes(body);
            dos.flush();
        }

        int rc = conn.getResponseCode();
        BufferedReader reader = new BufferedReader(new InputStreamReader(
                rc == 200 ? conn.getInputStream() : conn.getErrorStream()
        ));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) sb.append(line);
        reader.close();

        JSONObject tokenResp = new JSONObject(sb.toString());

        if (rc != 200) {
            System.err.println("Lỗi khi lấy token: " + sb.toString());
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Lỗi khi xác thực với Google: " + tokenResp.optString("error_description", "Unknown error"));
            return;
        }

        String accessToken = tokenResp.optString("access_token", null);

        String email = null;
        String name = null;
        if (accessToken != null) {
            URL u2 = new URL("https://www.googleapis.com/oauth2/v2/userinfo");
            HttpURLConnection c2 = (HttpURLConnection) u2.openConnection();
            c2.setRequestMethod("GET");
            c2.setRequestProperty("Authorization", "Bearer " + accessToken);
            BufferedReader r2 = new BufferedReader(new InputStreamReader(c2.getInputStream()));
            StringBuilder sb2 = new StringBuilder();
            while ((line = r2.readLine()) != null) sb2.append(line);
            r2.close();
            JSONObject user = new JSONObject(sb2.toString());
            email = user.optString("email", null);
            name = user.optString("name", email);
        }

        HttpSession session = req.getSession();
        if (name == null) name = email != null ? email : "google-user";
        session.setAttribute("user", name);

        resp.sendRedirect(req.getContextPath() + "/translate");
    }
}