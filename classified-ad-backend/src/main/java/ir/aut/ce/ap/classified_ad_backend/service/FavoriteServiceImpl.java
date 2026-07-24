package ir.aut.ce.ap.classified_ad_backend.service;

import ir.aut.ce.ap.classified_ad_backend.dto.response.AdSummaryResponse;
import ir.aut.ce.ap.classified_ad_backend.entity.AdvertisementEntity;
import ir.aut.ce.ap.classified_ad_backend.entity.FavoriteEntity;
import ir.aut.ce.ap.classified_ad_backend.entity.UserEntity;
import ir.aut.ce.ap.classified_ad_backend.entity.enums.AdStatusEnum;
import ir.aut.ce.ap.classified_ad_backend.entity.enums.UserStatusEnum;
import ir.aut.ce.ap.classified_ad_backend.exception.UnauthorizedException;
import ir.aut.ce.ap.classified_ad_backend.exception.ValidationException;
import ir.aut.ce.ap.classified_ad_backend.repository.AdvertisementRepository;
import ir.aut.ce.ap.classified_ad_backend.repository.FavoriteRepository;
import ir.aut.ce.ap.classified_ad_backend.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class FavoriteServiceImpl implements FavoriteService {

    private final FavoriteRepository favoriteRepository;
    private final UserRepository userRepository;
    private final AdvertisementRepository advertisementRepository;

    public FavoriteServiceImpl(FavoriteRepository favoriteRepository,
                               UserRepository userRepository,
                               AdvertisementRepository advertisementRepository) {
        this.favoriteRepository = favoriteRepository;
        this.userRepository = userRepository;
        this.advertisementRepository = advertisementRepository;
    }

    private UserEntity getUserEntity(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ValidationException("User not found"));
    }

    private AdvertisementEntity getAdvertisementEntity(Long adId) {
        return advertisementRepository.findById(adId)
                .orElseThrow(() -> new ValidationException("Advertisement not found"));
    }

    private void validateUserNotDeletedOrBlocked(UserEntity user) {
        if (user.getStatus() == UserStatusEnum.DELETED || user.getStatus() == UserStatusEnum.BLOCKED) {
            throw new UnauthorizedException("User account is not active");
        }
    }

    private String getMainImagePath(AdvertisementEntity ad) {
        if (ad.getImages() != null && !ad.getImages().isEmpty()) {
            return ad.getImages().get(0).getImagePath();
        }
        return null;
    }

    @Override
    @Transactional
    public void addFavorite(Long adId, Long userId) {
        UserEntity user = getUserEntity(userId);
        validateUserNotDeletedOrBlocked(user);

        AdvertisementEntity ad = getAdvertisementEntity(adId);

        if (ad.getStatus() != AdStatusEnum.ACTIVE) {
            throw new ValidationException("Only active advertisements can be favorited");
        }

        if (favoriteRepository.existsByUserIdAndAdvertisementId(userId, adId)) {
            throw new ValidationException("Advertisement already in favorites");
        }

        FavoriteEntity favorite = new FavoriteEntity(user, ad);
        favoriteRepository.save(favorite);
    }

    @Override
    @Transactional
    public void removeFavorite(Long adId, Long userId) {
        FavoriteEntity favorite = favoriteRepository.findByUserIdAndAdvertisementId(userId, adId)
                .orElseThrow(() -> new ValidationException("Favorite not found"));
        favoriteRepository.delete(favorite);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AdSummaryResponse> getUserFavorites(Long userId) {
        getUserEntity(userId);
        return favoriteRepository.findByUserId(userId).stream()
                .map(FavoriteEntity::getAdvertisement)
                .map(ad -> new AdSummaryResponse(ad, getMainImagePath(ad)))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isFavorite(Long adId, Long userId) {
        return favoriteRepository.existsByUserIdAndAdvertisementId(userId, adId);
    }
}