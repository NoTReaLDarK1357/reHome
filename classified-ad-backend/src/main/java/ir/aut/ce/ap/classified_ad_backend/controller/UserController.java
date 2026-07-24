package ir.aut.ce.ap.classified_ad_backend.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import ir.aut.ce.ap.classified_ad_backend.dto.request.*;
import ir.aut.ce.ap.classified_ad_backend.dto.response.JwtResponse;
import ir.aut.ce.ap.classified_ad_backend.dto.response.UserResponse;
import ir.aut.ce.ap.classified_ad_backend.entity.UserEntity;
import ir.aut.ce.ap.classified_ad_backend.entity.enums.UserStatusEnum;
import ir.aut.ce.ap.classified_ad_backend.exception.UnauthorizedException;
import ir.aut.ce.ap.classified_ad_backend.exception.ValidationException;
import ir.aut.ce.ap.classified_ad_backend.repository.UserRepository;
import ir.aut.ce.ap.classified_ad_backend.service.UserService;
import ir.aut.ce.ap.classified_ad_backend.util.JwtUtil;
import ir.aut.ce.ap.classified_ad_backend.util.PasswordHasher;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * کنترلر مدیریت کاربران و احراز هویت.
 * این کلاس شامل عملیات عمومی (ثبت‌نام، ورود)، عملیات کاربر احراز هویت‌شده (پروفایل، تغییر رمز)
 * و عملیات مدیریتی ادمین (مشاهده، مسدود، رفع مسدودی، حذف کاربران) است.
 *
 * @author Aria
 * @version 1.0
 */
@RestController
@RequestMapping("/api/users")
@Tag(name = "User Rest API Endpoints", description = "Operations related to users.")
public class UserController {

    private final UserService userService;
    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;
    private final PasswordHasher passwordHasher;

    public UserController(UserService userService,
                          UserRepository userRepository,
                          JwtUtil jwtUtil,
                          PasswordHasher passwordHasher) {
        this.userService = userService;
        this.userRepository = userRepository;
        this.jwtUtil = jwtUtil;
        this.passwordHasher = passwordHasher;
    }

    // ==================== Public Endpoints ====================

    /**
     * ثبت‌نام یک کاربر جدید در سیستم.
     * اعتبارسنجی‌های یکتایی نام کاربری، شماره تماس و ایمیل در سرویس انجام می‌شود.
     *
     * @param request داده‌های ثبت‌نام کاربر
     * @return ResponseEntity حاوی اطلاعات کاربر ایجادشده
     */
    @Operation(
            summary = "Register a new user",
            description = "Creates a new user account with the provided details. Username and phone must be unique."
    )
    @PostMapping("/register")
    public ResponseEntity<UserResponse> registerUser(@Valid @RequestBody RegisterRequest request) {
        // ارسال درخواست به سرویس برای ثبت‌نام کاربر
        UserResponse response = userService.registerUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * ورود کاربر به سیستم با نام کاربری و رمز عبور.
     * اگر کاربر مسدود شده باشد، دسترسی رد می‌شود. در صورت موفقیت، یک توکن JWT تولید می‌شود.
     *
     * @param request داده‌های ورود (نام کاربری و رمز عبور)
     * @return ResponseEntity حاوی توکن JWT و اطلاعات کاربر
     */
    @Operation(
            summary = "Login user",
            description = "Authenticates a user with username and password. Returns a JWT token if successful."
    )
    @PostMapping("/login")
    public ResponseEntity<JwtResponse> login(@Valid @RequestBody JwtRequest request) {
        // بررسی وجود کاربر با نام کاربری و وضعیت غیر از DELETED
        UserEntity user = userRepository.findByUserNameAndStatusNot(request.getUsername(), UserStatusEnum.DELETED)
                .orElseThrow(() -> new ValidationException("Invalid username or password"));

        // تطابق رمز عبور وارد شده با رمز ذخیره‌شده
        if (!passwordHasher.matches(request.getPassword(), user.getPassword())) {
            throw new ValidationException("Invalid username or password");
        }

        // بررسی وضعیت کاربر؛ در صورت مسدود بودن، خطا صادر می‌شود
        if (user.getStatus() == UserStatusEnum.BLOCKED) {
            throw new UnauthorizedException("Your account has been blocked.");
        }

        // تولید توکن JWT حاوی اطلاعات کاربر
        String token = jwtUtil.generateToken(
                user.getId(),
                user.getUserName(),
                user.getRole().name()
        );

        // بازگرداندن توکن و اطلاعات کاربر به فرانت‌اند
        return ResponseEntity.ok(new JwtResponse(
                token,
                user.getId(),
                user.getUserName(),
                user.getRole().name()
        ));
    }

    /**
     * دریافت اطلاعات یک کاربر بر اساس نام کاربری (برای نمایش عمومی فروشنده).
     *
     * @param username نام کاربری
     * @return ResponseEntity حاوی اطلاعات کاربر
     */
    @Operation(
            summary = "Get user by username",
            description = "Retrieves user details by username (for displaying seller info)."
    )
    @GetMapping("/by-username/{username}")
    public ResponseEntity<UserResponse> getUserByUsername(@PathVariable String username) {
        // فراخوانی سرویس برای دریافت کاربر توسط نام کاربری
        UserResponse response = userService.getUserByUsername(username);
        return ResponseEntity.ok(response);
    }

    // ==================== Authenticated User Endpoints ====================

    /**
     * دریافت پروفایل کاربر احراز هویت‌شده جاری.
     *
     * @param userId شناسه کاربر (تزریق‌شده از فیلتر JWT)
     * @return ResponseEntity حاوی اطلاعات پروفایل
     */
    @Operation(
            summary = "Get current user profile",
            description = "Retrieves the profile of the logged-in user."
    )
    @GetMapping("/profile")
    public ResponseEntity<UserResponse> getProfile(@RequestAttribute(name = "userId") Long userId) {
        // دریافت اطلاعات کاربر جاری از سرویس
        UserResponse response = userService.getUserById(userId);
        return ResponseEntity.ok(response);
    }

    /**
     * به‌روزرسانی نام و ایمیل کاربر احراز هویت‌شده جاری.
     *
     * @param userId  شناسه کاربر (تزریق‌شده)
     * @param request داده‌های جدید برای به‌روزرسانی
     * @return ResponseEntity حاوی اطلاعات به‌روزرسانی‌شده کاربر
     */
    @Operation(
            summary = "Update current user profile",
            description = "Updates the full name and/or email of the logged-in user."
    )
    @PutMapping("/profile")
    public ResponseEntity<UserResponse> updateProfile(
            @RequestAttribute(name = "userId") Long userId,
            @Valid @RequestBody UpdateProfileRequest request) {
        // ارسال درخواست به‌روزرسانی به سرویس
        UserResponse response = userService.updateProfile(userId, request);
        return ResponseEntity.ok(response);
    }

    /**
     * تغییر رمز عبور کاربر جاری.
     * رمز عبور فعلی برای تأیید هویت بررسی می‌شود.
     *
     * @param userId  شناسه کاربر (تزریق‌شده)
     * @param request حاوی رمز عبور فعلی و جدید
     * @return ResponseEntity با وضعیت OK
     */
    @Operation(
            summary = "Change password",
            description = "Changes the password of the logged-in user after verifying the old password."
    )
    @PutMapping("/change-password")
    public ResponseEntity<Void> changePassword(
            @RequestAttribute(name = "userId") Long userId,
            @Valid @RequestBody ChangePasswordRequest request) {
        // ارسال درخواست تغییر رمز به سرویس
        userService.changePassword(userId, request);
        return ResponseEntity.ok().build();
    }

    /**
     * حذف نرم حساب کاربری جاری.
     * وضعیت کاربر در پایگاه داده به `DELETED` تغییر می‌کند.
     *
     * @param userId شناسه کاربر (تزریق‌شده)
     * @return ResponseEntity با وضعیت No Content
     */
    @Operation(
            summary = "Delete current user account",
            description = "Soft-deletes the account of the logged-in user (status becomes DELETED)."
    )
    @DeleteMapping("/profile")
    public ResponseEntity<Void> deleteProfile(@RequestAttribute(name = "userId") Long userId) {
        // ارسال درخواست حذف خودکار به سرویس
        userService.deleteUser(userId, userId);
        return ResponseEntity.noContent().build();
    }

    // ==================== Admin Endpoints ====================

    /**
     * دریافت لیست تمام کاربران (به جز کاربران حذف‌شده) برای ادمین.
     *
     * @param adminUserId شناسه ادمین (تزریق‌شده)
     * @return ResponseEntity حاوی لیست کاربران
     */
    @Operation(
            summary = "Get all users (Admin only)",
            description = "Retrieves a list of all non-deleted users. Accessible only by administrators."
    )
    @GetMapping("/admin/users")
    public ResponseEntity<List<UserResponse>> getAllUsers(@RequestAttribute(name = "userId") Long adminUserId) {
        // فراخوانی سرویس برای دریافت لیست کاربران
        List<UserResponse> users = userService.getAllUsers(adminUserId);
        return ResponseEntity.ok(users);
    }

    /**
     * مسدود کردن یک کاربر توسط ادمین (وضعیت به `BLOCKED` تغییر می‌کند).
     *
     * @param adminUserId شناسه ادمین (تزریق‌شده)
     * @param userId      شناسه کاربر هدف
     * @return ResponseEntity با وضعیت OK
     */
    @Operation(
            summary = "Block a user (Admin only)",
            description = "Blocks a user account. Accessible only by administrators."
    )
    @PutMapping("/admin/users/{userId}/block")
    public ResponseEntity<Void> blockUser(
            @RequestAttribute(name = "userId") Long adminUserId,
            @PathVariable Long userId) {
        // ارسال درخواست مسدودسازی به سرویس
        userService.blockUser(adminUserId, userId);
        return ResponseEntity.ok().build();
    }

    /**
     * رفع مسدودی یک کاربر توسط ادمین (وضعیت به `ACTIVE` بازمی‌گردد).
     *
     * @param adminUserId شناسه ادمین (تزریق‌شده)
     * @param userId      شناسه کاربر هدف
     * @return ResponseEntity با وضعیت OK
     */
    @Operation(
            summary = "Unblock a user (Admin only)",
            description = "Unblocks a previously blocked user. Accessible only by administrators."
    )
    @PutMapping("/admin/users/{userId}/unblock")
    public ResponseEntity<Void> unblockUser(
            @RequestAttribute(name = "userId") Long adminUserId,
            @PathVariable Long userId) {
        // ارسال درخواست رفع مسدودی به سرویس
        userService.unblockUser(adminUserId, userId);
        return ResponseEntity.ok().build();
    }

    /**
     * حذف نرم یک کاربر توسط ادمین (وضعیت به `DELETED` تغییر می‌کند).
     * ادمین نمی‌تواند ادمین دیگر را حذف کند.
     *
     * @param adminUserId شناسه ادمین (تزریق‌شده)
     * @param userId      شناسه کاربر هدف
     * @return ResponseEntity با وضعیت No Content
     */
    @Operation(
            summary = "Delete a user (Admin only)",
            description = "Soft-deletes a user account. Admin cannot delete another admin. Accessible only by administrators."
    )
    @DeleteMapping("/admin/users/{userId}")
    public ResponseEntity<Void> deleteUser(
            @RequestAttribute(name = "userId") Long adminUserId,
            @PathVariable Long userId) {
        // ارسال درخواست حذف کاربر به سرویس
        userService.deleteUser(adminUserId, userId);
        return ResponseEntity.noContent().build();
    }
}