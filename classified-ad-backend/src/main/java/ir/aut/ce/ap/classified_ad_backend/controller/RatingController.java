package ir.aut.ce.ap.classified_ad_backend.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import ir.aut.ce.ap.classified_ad_backend.dto.request.RatingRequest;
import ir.aut.ce.ap.classified_ad_backend.dto.response.RatingResponse;
import ir.aut.ce.ap.classified_ad_backend.service.RatingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * کنترلر مدیریت امتیازات و نظرات فروشندگان.
 * این کلاس عملیات ثبت امتیاز، دریافت امتیازات یک فروشنده، و محاسبه میانگین را مدیریت می‌کند.
 *
 * @author Aria
 * @version 1.0
 */
@RestController
@RequestMapping("/api/ratings")
@Tag(name = "Rating Management", description = "Operations related to ratings.")
public class RatingController {

    private final RatingService ratingService;

    public RatingController(RatingService ratingService) {
        this.ratingService = ratingService;
    }

    /**
     * ثبت یک امتیاز جدید برای فروشنده توسط خریدار.
     * اعتبارسنجی‌هایی مانند جلوگیری از امتیاز تکراری و امتیاز به خود در سرویس انجام می‌شود.
     *
     * @param request داده‌های امتیاز (شامل نمره، نظر و شناسه آگهی)
     * @param buyerId شناسه کاربر خریدار (تزریق‌شده از فیلتر JWT)
     * @return ResponseEntity حاوی اطلاعات امتیاز ثبت‌شده
     */
    @Operation(summary = "Rate a seller for an advertisement")
    @PostMapping
    public ResponseEntity<RatingResponse> createRating(
            @Valid @RequestBody RatingRequest request,
            @RequestAttribute(name = "userId") Long buyerId) {
        // ارسال درخواست به سرویس برای ثبت امتیاز
        RatingResponse response = ratingService.createRating(request, buyerId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * دریافت لیست تمام امتیازات ثبت‌شده برای یک فروشنده.
     *
     * @param sellerId شناسه فروشنده
     * @return ResponseEntity حاوی لیست امتیازات
     */
    @Operation(summary = "Get all ratings for a seller")
    @GetMapping("/seller/{sellerId}")
    public ResponseEntity<List<RatingResponse>> getRatingsBySeller(@PathVariable Long sellerId) {
        // دریافت امتیازات فروشنده از سرویس
        return ResponseEntity.ok(ratingService.getRatingsBySeller(sellerId));
    }

    /**
     * دریافت لیست تمام امتیازات ثبت‌شده برای یک آگهی.
     *
     * @param adId شناسه آگهی
     * @return ResponseEntity حاوی لیست امتیازات
     */
    @Operation(summary = "Get all ratings for an advertisement")
    @GetMapping("/advertisement/{adId}")
    public ResponseEntity<List<RatingResponse>> getRatingsByAdvertisement(@PathVariable Long adId) {
        // دریافت امتیازات مرتبط با آگهی از سرویس
        return ResponseEntity.ok(ratingService.getRatingsByAdvertisement(adId));
    }

    /**
     * دریافت میانگین امتیازات یک فروشنده.
     *
     * @param sellerId شناسه فروشنده
     * @return ResponseEntity حاوی میانگین امتیازات
     */
    @Operation(summary = "Get average rating for a seller")
    @GetMapping("/seller/{sellerId}/average")
    public ResponseEntity<Double> getAverageRating(@PathVariable Long sellerId) {
        // محاسبه و بازگرداندن میانگین امتیازات فروشنده
        return ResponseEntity.ok(ratingService.getAverageRatingForSeller(sellerId));
    }

    /**
     * دریافت تعداد کل امتیازات ثبت‌شده برای یک فروشنده.
     *
     * @param sellerId شناسه فروشنده
     * @return ResponseEntity حاوی تعداد امتیازات
     */
    @Operation(summary = "Get rating count for a seller")
    @GetMapping("/seller/{sellerId}/count")
    public ResponseEntity<Long> getRatingCount(@PathVariable Long sellerId) {
        // دریافت تعداد امتیازات فروشنده از سرویس
        return ResponseEntity.ok(ratingService.getRatingCountForSeller(sellerId));
    }
}