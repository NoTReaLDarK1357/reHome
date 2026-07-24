package ir.aut.ce.ap.classified_ad_backend.service;

import ir.aut.ce.ap.classified_ad_backend.dto.request.RatingRequest;
import ir.aut.ce.ap.classified_ad_backend.dto.response.RatingResponse;
import ir.aut.ce.ap.classified_ad_backend.entity.AdvertisementEntity;
import ir.aut.ce.ap.classified_ad_backend.entity.RatingEntity;
import ir.aut.ce.ap.classified_ad_backend.entity.UserEntity;
import ir.aut.ce.ap.classified_ad_backend.entity.enums.UserStatusEnum;
import ir.aut.ce.ap.classified_ad_backend.exception.ValidationException;
import ir.aut.ce.ap.classified_ad_backend.repository.AdvertisementRepository;
import ir.aut.ce.ap.classified_ad_backend.repository.RatingRepository;
import ir.aut.ce.ap.classified_ad_backend.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RatingServiceImpl implements RatingService {

    private final RatingRepository ratingRepository;
    private final UserRepository userRepository;
    private final AdvertisementRepository advertisementRepository;

    public RatingServiceImpl(RatingRepository ratingRepository,
                             UserRepository userRepository,
                             AdvertisementRepository advertisementRepository) {
        this.ratingRepository = ratingRepository;
        this.userRepository = userRepository;
        this.advertisementRepository = advertisementRepository;
    }

    private UserEntity getUserEntity(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ValidationException("User not found"));
    }

    private AdvertisementEntity getAdvertisementEntity(Long adId) {
        return advertisementRepository.findById(adId)
                .orElseThrow(() -> new ValidationException("Advertisement not found with id: " + adId));
    }

    private void validateUserNotDeleted(UserEntity user) {
        if (user.getStatus() == UserStatusEnum.DELETED) {
            throw new ValidationException("User account has been deleted");
        }
    }

    // متد کمکی برای محاسبه و ذخیره میانگین در خود آگهی
    private void updateAdvertisementRating(Long adId) {
        List<RatingEntity> ratings = ratingRepository.findByAdvertisementId(adId);
        AdvertisementEntity ad = getAdvertisementEntity(adId);

        int count = ratings.size();
        double avg = 0.0;
        if (count > 0) {
            avg = ratings.stream().mapToInt(RatingEntity::getScore).average().orElse(0.0);
        }

        ad.setAverageRating(avg);
        ad.setRatingCount(count);
        advertisementRepository.save(ad);
    }

    // متد کمکی برای محاسبه و ذخیره میانگین فروشنده (متد جدید)
    private void updateSellerRating(Long sellerId) {
        List<RatingEntity> ratings = ratingRepository.findBySellerId(sellerId);
        UserEntity seller = getUserEntity(sellerId);

        int count = ratings.size();
        double sum = 0.0;
        for (RatingEntity r : ratings) {
            sum += r.getScore();
        }

        double avg = (count > 0) ? sum / count : 0.0;

        seller.setRatingSum(sum);
        seller.setRatingCount(count);
        seller.setAverageRating(avg);
        userRepository.save(seller);
    }

    @Override
    @Transactional
    public RatingResponse createRating(RatingRequest request, Long buyerId) {
        UserEntity buyer = getUserEntity(buyerId);
        validateUserNotDeleted(buyer);

        AdvertisementEntity advertisement = getAdvertisementEntity(request.getAdvertisementId());
        UserEntity seller = advertisement.getOwner();

        if (buyerId.equals(seller.getId())) {
            throw new ValidationException("You cannot rate yourself");
        }

        if (ratingRepository.existsByBuyerIdAndAdvertisementId(buyerId, request.getAdvertisementId())) {
            throw new ValidationException("You have already rated this advertisement");
        }

        RatingEntity rating = new RatingEntity(
                request.getScore(),
                request.getComment(),
                seller,
                buyer,
                advertisement
        );

        ratingRepository.save(rating);

        // 1. آپدیت میانگین آگهی
        updateAdvertisementRating(advertisement.getId());

        // 2. آپدیت میانگین فروشنده (اصلاح شده: دیگر اشتباه نیست)
        updateSellerRating(seller.getId());

        return new RatingResponse(rating);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RatingResponse> getRatingsBySeller(Long sellerId) {
        return ratingRepository.findBySellerId(sellerId).stream()
                .map(RatingResponse::new)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<RatingResponse> getRatingsByAdvertisement(Long advertisementId) {
        return ratingRepository.findByAdvertisementId(advertisementId).stream()
                .map(RatingResponse::new)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Double getAverageRatingForSeller(Long sellerId) {
        List<RatingEntity> ratings = ratingRepository.findBySellerId(sellerId);
        if (ratings.isEmpty()) {
            return 0.0;
        }
        return ratings.stream()
                .mapToInt(RatingEntity::getScore)
                .average()
                .orElse(0.0);
    }

    @Override
    @Transactional(readOnly = true)
    public Long getRatingCountForSeller(Long sellerId) {
        List<RatingEntity> ratings = ratingRepository.findBySellerId(sellerId);
        return (long) ratings.size();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasUserRatedAdvertisement(Long buyerId, Long advertisementId) {
        return ratingRepository.existsByBuyerIdAndAdvertisementId(buyerId, advertisementId);
    }
}