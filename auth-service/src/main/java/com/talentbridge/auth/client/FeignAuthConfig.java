package com.talentbridge.auth.client;

import feign.RequestInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

public class FeignAuthConfig {
    @Bean
    RequestInterceptor forwardToken() {
        return template -> {
            if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs) {
                String header = attrs.getRequest().getHeader("Authorization");
                if (header != null) template.header("Authorization", header);
            }
        };
    }
}