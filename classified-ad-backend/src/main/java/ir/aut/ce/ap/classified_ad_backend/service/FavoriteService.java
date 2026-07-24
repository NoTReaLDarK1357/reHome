package ir.aut.ce.ap.classified_ad_backend.service;

import ir.aut.ce.ap.classified_ad_backend.dto.response.AdSummaryResponse;

import java.util.List;

public interface FavoriteService {

    void addFavorite(Long adId, Long userId);

    void removeFavorite(Long adId, Long userId);

    List<AdSummaryResponse> getUserFavorites(Long userId);

    boolean isFavorite(Long adId, Long userId);
}