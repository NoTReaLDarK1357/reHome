package ir.aut.ce.ap.classified_ad_backend.service;

import ir.aut.ce.ap.classified_ad_backend.dto.response.AdminStatsResponse;
import ir.aut.ce.ap.classified_ad_backend.entity.AdminReviewEntity;
import ir.aut.ce.ap.classified_ad_backend.entity.AdvertisementEntity;
import ir.aut.ce.ap.classified_ad_backend.entity.UserEntity;
import ir.aut.ce.ap.classified_ad_backend.entity.enums.AdStatusEnum;
import ir.aut.ce.ap.classified_ad_backend.entity.enums.UserRoleEnum;
import ir.aut.ce.ap.classified_ad_backend.exception.UnauthorizedException;
import ir.aut.ce.ap.classified_ad_backend.exception.ValidationException;
import ir.aut.ce.ap.classified_ad_backend.repository.AdminReviewRepository;
import ir.aut.ce.ap.classified_ad_backend.repository.AdvertisementRepository;
import ir.aut.ce.ap.classified_ad_backend.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminReviewServiceImpl implements AdminReviewService {

    private final AdminReviewRepository adminReviewRepository;
    private final AdvertisementRepository advertisementRepository;
    private final UserRepository userRepository;

    public AdminReviewServiceImpl(AdminReviewRepository adminReviewRepository,
                                  AdvertisementRepository advertisementRepository,
                                  UserRepository userRepository) {
        this.adminReviewRepository = adminReviewRepository;
        this.advertisementRepository = advertisementRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public AdminReviewEntity saveReview(Long adId, Long adminId, AdStatusEnum decision, String rejectionReason) {
        UserEntity admin = userRepository.findById(adminId)
                .orElseThrow(() -> new ValidationException("Admin not found"));
        if (admin.getRole() != UserRoleEnum.ADMIN) {
            throw new UnauthorizedException("Only administrators can perform this action");
        }

        AdvertisementEntity ad = advertisementRepository.findById(adId)
                .orElseThrow(() -> new ValidationException("Advertisement not found"));

        // *** تغییر مهم: اگر ریویو قبلی وجود داشت، آن را آپدیت کن، نه اینکه خطا بدهی ***
        AdminReviewEntity existingReview = adminReviewRepository.findByAdvertisementId(adId).orElse(null);

        if (existingReview != null) {
            // آپدیت ریویو موجود
            existingReview.setDecision(decision);
            existingReview.setRejectionReason(rejectionReason);
            return adminReviewRepository.save(existingReview);
        } else {
            // ایجاد ریویو جدید
            AdminReviewEntity newReview = new AdminReviewEntity(ad, admin, decision, rejectionReason);
            return adminReviewRepository.save(newReview);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public AdminReviewEntity getReviewByAdId(Long adId) {
        return adminReviewRepository.findByAdvertisementId(adId)
                .orElseThrow(() -> new ValidationException("No review found for this advertisement"));
    }

    @Override
    @Transactional(readOnly = true)
    public AdminStatsResponse getStats() {
        long totalUsers = userRepository.count();
        long totalAds = advertisementRepository.count();
        long pendingAds = advertisementRepository.countByStatus(AdStatusEnum.PENDING);
        long totalAdminReviews = adminReviewRepository.count(); // اینجا شمارش می‌شود

        return new AdminStatsResponse(totalUsers, totalAds, pendingAds, totalAdminReviews);
    }
}