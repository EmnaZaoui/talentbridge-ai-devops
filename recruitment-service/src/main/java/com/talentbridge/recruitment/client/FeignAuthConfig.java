package com.talentbridge.recruitment.client;

import feign.RequestInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.web.context.request.*;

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