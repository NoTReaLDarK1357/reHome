package ir.aut.ce.ap.frontend.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import ir.aut.ce.ap.frontend.exception.ApiException;
import ir.aut.ce.ap.frontend.model.Message;
import ir.aut.ce.ap.frontend.model.MessageRequest;
import ir.aut.ce.ap.frontend.util.ApiConfig;
import ir.aut.ce.ap.frontend.util.SessionManager;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

public class MessageService {

    private final HttpClient client = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper().findAndRegisterModules();

    private HttpRequest.Builder authorizedRequest(String url) {
        return HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Authorization", "Bearer " + SessionManager.getInstance().getToken());
    }

    public Message sendMessage(Long conversationId, String content) {
        try {
            MessageRequest requestBody = new MessageRequest(content, conversationId);
            String jsonBody = mapper.writeValueAsString(requestBody);

            // ✅ آدرس اصلاح شد: /api/chat/messages  ==>  /api/conversations/{conversationId}/messages
            // اما چون در کنترلر بک‌اند conversationId را از مسیر (Path) می‌خوانیم،
            // آدرس صحیح به شکل زیر است:
            HttpRequest request = authorizedRequest(ApiConfig.BASE_URL + "/api/conversations/" + conversationId + "/messages")
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 201) {
                return mapper.readValue(response.body(), Message.class);
            } else {
                throw new ApiException("Failed to send message: status code " + response.statusCode());
            }
        } catch (ApiException e) {
            throw e;
        } catch (Exception e) {
            throw new ApiException("Could not connect to server: " + e.getMessage());
        }
    }

    public List<Message> getMessages(Long conversationId) {
        try {
            // ✅ آدرس اصلاح شد: /api/chat/conversations/...  ==>  /api/conversations/...
            HttpRequest request = authorizedRequest(
                    ApiConfig.BASE_URL + "/api/conversations/" + conversationId + "/messages")
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                return mapper.readValue(response.body(), new TypeReference<List<Message>>() {});
            } else {
                throw new ApiException("Failed to fetch messages: status code " + response.statusCode());
            }
        } catch (ApiException e) {
            throw e;
        } catch (Exception e) {
            throw new ApiException("Could not connect to server: " + e.getMessage());
        }
    }
}