package ir.aut.ce.ap.classified_ad_backend.repository;

import ir.aut.ce.ap.classified_ad_backend.entity.AdvertisementEntity;
import ir.aut.ce.ap.classified_ad_backend.entity.enums.AdStatusEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AdvertisementRepository extends JpaRepository<AdvertisementEntity, Long> {

    List<AdvertisementEntity> findByStatus(AdStatusEnum status);

    long countByStatus(AdStatusEnum status);

    List<AdvertisementEntity> findByOwnerId(Long ownerId);

    Optional<AdvertisementEntity> findByIdAndStatus(Long id, AdStatusEnum status);

    List<AdvertisementEntity> findByStatusAndTitleContainingIgnoreCase(AdStatusEnum status, String keyword);

    List<AdvertisementEntity> findByStatusAndCategoryId(AdStatusEnum status, Long categoryId);

    List<AdvertisementEntity> findByStatusAndCityId(AdStatusEnum status, Long cityId);
}