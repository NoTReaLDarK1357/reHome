package ir.aut.ce.ap.frontend.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.http.HttpResponse;
import java.util.Map;

public class ApiErrorParser {

    private static final ObjectMapper mapper = new ObjectMapper();

    /**
     * بدنه پاسخ خطا را دریافت کرده و پیام خطای خوانا را استخراج می‌کند.
     * از ساختار استاندارد بک‌اند (کلید 'message') یا خطاهای اعتبارسنجی (کلیدهای فیلد) پشتیبانی می‌کند.
     */
    public static String extractErrorMessage(HttpResponse<String> response) {
        // اگر بدنه خالی باشد
        if (response.body() == null || response.body().isBlank()) {
            return "Unknown error (status " + response.statusCode() + ")";
        }

        try {
            Map<String, Object> errorMap = mapper.readValue(response.body(), Map.class);

            // 1. اولویت اول: کلید "message" (خطاهای عمومی و سفارشی بک‌اند)
            if (errorMap.containsKey("message") && errorMap.get("message") != null) {
                return errorMap.get("message").toString();
            }

            // 2. اولویت دوم: کلید "error" (خطاهای پیش‌فرض Spring Boot)
            if (errorMap.containsKey("error")) {
                return errorMap.get("error").toString();
            }

            // 3. اولویت سوم: خطاهای اعتبارسنجی (Validation)
            // در این حالت کلیدها نام فیلدها و مقدارها پیام خطا هستند
            if (errorMap.size() > 0 && !errorMap.containsKey("timestamp") && !errorMap.containsKey("path")) {
                StringBuilder sb = new StringBuilder();
                for (Map.Entry<String, Object> entry : errorMap.entrySet()) {
                    if (sb.length() > 0) sb.append(". ");
                    sb.append(entry.getValue());
                }
                return sb.toString();
            }

            // 4. در غیر این صورت بدنه خام را برمی‌گردانیم (اگر طولانی نباشد)
            String body = response.body();
            if (body.length() > 150) {
                body = body.substring(0, 147) + "...";
            }
            return "Server error (status " + response.statusCode() + "): " + body;

        } catch (Exception e) {
            // اگر JSON معتبر نباشد، بدنه خام را برمی‌گردانیم
            return "Could not parse server error: " + response.body();
        }
    }
}