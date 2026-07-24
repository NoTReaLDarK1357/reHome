package ir.aut.ce.ap.classified_ad_backend.util;

import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

/**
 * مدیریت عملیات ذخیره‌سازی فایل‌های آپلود شده در سرور.
 * این کلاس با تولید نام‌های یکتا، از تداخل فایل‌ها جلوگیری کرده و پوشه‌های لازم را ایجاد می‌کند.
 *
 * @author Aria
 * @version 1.0
 */
@Component
public class FileManager {

    // دایرکتوری ذخیره‌سازی تصاویر نسبت به ریشه پروژه
    private static final String UPLOAD_DIR = "uploads/images/";

    /**
     * ذخیره یک فایل تصویر در سرور.
     * در صورت عدم وجود دایرکتوری، آن را ایجاد کرده و نام فایل یکتا (UUID + پسوند) تولید می‌کند.
     *
     * @param file فایل مالتی‌پارت دریافتی از سمت کلاینت
     * @return نام فایل ذخیره‌شده (بدون مسیر دایرکتوری)
     * @throws IOException در صورت بروز خطا در عملیات خواندن یا نوشتن فایل
     */
    public String saveImage(MultipartFile file) throws IOException {
        // ساختن مسیر کامل دایرکتوری از روی رشته ثابت
        Path uploadPath = Paths.get(UPLOAD_DIR);

        // اگر دایرکتوری وجود نداشته باشد، آن را ایجاد می‌کنیم
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        // استخراج پسوند فایل از نام اصلی برای حفظ نوع محتوا
        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }

        // تولید یک نام یکتا و تمیز با استفاده از UUID (جهت جلوگیری از تداخل و هک مسیر فایل)
        String fileName = UUID.randomUUID() + extension;

        // ترکیب مسیر و نام فایل و کپی کردن محتوای فایل دریافتی به آنجا
        Path filePath = uploadPath.resolve(fileName);
        Files.copy(file.getInputStream(), filePath);

        // فقط نام فایل را برمی‌گردانیم (فرانت‌اند آدرس کامل را با استفاده از BASE_URL می‌سازد)
        return fileName;
    }
}