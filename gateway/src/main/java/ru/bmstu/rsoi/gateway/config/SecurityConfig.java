package ru.bmstu.rsoi.gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        // السماح بالوصول إلى فحص الصحة (للـ Kubernetes و CI/CD)
                        .requestMatchers("/manage/health").permitAll()
                        // السماح بمسارات الـ Authorize (حسب متطلبات المدرس)
                        .requestMatchers("/api/v1/authorize", "/api/v1/callback").permitAll()
                        // كل المسارات الأخرى تتطلب Token صالح
                        .anyRequest().authenticated()
                )
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> {}));

        return http.build();
    }
}