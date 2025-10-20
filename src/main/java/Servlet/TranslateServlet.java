package Servlet; // Giữ nguyên package của bạn

import java.io.*;
import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import org.json.*;
import Model.Language; // Import lớp Language bạn vừa tạo

@WebServlet("/translate")
public class TranslateServlet extends HttpServlet {

    // ⚠️ Đảm bảo API Key của bạn là chính xác
    private static final String API_KEY = "AIzaSyB3x5o9vKqXUhPRW8cE22KMMiC1QbtOqUs";

    /**
     * Xử lý khi tải trang lần đầu (GET)
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        try {
            // Lấy danh sách ngôn ngữ (hiển thị bằng tiếng Việt)
            List<Language> languages = getSupportedLanguages("vi");
            request.setAttribute("supportedLanguages", languages);
        } catch (Exception e) {
            request.setAttribute("langError", "Lỗi khi tải danh sách ngôn ngữ: " + e.getMessage());
            System.err.println("Lỗi tải ngôn ngữ: " + e.getMessage());
        }

        // Đặt ngôn ngữ mặc định cho lần tải đầu tiên
        request.setAttribute("sourceLang", "en");
        request.setAttribute("targetLang", "vi");

        RequestDispatcher dispatcher = request.getRequestDispatcher("index.jsp");
        dispatcher.forward(request, response);
    }

    /**
     * Xử lý khi nhấn nút "Dịch" (POST)
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        String sourceText = request.getParameter("sourceText");
        String sourceLang = request.getParameter("sourceLang");
        String targetLang = request.getParameter("targetLang");

        String translatedText = "";

        if (sourceText != null && !sourceText.trim().isEmpty()) {
            try {
                System.out.println("Servlet Translate POST called!");
                translatedText = translateText(sourceText, sourceLang, targetLang);
            } catch (Exception e) {
                translatedText = "⚠️ Lỗi khi gọi API dịch: " + e.getMessage();
                System.err.println("Lỗi dịch: " + e.getMessage());
            }
        }

        // ----- CẬP NHẬT -----
        // Lấy lại danh sách ngôn ngữ để hiển thị lại dropdown
        try {
            List<Language> languages = getSupportedLanguages("vi");
            request.setAttribute("supportedLanguages", languages);
        } catch (Exception e) {
            request.setAttribute("langError", "Lỗi khi tải danh sách ngôn ngữ: " + e.getMessage());
            System.err.println("Lỗi tải ngôn ngữ: " + e.getMessage());
        }

        // Truyền dữ liệu về lại JSP
        request.setAttribute("sourceText", sourceText);
        request.setAttribute("translatedText", translatedText);
        request.setAttribute("sourceLang", sourceLang); // Gửi lại ngôn ngữ đã chọn
        request.setAttribute("targetLang", targetLang); // Gửi lại ngôn ngữ đã chọn

        RequestDispatcher dispatcher = request.getRequestDispatcher("index.jsp");
        dispatcher.forward(request, response);
    }

    /**
     * Phương thức gọi API dịch (không đổi)
     */
    private String translateText(String text, String sourceLang, String targetLang) throws Exception {
        String apiUrl = "https://translation.googleapis.com/language/translate/v2?key=" + API_KEY;

        // Tạo JSON request body
        JSONObject requestBody = new JSONObject();
        requestBody.put("q", text);
        requestBody.put("target", targetLang);
        if (!"auto".equals(sourceLang)) {
            requestBody.put("source", sourceLang);
        }

        // Gửi request POST đến API
        URL url = new URL(apiUrl);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
        conn.setDoOutput(true);

        try (OutputStream os = conn.getOutputStream()) {
            os.write(requestBody.toString().getBytes(StandardCharsets.UTF_8));
        }

        int responseCode = conn.getResponseCode();
        InputStream inputStream = (responseCode == 200) ? conn.getInputStream() : conn.getErrorStream();
        BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));
        StringBuilder responseBuilder = new StringBuilder();
        String line;

        while ((line = reader.readLine()) != null) {
            responseBuilder.append(line);
        }
        reader.close();

        if (responseCode != 200) {
            // Thử parse lỗi để hiển thị rõ hơn
            try {
                JSONObject errorJson = new JSONObject(responseBuilder.toString());
                String errorMessage = errorJson.getJSONObject("error").getString("message");
                throw new IOException("Lỗi API: " + errorMessage);
            } catch (Exception e) {
                throw new IOException("Lỗi API (HTTP " + responseCode + "): " + responseBuilder);
            }
        }

        // Parse JSON trả về
        JSONObject jsonResponse = new JSONObject(responseBuilder.toString());
        return jsonResponse
                .getJSONObject("data")
                .getJSONArray("translations")
                .getJSONObject(0)
                .getString("translatedText");
    }

    /**
     * PHƯƠNG THỨC MỚI: Lấy danh sách ngôn ngữ được hỗ trợ
     * * @param targetLangCode Mã ngôn ngữ để hiển thị tên (vd: "vi" để ra "Tiếng Việt")
     */
    private List<Language> getSupportedLanguages(String targetLangCode) throws Exception {
        List<Language> languages = new ArrayList<>();
        String apiUrl = "https://translation.googleapis.com/language/translate/v2/languages?key=" + API_KEY
                + "&target=" + targetLangCode;

        URL url = new URL(apiUrl);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");

        int responseCode = conn.getResponseCode();
        if (responseCode != 200) {
            throw new IOException("Lỗi khi lấy danh sách ngôn ngữ. HTTP Code: " + responseCode);
        }

        BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
        StringBuilder responseBuilder = new StringBuilder();
        String line;

        while ((line = reader.readLine()) != null) {
            responseBuilder.append(line);
        }
        reader.close();

        // Parse JSON response
        JSONObject jsonResponse = new JSONObject(responseBuilder.toString());
        JSONArray langArray = jsonResponse.getJSONObject("data").getJSONArray("languages");

        for (int i = 0; i < langArray.length(); i++) {
            JSONObject langObj = langArray.getJSONObject(i);
            String code = langObj.getString("language");
            String name = langObj.getString("name");
            languages.add(new Language(code, name));
        }

        return languages;
    }
}