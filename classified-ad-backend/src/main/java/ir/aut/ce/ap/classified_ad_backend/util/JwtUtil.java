package ir.aut.ce.ap.classified_ad_backend.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.function.Function;

/**
 * ابزار مدیریت توکن‌های JWT.
 * این کلاس وظایف تولید، اعتبارسنجی و استخراج ادعاها (Claims) از توکن‌های JWT را بر عهده دارد.
 *
 * @author Aria
 * @version 1.0
 */
@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private Long expiration;

    /**
     * تولید کلید مخفی امضای JWT بر اساس رشته secret.
     * از الگوریتم HMAC SHA-256 برای امضا استفاده می‌شود.
     *
     * @return کلید مخفی از نوع SecretKey
     */
    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * تولید یک توکن JWT جدید با استفاده از شناسه کاربر، نام کاربری و نقش.
     * توکن حاوی تاریخ صدور و تاریخ انقضا (طبق تنظیمات application.yaml) است.
     *
     * @param userId   شناسه کاربر
     * @param username نام کاربری
     * @param role     نقش کاربر در سیستم
     * @return توکن JWT به صورت رشته
     */
    public String generateToken(Long userId, String username, String role) {
        return Jwts.builder()
                .claim("userId", userId)
                .claim("username", username)
                .claim("role", role)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getSigningKey())
                .compact();
    }

    /**
     * اعتبارسنجی امضا و ساختار توکن JWT.
     *
     * @param token رشته توکن JWT
     * @return true اگر توکن معتبر باشد، false در غیر این صورت
     */
    public boolean validateToken(String token) {
        try {
            Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * استخراج شناسه کاربر (userId) از توکن.
     *
     * @param token رشته توکن JWT
     * @return شناسه کاربر به صورت Long
     */
    public Long extractUserId(String token) {
        return extractClaim(token, claims -> claims.get("userId", Long.class));
    }

    /**
     * استخراج نام کاربری (username) از توکن.
     *
     * @param token رشته توکن JWT
     * @return نام کاربری به صورت String
     */
    public String extractUsername(String token) {
        return extractClaim(token, claims -> claims.get("username", String.class));
    }

    /**
     * استخراج نقش کاربر (role) از توکن.
     *
     * @param token رشته توکن JWT
     * @return نقش کاربر به صورت String
     */
    public String extractRole(String token) {
        return extractClaim(token, claims -> claims.get("role", String.class));
    }

    /**
     * استخراج تاریخ انقضا از توکن.
     *
     * @param token رشته توکن JWT
     * @return تاریخ انقضا به صورت Date
     */
    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    /**
     * متد کمکی عمومی برای استخراج هر نوع ادعا از توکن با استفاده از یک تابع تبدیل.
     *
     * @param token         رشته توکن JWT
     * @param claimsResolver تابعی که Claims را به نوع مورد نظر تبدیل می‌کند
     * @param <T>           نوع داده خروجی
     * @return مقدار استخراج‌شده از ادعاها
     */
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    /**
     * استخراج تمام ادعاهای موجود در توکن.
     *
     * @param token رشته توکن JWT
     * @return شیء Claims حاوی تمام ادعاها
     */
    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * بررسی می‌کند که آیا توکن منقضی شده است یا خیر.
     *
     * @param token رشته توکن JWT
     * @return true اگر توکن منقضی شده باشد
     */
    public boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }
}