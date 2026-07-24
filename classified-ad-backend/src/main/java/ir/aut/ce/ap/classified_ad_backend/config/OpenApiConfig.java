package ir.aut.ce.ap.classified_ad_backend.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * تنظیمات OpenAPI (Swagger) برای مستندسازی API.
 * این کلاس یک امنیت از نوع Bearer JWT به تمام endpointها اضافه می‌کند.
 *
 * @author Aria
 * @version 1.0
 */
@Configuration
public class OpenApiConfig {

    /**
     * یک شیء OpenAPI سفارشی با اطلاعات API و تنظیمات امنیتی JWT ایجاد می‌کند.
     *
     * @return OpenAPI پیکربندی‌شده
     */
    @Bean
    public OpenAPI customOpenAPI() {
        final String securitySchemeName = "Bearer Authentication";

        return new OpenAPI()
                .info(new Info()
                        .title("Classified Ad Backend API")
                        .version("1.0")
                        .description("API documentation for the second-hand classified ad system."))
                .addSecurityItem(new SecurityRequirement().addList(securitySchemeName))
                .components(new Components()
                        .addSecuritySchemes(securitySchemeName,
                                new SecurityScheme()
                                        .name(securitySchemeName)
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("Enter your JWT token as: Bearer <your-token>")
                        )
                );
    }
}