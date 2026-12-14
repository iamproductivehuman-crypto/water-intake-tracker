package com.aquatrack.config;

import java.time.Clock;
import java.time.ZoneId;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class AppConfig implements WebMvcConfigurer {

    private final ActiveAccountInterceptor activeAccountInterceptor;

    public AppConfig(ActiveAccountInterceptor activeAccountInterceptor) {
        this.activeAccountInterceptor = activeAccountInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(activeAccountInterceptor).addPathPatterns("/app/**", "/admin/**", "/password")
                .excludePathPatterns("/admin/register");
    }

    @Configuration
    static class ClockConfig {
        @Bean
        Clock clock(@Value("${app.timezone}") String zone) {
            return Clock.system(ZoneId.of(zone));
        }
    }
}
