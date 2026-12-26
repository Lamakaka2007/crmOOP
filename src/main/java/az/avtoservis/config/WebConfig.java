package az.avtoservis.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.http.CacheControl;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.time.Duration;

/**
 * Bir neçə MB-lıq 3D modelləri brauzer bir gün saxlayır. Skript və stillər saxlanmır:
 * jar içində faylların tarixi həmişə eynidir və brauzer köhnə versiyanı göstərə bilər.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/models/**").addResourceLocations("classpath:/static/models/")
                .setCacheControl(CacheControl.maxAge(Duration.ofDays(1)));
    }
}
