package ir.aut.ce.ap.classified_ad_backend.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import ir.aut.ce.ap.classified_ad_backend.dto.response.AdSummaryResponse;
import ir.aut.ce.ap.classified_ad_backend.service.FavoriteService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * کنترلر مدیریت علاقه‌مندی‌های کاربران.
 * این کلاس عملیات افزودن، حذف، مشاهده و بررسی وضعیت آگهی‌های مورد علاقه کاربر را مدیریت می‌کند.
 * کاربر احراز هویت‌شده از طریق `@RequestAttribute` به کنترلر تزریق می‌شود.
 *
 * @author Aria
 * @version 1.0
 */
@RestController
@RequestMapping("/api/favorites")
@Tag(name = "Favorite Management", description = "Operations related to user favorites.")
public class FavoriteController {

    private final FavoriteService favoriteService;

    public FavoriteController(FavoriteService favoriteService) {
        this.favoriteService = favoriteService;
    }

    /**
     * افزودن یک آگهی به لیست علاقه‌مندی‌های کاربر جاری.
     * از ثبت تکراری در لایه سرویس جلوگیری می‌شود.
     *
     * @param adId   شناسه آگهی مورد نظر
     * @param userId شناسه کاربر جاری (تزریق‌شده از فیلتر JWT)
     * @return ResponseEntity با وضعیت Created
     */
    @Operation(summary = "Add an advertisement to favorites")
    @PostMapping("/{adId}")
    public ResponseEntity<Void> addFavorite(
            @PathVariable Long adId,
            @RequestAttribute(name = "userId") Long userId) {
        // ارسال شناسه آگهی و کاربر به سرویس برای ثبت علاقه‌مندی
        favoriteService.addFavorite(adId, userId);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    /**
     * حذف یک آگهی از لیست علاقه‌مندی‌های کاربر جاری.
     *
     * @param adId   شناسه آگهی
     * @param userId شناسه کاربر جاری (تزریق‌شده)
     * @return ResponseEntity با وضعیت No Content
     */
    @Operation(summary = "Remove an advertisement from favorites")
    @DeleteMapping("/{adId}")
    public ResponseEntity<Void> removeFavorite(
            @PathVariable Long adId,
            @RequestAttribute(name = "userId") Long userId) {
        // ارسال درخواست حذف به سرویس
        favoriteService.removeFavorite(adId, userId);
        return ResponseEntity.noContent().build();
    }

    /**
     * دریافت لیست کامل آگهی‌های موجود در لیست علاقه‌مندی‌های کاربر جاری.
     *
     * @param userId شناسه کاربر جاری (تزریق‌شده)
     * @return ResponseEntity حاوی لیست آگهی‌های علاقه‌مندی
     */
    @Operation(summary = "Get all favorites for the current user")
    @GetMapping
    public ResponseEntity<List<AdSummaryResponse>> getUserFavorites(
            @RequestAttribute(name = "userId") Long userId) {
        // دریافت لیست علاقه‌مندی‌های کاربر از سرویس
        return ResponseEntity.ok(favoriteService.getUserFavorites(userId));
    }

    /**
     * بررسی می‌کند که آیا یک آگهی خاص در لیست علاقه‌مندی‌های کاربر جاری وجود دارد یا خیر.
     *
     * @param adId   شناسه آگهی
     * @param userId شناسه کاربر جاری (تزریق‌شده)
     * @return ResponseEntity حاوی مقدار بولین (true/false)
     */
    @Operation(summary = "Check if an advertisement is in favorites")
    @GetMapping("/{adId}/check")
    public ResponseEntity<Boolean> isFavorite(
            @PathVariable Long adId,
            @RequestAttribute(name = "userId") Long userId) {
        // بررسی وضعیت علاقه‌مندی از طریق سرویس
        return ResponseEntity.ok(favoriteService.isFavorite(adId, userId));
    }
}