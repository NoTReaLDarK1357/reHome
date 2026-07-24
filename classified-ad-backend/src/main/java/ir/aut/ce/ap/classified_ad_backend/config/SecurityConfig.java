package ir.aut.ce.ap.classified_ad_backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * تنظیمات امنیتی Spring Security.
 * این کلاس دسترسی‌ها به endpointها را مشخص کرده و فیلتر JWT را قبل از فیلترهای پیش‌فرض اضافه می‌کند.
 *
 * @author Aria
 * @version 1.0
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    /**
     * زنجیره فیلترهای امنیتی را پیکربندی می‌کند.
     * شامل غیرفعال‌سازی CSRF، تنظیمات CORS، مدیریت نشست stateless،
     * تعیین مسیرهای عمومی و محافظت‌شده، و افزودن فیلتر JWT.
     *
     * @param http شیء HttpSecurity برای پیکربندی
     * @return SecurityFilterChain ساخته‌شده
     * @throws Exception در صورت بروز خطا در پیکربندی
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // مسیرهای عمومی
                        .requestMatchers("/api/users/register", "/api/users/login").permitAll()
                        .requestMatchers("/api/ads", "/api/ads/{id}", "/api/ads/search").permitAll()
                        .requestMatchers("/api/cities/**", "/api/categories/**").permitAll()
                        .requestMatchers("/uploads/**").permitAll()
                        .requestMatchers("/api/ratings/**").permitAll()
                        // مستندات Swagger
                        .requestMatchers("/swagger-ui/**", "/v3/api-docs/**", "/swagger-ui.html", "/docs/**").permitAll()
                        // هر مسیر دیگر نیاز به احراز هویت دارد
                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * منبع پیکربندی CORS را فراهم می‌کند.
     * به همه دامنه‌ها، متدها و هدرها اجازه می‌دهد.
     *
     * @return CorsConfigurationSource
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of("*"));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setExposedHeaders(List.of("Authorization"));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}