package ir.aut.ce.ap.classified_ad_backend.service;

import ir.aut.ce.ap.classified_ad_backend.dto.request.AdCreateRequest;
import ir.aut.ce.ap.classified_ad_backend.dto.request.AdEditRequest;
import ir.aut.ce.ap.classified_ad_backend.dto.request.SearchRequest;
import ir.aut.ce.ap.classified_ad_backend.dto.response.AdDetailResponse;
import ir.aut.ce.ap.classified_ad_backend.dto.response.AdSummaryResponse;
import ir.aut.ce.ap.classified_ad_backend.dto.response.ImageUploadResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface AdvertisementService {

    // ----- User Operations -----
    List<ImageUploadResponse> addImagesToAd(Long adId, List<MultipartFile> images, Long userId);
    AdDetailResponse createAd(AdCreateRequest request, Long userId);
    AdDetailResponse getAdById(Long adId, Long currentUserId);
    List<AdSummaryResponse> getAllActiveAds();
    List<AdSummaryResponse> getUserAds(Long userId);
    AdDetailResponse updateAd(Long adId, Long userId, AdEditRequest request);
    void deleteAd(Long adId, Long userId);
    void changeAdStatusToSold(Long adId, Long userId);
    List<AdSummaryResponse> searchAds(SearchRequest searchRequest);

    // ----- Admin Operations -----
    List<AdSummaryResponse> getPendingAds(Long adminUserId);
    void approveAd(Long adId, Long adminUserId);
    void rejectAd(Long adId, Long adminUserId, String rejectionReason);

    // *** متد جدید: دریافت تمام آگهی‌ها برای ادمین ***
    List<AdSummaryResponse> getAllAdsForAdmin(Long adminUserId);
}