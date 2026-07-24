package ir.aut.ce.ap.classified_ad_backend.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import ir.aut.ce.ap.classified_ad_backend.dto.request.MessageRequest;
import ir.aut.ce.ap.classified_ad_backend.dto.request.StartConversationRequest;
import ir.aut.ce.ap.classified_ad_backend.dto.response.ConversationResponse;
import ir.aut.ce.ap.classified_ad_backend.dto.response.MessageResponse;
import ir.aut.ce.ap.classified_ad_backend.service.ConversationService;
import ir.aut.ce.ap.classified_ad_backend.service.MessageService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * کنترلر مدیریت چت و مکالمات.
 * این کلاس عملیات مربوط به شروع مکالمه، ارسال پیام و مشاهده پیام‌ها را مدیریت می‌کند.
 * کاربر احراز هویت‌شده از طریق `@RequestAttribute` به کنترلر تزریق می‌شود.
 *
 * @author Aria
 * @version 1.0
 */
@RestController
@RequestMapping("/api/chat")
@Tag(name = "Chat Management", description = "Operations related to conversations and messages.")
public class ChatController {

    private final ConversationService conversationService;
    private final MessageService messageService;

    public ChatController(ConversationService conversationService, MessageService messageService) {
        this.conversationService = conversationService;
        this.messageService = messageService;
    }

    /**
     * شروع یک مکالمه جدید با فروشنده.
     * اگر مکالمه‌ای بین خریدار و فروشنده برای آگهی مشخص وجود داشته باشد، پیام به همان مکالمه اضافه می‌شود.
     * در غیر این صورت، یک مکالمه جدید ایجاد می‌شود.
     *
     * @param request درخواست حاوی شناسه آگهی و متن اولین پیام
     * @param userId  شناسه کاربر خریدار (تزریق‌شده از فیلتر JWT)
     * @return ResponseEntity حاوی اطلاعات مکالمه ایجادشده
     */
    @Operation(summary = "Start a new conversation with a seller")
    @PostMapping("/conversations")
    public ResponseEntity<ConversationResponse> startConversation(
            @Valid @RequestBody StartConversationRequest request,
            @RequestAttribute(name = "userId") Long userId) {
        // ارسال درخواست به سرویس برای یافتن یا ایجاد مکالمه و ذخیره پیام اول
        ConversationResponse response = conversationService.startConversation(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * دریافت لیست تمام مکالمات کاربر جاری.
     * این لیست شامل مکالماتی است که کاربر در آن‌ها نقش خریدار یا فروشنده را دارد.
     *
     * @param userId شناسه کاربر جاری (تزریق‌شده)
     * @return ResponseEntity حاوی لیست مکالمات
     */
    @Operation(summary = "Get all conversations for the current user")
    @GetMapping("/conversations")
    public ResponseEntity<List<ConversationResponse>> getUserConversations(
            @RequestAttribute(name = "userId") Long userId) {
        // دریافت لیست مکالمات کاربر از سرویس
        return ResponseEntity.ok(conversationService.getUserConversations(userId));
    }

    /**
     * دریافت اطلاعات یک مکالمه خاص بر اساس شناسه.
     *
     * @param conversationId شناسه مکالمه
     * @param userId         شناسه کاربر جاری (برای بررسی دسترسی)
     * @return ResponseEntity حاوی اطلاعات مکالمه
     */
    @Operation(summary = "Get a conversation by ID")
    @GetMapping("/conversations/{conversationId}")
    public ResponseEntity<ConversationResponse> getConversationById(
            @PathVariable Long conversationId,
            @RequestAttribute(name = "userId") Long userId) {
        // سرویس بررسی می‌کند که آیا کاربر جاری عضو این مکالمه است یا خیر
        return ResponseEntity.ok(conversationService.getConversationById(conversationId, userId));
    }

    /**
     * ارسال یک پیام جدید در یک مکالمه موجود.
     *
     * @param request درخواست حاوی محتوای پیام و شناسه مکالمه
     * @param userId  شناسه کاربر ارسال‌کننده (تزریق‌شده)
     * @return ResponseEntity حاوی اطلاعات پیام ذخیره‌شده
     */
    @Operation(summary = "Send a message in a conversation")
    @PostMapping("/messages")
    public ResponseEntity<MessageResponse> sendMessage(
            @Valid @RequestBody MessageRequest request,
            @RequestAttribute(name = "userId") Long userId) {
        // ارسال درخواست پیام به سرویس پیام‌ها
        MessageResponse response = messageService.sendMessage(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * دریافت لیست تمام پیام‌های یک مکالمه خاص.
     * پیام‌ها به ترتیب زمان ارسال (قدیمی‌ترین به جدیدترین) مرتب می‌شوند.
     *
     * @param conversationId شناسه مکالمه
     * @param userId         شناسه کاربر جاری (برای بررسی دسترسی)
     * @return ResponseEntity حاوی لیست پیام‌ها
     */
    @Operation(summary = "Get all messages in a conversation")
    @GetMapping("/conversations/{conversationId}/messages")
    public ResponseEntity<List<MessageResponse>> getMessages(
            @PathVariable Long conversationId,
            @RequestAttribute(name = "userId") Long userId) {
        // فراخوانی سرویس برای دریافت پیام‌های مکالمه (متد getMessagesByConversation)
        return ResponseEntity.ok(messageService.getMessagesByConversation(conversationId, userId));
    }
}