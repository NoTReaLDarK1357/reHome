package ir.aut.ce.ap.classified_ad_backend.repository;

import ir.aut.ce.ap.classified_ad_backend.entity.ConversationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ConversationRepository extends JpaRepository<ConversationEntity, Long> {

    List<ConversationEntity> findByAdvertisementId(Long advertisementId);

    Optional<ConversationEntity> findByAdvertisementIdAndBuyerIdAndSellerId(Long advertisementId, Long buyerId, Long sellerId);

    // ✅ این خط را اضافه کنید (برای پیدا کردن چت‌های خریدار یا فروشنده)
    List<ConversationEntity> findByBuyerIdOrSellerId(Long buyerId, Long sellerId);

    List<ConversationEntity> findByBuyerId(Long buyerId);

    List<ConversationEntity> findBySellerId(Long sellerId);
}