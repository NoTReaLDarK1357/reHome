package ir.aut.ce.ap.classified_ad_backend.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.HashMap;
import java.util.Map;

/**
 * مدیریت متمرکز خطاها و استثناهای برنامه در سطح REST API.
 * این کلاس خطاهای سفارشی و خطاهای اعتبارسنجی Spring را به پاسخ‌های استاندارد JSON تبدیل می‌کند.
 *
 * @author Aria
 * @version 1.0
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    /**
     * مدیریت خطاهای اعتبارسنجی هنگام استفاده از `@Valid` در پارامترهای کنترلر.
     * یک نقشه (Map) شامل نام فیلدهای دارای خطا و پیام خطای مربوط به هر فیلد را برمی‌گرداند.
     *
     * @param ex استثنای اعتبارسنجی
     * @return ResponseEntity شامل نقشه خطاهای فیلدها و کد وضعیت 400 (Bad Request)
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        // ایجاد یک نقشه برای نگهداری نام فیلدها و پیام‌های خطای متناظر
        Map<String, String> errors = new HashMap<>();
        // استخراج خطاهای هر فیلد از نتیجه اتصال (BindingResult) و افزودن به نقشه
        ex.getBindingResult().getFieldErrors().forEach(error ->
                errors.put(error.getField(), error.getDefaultMessage())
        );
        // بازگرداندن نقشه خطاها با کد وضعیت 400 (Bad Request)
        return new ResponseEntity<>(errors, HttpStatus.BAD_REQUEST);
    }

    /**
     * مدیریت استثنای سفارشی `ValidationException`.
     * یک پاسخ استاندارد با کلید `message` و کد وضعیت 400 برمی‌گرداند.
     *
     * @param ex استثنای اعتبارسنجی سفارشی
     * @return ResponseEntity شامل پیام خطا و کد وضعیت 400
     */
    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<Map<String, String>> handleValidationException(ValidationException ex) {
        Map<String, String> errorResponse = new HashMap<>();
        errorResponse.put("message", ex.getMessage());
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    /**
     * مدیریت استثنای سفارشی `DuplicateException` (تکرار داده).
     * یک پاسخ استاندارد با کلید `message` و کد وضعیت 409 (Conflict) برمی‌گرداند.
     *
     * @param ex استثنای تکراری بودن داده
     * @return ResponseEntity شامل پیام خطا و کد وضعیت 409
     */
    @ExceptionHandler(DuplicateException.class)
    public ResponseEntity<Map<String, String>> handleDuplicateException(DuplicateException ex) {
        Map<String, String> errorResponse = new HashMap<>();
        errorResponse.put("message", ex.getMessage());
        return new ResponseEntity<>(errorResponse, HttpStatus.CONFLICT);
    }

    /**
     * مدیریت استثنای سفارشی `UnauthorizedException` (دسترسی غیرمجاز).
     * یک پاسخ استاندارد با کلید `message` و کد وضعیت 403 (Forbidden) برمی‌گرداند.
     *
     * @param ex استثنای عدم دسترسی
     * @return ResponseEntity شامل پیام خطا و کد وضعیت 403
     */
    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<Map<String, String>> handleUnauthorizedException(UnauthorizedException ex) {
        Map<String, String> errorResponse = new HashMap<>();
        errorResponse.put("message", ex.getMessage());
        return new ResponseEntity<>(errorResponse, HttpStatus.FORBIDDEN);
    }

    /**
     * مدیریت تمام استثناهای پیش‌بینی‌نشده و عمومی.
     * یک پاسخ عمومی با کد وضعیت 500 (Internal Server Error) برمی‌گرداند.
     *
     * @param ex استثنای عمومی
     * @return ResponseEntity شامل پیام خطای عمومی و کد وضعیت 500
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleGlobalException(Exception ex) {
        Map<String, String> errorResponse = new HashMap<>();
        errorResponse.put("message", "An unexpected error occurred: " + ex.getMessage());
        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}