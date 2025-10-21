//package Servlet;
//
//import java.io.IOException;
//import java.io.PrintWriter;
//import java.util.ArrayList;
//import java.util.List;
//import javax.servlet.RequestDispatcher;
//import javax.servlet.ServletException;
//import javax.servlet.annotation.WebServlet;
//import javax.servlet.http.HttpServlet;
//import javax.servlet.http.HttpServletRequest;
//import javax.servlet.http.HttpServletResponse;
//import org.json.JSONObject;
//import Model.Language;
//import com.google.cloud.translate.Translate;
//import com.google.cloud.translate.Translate.LanguageListOption;
//import com.google.cloud.translate.Translate.TranslateOption;
//import com.google.cloud.translate.TranslateException;
//import com.google.cloud.translate.TranslateOptions;
//import com.google.cloud.translate.Translation;
//import com.google.cloud.translate.SupportedLanguage;
//
//@WebServlet("/translate")
//public class TranslateServlet extends HttpServlet {
//
//    private static final String API_KEY = "YOUR_NEW_API_KEY_HERE";
//    private Translate translateService;
//
//    @Override
//    public void init() throws ServletException {
//        try {
//            translateService = TranslateOptions.newBuilder()
//                    .setApiKey(API_KEY)
//                    .build()
//                    .getService();
//            System.out.println("Google Translate Service Initialized Successfully.");
//        } catch (Exception e) {
//            System.err.println("FAILED to initialize Google Translate Service: " + e.getMessage());
//            throw new ServletException("Failed to initialize Google Translate service", e);
//        }
//    }
//
//    @Override
//    protected void doGet(HttpServletRequest request, HttpServletResponse response)
//            throws ServletException, IOException {
//        request.setCharacterEncoding("UTF-8");
//        response.setCharacterEncoding("UTF-8");
//
//        try {
//            List<Language> languages = getSupportedLanguages("vi");
//            request.setAttribute("supportedLanguages", languages);
//        } catch (TranslateException e) {
//            request.setAttribute("langError", "Lỗi khi tải danh sách ngôn ngữ: " + e.getMessage());
//            System.err.println("Lỗi tải ngôn ngữ: " + e.getMessage());
//        }
//
//        request.setAttribute("sourceLang", "en");
//        request.setAttribute("targetLang", "vi");
//
//        RequestDispatcher dispatcher = request.getRequestDispatcher("index.jsp");
//        dispatcher.forward(request, response);
//    }
//
//    @Override
//    protected void doPost(HttpServletRequest request, HttpServletResponse response)
//            throws ServletException, IOException {
//        request.setCharacterEncoding("UTF-8");
//        response.setCharacterEncoding("UTF-8");
//        response.setContentType("application/json");
//
//        String sourceText = request.getParameter("sourceText");
//        String sourceLang = request.getParameter("sourceLang");
//        String targetLang = request.getParameter("targetLang");
//
//        JSONObject jsonResponse = new JSONObject();
//
//        try {
//            if (targetLang == null || targetLang.isEmpty()) {
//                targetLang = "vi";
//            }
//            if (sourceText != null && !sourceText.trim().isEmpty()) {
//                String translatedText = translateText(sourceText, sourceLang, targetLang);
//                jsonResponse.put("translatedText", translatedText);
//            } else {
//                jsonResponse.put("translatedText", "");
//            }
//        } catch (TranslateException e) {
//            System.err.println("Lỗi dịch (AJAX): " + e.getMessage());
//            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
//            jsonResponse.put("error", "⚠️ Lỗi API: " + e.getMessage());
//        }
//
//        try (PrintWriter out = response.getWriter()) {
//            out.print(jsonResponse.toString());
//            out.flush();
//        }
//    }
//
//    private String translateText(String text, String sourceLang, String targetLang) throws TranslateException {
//        List<TranslateOption> options = new ArrayList<>();
//        options.add(TranslateOption.targetLanguage(targetLang));
//        if (!"auto".equals(sourceLang)) {
//            options.add(TranslateOption.sourceLanguage(sourceLang));
//        }
//        Translation translation = translateService.translate(text, options.toArray(new TranslateOption[0]));
//        return translation.getTranslatedText();
//    }
//
//    private List<Language> getSupportedLanguages(String targetLangCode) throws TranslateException {
//        LanguageListOption targetOption = LanguageListOption.targetLanguage(targetLangCode);
//        List<SupportedLanguage> supportedLanguages = translateService.listSupportedLanguages(targetOption);
//        List<Language> languages = new ArrayList<>();
//        for (SupportedLanguage lang : supportedLanguages) {
//            languages.add(new Language(lang.getCode(), lang.getName()));
//        }
//        return languages;
//    }
//}

//package Servlet; // Giữ nguyên package của bạn
//
//import java.io.*;
//import javax.servlet.*;
//import javax.servlet.annotation.WebServlet;
//import javax.servlet.http.*;
//import java.net.*;
//import java.nio.charset.StandardCharsets;
//import java.util.ArrayList;
//import java.util.List;
//
//import org.json.*;
//import Model.Language; // Import lớp Language bạn vừa tạo
//
//@WebServlet("/translate")
//public class TranslateServlet extends HttpServlet {
//
//    // ⚠️ Đảm bảo API Key của bạn là chính xác
//    private static final String API_KEY = "AIzaSyB3x5o9vKqXUhPRW8cE22KMMiC1QbtOqUs";
//
//    /**
//     * Xử lý khi tải trang lần đầu (GET)
//     */
//    @Override
//    protected void doGet(HttpServletRequest request, HttpServletResponse response)
//            throws ServletException, IOException {
//
//        request.setCharacterEncoding("UTF-8");
//        response.setCharacterEncoding("UTF-8");
//
//        try {
//            // Lấy danh sách ngôn ngữ (hiển thị bằng tiếng Việt)
//            List<Language> languages = getSupportedLanguages("vi");
//            request.setAttribute("supportedLanguages", languages);
//        } catch (Exception e) {
//            request.setAttribute("langError", "Lỗi khi tải danh sách ngôn ngữ: " + e.getMessage());
//            System.err.println("Lỗi tải ngôn ngữ: " + e.getMessage());
//        }
//
//        // Đặt ngôn ngữ mặc định cho lần tải đầu tiên
//        request.setAttribute("sourceLang", "en");
//        request.setAttribute("targetLang", "vi");
//
//        RequestDispatcher dispatcher = request.getRequestDispatcher("index.jsp");
//        dispatcher.forward(request, response);
//    }
//
//    /**
//     * Xử lý khi nhấn nút "Dịch" (POST)
//     */
//    @Override
//    protected void doPost(HttpServletRequest request, HttpServletResponse response)
//            throws ServletException, IOException {
//
//        request.setCharacterEncoding("UTF-8");
//        response.setCharacterEncoding("UTF-8");
//
//        String sourceText = request.getParameter("sourceText");
//        String sourceLang = request.getParameter("sourceLang");
//        String targetLang = request.getParameter("targetLang");
//
//        String translatedText = "";
//
//        if (sourceText != null && !sourceText.trim().isEmpty()) {
//            try {
//                System.out.println("Servlet Translate POST called!");
//                translatedText = translateText(sourceText, sourceLang, targetLang);
//            } catch (Exception e) {
//                translatedText = "⚠️ Lỗi khi gọi API dịch: " + e.getMessage();
//                System.err.println("Lỗi dịch: " + e.getMessage());
//            }
//        }
//
//        // ----- CẬP NHẬT -----
//        // Lấy lại danh sách ngôn ngữ để hiển thị lại dropdown
//        try {
//            List<Language> languages = getSupportedLanguages("vi");
//            request.setAttribute("supportedLanguages", languages);
//        } catch (Exception e) {
//            request.setAttribute("langError", "Lỗi khi tải danh sách ngôn ngữ: " + e.getMessage());
//            System.err.println("Lỗi tải ngôn ngữ: " + e.getMessage());
//        }
//
//        // Truyền dữ liệu về lại JSP
//        request.setAttribute("sourceText", sourceText);
//        request.setAttribute("translatedText", translatedText);
//        request.setAttribute("sourceLang", sourceLang); // Gửi lại ngôn ngữ đã chọn
//        request.setAttribute("targetLang", targetLang); // Gửi lại ngôn ngữ đã chọn
//
//        RequestDispatcher dispatcher = request.getRequestDispatcher("index.jsp");
//        dispatcher.forward(request, response);
//    }
//
//    /**
//     * Phương thức gọi API dịch (không đổi)
//     */
//    private String translateText(String text, String sourceLang, String targetLang) throws Exception {
//        String apiUrl = "https://translation.googleapis.com/language/translate/v2?key=" + API_KEY;
//
//        // Tạo JSON request body
//        JSONObject requestBody = new JSONObject();
//        requestBody.put("q", text);
//        requestBody.put("target", targetLang);
//        if (!"auto".equals(sourceLang)) {
//            requestBody.put("source", sourceLang);
//        }
//
//        // Gửi request POST đến API
//        URL url = new URL(apiUrl);
//        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
//        conn.setRequestMethod("POST");
//        conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
//        conn.setDoOutput(true);
//
//        try (OutputStream os = conn.getOutputStream()) {
//            os.write(requestBody.toString().getBytes(StandardCharsets.UTF_8));
//        }
//
//        int responseCode = conn.getResponseCode();
//        InputStream inputStream = (responseCode == 200) ? conn.getInputStream() : conn.getErrorStream();
//        BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));
//        StringBuilder responseBuilder = new StringBuilder();
//        String line;
//
//        while ((line = reader.readLine()) != null) {
//            responseBuilder.append(line);
//        }
//        reader.close();
//
//        if (responseCode != 200) {
//            // Thử parse lỗi để hiển thị rõ hơn
//            try {
//                JSONObject errorJson = new JSONObject(responseBuilder.toString());
//                String errorMessage = errorJson.getJSONObject("error").getString("message");
//                throw new IOException("Lỗi API: " + errorMessage);
//            } catch (Exception e) {
//                throw new IOException("Lỗi API (HTTP " + responseCode + "): " + responseBuilder);
//            }
//        }
//
//        // Parse JSON trả về
//        JSONObject jsonResponse = new JSONObject(responseBuilder.toString());
//        return jsonResponse
//                .getJSONObject("data")
//                .getJSONArray("translations")
//                .getJSONObject(0)
//                .getString("translatedText");
//    }
//
//    /**
//     * PHƯƠNG THỨC MỚI: Lấy danh sách ngôn ngữ được hỗ trợ
//     * * @param targetLangCode Mã ngôn ngữ để hiển thị tên (vd: "vi" để ra "Tiếng Việt")
//     */
//    private List<Language> getSupportedLanguages(String targetLangCode) throws Exception {
//        List<Language> languages = new ArrayList<>();
//        String apiUrl = "https://translation.googleapis.com/language/translate/v2/languages?key=" + API_KEY
//                + "&target=" + targetLangCode;
//
//        URL url = new URL(apiUrl);
//        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
//        conn.setRequestMethod("GET");
//        conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
//
//        int responseCode = conn.getResponseCode();
//        if (responseCode != 200) {
//            throw new IOException("Lỗi khi lấy danh sách ngôn ngữ. HTTP Code: " + responseCode);
//        }
//
//        BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
//        StringBuilder responseBuilder = new StringBuilder();
//        String line;
//
//        while ((line = reader.readLine()) != null) {
//            responseBuilder.append(line);
//        }
//        reader.close();
//
//        // Parse JSON response
//        JSONObject jsonResponse = new JSONObject(responseBuilder.toString());
//        JSONArray langArray = jsonResponse.getJSONObject("data").getJSONArray("languages");
//
//        for (int i = 0; i < langArray.length(); i++) {
//            JSONObject langObj = langArray.getJSONObject(i);
//            String code = langObj.getString("language");
//            String name = langObj.getString("name");
//            languages.add(new Language(code, name));
//        }
//
//        return languages;
//    }
//}

package Servlet;

import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import org.json.*;
import com.google.cloud.translate.v3.*;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.api.gax.core.FixedCredentialsProvider;
import java.util.*;

import Model.Language;

@WebServlet("/translate")
public class TranslateServlet extends HttpServlet {

    private static final String API_KEY = "AIzaSyB3x5o9vKqXUhPRW8cE22KMMiC1QbtOqUs"; // dùng cho v2
    private static final String PROJECT_ID = "youtube-data-project-475005";
    private static final String GLOSSARY_ID = "glossary-en-vi";
    // Prefer Application Default Credentials (GOOGLE_APPLICATION_CREDENTIALS env or ADC),
    // fall back to the mounted file inside the container.
    private static final String SERVICE_ACCOUNT_PATH = "/secrets/service.json";

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");

        HttpSession session = request.getSession(false);
        String sourceText = request.getParameter("sourceText");
        String sourceLang = request.getParameter("sourceLang");
        String targetLang = request.getParameter("targetLang");

        String translatedText = "";

        try {
            if (session == null || session.getAttribute("user") == null) {
                System.out.println("DEBUG: Đang chạy V2 ");
                translatedText = translateWithV2(sourceText, sourceLang, targetLang);
            } else {
                System.out.println("DEBUG: Đang chạy V3 GLOSSARY");
                translatedText = translateWithV3Glossary(sourceText, sourceLang, targetLang);
            }
        } catch (Exception e) {
            translatedText = "⚠️ Lỗi dịch: " + e.getMessage();
            e.printStackTrace();
        }

        try {
            List<Language> languages = getSupportedLanguages("vi");
            request.setAttribute("supportedLanguages", languages);
        } catch (Exception e) {
            request.setAttribute("langError", "Lỗi khi tải danh sách ngôn ngữ: " + e.getMessage());
            System.err.println("Lỗi tải ngôn ngữ: " + e.getMessage());
        }

        request.setAttribute("translatedText", translatedText);
        request.getRequestDispatcher("index.jsp").forward(request, response);
    }

    // -------------------- V2 --------------------
    private String translateWithV2(String text, String source, String target) throws IOException {
        String apiUrl = "https://translation.googleapis.com/language/translate/v2?key=" + API_KEY;
        JSONObject requestBody = new JSONObject();
        requestBody.put("q", text);
        requestBody.put("target", target);
        if (!"auto".equals(source)) {
            requestBody.put("source", source);
        }

        URL url = new URL(apiUrl);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
        conn.setDoOutput(true);

        try (OutputStream os = conn.getOutputStream()) {
            os.write(requestBody.toString().getBytes(StandardCharsets.UTF_8));
        }

        BufferedReader reader = new BufferedReader(
                new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null)
            sb.append(line);
        reader.close();

        JSONObject json = new JSONObject(sb.toString());
        return json.getJSONObject("data").getJSONArray("translations").getJSONObject(0).getString("translatedText");
    }

    // -------------------- V3 + Glossary --------------------
    private String translateWithV3Glossary(String text, String sourceLang, String targetLang) throws IOException {
        // Try to use Application Default Credentials first (honors GOOGLE_APPLICATION_CREDENTIALS env var)
        final GoogleCredentials creds;
        GoogleCredentials tmpCreds = null;
        try {
            tmpCreds = GoogleCredentials.getApplicationDefault();
            System.out.println("DEBUG V3: Using Application Default Credentials");
        } catch (IOException e) {
            // Fallback: try to load service account from mounted path
            String fallbackPath = System.getenv("GOOGLE_APPLICATION_CREDENTIALS");
            if (fallbackPath == null || fallbackPath.isEmpty()) {
                fallbackPath = SERVICE_ACCOUNT_PATH;
            }
            System.out.println("DEBUG V3: Falling back to service account file: " + fallbackPath);
            tmpCreds = GoogleCredentials.fromStream(new FileInputStream(fallbackPath));
        }
        creds = tmpCreds;

        TranslationServiceSettings settings = TranslationServiceSettings.newBuilder()
                .setCredentialsProvider(FixedCredentialsProvider.create(creds))
                .build();

        try (TranslationServiceClient client = TranslationServiceClient.create(settings)) {
            String parent = String.format("projects/%s/locations/global", PROJECT_ID);

            TranslateTextRequest.Builder requestBuilder = TranslateTextRequest.newBuilder()
                    .setParent(parent)
                    .setTargetLanguageCode(targetLang)
                    .addContents(text);

            if ("auto".equals(sourceLang)) {
                // Nếu là "auto", KHÔNG set source language và KHÔNG set glossary config
                // API sẽ tự động phát hiện ngôn ngữ
                System.out.println("DEBUG V3: Phát hiện 'auto', bỏ qua glossary.");
            } else {
                // Nếu là ngôn ngữ cụ thể, set cả source language VÀ glossary
                requestBuilder.setSourceLanguageCode(sourceLang);

                TranslateTextGlossaryConfig glossaryConfig = TranslateTextGlossaryConfig.newBuilder()
                        .setGlossary(String.format("%s/glossaries/%s", parent, GLOSSARY_ID))
                        .build();

                requestBuilder.setGlossaryConfig(glossaryConfig);
                System.out.println("DEBUG V3: Đang dùng glossary cho " + sourceLang);
            }

            TranslateTextResponse response = client.translateText(requestBuilder.build());

            // Ưu tiên trả về bản dịch glossary nếu có
            if (response.getGlossaryTranslationsCount() > 0) {
                return response.getGlossaryTranslations(0).getTranslatedText();
            } else {
                // Nếu không thì trả về bản dịch thường
                return response.getTranslations(0).getTranslatedText();
            }
        }
    }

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

