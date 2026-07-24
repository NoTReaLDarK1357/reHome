package ir.aut.ce.ap.frontend.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import ir.aut.ce.ap.frontend.util.SessionManager;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Map;

public class AuthService {

    private static final String BASE_URL = "http://localhost:8080/api/users";
    private final ObjectMapper objectMapper = new ObjectMapper();

    // کلاس کمکی برای برگرداندن نتیجه لاگین همراه با پیام خطا
    public static class LoginResult {
        public boolean success;
        public String message;

        public LoginResult(boolean success, String message) {
            this.success = success;
            this.message = message;
        }
    }

    public static class RegisterResult {
        public boolean success;
        public String errorMessage;

        public RegisterResult(boolean success, String errorMessage) {
            this.success = success;
            this.errorMessage = errorMessage;
        }
    }

    public RegisterResult registerWithMessage(String fullName, String userName, String email, String password, String phone) {
        try {
            URL url = new URL(BASE_URL + "/register");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            conn.setDoOutput(true);

            String jsonInputString = String.format(
                    "{\"fullName\":\"%s\",\"userName\":\"%s\",\"email\":\"%s\",\"password\":\"%s\",\"phone\":\"%s\"}",
                    fullName, userName, email, password, phone
            );

            try (OutputStream os = conn.getOutputStream()) {
                byte[] input = jsonInputString.getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);
            }

            int responseCode = conn.getResponseCode();

            if (responseCode == HttpURLConnection.HTTP_CREATED || responseCode == HttpURLConnection.HTTP_OK) {
                return new RegisterResult(true, null);
            }

            String responseBody = new String(conn.getErrorStream().readAllBytes(), StandardCharsets.UTF_8);
            Map<String, String> errorMap = objectMapper.readValue(responseBody, new TypeReference<Map<String, String>>() {});

            StringBuilder combinedErrorMessage = new StringBuilder();
            if (errorMap.containsKey("message")) {
                combinedErrorMessage.append(errorMap.get("message"));
            } else {
                for (String key : errorMap.keySet()) {
                    if (combinedErrorMessage.length() > 0) combinedErrorMessage.append(". ");
                    combinedErrorMessage.append(errorMap.get(key));
                }
            }
            return new RegisterResult(false, combinedErrorMessage.toString());

        } catch (Exception e) {
            e.printStackTrace();
            return new RegisterResult(false, "Could not connect to server.");
        }
    }

    public LoginResult login(String username, String password) {
        try {
            URL url = new URL(BASE_URL + "/login");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            conn.setDoOutput(true);

            String jsonInputString = String.format("{\"username\":\"%s\",\"password\":\"%s\"}", username, password);

            try (OutputStream os = conn.getOutputStream()) {
                byte[] input = jsonInputString.getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);
            }

            int responseCode = conn.getResponseCode();

            if (responseCode == HttpURLConnection.HTTP_OK) {
                String responseBody = new String(conn.getInputStream().readAllBytes(), StandardCharsets.UTF_8);

                Map<String, Object> jwtResponse = objectMapper.readValue(responseBody, new TypeReference<Map<String, Object>>() {});

                String token = String.valueOf(jwtResponse.get("token"));
                String role = String.valueOf(jwtResponse.get("role"));
                Long userId = Long.valueOf(String.valueOf(jwtResponse.get("userId")));

                // *** تغییر مهم: استفاده از کلید "username" (با حرف کوچک u) ***
                Object usernameObj = jwtResponse.get("username");
                String serverUsername = usernameObj != null ? usernameObj.toString() : "";

                SessionManager.getInstance().saveSession(token, userId, serverUsername, role);
                return new LoginResult(true, null);
            } else {
                String errorBody = new String(conn.getErrorStream().readAllBytes(), StandardCharsets.UTF_8);
                Map<String, String> errorMap = objectMapper.readValue(errorBody, new TypeReference<Map<String, String>>() {});
                String errorMessage = errorMap.getOrDefault("message", "Login failed.");
                return new LoginResult(false, errorMessage);
            }

        } catch (Exception e) {
            e.printStackTrace();
            return new LoginResult(false, "Could not connect to server.");
        }
    }
}