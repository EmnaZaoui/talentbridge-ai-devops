package com.talentbridge.job;


import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import com.talentbridge.security.SharedSecurityConfig;
import org.springframework.context.annotation.Import;

@Import(SharedSecurityConfig.class)

@SpringBootApplication
public class JobServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(JobServiceApplication.class, args);
    }
}
