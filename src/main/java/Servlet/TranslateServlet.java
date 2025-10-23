package Servlet;

import Model.Language;
import com.google.api.gax.core.FixedCredentialsProvider;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.translate.v3.TranslateTextGlossaryConfig;
import com.google.cloud.translate.v3.TranslateTextRequest;
import com.google.cloud.translate.v3.TranslateTextResponse;
import com.google.cloud.translate.v3.TranslationServiceClient;
import com.google.cloud.translate.v3.TranslationServiceSettings;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import org.json.JSONArray;
import org.json.JSONObject;

@WebServlet({"/translate"})
public class TranslateServlet extends HttpServlet {
    private final String V2_API_KEY = System.getenv("TRANSLATE_V2_API_KEY");
    private final String PROJECT_ID = System.getenv("GOOGLE_PROJECT_ID");
    private final String GLOSSARY_ID = System.getenv("GOOGLE_GLOSSARY_ID");

    public TranslateServlet() {
        if (this.V2_API_KEY != null && !this.V2_API_KEY.isEmpty()) {
            if (this.PROJECT_ID != null && !this.PROJECT_ID.isEmpty()) {
                if (this.GLOSSARY_ID == null || this.GLOSSARY_ID.isEmpty()) {
                    throw new RuntimeException("LỖI CẤU HÌNH: Biến môi trường 'GOOGLE_GLOSSARY_ID' chưa được set.");
                }
            } else {
                throw new RuntimeException("LỖI CẤU HÌNH: Biến môi trường 'GOOGLE_PROJECT_ID' chưa được set.");
            }
        } else {
            throw new RuntimeException("LỖI CẤU HÌNH: Biến môi trường 'TRANSLATE_V2_API_KEY' chưa được set.");
        }
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        try {
            List<Language> languages = this.getSupportedLanguages("vi");
            request.setAttribute("supportedLanguages", languages);
        } catch (Exception var4) {
            request.setAttribute("langError", "Lỗi khi tải danh sách ngôn ngữ: " + var4.getMessage());
            System.err.println("Lỗi tải ngôn ngữ: " + var4.getMessage());
        }

        request.setAttribute("sourceLang", "en");
        request.setAttribute("targetLang", "vi");
        RequestDispatcher dispatcher = request.getRequestDispatcher("index.jsp");
        dispatcher.forward(request, response);
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");
        HttpSession session = request.getSession(false);
        String sourceText = request.getParameter("sourceText");
        String sourceLang = request.getParameter("sourceLang");
        String targetLang = request.getParameter("targetLang");
        String translatedText = "";

        try {
            if (sourceText != null && !sourceText.trim().isEmpty()) {
                if (session != null && session.getAttribute("user") != null) {
                    System.out.println("DEBUG: Đang chạy V3 GLOSSARY (Đã đăng nhập)");
                    translatedText = this.translateWithV3Glossary(sourceText, sourceLang, targetLang);
                } else {
                    System.out.println("DEBUG: Đang chạy V2 (Không đăng nhập)");
                    translatedText = this.translateWithV2(sourceText, sourceLang, targetLang);
                }
            } else {
                translatedText = "";
            }
        } catch (Exception var10) {
            translatedText = "⚠️ Lỗi dịch: " + var10.getMessage();
            var10.printStackTrace();
        }

        try {
            List<Language> languages = this.getSupportedLanguages("vi");
            request.setAttribute("supportedLanguages", languages);
        } catch (Exception var9) {
            request.setAttribute("langError", "Lỗi khi tải danh sách ngôn ngữ: " + var9.getMessage());
            System.err.println("Lỗi tải ngôn ngữ: " + var9.getMessage());
        }

        request.setAttribute("translatedText", translatedText);
        request.setAttribute("sourceText", sourceText);
        request.setAttribute("sourceLang", sourceLang);
        request.setAttribute("targetLang", targetLang);
        request.getRequestDispatcher("index.jsp").forward(request, response);
    }

    private String translateWithV2(String text, String source, String target) throws IOException {
        String apiUrl = "https://translation.googleapis.com/language/translate/v2?key=" + this.V2_API_KEY;
        JSONObject requestBody = new JSONObject();
        requestBody.put("q", text);
        requestBody.put("target", target);
        if (!"auto".equals(source)) {
            requestBody.put("source", source);
        }

        URL url = new URL(apiUrl);
        HttpURLConnection conn = (HttpURLConnection)url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
        conn.setDoOutput(true);
        OutputStream os = conn.getOutputStream();

        try {
            os.write(requestBody.toString().getBytes(StandardCharsets.UTF_8));
        } catch (Throwable var16) {
            if (os != null) {
                try {
                    os.close();
                } catch (Throwable var15) {
                    var16.addSuppressed(var15);
                }
            }

            throw var16;
        }

        if (os != null) {
            os.close();
        }

        int responseCode = conn.getResponseCode();
        InputStream inputStream = responseCode == 200 ? conn.getInputStream() : conn.getErrorStream();
        BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();

        String line;
        while((line = reader.readLine()) != null) {
            sb.append(line);
        }

        reader.close();
        JSONObject json = new JSONObject(sb.toString());
        if (responseCode != 200) {
            String errorMessage = json.getJSONObject("error").getString("message");
            throw new IOException("Lỗi API V2: " + errorMessage);
        } else {
            return json.getJSONObject("data").getJSONArray("translations").getJSONObject(0).getString("translatedText");
        }
    }

    private String translateWithV3Glossary(String text, String sourceLang, String targetLang) throws IOException {
        InputStream credentialsStream = this.getClass().getClassLoader().getResourceAsStream("service.json");
        if (credentialsStream == null) {
            throw new IOException("LỖI: Không tìm thấy tệp 'service.json' trong resources. Hãy đảm bảo bạn đã đặt nó trong 'src/main/resources'.");
        } else {
            GoogleCredentials creds = GoogleCredentials.fromStream(credentialsStream);
            System.out.println("DEBUG V3: Đã tải credentials từ tệp service.json trong resources.");
            TranslationServiceSettings settings = ((TranslationServiceSettings.Builder)TranslationServiceSettings.newBuilder().setCredentialsProvider(FixedCredentialsProvider.create(creds))).build();
            TranslationServiceClient client = TranslationServiceClient.create(settings);

            String var11;
            label59: {
                try {
                    String parent = String.format("projects/%s/locations/global", this.PROJECT_ID);
                    TranslateTextRequest.Builder requestBuilder = TranslateTextRequest.newBuilder().setParent(parent).setTargetLanguageCode(targetLang).addContents(text);
                    if ("auto".equals(sourceLang)) {
                        System.out.println("DEBUG V3: Phát hiện 'auto', bỏ qua glossary.");
                    } else {
                        requestBuilder.setSourceLanguageCode(sourceLang);
                        if ("en".equals(sourceLang) && "vi".equals(targetLang)) {
                            TranslateTextGlossaryConfig glossaryConfig = TranslateTextGlossaryConfig.newBuilder().setGlossary(String.format("%s/glossaries/%s", parent, this.GLOSSARY_ID)).build();
                            requestBuilder.setGlossaryConfig(glossaryConfig);
                            System.out.println("DEBUG V3: Đang dùng glossary cho " + sourceLang);
                        } else {
                            System.out.println("DEBUG V3: Bỏ qua glossary vì không đúng cặp ngôn ngữ (chỉ hỗ trợ en-vi).");
                        }
                    }

                    TranslateTextResponse response = client.translateText(requestBuilder.build());
                    if (response.getGlossaryTranslationsCount() > 0) {
                        var11 = response.getGlossaryTranslations(0).getTranslatedText();
                        break label59;
                    }

                    var11 = response.getTranslations(0).getTranslatedText();
                } catch (Throwable var13) {
                    if (client != null) {
                        try {
                            client.close();
                        } catch (Throwable var12) {
                            var13.addSuppressed(var12);
                        }
                    }

                    throw var13;
                }

                if (client != null) {
                    client.close();
                }

                return var11;
            }

            if (client != null) {
                client.close();
            }

            return var11;
        }
    }

    private List<Language> getSupportedLanguages(String targetLangCode) throws Exception {
        List<Language> languages = new ArrayList();
        String apiUrl = "https://translation.googleapis.com/language/translate/v2/languages?key=" + this.V2_API_KEY + "&target=" + targetLangCode;
        URL url = new URL(apiUrl);
        HttpURLConnection conn = (HttpURLConnection)url.openConnection();
        conn.setRequestMethod("GET");
        conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
        int responseCode = conn.getResponseCode();
        InputStream inputStream = responseCode == 200 ? conn.getInputStream() : conn.getErrorStream();
        BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));
        StringBuilder responseBuilder = new StringBuilder();

        String line;
        while((line = reader.readLine()) != null) {
            responseBuilder.append(line);
        }

        reader.close();
        JSONObject jsonResponse = new JSONObject(responseBuilder.toString());
        if (responseCode != 200) {
            String errorMessage = jsonResponse.getJSONObject("error").getString("message");
            throw new IOException("Lỗi API V2 (Lấy ngôn ngữ): " + errorMessage);
        } else {
            JSONArray langArray = jsonResponse.getJSONObject("data").getJSONArray("languages");

            for(int i = 0; i < langArray.length(); ++i) {
                JSONObject langObj = langArray.getJSONObject(i);
                String code = langObj.getString("language");
                String name = langObj.getString("name");
                languages.add(new Language(code, name));
            }

            return languages;
        }
    }
}
