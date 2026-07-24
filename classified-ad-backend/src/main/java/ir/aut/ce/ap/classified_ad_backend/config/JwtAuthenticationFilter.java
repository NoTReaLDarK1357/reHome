package ir.aut.ce.ap.classified_ad_backend.config;

import ir.aut.ce.ap.classified_ad_backend.entity.UserEntity;
import ir.aut.ce.ap.classified_ad_backend.entity.enums.UserStatusEnum;
import ir.aut.ce.ap.classified_ad_backend.repository.UserRepository;
import ir.aut.ce.ap.classified_ad_backend.util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Optional;

/**
 * فیلتر احراز هویت JWT که درخواست‌های دریافتی را بررسی می‌کند.
 * این فیلتر اعتبار توکن JWT را تأیید کرده، اطلاعات کاربر را استخراج کرده
 * و وضعیت کاربر را از پایگاه داده بررسی می‌کند (فعال، مسدود یا حذف‌شده).
 * در صورت مسدود یا حذف بودن کاربر، دسترسی با خطای ۴۰۳ رد می‌شود.
 *
 * @author Aria
 * @version 1.0
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;

    public JwtAuthenticationFilter(JwtUtil jwtUtil, UserRepository userRepository) {
        this.jwtUtil = jwtUtil;
        this.userRepository = userRepository;
    }

    /**
     * فیلتر اصلی که برای هر درخواست HTTP فراخوانی می‌شود.
     * در صورت وجود توکن معتبر، کاربر را از دیتابیس واکشی کرده و وضعیت او را بررسی می‌کند.
     * اگر کاربر مسدود یا حذف شده باشد، پاسخ خطای ۴۰۳ ارسال می‌شود.
     * در غیر این صورت، احراز هویت در Spring Security تنظیم می‌شود.
     *
     * @param request  درخواست HTTP
     * @param response پاسخ HTTP
     * @param filterChain زنجیره فیلترها
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);

            if (jwtUtil.validateToken(token)) {
                Long userId = jwtUtil.extractUserId(token);
                String role = jwtUtil.extractRole(token);

                // بررسی وضعیت کاربر در دیتابیس
                Optional<UserEntity> userOpt = userRepository.findById(userId);
                if (userOpt.isEmpty()) {
                    // کاربر حذف شده یا وجود ندارد
                    sendErrorResponse(response, HttpServletResponse.SC_FORBIDDEN, "User account not found.");
                    return;
                }

                UserEntity user = userOpt.get();
                if (user.getStatus() == UserStatusEnum.BLOCKED) {
                    sendErrorResponse(response, HttpServletResponse.SC_FORBIDDEN, "Your account has been blocked.");
                    return;
                }
                if (user.getStatus() == UserStatusEnum.DELETED) {
                    sendErrorResponse(response, HttpServletResponse.SC_FORBIDDEN, "This account has been deleted.");
                    return;
                }

                // اگر کاربر فعال (ACTIVE) بود، احراز هویت را ادامه بده
                request.setAttribute("userId", userId);
                request.setAttribute("role", role);

                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(userId, null, new ArrayList<>());
                SecurityContextHolder.getContext().setAuthentication(authentication);
            } else {
                System.out.println("❌ Invalid JWT token");
                // در صورت نیاز می‌توان خطای ۴۰۱ بازگرداند
            }
        }

        filterChain.doFilter(request, response);
    }

    /**
     * متد کمکی برای ارسال پاسخ خطا با فرمت JSON.
     *
     * @param response شیء پاسخ
     * @param status  کد وضعیت HTTP
     * @param message متن پیام خطا
     */
    private void sendErrorResponse(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        String json = String.format("{\"message\":\"%s\",\"status\":%d}", message, status);
        response.getWriter().write(json);
    }

    /**
     * تعیین می‌کند که آیا فیلتر نباید برای مسیر مشخصی اعمال شود (مسیرهای عمومی).
     *
     * @param request درخواست HTTP
     * @return true اگر فیلتر اعمال نشود
     */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return path.equals("/api/users/login") ||
                path.equals("/api/users/register") ||
                (path.startsWith("/api/ads") && !path.contains("/admin") && request.getMethod().equals("GET")) ||
                path.startsWith("/api/cities") ||
                path.startsWith("/api/categories") ||
                path.startsWith("/swagger-ui") ||
                path.startsWith("/v3/api-docs");
    }
}