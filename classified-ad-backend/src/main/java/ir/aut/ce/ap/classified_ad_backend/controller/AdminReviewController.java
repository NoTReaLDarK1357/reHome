package ir.aut.ce.ap.classified_ad_backend.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import ir.aut.ce.ap.classified_ad_backend.dto.response.AdminReviewResponse;
import ir.aut.ce.ap.classified_ad_backend.dto.response.AdminStatsResponse;
import ir.aut.ce.ap.classified_ad_backend.service.AdminReviewService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * کنترلر مدیریت بررسی‌ها و آمارهای ادمین.
 * این کلاس شامل endpointهای مربوط به مشاهده تاریخچه بررسی آگهی‌ها و
 * دریافت آمار کلی داشبورد مدیر است.
 *
 * @author Aria
 * @version 1.0
 */
@RestController
@RequestMapping("/api/admin")
@Tag(name = "Admin Management", description = "Admin review and statistics operations")
public class AdminReviewController {

    private final AdminReviewService adminReviewService;

    public AdminReviewController(AdminReviewService adminReviewService) {
        this.adminReviewService = adminReviewService;
    }

    /**
     * دریافت تاریخچه بررسی یک آگهی خاص بر اساس شناسه آگهی.
     * تنها مدیران سیستم می‌توانند به این endpoint دسترسی داشته باشند.
     *
     * @param adId شناسه آگهی مورد نظر
     * @return ResponseEntity حاوی اطلاعات بررسی (AdminReviewResponse)
     */
    @Operation(summary = "Get review by advertisement ID (Admin only)")
    @GetMapping("/reviews/ad/{adId}")
    public ResponseEntity<AdminReviewResponse> getReviewByAdId(@PathVariable Long adId) {
        // فراخوانی سرویس برای دریافت موجودیت بررسی و تبدیل آن به DTO
        return ResponseEntity.ok(new AdminReviewResponse(adminReviewService.getReviewByAdId(adId)));
    }

    /**
     * دریافت آمار کلی برای نمایش در داشبورد ادمین.
     * این آمار شامل تعداد کاربران، تعداد آگهی‌ها، آگهی‌های در انتظار و نظرات ادمین است.
     *
     * @return ResponseEntity حاوی شیء AdminStatsResponse
     */
    @Operation(summary = "Get admin dashboard statistics")
    @GetMapping("/stats")
    public ResponseEntity<AdminStatsResponse> getDashboardStats() {
        // فراخوانی سرویس برای محاسبه و برگرداندن آمار
        return ResponseEntity.ok(adminReviewService.getStats());
    }
}