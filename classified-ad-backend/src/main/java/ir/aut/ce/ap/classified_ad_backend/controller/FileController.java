package ir.aut.ce.ap.classified_ad_backend.controller;

import ir.aut.ce.ap.classified_ad_backend.util.FileManager;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * کنترلر مدیریت فایل‌ها و آپلود تصاویر.
 * این کلاس مسئول دریافت فایل‌های آپلود شده و ارائه‌ی آن‌ها از طریق آدرس‌های عمومی است.
 *
 * @author Aria
 * @version 1.0
 */
@RestController
@RequestMapping("/uploads")
public class FileController {

    // مسیر دایرکتوری ذخیره‌سازی تصاویر بر اساس مسیر اجرای برنامه
    private static final String UPLOAD_DIR = System.getProperty("user.dir") + "/uploads/images/";
    private final FileManager fileManager;

    public FileController(FileManager fileManager) {
        this.fileManager = fileManager;
    }

    /**
     * دریافت و ذخیره یک فایل تصویر در سرور.
     * عملیات آپلود توسط FileManager انجام می‌شود تا نام فایل یکتا تولید شود.
     *
     * @param file فایل تصویر ارسال‌شده از سمت کلاینت
     * @return نام فایل ذخیره‌شده در صورت موفقیت، یا پیام خطا در صورت شکست
     */
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<String> uploadFile(@RequestParam("file") MultipartFile file) {
        try {
            // فراخوانی FileManager برای ذخیره فایل و برگرداندن نام یکتای تولیدشده
            String fileName = fileManager.saveImage(file);
            return ResponseEntity.ok(fileName);
        } catch (Exception e) {
            // لاگ خطا و بازگرداندن پیام خطا به کلاینت
            System.err.println(">>> خطای بحرانی در آپلود فایل:");
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("Upload failed: " + e.getMessage());
        }
    }

    /**
     * ارائه یک فایل تصویر برای دسترسی عمومی (مثلاً نمایش در مرورگر یا اپلیکیشن).
     *
     * @param filename نام فایل درخواستی
     * @return ResponseEntity حاوی منبع (Resource) فایل، یا خطای Not Found
     */
    @GetMapping("/images/{filename}")
    public ResponseEntity<Resource> getImage(@PathVariable String filename) {
        try {
            // ساخت مسیر کامل فایل و تبدیل آن به Resource
            Path filePath = Paths.get(UPLOAD_DIR).resolve(filename).normalize();
            Resource resource = new UrlResource(filePath.toUri());

            // بررسی وجود و قابل خواندن بودن فایل
            if (resource.exists() && resource.isReadable()) {
                return ResponseEntity.ok()
                        .contentType(MediaType.IMAGE_JPEG)
                        .body(resource);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            // در صورت بروز خطای غیرمنتظره، خطای ۵۰۰ بازگردانده می‌شود
            return ResponseEntity.internalServerError().build();
        }
    }
}