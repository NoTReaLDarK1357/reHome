package ir.aut.ce.ap.classified_ad_backend.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import ir.aut.ce.ap.classified_ad_backend.dto.request.MessageRequest;
import ir.aut.ce.ap.classified_ad_backend.dto.response.MessageResponse;
import ir.aut.ce.ap.classified_ad_backend.service.MessageService;
import ir.aut.ce.ap.classified_ad_backend.util.JwtUtil;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * کنترلر مدیریت پیام‌های درون مکالمات.
 * این کلاس عملیات ارسال و دریافت پیام‌ها را برای مکالمات مشخص مدیریت می‌کند.
 * احراز هویت از طریق هدر `Authorization` انجام می‌شود.
 *
 * @author Aria
 * @version 1.0
 */
@RestController
@RequestMapping("/api/conversations")
@Tag(name = "Message Management", description = "Operations related to messages within conversations.")
public class MessageController {

    private final MessageService messageService;
    private final JwtUtil jwtUtil;

    public MessageController(MessageService messageService, JwtUtil jwtUtil) {
        this.messageService = messageService;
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
     * دریافت لیست تمام پیام‌های یک مکالمه خاص.
     * پیام‌ها به ترتیب زمان ارسال (قدیمی‌ترین به جدیدترین) مرتب می‌شوند.
     *
     * @param conversationId شناسه مکالمه
     * @param authHeader     هدر احراز هویت
     * @return ResponseEntity حاوی لیست پیام‌های مکالمه
     */
    @Operation(summary = "Get all messages of a conversation")
    @GetMapping("/{conversationId}/messages")
    public ResponseEntity<List<MessageResponse>> getConversationMessages(
            @PathVariable Long conversationId,
            @RequestHeader("Authorization") String authHeader) {
        // استخراج کاربر و ارسال به سرویس پیام‌ها برای دریافت لیست پیام‌ها
        Long userId = getUserIdFromToken(authHeader);
        return ResponseEntity.ok(messageService.getMessagesByConversation(conversationId, userId));
    }

    /**
     * ارسال یک پیام جدید در یک مکالمه موجود.
     * شناسه مکالمه از مسیر URL استخراج شده و به درخواست اضافه می‌شود.
     *
     * @param conversationId شناسه مکالمه
     * @param request        محتوای پیام
     * @param authHeader     هدر احراز هویت
     * @return ResponseEntity حاوی اطلاعات پیام ذخیره‌شده
     */
    @Operation(summary = "Send a new message to a conversation")
    @PostMapping("/{conversationId}/messages")
    public ResponseEntity<MessageResponse> sendMessage(
            @PathVariable Long conversationId,
            @Valid @RequestBody MessageRequest request,
            @RequestHeader("Authorization") String authHeader) {
        // استخراج کاربر ارسال‌کننده
        Long userId = getUserIdFromToken(authHeader);
        // تنظیم شناسه مکالمه در درخواست برای سرویس
        request.setConversationId(conversationId);
        // ارسال درخواست به سرویس برای ذخیره پیام
        MessageResponse response = messageService.sendMessage(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}