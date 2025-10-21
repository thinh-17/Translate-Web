package Servlet;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import org.json.JSONObject;
import org.json.JSONTokener;

@WebServlet("/auth/google/callback")
public class GoogleCallbackServlet extends HttpServlet {

    private static final String CLIENT_FILE = "/secrets/client_secret.json";
    private String clientId = null;
    private String clientSecret = null;
    private String redirectUri = null;

    @Override
    public void init() throws ServletException {
        try (FileReader fr = new FileReader(CLIENT_FILE)) {
            JSONObject obj = new JSONObject(new JSONTokener(fr));
            JSONObject web = obj.optJSONObject("web");
            if (web != null) {
                clientId = web.optString("client_id", null);
                clientSecret = web.optString("client_secret", null);
                if (web.has("redirect_uris")) {
                    Object arr = web.get("redirect_uris");
                    if (arr instanceof org.json.JSONArray && ((org.json.JSONArray) arr).length() > 0) {
                        redirectUri = ((org.json.JSONArray) arr).getString(0);
                    }
                }
            }
        } catch (Exception e) {
            // ignore
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String code = req.getParameter("code");
        if (code == null || code.isEmpty()) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing code");
            return;
        }

        String client = clientId != null ? clientId : System.getenv("GOOGLE_OAUTH_CLIENT_ID");
        String secret = clientSecret != null ? clientSecret : System.getenv("GOOGLE_OAUTH_CLIENT_SECRET");
        String redirect = redirectUri;
        if (redirect == null) {
            String base = req.getRequestURL().toString();
            redirect = base.replaceAll("/auth/google/callback$", "/auth/google/callback");
        }

        if (client == null || secret == null) {
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Missing OAuth client config");
            return;
        }

        // Exchange code for tokens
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
        BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) sb.append(line);

        JSONObject tokenResp = new JSONObject(sb.toString());
        String idToken = tokenResp.optString("id_token", null);
        String accessToken = tokenResp.optString("access_token", null);

        // Fetch userinfo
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
            JSONObject user = new JSONObject(sb2.toString());
            email = user.optString("email", null);
            name = user.optString("name", email);
        }

        // Set session attribute and redirect to index
        HttpSession session = req.getSession();
        if (name == null) name = email != null ? email : "google-user";
        session.setAttribute("user", name);

        resp.sendRedirect(req.getContextPath() + "/index.jsp");
    }
}
