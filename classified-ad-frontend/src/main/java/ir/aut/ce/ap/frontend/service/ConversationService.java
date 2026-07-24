package ir.aut.ce.ap.frontend.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import ir.aut.ce.ap.frontend.exception.ApiException;
import ir.aut.ce.ap.frontend.model.Conversation;
import ir.aut.ce.ap.frontend.model.StartConversationRequest;
import ir.aut.ce.ap.frontend.util.ApiConfig;
import ir.aut.ce.ap.frontend.util.ApiErrorParser;
import ir.aut.ce.ap.frontend.util.SessionManager;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

public class ConversationService {

    private final HttpClient client = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper().findAndRegisterModules();

    private HttpRequest.Builder authorizedRequest(String url) {
        return HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Authorization", "Bearer " + SessionManager.getInstance().getToken());
    }

    public Conversation startConversation(Long advertisementId, String firstMessage) {
        try {
            StartConversationRequest requestBody = new StartConversationRequest(advertisementId, firstMessage);
            String jsonBody = mapper.writeValueAsString(requestBody);

            HttpRequest request = authorizedRequest(ApiConfig.BASE_URL + "/api/conversations")
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 201) {
                return mapper.readValue(response.body(), Conversation.class);
            } else {
                throw new ApiException(ApiErrorParser.extractErrorMessage(response));
            }
        } catch (ApiException e) {
            throw e;
        } catch (Exception e) {
            throw new ApiException("Could not connect to server: " + e.getMessage());
        }
    }

    public List<Conversation> getUserConversations() {
        try {
            HttpRequest request = authorizedRequest(ApiConfig.BASE_URL + "/api/conversations")
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                return mapper.readValue(response.body(), new TypeReference<List<Conversation>>() {});
            } else {
                throw new ApiException(ApiErrorParser.extractErrorMessage(response));
            }
        } catch (ApiException e) {
            throw e;
        } catch (Exception e) {
            throw new ApiException("Could not connect to server: " + e.getMessage());
        }
    }

    public Conversation getConversationById(Long conversationId) {
        try {
            HttpRequest request = authorizedRequest(ApiConfig.BASE_URL + "/api/conversations/" + conversationId)
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                return mapper.readValue(response.body(), Conversation.class);
            } else {
                throw new ApiException(ApiErrorParser.extractErrorMessage(response));
            }
        } catch (ApiException e) {
            throw e;
        } catch (Exception e) {
            throw new ApiException("Could not connect to server: " + e.getMessage());
        }
    }

    public void deleteConversation(Long conversationId) throws ApiException {
        try {
            HttpRequest request = authorizedRequest(ApiConfig.BASE_URL + "/api/conversations/" + conversationId)
                    .DELETE()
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
}