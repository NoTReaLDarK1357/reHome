package ir.aut.ce.ap.frontend.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import ir.aut.ce.ap.frontend.exception.ApiException;
import ir.aut.ce.ap.frontend.model.User;
import ir.aut.ce.ap.frontend.util.ApiConfig;
import ir.aut.ce.ap.frontend.util.SessionManager;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class UserService {

    private final HttpClient client = HttpClient.newHttpClient();

    // findAndRegisterModules() auto-detects JavaTimeModule on the classpath,
    // which is required to deserialize LocalDateTime fields (createdAt, updatedAt).
    private final ObjectMapper mapper = new ObjectMapper().findAndRegisterModules();

    public User getProfile() {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(ApiConfig.BASE_URL + "/api/users/profile"))
                    .header("Authorization", "Bearer " + SessionManager.getInstance().getToken())
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                return mapper.readValue(response.body(), User.class);
            } else {
                throw new ApiException("Failed to fetch profile: status code " + response.statusCode());
            }
        } catch (ApiException e) {
            throw e;
        } catch (Exception e) {
            throw new ApiException("Could not connect to server: " + e.getMessage());
        }
    }
}