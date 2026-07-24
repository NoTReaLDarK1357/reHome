package ir.aut.ce.ap.classified_ad_backend.service;

import ir.aut.ce.ap.classified_ad_backend.dto.response.AdminStatsResponse;
import ir.aut.ce.ap.classified_ad_backend.entity.AdminReviewEntity;
import ir.aut.ce.ap.classified_ad_backend.entity.enums.AdStatusEnum;

public interface AdminReviewService {

    AdminReviewEntity saveReview(Long adId, Long adminId, AdStatusEnum decision, String rejectionReason);

    AdminReviewEntity getReviewByAdId(Long adId);

    AdminStatsResponse getStats();
}