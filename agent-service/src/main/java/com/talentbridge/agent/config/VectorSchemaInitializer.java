package com.talentbridge.agent.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.*;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
public class VectorSchemaInitializer {

    @Bean
    CommandLineRunner vectorSchema(JdbcTemplate jdbc) {
        return args -> {
            jdbc.execute("CREATE EXTENSION IF NOT EXISTS vector");
            jdbc.execute("""
                    CREATE TABLE IF NOT EXISTS cv_embedding (
                        application_id BIGINT PRIMARY KEY,
                        company_id BIGINT NOT NULL,
                        candidate_name TEXT,
                        embedding vector(768) NOT NULL)
                    """);
        };
    }
}