package ir.aut.ce.ap.classified_ad_backend.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import ir.aut.ce.ap.classified_ad_backend.dto.request.AdCreateRequest;
import ir.aut.ce.ap.classified_ad_backend.dto.request.AdEditRequest;
import ir.aut.ce.ap.classified_ad_backend.dto.request.AdminReviewRequest;
import ir.aut.ce.ap.classified_ad_backend.dto.request.SearchRequest;
import ir.aut.ce.ap.classified_ad_backend.dto.response.AdDetailResponse;
import ir.aut.ce.ap.classified_ad_backend.dto.response.AdSummaryResponse;
import ir.aut.ce.ap.classified_ad_backend.dto.response.ImageUploadResponse;
import ir.aut.ce.ap.classified_ad_backend.entity.enums.AdStatusEnum;
import ir.aut.ce.ap.classified_ad_backend.exception.UnauthorizedException;
import ir.aut.ce.ap.classified_ad_backend.service.AdminReviewService;
import ir.aut.ce.ap.classified_ad_backend.service.AdvertisementService;
import ir.aut.ce.ap.classified_ad_backend.util.JwtUtil;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * کنترلر مدیریت آگهی‌ها.
 * این کلاس شامل عملیات مربوط به ایجاد، مشاهده، ویرایش، حذف، جستجو و آپلود تصویر برای آگهی‌ها است.
 * همچنین عملیات مدیریتی (تأیید و رد) برای مدیران سیستم در این کنترلر پیاده‌سازی شده است.
 *
 * @author Aria
 * @version 1.0
 */
@RestController
@RequestMapping("/api/ads")
@Tag(name = "Advertisement Management", description = "Operations related to advertisements.")
public class AdvertisementController {

    private final AdvertisementService advertisementService;
    private final AdminReviewService adminReviewService;
    private final JwtUtil jwtUtil;

    public AdvertisementController(AdvertisementService advertisementService,
                                   AdminReviewService adminReviewService,
                                   JwtUtil jwtUtil) {
        this.advertisementService = advertisementService;
        this.adminReviewService = adminReviewService;
        this.jwtUtil = jwtUtil;
    }

    /**
     * استخراج شناسه کاربر از هدر احراز هویت.
     * این متد کمکی توکن JWT را از هدر Authorization استخراج کرده و userId را برمی‌گرداند.
     *
     * @param authHeader هدر Authorization حاوی توکن Bearer
     * @return شناسه کاربر (userId) استخراج‌شده از توکن
     * @throws UnauthorizedException اگر هدر نامعتبر یا توکن وجود نداشته باشد
     */
    private Long getUserIdFromToken(String authHeader) {
        // بررسی وجود هدر و فرمت صحیح آن
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new UnauthorizedException("Missing or invalid Authorization header");
        }
        // حذف پیشوند "Bearer " و استخراج userId از توکن
        String token = authHeader.substring(7);
        return jwtUtil.extractUserId(token);
    }

    /**
     * ایجاد یک آگهی جدید توسط کاربر احراز هویت‌شده.
     * آگهی با وضعیت اولیه PENDING ذخیره می‌شود.
     *
     * @param request   داده‌های آگهی جدید
     * @param authHeader هدر احراز هویت
     * @return ResponseEntity حاوی جزئیات آگهی ایجادشده
     */
    @PostMapping
    public ResponseEntity<AdDetailResponse> createAd(
            @Valid @RequestBody AdCreateRequest request,
            @RequestHeader("Authorization") String authHeader) {
        // استخراج کاربر ارسال‌کننده و فراخوانی سرویس برای ثبت آگهی
        Long userId = getUserIdFromToken(authHeader);
        AdDetailResponse response = advertisementService.createAd(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * دریافت لیست تمام آگهی‌های فعال (عمومی).
     *
     * @return ResponseEntity حاوی لیست آگهی‌های فعال
     */
    @GetMapping
    public ResponseEntity<List<AdSummaryResponse>> getAllActiveAds() {
        // فراخوانی سرویس برای دریافت آگهی‌های فعال
        return ResponseEntity.ok(advertisementService.getAllActiveAds());
    }

    /**
     * دریافت جزئیات یک آگهی بر اساس شناسه.
     * اگر کاربر لاگین نباشد، فقط آگهی‌های فعال را می‌تواند ببیند.
     * اگر مالک آگهی یا ادمین باشد، می‌تواند آگهی‌های غیرفعال را نیز ببیند.
     *
     * @param id         شناسه آگهی
     * @param authHeader هدر احراز هویت (اختیاری)
     * @return ResponseEntity حاوی جزئیات کامل آگهی
     */
    @GetMapping("/{id}")
    public ResponseEntity<AdDetailResponse> getAdById(
            @PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        Long currentUserId = null;
        // اگر هدر ارسال شده باشد، سعی می‌کنیم کاربر را استخراج کنیم
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            try {
                currentUserId = getUserIdFromToken(authHeader);
            } catch (Exception e) {
                // در صورت خطا در توکن، آن را نادیده می‌گیریم و به‌عنوان کاربر مهمان رفتار می‌کنیم
            }
        }
        // ارسال شناسه آگهی و کاربر جاری (در صورت وجود) به سرویس
        AdDetailResponse response = advertisementService.getAdById(id, currentUserId);
        return ResponseEntity.ok(response);
    }

    /**
     * دریافت لیست تمام آگهی‌های متعلق به کاربر جاری.
     *
     * @param authHeader هدر احراز هویت
     * @return ResponseEntity حاوی لیست آگهی‌های کاربر
     */
    @GetMapping("/my-ads")
    public ResponseEntity<List<AdSummaryResponse>> getUserAds(
            @RequestHeader("Authorization") String authHeader) {
        // استخراج کاربر جاری و فراخوانی سرویس برای دریافت آگهی‌های او
        Long userId = getUserIdFromToken(authHeader);
        return ResponseEntity.ok(advertisementService.getUserAds(userId));
    }

    /**
     * ویرایش یک آگهی موجود توسط مالک آگهی.
     *
     * @param id          شناسه آگهی مورد نظر
     * @param request     داده‌های جدید برای ویرایش
     * @param authHeader  هدر احراز هویت
     * @return ResponseEntity حاوی جزئیات آگهی به‌روزرسانی‌شده
     */
    @PutMapping("/{id}")
    public ResponseEntity<AdDetailResponse> updateAd(
            @PathVariable Long id,
            @Valid @RequestBody AdEditRequest request,
            @RequestHeader("Authorization") String authHeader) {
        // استخراج کاربر و ارسال درخواست به سرویس جهت ویرایش
        Long userId = getUserIdFromToken(authHeader);
        AdDetailResponse response = advertisementService.updateAd(id, userId, request);
        return ResponseEntity.ok(response);
    }

    /**
     * حذف یک آگهی (حذف نرم) توسط مالک آگهی یا مدیر.
     *
     * @param id          شناسه آگهی مورد نظر
     * @param authHeader  هدر احراز هویت
     * @return ResponseEntity با وضعیت No Content در صورت موفقیت
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAd(
            @PathVariable Long id,
            @RequestHeader("Authorization") String authHeader) {
        // استخراج کاربر و ارسال به سرویس برای حذف آگهی
        Long userId = getUserIdFromToken(authHeader);
        advertisementService.deleteAd(id, userId);
        return ResponseEntity.noContent().build();
    }

    /**
     * تغییر وضعیت یک آگهی به "فروخته‌شده" (SOLD) توسط مالک آگهی.
     *
     * @param id          شناسه آگهی
     * @param authHeader  هدر احراز هویت
     * @return ResponseEntity با وضعیت OK
     */
    @PutMapping("/{id}/sold")
    public ResponseEntity<Void> changeAdStatusToSold(
            @PathVariable Long id,
            @RequestHeader("Authorization") String authHeader) {
        // استخراج کاربر و تغییر وضعیت آگهی به فروخته‌شده
        Long userId = getUserIdFromToken(authHeader);
        advertisementService.changeAdStatusToSold(id, userId);
        return ResponseEntity.ok().build();
    }

    /**
     * افزودن یک یا چند تصویر به یک آگهی موجود توسط مالک یا مدیر.
     *
     * @param adId    شناسه آگهی
     * @param images  لیست فایل‌های تصویر
     * @param authHeader هدر احراز هویت
     * @return ResponseEntity حاوی لیست مسیرهای تصاویر آپلودشده
     */
    @PostMapping(value = "/{adId}/images", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<List<ImageUploadResponse>> addImagesToAd(
            @PathVariable Long adId,
            @RequestParam("images") List<MultipartFile> images,
            @RequestHeader("Authorization") String authHeader) {
        // استخراج کاربر و ارسال درخواست آپلود به سرویس
        Long userId = getUserIdFromToken(authHeader);
        List<ImageUploadResponse> responses = advertisementService.addImagesToAd(adId, images, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(responses);
    }

    /**
     * جستجوی پیشرفته آگهی‌های فعال بر اساس معیارهای مختلف.
     *
     * @param searchRequest شیء حاوی فیلترهای جستجو (کلمه کلیدی، دسته، شهر، قیمت و ...)
     * @return ResponseEntity حاوی لیست آگهی‌های منطبق با فیلترها
     */
    @PostMapping("/search")
    public ResponseEntity<List<AdSummaryResponse>> searchAds(@RequestBody SearchRequest searchRequest) {
        // ارسال درخواست جستجو به سرویس
        return ResponseEntity.ok(advertisementService.searchAds(searchRequest));
    }

    /**
     * دریافت لیست آگهی‌های در انتظار بررسی (PENDING) برای مدیران.
     *
     * @param authHeader هدر احراز هویت
     * @return ResponseEntity حاوی لیست آگهی‌های در انتظار
     */
    @GetMapping("/admin/pending")
    public ResponseEntity<List<AdSummaryResponse>> getPendingAds(
            @RequestHeader("Authorization") String authHeader) {
        // استخراج ادمین و دریافت آگهی‌های در انتظار
        Long adminUserId = getUserIdFromToken(authHeader);
        return ResponseEntity.ok(advertisementService.getPendingAds(adminUserId));
    }

    /**
     * دریافت تمام آگهی‌های سیستم (به جز حذف‌شده‌ها) برای مدیران.
     *
     * @param authHeader هدر احراز هویت
     * @return ResponseEntity حاوی لیست تمام آگهی‌ها
     */
    @Operation(summary = "Get all ads (Admin only)", description = "Retrieves all non-deleted ads. Accessible only by administrators.")
    @GetMapping("/admin/all")
    public ResponseEntity<List<AdSummaryResponse>> getAllAdsForAdmin(
            @RequestHeader("Authorization") String authHeader) {
        // استخراج ادمین و دریافت تمام آگهی‌ها
        Long adminUserId = getUserIdFromToken(authHeader);
        return ResponseEntity.ok(advertisementService.getAllAdsForAdmin(adminUserId));
    }

    /**
     * تأیید یک آگهی در انتظار توسط مدیر.
     * این عملیات وضعیت آگهی را به ACTIVE تغییر داده و یک رکورد جدید در جدول admin_reviews ثبت می‌کند.
     *
     * @param id          شناسه آگهی
     * @param authHeader  هدر احراز هویت
     * @return ResponseEntity با وضعیت OK
     */
    @PutMapping("/admin/{id}/approve")
    public ResponseEntity<Void> approveAd(
            @PathVariable Long id,
            @RequestHeader("Authorization") String authHeader) {
        Long adminUserId = getUserIdFromToken(authHeader);

        // 1. تغییر وضعیت آگهی به ACTIVE از طریق سرویس آگهی
        advertisementService.approveAd(id, adminUserId);

        // 2. ذخیره رکورد بررسی (Review) در دیتابیس از طریق سرویس ریویو
        adminReviewService.saveReview(id, adminUserId, AdStatusEnum.ACTIVE, null);

        return ResponseEntity.ok().build();
    }

    /**
     * رد یک آگهی در انتظار توسط مدیر.
     * این عملیات وضعیت آگهی را به REJECTED تغییر داده، دلیل رد را ذخیره کرده و یک رکورد جدید در جدول admin_reviews ثبت می‌کند.
     *
     * @param id          شناسه آگهی
     * @param request     حاوی دلیل رد کردن آگهی
     * @param authHeader  هدر احراز هویت
     * @return ResponseEntity با وضعیت OK
     */
    @PutMapping("/admin/{id}/reject")
    public ResponseEntity<Void> rejectAd(
            @PathVariable Long id,
            @Valid @RequestBody AdminReviewRequest request,
            @RequestHeader("Authorization") String authHeader) {
        Long adminUserId = getUserIdFromToken(authHeader);

        // 1. تغییر وضعیت آگهی به REJECTED و ذخیره دلیل رد از طریق سرویس آگهی
        advertisementService.rejectAd(id, adminUserId, request.getRejectionReason());

        // 2. ذخیره رکورد بررسی (Review) در دیتابیس از طریق سرویس ریویو
        adminReviewService.saveReview(id, adminUserId, AdStatusEnum.REJECTED, request.getRejectionReason());

        return ResponseEntity.ok().build();
    }
}