package ir.aut.ce.ap.classified_ad_backend.service;

import ir.aut.ce.ap.classified_ad_backend.dto.request.MessageRequest;
import ir.aut.ce.ap.classified_ad_backend.dto.response.MessageResponse;
import ir.aut.ce.ap.classified_ad_backend.entity.ConversationEntity;
import ir.aut.ce.ap.classified_ad_backend.entity.MessageEntity;
import ir.aut.ce.ap.classified_ad_backend.entity.UserEntity;
import ir.aut.ce.ap.classified_ad_backend.exception.UnauthorizedException;
import ir.aut.ce.ap.classified_ad_backend.exception.ValidationException;
import ir.aut.ce.ap.classified_ad_backend.repository.ConversationRepository;
import ir.aut.ce.ap.classified_ad_backend.repository.MessageRepository;
import ir.aut.ce.ap.classified_ad_backend.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class MessageServiceImpl implements MessageService {

    private final MessageRepository messageRepository;
    private final ConversationRepository conversationRepository;
    private final UserRepository userRepository;

    public MessageServiceImpl(MessageRepository messageRepository,
                              ConversationRepository conversationRepository,
                              UserRepository userRepository) {
        this.messageRepository = messageRepository;
        this.conversationRepository = conversationRepository;
        this.userRepository = userRepository;
    }

    // *** تغییر: readOnly = true حذف شد تا تغییرات ذخیره شوند ***
    @Override
    @Transactional
    public List<MessageResponse> getMessagesByConversation(Long conversationId, Long userId) {
        ConversationEntity conv = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new ValidationException("Conversation not found"));

        if (!conv.getBuyer().getId().equals(userId) && !conv.getSeller().getId().equals(userId)) {
            throw new UnauthorizedException("You are not part of this conversation");
        }

        List<MessageEntity> messages = messageRepository.findByConversationIdOrderBySentAtAsc(conversationId);

        // علامت‌گذاری پیام‌های خوانده‌نشده (فقط برای پیام‌های کاربر مقابل)
        messages.stream()
                .filter(msg -> !msg.getSender().getId().equals(userId) && !msg.isRead())
                .forEach(msg -> msg.setRead(true));
        messageRepository.saveAll(messages);

        return messages.stream()
                .map(MessageResponse::new)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public MessageResponse sendMessage(MessageRequest request, Long userId) {
        ConversationEntity conv = conversationRepository.findById(request.getConversationId())
                .orElseThrow(() -> new ValidationException("Conversation not found"));

        if (!conv.getBuyer().getId().equals(userId) && !conv.getSeller().getId().equals(userId)) {
            throw new UnauthorizedException("You are not part of this conversation");
        }

        UserEntity sender = userRepository.findById(userId)
                .orElseThrow(() -> new ValidationException("Sender not found"));

        MessageEntity message = new MessageEntity(request.getContent(), conv, sender);
        // پیام جدید read = false است

        MessageEntity savedMessage = messageRepository.save(message);

        return new MessageResponse(savedMessage);
    }
}