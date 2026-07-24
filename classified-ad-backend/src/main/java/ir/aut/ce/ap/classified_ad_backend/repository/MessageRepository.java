package ir.aut.ce.ap.classified_ad_backend.repository;

import ir.aut.ce.ap.classified_ad_backend.entity.MessageEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<MessageEntity, Long> {

    List<MessageEntity> findByConversationId(Long conversationId);

    List<MessageEntity> findByConversationIdOrderBySentAtAsc(Long conversationId);

    void deleteByConversationId(Long conversationId);

    // *** متد جدید با نام‌گذاری استاندارد Spring Data (بدون نیاز به @Query) ***
    long countByConversationIdAndSenderIdNotAndReadFalse(Long conversationId, Long senderId);
}