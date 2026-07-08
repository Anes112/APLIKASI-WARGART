import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;

public class RemoteStorageClient {

    public static class UploadedFile {
        public final String fileName;
        public final String filePath;
        public final String fileUrl;

        public UploadedFile(String fileName, String filePath, String fileUrl) {
            this.fileName = fileName;
            this.filePath = filePath;
            this.fileUrl = fileUrl;
        }
    }

    public static UploadedFile uploadGeneratedLetter(Path localFile, String fileName) throws Exception {
        String base64 = Base64.getEncoder().encodeToString(Files.readAllBytes(localFile));
        String body = "{"
            + "\"file_name\":\"" + escapeJson(fileName) + "\","
            + "\"file_base64\":\"" + base64 + "\""
            + "}";

        HttpURLConnection conn = (HttpURLConnection) new URI(AppConfig.apiUrl("upload_generated_letter.php")).toURL().openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json");
        String token = AppConfig.uploadToken();
        if (!token.isBlank()) {
            conn.setRequestProperty("X-Upload-Token", token);
        }
        conn.setDoOutput(true);
        conn.setConnectTimeout(10000);
        conn.setReadTimeout(20000);

        try (OutputStream os = conn.getOutputStream()) {
            os.write(body.getBytes(StandardCharsets.UTF_8));
        }

        int code = conn.getResponseCode();
        BufferedReader br = new BufferedReader(new InputStreamReader(
            code >= 400 ? conn.getErrorStream() : conn.getInputStream(), StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = br.readLine()) != null) sb.append(line);
        br.close();

        if (code >= 400) {
            throw new IllegalStateException("Upload surat gagal. HTTP " + code + ": " + sb);
        }

        String response = sb.toString();
        String filePath = extractValue(response, "file_path");
        String uploadedName = extractValue(response, "file_name");
        String fileUrl = extractValue(response, "file_url");
        if (filePath == null || uploadedName == null) {
            throw new IllegalStateException("Response upload surat tidak valid: " + response);
        }
        return new UploadedFile(uploadedName, filePath, fileUrl != null ? fileUrl : AppConfig.publicFileUrl(filePath));
    }

    private static String extractValue(String json, String key) {
        String search = "\"" + key + "\":";
        int idx = json.indexOf(search);
        if (idx == -1) return null;
        idx += search.length();
        while (idx < json.length() && json.charAt(idx) == ' ') idx++;
        if (idx >= json.length() || json.charAt(idx) != '"') return null;
        int start = idx + 1;
        boolean escaped = false;
        for (int i = start; i < json.length(); i++) {
            char c = json.charAt(i);
            if (escaped) {
                escaped = false;
            } else if (c == '\\') {
                escaped = true;
            } else if (c == '"') {
                return unescapeJson(json.substring(start, i));
            }
        }
        return null;
    }

    private static String escapeJson(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private static String unescapeJson(String value) {
        return value
            .replace("\\\"", "\"")
            .replace("\\\\", "\\")
            .replace("\\n", "\n")
            .replace("\\r", "\r")
            .replace("\\t", "\t");
    }
}
