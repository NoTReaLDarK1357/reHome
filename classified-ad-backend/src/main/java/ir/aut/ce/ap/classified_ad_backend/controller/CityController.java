package ir.aut.ce.ap.classified_ad_backend.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import ir.aut.ce.ap.classified_ad_backend.dto.request.CityRequest;
import ir.aut.ce.ap.classified_ad_backend.dto.response.CityResponse;
import ir.aut.ce.ap.classified_ad_backend.service.CityService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * کنترلر مدیریت شهرها.
 * این کلاس عملیات CRUD را برای موجودیت شهر فراهم می‌کند.
 * شهرها برای مشخص کردن محل آگهی‌ها و فیلترهای جستجو استفاده می‌شوند.
 *
 * @author Aria
 * @version 1.0
 */
@RestController
@RequestMapping("/api/cities")
@Tag(name = "City Management", description = "Operations related to cities.")
public class CityController {

    private final CityService cityService;

    public CityController(CityService cityService) {
        this.cityService = cityService;
    }

    /**
     * ایجاد یک شهر جدید در سیستم.
     *
     * @param request داده‌های شهر جدید (شامل نام و استان)
     * @return ResponseEntity حاوی اطلاعات شهر ایجادشده
     */
    @Operation(summary = "Create a new city")
    @PostMapping
    public ResponseEntity<CityResponse> createCity(@Valid @RequestBody CityRequest request) {
        // اعتبارسنجی ورودی توسط @Valid و ارسال به سرویس برای ذخیره
        CityResponse response = cityService.createCity(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * دریافت لیست تمام شهرهای موجود در سیستم.
     *
     * @return ResponseEntity حاوی لیست شهرها
     */
    @Operation(summary = "Get all cities")
    @GetMapping
    public ResponseEntity<List<CityResponse>> getAllCities() {
        // دریافت لیست کامل شهرها از سرویس
        return ResponseEntity.ok(cityService.getAllCities());
    }

    /**
     * دریافت اطلاعات یک شهر بر اساس شناسه.
     *
     * @param id شناسه شهر
     * @return ResponseEntity حاوی اطلاعات شهر
     */
    @Operation(summary = "Get city by ID")
    @GetMapping("/{id}")
    public ResponseEntity<CityResponse> getCityById(@PathVariable Long id) {
        // دریافت شهر توسط شناسه از سرویس
        return ResponseEntity.ok(cityService.getCityById(id));
    }

    /**
     * دریافت یک شهر بر اساس نام دقیق (حساس به بزرگی/کوچکی حروف).
     *
     * @param name نام شهر
     * @return ResponseEntity حاوی اطلاعات شهر
     */
    @Operation(
            summary = "Get city by name",
            description = "Retrieves a city by its exact name (case-sensitive). Useful for autocomplete or validation."
    )
    @GetMapping("/by-name")
    public ResponseEntity<CityResponse> getCityByName(@RequestParam String name) {
        // جستجوی شهر بر اساس نام از طریق سرویس
        CityResponse response = cityService.getCityByName(name);
        return ResponseEntity.ok(response);
    }

    /**
     * به‌روزرسانی اطلاعات یک شهر موجود.
     *
     * @param id      شناسه شهر مورد نظر
     * @param request داده‌های جدید برای به‌روزرسانی
     * @return ResponseEntity حاوی اطلاعات شهر به‌روزرسانی‌شده
     */
    @Operation(summary = "Update a city")
    @PutMapping("/{id}")
    public ResponseEntity<CityResponse> updateCity(@PathVariable Long id, @Valid @RequestBody CityRequest request) {
        // ارسال درخواست به‌روزرسانی به سرویس
        return ResponseEntity.ok(cityService.updateCity(id, request));
    }

    /**
     * حذف یک شهر از سیستم بر اساس شناسه.
     *
     * @param id شناسه شهر
     * @return ResponseEntity با وضعیت No Content
     */
    @Operation(summary = "Delete a city")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCity(@PathVariable Long id) {
        // ارسال درخواست حذف به سرویس
        cityService.deleteCity(id);
        return ResponseEntity.noContent().build();
    }
}