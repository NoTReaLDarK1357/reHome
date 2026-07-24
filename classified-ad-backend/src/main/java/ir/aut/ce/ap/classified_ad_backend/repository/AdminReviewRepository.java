package ir.aut.ce.ap.classified_ad_backend.repository;

import ir.aut.ce.ap.classified_ad_backend.entity.AdminReviewEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AdminReviewRepository extends JpaRepository<AdminReviewEntity, Long> {

    Optional<AdminReviewEntity> findByAdvertisementId(Long advertisementId);
}