package ir.aut.ce.ap.classified_ad_backend.repository;

import ir.aut.ce.ap.classified_ad_backend.entity.RatingEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RatingRepository extends JpaRepository<RatingEntity, Long> {

    List<RatingEntity> findBySellerId(Long sellerId);

    boolean existsByBuyerIdAndAdvertisementId(Long buyerId, Long advertisementId);

    Optional<RatingEntity> findByBuyerIdAndAdvertisementId(Long buyerId, Long advertisementId);

    List<RatingEntity> findByAdvertisementId(Long advertisementId);
}