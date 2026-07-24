package ir.aut.ce.ap.classified_ad_backend.service;

import ir.aut.ce.ap.classified_ad_backend.dto.request.StartConversationRequest;
import ir.aut.ce.ap.classified_ad_backend.dto.response.ConversationResponse;
import ir.aut.ce.ap.classified_ad_backend.entity.AdvertisementEntity;
import ir.aut.ce.ap.classified_ad_backend.entity.ConversationEntity;
import ir.aut.ce.ap.classified_ad_backend.entity.MessageEntity;
import ir.aut.ce.ap.classified_ad_backend.entity.UserEntity;
import ir.aut.ce.ap.classified_ad_backend.entity.enums.UserStatusEnum;
import ir.aut.ce.ap.classified_ad_backend.exception.UnauthorizedException;
import ir.aut.ce.ap.classified_ad_backend.exception.ValidationException;
import ir.aut.ce.ap.classified_ad_backend.repository.AdvertisementRepository;
import ir.aut.ce.ap.classified_ad_backend.repository.ConversationRepository;
import ir.aut.ce.ap.classified_ad_backend.repository.MessageRepository;
import ir.aut.ce.ap.classified_ad_backend.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ConversationServiceImpl implements ConversationService {

    private final ConversationRepository conversationRepository;
    private final MessageRepository messageRepository;
    private final UserRepository userRepository;
    private final AdvertisementRepository advertisementRepository;

    public ConversationServiceImpl(ConversationRepository conversationRepository,
                                   MessageRepository messageRepository,
                                   UserRepository userRepository,
                                   AdvertisementRepository advertisementRepository) {
        this.conversationRepository = conversationRepository;
        this.messageRepository = messageRepository;
        this.userRepository = userRepository;
        this.advertisementRepository = advertisementRepository;
    }

    private UserEntity getUserEntity(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ValidationException("User not found"));
    }

    private void validateUserNotDeleted(UserEntity user) {
        if (user.getStatus() == UserStatusEnum.DELETED) {
            throw new ValidationException("User account has been deleted");
        }
    }

    @Override
    @Transactional
    public ConversationResponse startConversation(StartConversationRequest request, Long buyerId) {
        UserEntity buyer = getUserEntity(buyerId);
        validateUserNotDeleted(buyer);

        AdvertisementEntity ad = advertisementRepository.findById(request.getAdvertisementId())
                .orElseThrow(() -> new ValidationException("Advertisement not found"));

        UserEntity seller = ad.getOwner();

        if (buyerId.equals(seller.getId())) {
            throw new ValidationException("You cannot start a conversation with yourself");
        }

        return conversationRepository
                .findByAdvertisementIdAndBuyerIdAndSellerId(ad.getId(), buyerId, seller.getId())
                .map(conv -> {
                    MessageEntity message = new MessageEntity(request.getFirstMessage(), conv, buyer);
                    message.setRead(true); // پیام خود کاربر بلافاصله خوانده‌شده محسوب می‌شود
                    messageRepository.save(message);
                    return new ConversationResponse(conv, buyerId, 0); // تازه شروع شده، تعداد خوانده‌نشده = 0
                })
                .orElseGet(() -> {
                    ConversationEntity newConv = new ConversationEntity(ad, buyer, seller);
                    ConversationEntity savedConv = conversationRepository.save(newConv);
                    MessageEntity message = new MessageEntity(request.getFirstMessage(), savedConv, buyer);
                    message.setRead(true);
                    messageRepository.save(message);
                    return new ConversationResponse(savedConv, buyerId, 0);
                });
    }

    @Override
    @Transactional(readOnly = true)
    public List<ConversationResponse> getUserConversations(Long userId) {
        UserEntity user = getUserEntity(userId);
        validateUserNotDeleted(user);

        List<ConversationEntity> conversations = conversationRepository.findByBuyerIdOrSellerId(userId, userId);

        return conversations.stream()
                .map(conv -> {
                    // *** اصلاح شده: استفاده از نام متد صحیح موجود در Repository ***
                    long unreadCount = messageRepository.countByConversationIdAndSenderIdNotAndReadFalse(conv.getId(), userId);
                    return new ConversationResponse(conv, userId, unreadCount);
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public ConversationResponse getConversationById(Long conversationId, Long userId) {
        ConversationEntity conv = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new ValidationException("Conversation not found"));
        if (!conv.getBuyer().getId().equals(userId) && !conv.getSeller().getId().equals(userId)) {
            throw new UnauthorizedException("You are not part of this conversation");
        }
        // *** اصلاح شده: استفاده از نام متد صحیح موجود در Repository ***
        long unreadCount = messageRepository.countByConversationIdAndSenderIdNotAndReadFalse(conversationId, userId);
        return new ConversationResponse(conv, userId, unreadCount);
    }

    @Override
    @Transactional
    public void deleteConversation(Long conversationId, Long userId) {
        ConversationEntity conv = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new ValidationException("Conversation not found"));

        if (!conv.getBuyer().getId().equals(userId) && !conv.getSeller().getId().equals(userId)) {
            throw new UnauthorizedException("You are not allowed to delete this conversation");
        }

        messageRepository.deleteByConversationId(conversationId);
        conversationRepository.delete(conv);
    }
}