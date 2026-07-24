package ir.aut.ce.ap.frontend.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import ir.aut.ce.ap.frontend.exception.ApiException;
import ir.aut.ce.ap.frontend.model.Advertisement;
import ir.aut.ce.ap.frontend.util.ApiConfig;
import ir.aut.ce.ap.frontend.util.SessionManager;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

public class FavoriteService {

    private final HttpClient client = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper().findAndRegisterModules();

    private HttpRequest.Builder authorizedRequest(String url) {
        return HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Authorization", "Bearer " + SessionManager.getInstance().getToken());
    }

    public void addFavorite(Long adId) {
        try {
            HttpRequest request = authorizedRequest(ApiConfig.BASE_URL + "/api/favorites/" + adId)
                    .POST(HttpRequest.BodyPublishers.noBody())
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 201) {
                throw new ApiException("Failed to add favorite: status code " + response.statusCode());
            }
        } catch (ApiException e) {
            throw e;
        } catch (Exception e) {
            throw new ApiException("Could not connect to server: " + e.getMessage());
        }
    }

    public void removeFavorite(Long adId) {
        try {
            HttpRequest request = authorizedRequest(ApiConfig.BASE_URL + "/api/favorites/" + adId)
                    .DELETE()
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 204) {
                throw new ApiException("Failed to remove favorite: status code " + response.statusCode());
            }
        } catch (ApiException e) {
            throw e;
        } catch (Exception e) {
            throw new ApiException("Could not connect to server: " + e.getMessage());
        }
    }

    public List<Advertisement> getUserFavorites() {
        try {
            HttpRequest request = authorizedRequest(ApiConfig.BASE_URL + "/api/favorites")
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                return mapper.readValue(response.body(), new TypeReference<List<Advertisement>>() {});
            } else {
                throw new ApiException("Failed to fetch favorites: status code " + response.statusCode());
            }
        } catch (ApiException e) {
            throw e;
        } catch (Exception e) {
            throw new ApiException("Could not connect to server: " + e.getMessage());
        }
    }

    public boolean isFavorite(Long adId) {
        try {
            HttpRequest request = authorizedRequest(ApiConfig.BASE_URL + "/api/favorites/" + adId + "/check")
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                return Boolean.parseBoolean(response.body());
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }
}