package ir.aut.ce.ap.frontend.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import ir.aut.ce.ap.frontend.exception.ApiException;
import ir.aut.ce.ap.frontend.model.AdminDashboardStats;
import ir.aut.ce.ap.frontend.model.AdminReviewRequest;
import ir.aut.ce.ap.frontend.model.Advertisement;
import ir.aut.ce.ap.frontend.model.User;
import ir.aut.ce.ap.frontend.util.ApiConfig;
import ir.aut.ce.ap.frontend.util.ApiErrorParser;
import ir.aut.ce.ap.frontend.util.SessionManager;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

public class AdminService {

    private final HttpClient client = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper().findAndRegisterModules();

    private HttpRequest.Builder authorizedRequest(String url) {
        return HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Authorization", "Bearer " + SessionManager.getInstance().getToken());
    }

    // ==================== Ads ====================

    public List<Advertisement> getPendingAds() {
        try {
            HttpRequest request = authorizedRequest(ApiConfig.BASE_URL + "/api/ads/admin/pending")
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                return mapper.readValue(response.body(), new TypeReference<List<Advertisement>>() {});
            } else {
                throw new ApiException(ApiErrorParser.extractErrorMessage(response));
            }
        } catch (ApiException e) {
            throw e;
        } catch (Exception e) {
            throw new ApiException("Could not connect to server: " + e.getMessage());
        }
    }

    public void approveAd(Long adId) {
        try {
            HttpRequest request = authorizedRequest(ApiConfig.BASE_URL + "/api/ads/admin/" + adId + "/approve")
                    .PUT(HttpRequest.BodyPublishers.noBody())
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                throw new ApiException(ApiErrorParser.extractErrorMessage(response));
            }
        } catch (ApiException e) {
            throw e;
        } catch (Exception e) {
            throw new ApiException("Could not connect to server: " + e.getMessage());
        }
    }

    public void rejectAd(Long adId, String rejectionReason) {
        try {
            AdminReviewRequest reviewRequest = new AdminReviewRequest("REJECTED", rejectionReason);
            String requestBody = mapper.writeValueAsString(reviewRequest);

            HttpRequest request = authorizedRequest(ApiConfig.BASE_URL + "/api/ads/admin/" + adId + "/reject")
                    .header("Content-Type", "application/json")
                    .PUT(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                throw new ApiException(ApiErrorParser.extractErrorMessage(response));
            }
        } catch (ApiException e) {
            throw e;
        } catch (Exception e) {
            throw new ApiException("Could not connect to server: " + e.getMessage());
        }
    }

    // ==================== Users ====================

    public List<User> getAllUsers() {
        try {
            HttpRequest request = authorizedRequest(ApiConfig.BASE_URL + "/api/users/admin/users")
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                return mapper.readValue(response.body(), new TypeReference<List<User>>() {});
            } else {
                throw new ApiException(ApiErrorParser.extractErrorMessage(response));
            }
        } catch (ApiException e) {
            throw e;
        } catch (Exception e) {
            throw new ApiException("Could not connect to server: " + e.getMessage());
        }
    }

    public void blockUser(Long userId) {
        try {
            HttpRequest request = authorizedRequest(ApiConfig.BASE_URL + "/api/users/admin/users/" + userId + "/block")
                    .PUT(HttpRequest.BodyPublishers.noBody())
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                throw new ApiException(ApiErrorParser.extractErrorMessage(response));
            }
        } catch (ApiException e) {
            throw e;
        } catch (Exception e) {
            throw new ApiException("Could not connect to server: " + e.getMessage());
        }
    }

    public void unblockUser(Long userId) {
        try {
            HttpRequest request = authorizedRequest(ApiConfig.BASE_URL + "/api/users/admin/users/" + userId + "/unblock")
                    .PUT(HttpRequest.BodyPublishers.noBody())
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                throw new ApiException(ApiErrorParser.extractErrorMessage(response));
            }
        } catch (ApiException e) {
            throw e;
        } catch (Exception e) {
            throw new ApiException("Could not connect to server: " + e.getMessage());
        }
    }

    public void deleteUser(Long userId) {
        try {
            HttpRequest request = authorizedRequest(ApiConfig.BASE_URL + "/api/users/admin/users/" + userId)
                    .DELETE()
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 204) {
                throw new ApiException(ApiErrorParser.extractErrorMessage(response));
            }
        } catch (ApiException e) {
            throw e;
        } catch (Exception e) {
            throw new ApiException("Could not connect to server: " + e.getMessage());
        }
    }

    // ==================== Dashboard Stats ====================

    public AdminDashboardStats getDashboardStats() {
        try {
            HttpRequest request = authorizedRequest(ApiConfig.BASE_URL + "/api/admin/stats")
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                return mapper.readValue(response.body(), AdminDashboardStats.class);
            } else {
                throw new ApiException(ApiErrorParser.extractErrorMessage(response));
            }
        } catch (ApiException e) {
            throw e;
        } catch (Exception e) {
            throw new ApiException("Could not connect to server: " + e.getMessage());
        }
    }
}