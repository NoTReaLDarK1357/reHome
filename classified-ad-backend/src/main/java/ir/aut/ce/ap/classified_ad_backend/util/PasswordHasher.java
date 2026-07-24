package ir.aut.ce.ap.classified_ad_backend.util;

import org.springframework.stereotype.Component;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * ابزار هش‌سازی و تطابق رمزهای عبور با استفاده از الگوریتم SHA-256.
 * این کلاس جایگزینی ساده برای BCrypt فراهم کرده و در محیط‌های آموزشی/نمونه کاربرد دارد.
 *
 * @author Aria
 * @version 1.0
 */
@Component
public class PasswordHasher {

    /**
     * هش کردن یک رمز عبور خام با استفاده از الگوریتم SHA-256.
     * خروجی به صورت رشته هگزادسیمال (۱۶ کاراکتری) بازگردانده می‌شود.
     *
     * @param password رمز عبور خام
     * @return رشته هش‌شده رمز عبور
     * @throws RuntimeException اگر الگوریتم هش در دسترس نباشد
     */
    public String hash(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes());

            // تبدیل بایت‌های هش به رشته هگزادسیمال برای ذخیره‌سازی و نمایش آسان‌تر
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                hexString.append(String.format("%02x", b));
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            // در صورت عدم وجود الگوریتم SHA-256 در محیط اجرا، خطا صادر می‌شود
            throw new RuntimeException("Error hashing password", e);
        }
    }

    /**
     * تطابق رمز عبور خام با یک رشته هش‌شده.
     *
     * @param rawPassword   رمز عبور خام دریافتی از کاربر
     * @param hashedPassword رشته هش‌شده ذخیره‌شده در پایگاه داده
     * @return true اگر رمز عبور خام با هش برابر باشد، false در غیر این صورت
     */
    public boolean matches(String rawPassword, String hashedPassword) {
        // هش کردن رمز عبور خام و مقایسه با هش ذخیره‌شده (مقایسه رشته‌ای)
        return hash(rawPassword).equals(hashedPassword);
    }
}