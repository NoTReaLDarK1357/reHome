package ir.aut.ce.ap.classified_ad_backend.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import ir.aut.ce.ap.classified_ad_backend.dto.request.CategoryRequest;
import ir.aut.ce.ap.classified_ad_backend.dto.response.CategoryResponse;
import ir.aut.ce.ap.classified_ad_backend.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * کنترلر مدیریت دسته‌بندی‌ها (Categories).
 * این کلاس عملیات CRUD را برای دسته‌بندی‌های آگهی فراهم می‌کند.
 * ساختار دسته‌بندی‌ها به صورت سلسله‌مراتبی (زیردسته) پشتیبانی می‌شود.
 *
 * @author Aria
 * @version 1.0
 */
@RestController
@RequestMapping("/api/categories")
@Tag(name = "Category Management", description = "Operations related to categories (with hierarchy support).")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    /**
     * ایجاد یک دسته‌بندی جدید.
     * دسته‌بندی می‌تواند یک زیردسته (با parentCategoryId) یا یک دسته اصلی باشد.
     *
     * @param request داده‌های دسته‌بندی جدید (شامل نام، توضیحات و شناسه والد اختیاری)
     * @return ResponseEntity حاوی اطلاعات دسته‌بندی ایجادشده
     */
    @Operation(summary = "Create a new category (with optional parent)")
    @PostMapping
    public ResponseEntity<CategoryResponse> createCategory(@Valid @RequestBody CategoryRequest request) {
        // ارسال درخواست به سرویس برای ایجاد دسته‌بندی
        CategoryResponse response = categoryService.createCategory(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * دریافت لیست تمام دسته‌بندی‌های موجود.
     *
     * @return ResponseEntity حاوی لیست دسته‌بندی‌ها
     */
    @Operation(summary = "Get all categories")
    @GetMapping
    public ResponseEntity<List<CategoryResponse>> getAllCategories() {
        // دریافت همه دسته‌بندی‌ها از سرویس
        return ResponseEntity.ok(categoryService.getAllCategories());
    }

    /**
     * دریافت اطلاعات یک دسته‌بندی بر اساس شناسه.
     *
     * @param id شناسه دسته‌بندی
     * @return ResponseEntity حاوی اطلاعات دسته‌بندی
     */
    @Operation(summary = "Get category by ID")
    @GetMapping("/{id}")
    public ResponseEntity<CategoryResponse> getCategoryById(@PathVariable Long id) {
        // دریافت دسته‌بندی توسط شناسه
        return ResponseEntity.ok(categoryService.getCategoryById(id));
    }

    /**
     * دریافت یک دسته‌بندی بر اساس نام دقیق.
     *
     * @param name نام دسته‌بندی
     * @return ResponseEntity حاوی اطلاعات دسته‌بندی
     */
    @Operation(
            summary = "Get category by name",
            description = "Retrieves a category by its exact name (case-sensitive). Useful for validation and auto-complete."
    )
    @GetMapping("/by-name")
    public ResponseEntity<CategoryResponse> getCategoryByName(@RequestParam String name) {
        // دریافت دسته‌بندی توسط نام
        CategoryResponse response = categoryService.getCategoryByName(name);
        return ResponseEntity.ok(response);
    }

    /**
     * به‌روزرسانی اطلاعات یک دسته‌بندی موجود.
     *
     * @param id      شناسه دسته‌بندی
     * @param request داده‌های جدید برای به‌روزرسانی
     * @return ResponseEntity حاوی اطلاعات دسته‌بندی به‌روزرسانی‌شده
     */
    @Operation(summary = "Update a category")
    @PutMapping("/{id}")
    public ResponseEntity<CategoryResponse> updateCategory(@PathVariable Long id, @Valid @RequestBody CategoryRequest request) {
        // ارسال درخواست به‌روزرسانی به سرویس
        return ResponseEntity.ok(categoryService.updateCategory(id, request));
    }

    /**
     * حذف یک دسته‌بندی بر اساس شناسه.
     *
     * @param id شناسه دسته‌بندی
     * @return ResponseEntity با وضعیت No Content
     */
    @Operation(summary = "Delete a category")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable Long id) {
        // ارسال درخواست حذف به سرویس
        categoryService.deleteCategory(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * دریافت لیست زیردسته‌های یک دسته‌بندی والد بر اساس شناسه والد.
     *
     * @param parentId شناسه دسته‌بندی والد
     * @return ResponseEntity حاوی لیست زیردسته‌ها
     */
    @Operation(summary = "Get subcategories of a parent category")
    @GetMapping("/{parentId}/subcategories")
    public ResponseEntity<List<CategoryResponse>> getSubcategories(@PathVariable Long parentId) {
        // دریافت زیردسته‌ها از سرویس با استفاده از شناسه والد
        return ResponseEntity.ok(categoryService.getSubcategories(parentId));
    }
}