package ir.aut.ce.ap.classified_ad_backend.service;

import ir.aut.ce.ap.classified_ad_backend.dto.request.RatingRequest;
import ir.aut.ce.ap.classified_ad_backend.dto.response.RatingResponse;

import java.util.List;

public interface RatingService {

    RatingResponse createRating(RatingRequest request, Long buyerId);

    List<RatingResponse> getRatingsBySeller(Long sellerId);

    List<RatingResponse> getRatingsByAdvertisement(Long advertisementId);

    Double getAverageRatingForSeller(Long sellerId);

    Long getRatingCountForSeller(Long sellerId);

    boolean hasUserRatedAdvertisement(Long buyerId, Long advertisementId);
}