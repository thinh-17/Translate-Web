package Servlet;

import java.io.IOException;
import java.io.InputStream;

import com.google.api.gax.core.FixedCredentialsProvider;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.texttospeech.v1.*;
import com.google.protobuf.ByteString;

import javax.servlet.ServletException;
import javax.servlet.ServletOutputStream;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/speak")
public class TextToSpeechServlet extends HttpServlet {

    private final String PROJECT_ID = System.getenv("GOOGLE_PROJECT_ID");
    private TextToSpeechClient ttsClient;

    @Override
    public void init() throws ServletException {
        try {
            InputStream credentialsStream = getClass().getClassLoader().getResourceAsStream("service.json");
            if (credentialsStream == null) {
                throw new IOException("LỖI: Không tìm thấy tệp 'service.json' trong resources.");
            }

            GoogleCredentials creds = GoogleCredentials.fromStream(credentialsStream);
            System.out.println("DEBUG TTS: Đã tải credentials từ tệp service.json.");

            TextToSpeechSettings settings = TextToSpeechSettings.newBuilder()
                    .setCredentialsProvider(FixedCredentialsProvider.create(creds))
                    .build();

            this.ttsClient = TextToSpeechClient.create(settings);
            System.out.println("DEBUG TTS: Google TextToSpeechClient đã sẵn sàng.");

        } catch (IOException e) {
            throw new ServletException("Không thể khởi tạo TextToSpeechClient", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String text = request.getParameter("text");
        String langCode = request.getParameter("lang");

        if (text == null || text.trim().isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Không có văn bản để đọc.");
            return;
        }

        try {
            SynthesisInput input = SynthesisInput.newBuilder().setText(text).build();

            VoiceSelectionParams voice = VoiceSelectionParams.newBuilder()
                    .setLanguageCode(getGoogleLanguageCode(langCode))
                    .build();

            AudioConfig audioConfig = AudioConfig.newBuilder()
                    .setAudioEncoding(AudioEncoding.MP3)
                    .build();

            SynthesizeSpeechResponse ttsResponse = ttsClient.synthesizeSpeech(input, voice, audioConfig);
            ByteString audioContents = ttsResponse.getAudioContent();

            response.setContentType("audio/mpeg");
            response.setContentLength(audioContents.size());

            ServletOutputStream outputStream = response.getOutputStream();
            outputStream.write(audioContents.toByteArray());
            outputStream.flush();
            outputStream.close();

        } catch (Exception e) {
            System.err.println("Lỗi Text-to-Speech: " + e.getMessage());
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Lỗi khi tổng hợp giọng nói.");
        }
    }

    private String getGoogleLanguageCode(String simpleCode) {
        switch (simpleCode) {
            case "vi": return "vi-VN";
            case "en": return "en-US";
            case "ja": return "ja-JP";
            case "ko": return "ko-KR";
            case "es": return "es-ES";
            case "fr": return "fr-FR";
            default: return "en-US";
        }
    }

    @Override
    public void destroy() {
        if (ttsClient != null) {
            ttsClient.close();
        }
    }
}