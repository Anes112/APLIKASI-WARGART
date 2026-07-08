public class AppConfig {

    private static final String DEFAULT_API_BASE_URL = "https://your-api-domain.example/";
    private static final String DEFAULT_UPLOAD_TOKEN = "";

    public static String apiBaseUrl() {
        String env = read("WARGART_API_BASE_URL", "wargart.apiBaseUrl");
        String value = (env == null || env.isBlank()) ? DEFAULT_API_BASE_URL : env.trim();
        return value.endsWith("/") ? value : value + "/";
    }

    public static String apiUrl(String relativePath) {
        return apiBaseUrl() + relativePath.replaceFirst("^/+", "");
    }

    public static String publicFileUrl(String relativePath) {
        if (relativePath == null || relativePath.isBlank()) {
            return apiBaseUrl();
        }
        if (relativePath.startsWith("http://") || relativePath.startsWith("https://")) {
            return relativePath;
        }
        return apiUrl(relativePath);
    }

    public static String uploadToken() {
        String token = read("WARGART_UPLOAD_TOKEN", "wargart.uploadToken");
        return (token == null || token.isBlank()) ? DEFAULT_UPLOAD_TOKEN : token.trim();
    }

    public static String dbHost() {
        return fallback(read("WARGART_DB_HOST", "wargart.dbHost"), "127.0.0.1");
    }

    public static String dbPort() {
        return fallback(read("WARGART_DB_PORT", "wargart.dbPort"), "3306");
    }

    public static String dbName() {
        return fallback(read("WARGART_DB_NAME", "wargart.dbName"), "railway");
    }

    public static String dbUser() {
        return fallback(read("WARGART_DB_USER", "wargart.dbUser"), "root");
    }

    public static String dbPassword() {
        return fallback(read("WARGART_DB_PASS", "wargart.dbPass"), "");
    }

    private static String read(String envKey, String propertyKey) {
        String env = System.getenv(envKey);
        if (env != null && !env.isBlank()) {
            return env;
        }
        return System.getProperty(propertyKey);
    }

    private static String fallback(String value, String fallback) {
        return (value == null || value.isBlank()) ? fallback : value.trim();
    }
}
