package Servlet;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.FileReader;
import java.io.IOException;
import java.net.URLEncoder;
import org.json.JSONObject;
import org.json.JSONTokener;

@WebServlet("/auth/google")
public class GoogleAuthServlet extends HttpServlet {

    private static final String CLIENT_FILE = "/secrets/client_secret.json"; // recommended mount

    private String clientId = null;
    private String redirectUri = null;

    @Override
    public void init() throws ServletException {
        // Try to read client_id and redirect URI from mounted JSON if available
        try (FileReader fr = new FileReader(CLIENT_FILE)) {
            JSONObject obj = new JSONObject(new JSONTokener(fr));
            JSONObject web = obj.optJSONObject("web");
            if (web != null) {
                clientId = web.optString("client_id", null);
                // Use the first redirect_uri if present
                if (web.has("redirect_uris")) {
                    Object arr = web.get("redirect_uris");
                    if (arr instanceof org.json.JSONArray && ((org.json.JSONArray) arr).length() > 0) {
                        redirectUri = ((org.json.JSONArray) arr).getString(0);
                    }
                }
            }
        } catch (Exception e) {
            // ignore - will construct redirect using request URL later
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String state = ""; // could include CSRF token if desired

        String redirect = redirectUri;
        if (redirect == null) {
            // fallback to request-based redirect
            String base = req.getRequestURL().toString();
            // remove the path /auth/google
            redirect = base.replaceAll("/auth/google$", "/auth/google/callback");
        }

        String client = clientId;
        if (client == null) {
            // try read client id from env var
            client = System.getenv("GOOGLE_OAUTH_CLIENT_ID");
        }

        if (client == null) {
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Missing Google client_id configuration");
            return;
        }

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
