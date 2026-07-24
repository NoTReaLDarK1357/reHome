package ir.aut.ce.ap.classified_ad_backend.service;

import ir.aut.ce.ap.classified_ad_backend.dto.request.AdCreateRequest;
import ir.aut.ce.ap.classified_ad_backend.dto.request.AdEditRequest;
import ir.aut.ce.ap.classified_ad_backend.dto.response.AdDetailResponse;
import ir.aut.ce.ap.classified_ad_backend.entity.*;
import ir.aut.ce.ap.classified_ad_backend.entity.enums.AdStatusEnum;
import ir.aut.ce.ap.classified_ad_backend.entity.enums.UserRoleEnum;
import ir.aut.ce.ap.classified_ad_backend.entity.enums.UserStatusEnum;
import ir.aut.ce.ap.classified_ad_backend.exception.ValidationException;
import ir.aut.ce.ap.classified_ad_backend.repository.*;
import ir.aut.ce.ap.classified_ad_backend.util.FileManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdvertisementServiceImplTest {

    @Mock
    private AdvertisementRepository advertisementRepository;

    @Mock
    private ImageRepository imageRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private CityRepository cityRepository;

    @Mock
    private UserService userService;

    @Mock
    private FileManager fileManager;

    @Mock
    private ConversationRepository conversationRepository;

    @Mock
    private MessageRepository messageRepository;

    @InjectMocks
    private AdvertisementServiceImpl advertisementService;

    private UserEntity owner;
    private CategoryEntity category;
    private CityEntity city;
    private AdvertisementEntity ad;

    @BeforeEach
    void setUp() {
        owner = new UserEntity();
        owner.setId(1L);
        owner.setRole(UserRoleEnum.REGULAR);
        owner.setStatus(UserStatusEnum.ACTIVE);

        category = new CategoryEntity();
        category.setId(10L);
        category.setName("Electronics");

        city = new CityEntity();
        city.setId(20L);
        city.setName("Tehran");

        ad = new AdvertisementEntity();
        ad.setId(100L);
        ad.setTitle("Test Ad");
        ad.setDescription("Test Description");
        ad.setPrice(500.0);
        ad.setOwner(owner);
        ad.setCategory(category);
        ad.setCity(city);
        ad.setStatus(AdStatusEnum.PENDING);
        ad.setImages(new ArrayList<>());
    }

    @Test
    void createAd_Success() {
        AdCreateRequest request = new AdCreateRequest();
        request.setTitle("New Ad");
        request.setDescription("Description");
        request.setPrice(1000.0);
        request.setCategoryId(10L);
        request.setCityId(20L);
        request.setImagePaths(List.of("/img1.jpg", "/img2.jpg"));

        when(userRepository.findById(1L)).thenReturn(Optional.of(owner));
        when(categoryRepository.findById(10L)).thenReturn(Optional.of(category));
        when(cityRepository.findById(20L)).thenReturn(Optional.of(city));
        when(advertisementRepository.save(any(AdvertisementEntity.class))).thenAnswer(invocation -> {
            AdvertisementEntity saved = invocation.getArgument(0);
            saved.setId(200L);
            return saved;
        });
        when(imageRepository.saveAll(any())).thenReturn(new ArrayList<>());

        AdDetailResponse response = advertisementService.createAd(request, 1L);

        assertNotNull(response);
        assertEquals("New Ad", response.getTitle());
        verify(advertisementRepository, times(1)).save(any(AdvertisementEntity.class));
        verify(imageRepository, times(1)).saveAll(any());
    }

    @Test
    void updateAd_RejectedAdCanBeEdited_Success() {
        // آگهی در وضعیت REJECTED
        ad.setStatus(AdStatusEnum.REJECTED);
        ad.setRejectionReason("Inappropriate content");

        AdEditRequest editRequest = new AdEditRequest();
        editRequest.setTitle("Updated Title");
        editRequest.setDescription("Updated Desc");
        editRequest.setPrice(2000.0);
        editRequest.setCategoryId(10L);
        editRequest.setCityId(20L);

        when(userRepository.findById(1L)).thenReturn(Optional.of(owner));
        when(advertisementRepository.findById(100L)).thenReturn(Optional.of(ad));
        when(categoryRepository.findById(10L)).thenReturn(Optional.of(category));
        when(cityRepository.findById(20L)).thenReturn(Optional.of(city));
        when(advertisementRepository.save(any(AdvertisementEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        AdDetailResponse response = advertisementService.updateAd(100L, 1L, editRequest);

        assertEquals("Updated Title", response.getTitle());
        assertEquals(AdStatusEnum.PENDING, ad.getStatus()); // وضعیت به PENDING برگشت
        assertNull(ad.getRejectionReason()); // دلیل رد پاک شد
        verify(advertisementRepository).save(ad);
    }

    @Test
    void updateAd_SoldAdCannotBeEdited_ThrowsException() {
        ad.setStatus(AdStatusEnum.SOLD);

        AdEditRequest editRequest = new AdEditRequest();
        editRequest.setTitle("Updated Title");

        when(userRepository.findById(1L)).thenReturn(Optional.of(owner));
        when(advertisementRepository.findById(100L)).thenReturn(Optional.of(ad));

        assertThrows(ValidationException.class, () -> advertisementService.updateAd(100L, 1L, editRequest));
    }

    @Test
    void approveAd_Success() {
        ad.setStatus(AdStatusEnum.PENDING);

        when(userRepository.findById(1L)).thenReturn(Optional.of(owner));
        when(advertisementRepository.findById(100L)).thenReturn(Optional.of(ad));

        advertisementService.approveAd(100L, 1L);

        assertEquals(AdStatusEnum.ACTIVE, ad.getStatus());
        verify(advertisementRepository).save(ad);
    }

    @Test
    void approveAd_AlreadyRejected_ThrowsException() {
        ad.setStatus(AdStatusEnum.REJECTED);

        when(userRepository.findById(1L)).thenReturn(Optional.of(owner));
        when(advertisementRepository.findById(100L)).thenReturn(Optional.of(ad));

        assertThrows(ValidationException.class, () -> advertisementService.approveAd(100L, 1L));
    }

    @Test
    void rejectAd_Success() {
        ad.setStatus(AdStatusEnum.PENDING);

        when(userRepository.findById(1L)).thenReturn(Optional.of(owner));
        when(advertisementRepository.findById(100L)).thenReturn(Optional.of(ad));

        advertisementService.rejectAd(100L, 1L, "Inappropriate content");

        assertEquals(AdStatusEnum.REJECTED, ad.getStatus());
        assertEquals("Inappropriate content", ad.getRejectionReason());
        verify(advertisementRepository).save(ad);
    }

    @Test
    void rejectAd_AlreadyRejected_ThrowsException() {
        ad.setStatus(AdStatusEnum.REJECTED);

        when(userRepository.findById(1L)).thenReturn(Optional.of(owner));
        when(advertisementRepository.findById(100L)).thenReturn(Optional.of(ad));

        assertThrows(ValidationException.class, () -> advertisementService.rejectAd(100L, 1L, "any reason"));
    }

    @Test
    void deleteAd_AdminDeletesAd_Success() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(owner));
        when(advertisementRepository.findById(100L)).thenReturn(Optional.of(ad));
        when(conversationRepository.findByAdvertisementId(100L)).thenReturn(new ArrayList<>());

        advertisementService.deleteAd(100L, 1L);

        assertEquals(AdStatusEnum.DELETED, ad.getStatus());
        verify(advertisementRepository).save(ad);
    }

    @Test
    void deleteAd_NonOwnerNonAdmin_ThrowsException() {
        UserEntity otherUser = new UserEntity();
        otherUser.setId(2L);
        otherUser.setRole(UserRoleEnum.REGULAR);

        when(userRepository.findById(2L)).thenReturn(Optional.of(otherUser));
        when(advertisementRepository.findById(100L)).thenReturn(Optional.of(ad));

        assertThrows(ir.aut.ce.ap.classified_ad_backend.exception.UnauthorizedException.class,
                () -> advertisementService.deleteAd(100L, 2L));
    }
}