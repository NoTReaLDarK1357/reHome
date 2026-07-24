package ir.aut.ce.ap.classified_ad_backend.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import ir.aut.ce.ap.classified_ad_backend.dto.request.StartConversationRequest;
import ir.aut.ce.ap.classified_ad_backend.dto.response.ConversationResponse;
import ir.aut.ce.ap.classified_ad_backend.service.ConversationService;
import ir.aut.ce.ap.classified_ad_backend.util.JwtUtil;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * کنترلر مدیریت مکالمات (معادل چت).
 * این کلاس عملیات مربوط به مکالمات (شروع، لیست، مشاهده و حذف) را مدیریت می‌کند.
 * برخلاف ChatController، این کنترلر احراز هویت را از طریق هدر `Authorization` انجام می‌دهد.
 *
 * @author Aria
 * @version 1.0
 */
@RestController
@RequestMapping("/api/conversations")
@Tag(name = "Conversation Management", description = "Operations related to conversations/chat.")
public class ConversationController {

    private final ConversationService conversationService;
    private final JwtUtil jwtUtil;

    public ConversationController(ConversationService conversationService, JwtUtil jwtUtil) {
        this.conversationService = conversationService;
        this.jwtUtil = jwtUtil;
    }

    /**
     * استخراج شناسه کاربر از هدر احراز هویت.
     * این متد کمکی توکن JWT را از هدر Authorization استخراج کرده و userId را برمی‌گرداند.
     *
     * @param authHeader هدر Authorization حاوی توکن Bearer
     * @return شناسه کاربر (userId) استخراج‌شده از توکن
     * @throws RuntimeException اگر هدر نامعتبر یا توکن وجود نداشته باشد
     */
    private Long getUserIdFromToken(String authHeader) {
        // بررسی وجود هدر و فرمت صحیح آن
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new RuntimeException("Missing or invalid Authorization header");
        }
        // حذف پیشوند "Bearer " و استخراج userId از توکن
        String token = authHeader.substring(7);
        return jwtUtil.extractUserId(token);
    }

    /**
     * شروع یک مکالمه جدید.
     *
     * @param request    درخواست حاوی شناسه آگهی و متن اولین پیام
     * @param authHeader هدر احراز هویت
     * @return ResponseEntity حاوی اطلاعات مکالمه ایجادشده
     */
    @Operation(summary = "Start a new conversation")
    @PostMapping
    public ResponseEntity<ConversationResponse> startConversation(
            @Valid @RequestBody StartConversationRequest request,
            @RequestHeader("Authorization") String authHeader) {
        // استخراج کاربر ارسال‌کننده و ارسال به سرویس برای شروع مکالمه
        Long userId = getUserIdFromToken(authHeader);
        ConversationResponse response = conversationService.startConversation(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * دریافت لیست تمام مکالمات کاربر جاری.
     *
     * @param authHeader هدر احراز هویت
     * @return ResponseEntity حاوی لیست مکالمات کاربر
     */
    @Operation(summary = "Get all conversations for current user")
    @GetMapping
    public ResponseEntity<List<ConversationResponse>> getUserConversations(
            @RequestHeader("Authorization") String authHeader) {
        // استخراج کاربر و دریافت لیست مکالمات از سرویس
        Long userId = getUserIdFromToken(authHeader);
        return ResponseEntity.ok(conversationService.getUserConversations(userId));
    }

    /**
     * دریافت اطلاعات یک مکالمه خاص بر اساس شناسه.
     *
     * @param conversationId شناسه مکالمه
     * @param authHeader     هدر احراز هویت
     * @return ResponseEntity حاوی اطلاعات مکالمه
     */
    @Operation(summary = "Get a specific conversation by ID")
    @GetMapping("/{conversationId}")
    public ResponseEntity<ConversationResponse> getConversationById(
            @PathVariable Long conversationId,
            @RequestHeader("Authorization") String authHeader) {
        // استخراج کاربر و ارسال به سرویس برای دریافت مکالمه (با بررسی دسترسی)
        Long userId = getUserIdFromToken(authHeader);
        return ResponseEntity.ok(conversationService.getConversationById(conversationId, userId));
    }

    /**
     * حذف یک مکالمه بر اساس شناسه توسط کاربر.
     * کاربر باید خریدار یا فروشنده در آن مکالمه باشد تا اجازه حذف داشته باشد.
     *
     * @param conversationId شناسه مکالمه
     * @param authHeader     هدر احراز هویت
     * @return ResponseEntity با وضعیت No Content
     */
    @Operation(summary = "Delete a conversation")
    @DeleteMapping("/{conversationId}")
    public ResponseEntity<Void> deleteConversation(
            @PathVariable Long conversationId,
            @RequestHeader("Authorization") String authHeader) {
        // استخراج کاربر و ارسال به سرویس برای حذف مکالمه
        Long userId = getUserIdFromToken(authHeader);
        conversationService.deleteConversation(conversationId, userId);
        return ResponseEntity.noContent().build();
    }
}