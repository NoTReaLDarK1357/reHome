package ir.aut.ce.ap.classified_ad_backend.service;

import ir.aut.ce.ap.classified_ad_backend.dto.request.AdCreateRequest;
import ir.aut.ce.ap.classified_ad_backend.dto.request.AdEditRequest;
import ir.aut.ce.ap.classified_ad_backend.dto.request.SearchRequest;
import ir.aut.ce.ap.classified_ad_backend.dto.response.AdDetailResponse;
import ir.aut.ce.ap.classified_ad_backend.dto.response.AdSummaryResponse;
import ir.aut.ce.ap.classified_ad_backend.dto.response.ImageUploadResponse;
import ir.aut.ce.ap.classified_ad_backend.dto.response.UserResponse;
import ir.aut.ce.ap.classified_ad_backend.entity.*;
import ir.aut.ce.ap.classified_ad_backend.entity.enums.AdStatusEnum;
import ir.aut.ce.ap.classified_ad_backend.entity.enums.UserRoleEnum;
import ir.aut.ce.ap.classified_ad_backend.entity.enums.UserStatusEnum;
import ir.aut.ce.ap.classified_ad_backend.exception.UnauthorizedException;
import ir.aut.ce.ap.classified_ad_backend.exception.ValidationException;
import ir.aut.ce.ap.classified_ad_backend.repository.*;
import ir.aut.ce.ap.classified_ad_backend.util.FileManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AdvertisementServiceImpl implements AdvertisementService {

    private final AdvertisementRepository advertisementRepository;
    private final ImageRepository imageRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final CityRepository cityRepository;
    private final UserService userService;
    private final FileManager fileManager;
    private final ConversationRepository conversationRepository;
    private final MessageRepository messageRepository;

    public AdvertisementServiceImpl(AdvertisementRepository advertisementRepository,
                                    ImageRepository imageRepository,
                                    UserRepository userRepository,
                                    CategoryRepository categoryRepository,
                                    CityRepository cityRepository,
                                    UserService userService,
                                    FileManager fileManager,
                                    ConversationRepository conversationRepository,
                                    MessageRepository messageRepository) {
        this.advertisementRepository = advertisementRepository;
        this.imageRepository = imageRepository;
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.cityRepository = cityRepository;
        this.userService = userService;
        this.fileManager = fileManager;
        this.conversationRepository = conversationRepository;
        this.messageRepository = messageRepository;
    }

    // ==================== Helper Methods ====================

    private UserEntity getUserEntity(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ValidationException("User not found"));
    }

    private void validateUserNotDeleted(UserEntity user) {
        if (user.getStatus() == UserStatusEnum.DELETED) {
            throw new ValidationException("User account has been deleted");
        }
    }

    private void validateAdmin(Long userId) {
        UserEntity user = getUserEntity(userId);
        if (user.getRole() != UserRoleEnum.ADMIN) {
            throw new UnauthorizedException("Only administrators can perform this action");
        }
    }

    private void validateAdOwner(AdvertisementEntity ad, Long userId) {
        if (!ad.getOwner().getId().equals(userId)) {
            throw new UnauthorizedException("You are not the owner of this advertisement");
        }
    }

    private void validateAdNotDeleted(AdvertisementEntity ad) {
        if (ad.getStatus() == AdStatusEnum.DELETED) {
            throw new ValidationException("This advertisement has been deleted");
        }
    }

    // *** اصلاح ۱: حذف وضعیت REJECTED از این متد ***
    private void validateAdCanBeEdited(AdvertisementEntity ad) {
        if (ad.getStatus() == AdStatusEnum.SOLD || ad.getStatus() == AdStatusEnum.DELETED) {
            throw new ValidationException("Cannot edit this advertisement. Current status: " + ad.getStatus());
        }
        // REJECTED حذف شد تا کاربر بتواند آگهی را ادیت کند
    }

    private AdvertisementEntity getAdEntity(Long adId) {
        return advertisementRepository.findById(adId)
                .orElseThrow(() -> new ValidationException("Advertisement not found with id: " + adId));
    }

    private CategoryEntity getCategoryEntity(Long categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ValidationException("Category not found with id: " + categoryId));
    }

    private CityEntity getCityEntity(Long cityId) {
        return cityRepository.findById(cityId)
                .orElseThrow(() -> new ValidationException("City not found with id: " + cityId));
    }

    private List<String> getImagePaths(AdvertisementEntity ad) {
        return ad.getImages().stream()
                .map(ImageEntity::getImagePath)
                .collect(Collectors.toList());
    }

    private String getMainImagePath(AdvertisementEntity ad) {
        if (ad.getImages() != null && !ad.getImages().isEmpty()) {
            return ad.getImages().get(0).getImagePath();
        }
        return null;
    }

    private UserResponse getUserResponse(Long userId) {
        return userService.getUserById(userId);
    }

    private boolean isAdmin(Long userId) {
        UserEntity user = getUserEntity(userId);
        return user.getRole() == UserRoleEnum.ADMIN;
    }

    private AdDetailResponse buildDetailResponse(AdvertisementEntity ad) {
        UserResponse sellerInfo = getUserResponse(ad.getOwner().getId());
        Double averageRating = ad.getAverageRating();
        List<String> imagePaths = getImagePaths(ad);

        return new AdDetailResponse(ad, sellerInfo, averageRating, imagePaths);
    }

    // ==================== User Operations ====================

    @Override
    @Transactional
    public List<ImageUploadResponse> addImagesToAd(Long adId, List<MultipartFile> images, Long userId) {
        AdvertisementEntity ad = getAdEntity(adId);
        validateAdNotDeleted(ad);

        UserEntity user = getUserEntity(userId);
        boolean isOwner = ad.getOwner().getId().equals(userId);
        boolean isAdmin = user.getRole() == UserRoleEnum.ADMIN;
        if (!isOwner && !isAdmin) {
            throw new UnauthorizedException("You are not allowed to add images to this ad");
        }

        if (ad.getStatus() == AdStatusEnum.SOLD ||
                ad.getStatus() == AdStatusEnum.REJECTED ||
                ad.getStatus() == AdStatusEnum.DELETED) {
            throw new ValidationException("Cannot add images to an ad with status: " + ad.getStatus());
        }

        List<ImageUploadResponse> responses = new ArrayList<>();
        for (MultipartFile file : images) {
            try {
                String fileName = fileManager.saveImage(file);
                ImageEntity imageEntity = new ImageEntity(fileName, ad);
                imageRepository.save(imageEntity);
                responses.add(new ImageUploadResponse(imageEntity.getId(), imageEntity.getImagePath()));
            } catch (IOException e) {
                throw new RuntimeException("Failed to save image: " + e.getMessage(), e);
            }
        }
        return responses;
    }

    @Override
    @Transactional
    public AdDetailResponse createAd(AdCreateRequest request, Long userId) {
        UserEntity owner = getUserEntity(userId);
        validateUserNotDeleted(owner);

        CategoryEntity category = getCategoryEntity(request.getCategoryId());
        CityEntity city = getCityEntity(request.getCityId());

        AdvertisementEntity ad = new AdvertisementEntity(
                request.getTitle(),
                request.getDescription(),
                request.getPrice(),
                owner,
                category,
                city
        );

        // ست کردن ساب‌کتگوری در صورت وجود
        if (request.getSubCategoryId() != null) {
            CategoryEntity subCategory = getCategoryEntity(request.getSubCategoryId());
            ad.setSubCategory(subCategory);
        }

        AdvertisementEntity savedAd = advertisementRepository.save(ad);

        if (request.getImagePaths() != null && !request.getImagePaths().isEmpty()) {
            List<ImageEntity> images = request.getImagePaths().stream()
                    .map(path -> new ImageEntity(path, savedAd))
                    .collect(Collectors.toList());
            imageRepository.saveAll(images);
            savedAd.setImages(images);
        }

        return buildDetailResponse(savedAd);
    }

    @Override
    @Transactional(readOnly = true)
    public AdDetailResponse getAdById(Long adId, Long currentUserId) {
        AdvertisementEntity ad = getAdEntity(adId);
        validateAdNotDeleted(ad);

        boolean isOwner = currentUserId != null && ad.getOwner().getId().equals(currentUserId);
        boolean isAdmin = currentUserId != null && isAdmin(currentUserId);

        if (!isOwner && !isAdmin && ad.getStatus() != AdStatusEnum.ACTIVE) {
            throw new ValidationException("Advertisement is not available");
        }

        return buildDetailResponse(ad);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AdSummaryResponse> getAllActiveAds() {
        return advertisementRepository.findByStatus(AdStatusEnum.ACTIVE).stream()
                .map(ad -> new AdSummaryResponse(ad, getMainImagePath(ad)))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AdSummaryResponse> getUserAds(Long userId) {
        getUserEntity(userId);
        return advertisementRepository.findByOwnerId(userId).stream()
                .filter(ad -> ad.getStatus() != AdStatusEnum.DELETED)
                .map(ad -> new AdSummaryResponse(ad, getMainImagePath(ad)))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AdSummaryResponse> getAllAdsForAdmin(Long adminUserId) {
        validateAdmin(adminUserId);
        return advertisementRepository.findAll().stream()
                .filter(ad -> ad.getStatus() != AdStatusEnum.DELETED)
                .map(ad -> new AdSummaryResponse(ad, getMainImagePath(ad)))
                .collect(Collectors.toList());
    }

    // ==================== *** اصلاح ۲: متد updateAd *** ====================
    @Override
    @Transactional
    public AdDetailResponse updateAd(Long adId, Long userId, AdEditRequest request) {
        UserEntity user = getUserEntity(userId);
        validateUserNotDeleted(user);

        AdvertisementEntity ad = getAdEntity(adId);
        validateAdNotDeleted(ad);
        validateAdOwner(ad, userId);
        validateAdCanBeEdited(ad); // حالا آگهی‌های REJECTED نیز از این مرحله عبور می‌کنند

        if (request.getTitle() != null && !request.getTitle().isEmpty()) {
            ad.setTitle(request.getTitle());
        }
        if (request.getDescription() != null && !request.getDescription().isEmpty()) {
            ad.setDescription(request.getDescription());
        }
        if (request.getPrice() != null) {
            ad.setPrice(request.getPrice());
        }
        if (request.getCategoryId() != null) {
            ad.setCategory(getCategoryEntity(request.getCategoryId()));
        }
        if (request.getSubCategoryId() != null) {
            ad.setSubCategory(getCategoryEntity(request.getSubCategoryId()));
        }
        if (request.getCityId() != null) {
            ad.setCity(getCityEntity(request.getCityId()));
        }

        // --- مدیریت عکس‌ها: جایگزینی کامل ---
        List<ImageEntity> existingImages = ad.getImages();
        if (!existingImages.isEmpty()) {
            imageRepository.deleteAll(existingImages);
            ad.getImages().clear();
        }

        if (request.getImagePaths() != null && !request.getImagePaths().isEmpty()) {
            List<ImageEntity> newImages = request.getImagePaths().stream()
                    .map(path -> new ImageEntity(path, ad))
                    .collect(Collectors.toList());
            imageRepository.saveAll(newImages);
            ad.getImages().addAll(newImages);
        }

        // *** تغییر وضعیت به PENDING و پاک کردن دلیل رد ***
        ad.setStatus(AdStatusEnum.PENDING);
        ad.setRejectionReason(null);

        AdvertisementEntity updatedAd = advertisementRepository.save(ad);
        return buildDetailResponse(updatedAd);
    }
    // ============================================================================

    @Override
    @Transactional
    public void deleteAd(Long adId, Long userId) {
        UserEntity user = getUserEntity(userId);
        validateUserNotDeleted(user);

        AdvertisementEntity ad = getAdEntity(adId);
        boolean isOwner = ad.getOwner().getId().equals(userId);
        boolean isAdmin = user.getRole() == UserRoleEnum.ADMIN;

        if (!isOwner && !isAdmin) {
            throw new UnauthorizedException("You are not allowed to delete this advertisement");
        }

        // 1. پیدا کردن و پاک کردن مکالمات (چت‌ها) و پیام‌های مرتبط با این آگهی
        List<ConversationEntity> conversations = conversationRepository.findByAdvertisementId(adId);
        for (ConversationEntity conv : conversations) {
            List<MessageEntity> messages = messageRepository.findByConversationId(conv.getId());
            messageRepository.deleteAll(messages);
        }
        conversationRepository.deleteAll(conversations);

        // 2. حذف نرم آگهی
        ad.setStatus(AdStatusEnum.DELETED);
        advertisementRepository.save(ad);
    }

    @Override
    @Transactional
    public void changeAdStatusToSold(Long adId, Long userId) {
        UserEntity user = getUserEntity(userId);
        validateUserNotDeleted(user);

        AdvertisementEntity ad = getAdEntity(adId);
        validateAdNotDeleted(ad);
        validateAdOwner(ad, userId);

        if (ad.getStatus() != AdStatusEnum.ACTIVE) {
            throw new ValidationException("Only active ads can be marked as sold");
        }

        ad.setStatus(AdStatusEnum.SOLD);
        advertisementRepository.save(ad);
    }

    // ==================== Search ====================

    @Override
    public List<AdSummaryResponse> searchAds(SearchRequest searchRequest) {
        List<AdvertisementEntity> results = advertisementRepository.findByStatus(AdStatusEnum.ACTIVE);

        return results.stream()
                .filter(ad -> searchRequest.getKeyword() == null ||
                        ad.getTitle().toLowerCase().contains(searchRequest.getKeyword().toLowerCase()) ||
                        ad.getDescription().toLowerCase().contains(searchRequest.getKeyword().toLowerCase()))
                .filter(ad -> searchRequest.getCategoryId() == null ||
                        ad.getCategory().getId().equals(searchRequest.getCategoryId()))
                .filter(ad -> searchRequest.getSubCategoryId() == null ||
                        (ad.getSubCategory() != null && ad.getSubCategory().getId().equals(searchRequest.getSubCategoryId())))
                .filter(ad -> searchRequest.getCityId() == null ||
                        ad.getCity().getId().equals(searchRequest.getCityId()))
                .filter(ad -> searchRequest.getMinPrice() == null ||
                        ad.getPrice() >= searchRequest.getMinPrice())
                .filter(ad -> searchRequest.getMaxPrice() == null ||
                        ad.getPrice() <= searchRequest.getMaxPrice())
                .map(ad -> new AdSummaryResponse(ad, getMainImagePath(ad)))
                .collect(Collectors.toList());
    }

    // ==================== Admin Operations ====================

    @Override
    @Transactional(readOnly = true)
    public List<AdSummaryResponse> getPendingAds(Long adminUserId) {
        validateAdmin(adminUserId);
        return advertisementRepository.findByStatus(AdStatusEnum.PENDING).stream()
                .map(ad -> new AdSummaryResponse(ad, getMainImagePath(ad)))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void approveAd(Long adId, Long adminUserId) {
        validateAdmin(adminUserId);

        AdvertisementEntity ad = getAdEntity(adId);
        validateAdNotDeleted(ad);

        if (ad.getStatus() == AdStatusEnum.REJECTED) {
            throw new ValidationException("Cannot approve a rejected advertisement");
        }
        if (ad.getStatus() == AdStatusEnum.SOLD) {
            throw new ValidationException("Cannot approve a sold advertisement");
        }

        ad.setStatus(AdStatusEnum.ACTIVE);
        advertisementRepository.save(ad);
    }

    @Override
    @Transactional
    public void rejectAd(Long adId, Long adminUserId, String rejectionReason) {
        validateAdmin(adminUserId);

        AdvertisementEntity ad = getAdEntity(adId);
        validateAdNotDeleted(ad);

        if (ad.getStatus() == AdStatusEnum.SOLD) {
            throw new ValidationException("Cannot reject a sold advertisement");
        }
        if (ad.getStatus() == AdStatusEnum.REJECTED) {
            throw new ValidationException("Advertisement is already rejected");
        }

        ad.setStatus(AdStatusEnum.REJECTED);
        // ذخیره دلیل رد در خود آگهی
        ad.setRejectionReason(rejectionReason);
        advertisementRepository.save(ad);
    }
}