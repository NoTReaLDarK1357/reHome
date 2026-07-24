package ir.aut.ce.ap.classified_ad_backend.service;

import ir.aut.ce.ap.classified_ad_backend.dto.request.MessageRequest;
import ir.aut.ce.ap.classified_ad_backend.dto.response.MessageResponse;

import java.util.List;

public interface MessageService {

    MessageResponse sendMessage(MessageRequest request, Long senderId);

    List<MessageResponse> getMessagesByConversation(Long conversationId, Long userId);
}