package ir.aut.ce.ap.classified_ad_backend.service;

import ir.aut.ce.ap.classified_ad_backend.dto.request.StartConversationRequest;
import ir.aut.ce.ap.classified_ad_backend.dto.response.ConversationResponse;

import java.util.List;

public interface ConversationService {

    ConversationResponse startConversation(StartConversationRequest request, Long buyerId);

    List<ConversationResponse> getUserConversations(Long userId);

    ConversationResponse getConversationById(Long conversationId, Long userId);

    // ✅ متد جدید حذف چت که به اینترفیس اضافه شد
    void deleteConversation(Long conversationId, Long userId);
}