package ir.aut.ce.ap.frontend.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import ir.aut.ce.ap.frontend.exception.ApiException;
import ir.aut.ce.ap.frontend.model.AdCreateRequest;
import ir.aut.ce.ap.frontend.model.AdDetail;
import ir.aut.ce.ap.frontend.model.AdEditRequest;
import ir.aut.ce.ap.frontend.model.Advertisement;
import ir.aut.ce.ap.frontend.model.SearchRequest;
import ir.aut.ce.ap.frontend.util.ApiConfig;
import ir.aut.ce.ap.frontend.util.ApiErrorParser;
import ir.aut.ce.ap.frontend.util.SessionManager;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

public class AdvertisementService {

    private final HttpClient client = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper().findAndRegisterModules();

    public List<Advertisement> getAllActiveAds() {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(ApiConfig.BASE_URL + "/api/ads"))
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

    public List<Advertisement> searchAds(SearchRequest searchRequest) {
        try {
            String requestBody = mapper.writeValueAsString(searchRequest);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(ApiConfig.BASE_URL + "/api/ads/search"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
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

    public AdDetail getAdById(Long adId) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(ApiConfig.BASE_URL + "/api/ads/" + adId))
                    .header("Authorization", "Bearer " + SessionManager.getInstance().getToken())
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                String rawJson = response.body();
                try {
                    return mapper.readValue(rawJson, AdDetail.class);
                } catch (Exception e) {
                    throw new ApiException("Error parsing ad details: " + e.getMessage());
                }
            } else {
                throw new ApiException(ApiErrorParser.extractErrorMessage(response));
            }
        } catch (ApiException e) {
            throw e;
        } catch (Exception e) {
            throw new ApiException("Could not connect to server: " + e.getMessage());
        }
    }

    public AdDetail createAd(AdCreateRequest createRequest) {
        try {
            String requestBody = mapper.writeValueAsString(createRequest);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(ApiConfig.BASE_URL + "/api/ads"))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + SessionManager.getInstance().getToken())
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 201 || response.statusCode() == 200) {
                return mapper.readValue(response.body(), AdDetail.class);
            } else {
                throw new ApiException(ApiErrorParser.extractErrorMessage(response));
            }
        } catch (ApiException e) {
            throw e;
        } catch (Exception e) {
            throw new ApiException("Could not connect to server: " + e.getMessage());
        }
    }

    public List<Advertisement> getMyAds() {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(ApiConfig.BASE_URL + "/api/ads/my-ads"))
                    .header("Authorization", "Bearer " + SessionManager.getInstance().getToken())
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

    public void deleteAd(Long adId) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(ApiConfig.BASE_URL + "/api/ads/" + adId))
                    .header("Authorization", "Bearer " + SessionManager.getInstance().getToken())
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

    public AdDetail updateAd(Long adId, AdEditRequest editRequest) {
        try {
            String requestBody = mapper.writeValueAsString(editRequest);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(ApiConfig.BASE_URL + "/api/ads/" + adId))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + SessionManager.getInstance().getToken())
                    .PUT(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                return mapper.readValue(response.body(), AdDetail.class);
            } else {
                throw new ApiException(ApiErrorParser.extractErrorMessage(response));
            }
        } catch (ApiException e) {
            throw e;
        } catch (Exception e) {
            throw new ApiException("Could not connect to server: " + e.getMessage());
        }
    }

    public void changeAdStatusToSold(Long adId) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(ApiConfig.BASE_URL + "/api/ads/" + adId + "/sold"))
                    .header("Authorization", "Bearer " + SessionManager.getInstance().getToken())
                    .PUT(HttpRequest.BodyPublishers.noBody())
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200 && response.statusCode() != 204) {
                throw new ApiException(ApiErrorParser.extractErrorMessage(response));
            }
        } catch (ApiException e) {
            throw e;
        } catch (Exception e) {
            throw new ApiException("Could not connect to server: " + e.getMessage());
        }
    }

    public List<Advertisement> getAllAdsForAdmin() {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(ApiConfig.BASE_URL + "/api/ads/admin/all"))
                    .header("Authorization", "Bearer " + SessionManager.getInstance().getToken())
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
}