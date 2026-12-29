package com.talentbridge.recruitment;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

import com.talentbridge.security.SharedSecurityConfig;
import org.springframework.context.annotation.Import;

@Import(SharedSecurityConfig.class)

@SpringBootApplication
@EnableFeignClients
public class RecruitmentServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(RecruitmentServiceApplication.class, args);
    }
}