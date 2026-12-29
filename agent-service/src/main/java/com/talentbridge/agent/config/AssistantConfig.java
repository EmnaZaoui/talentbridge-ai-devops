package com.talentbridge.agent.config;

import org.springframework.ai.chat.memory.*;
import org.springframework.context.annotation.*;

@Configuration
public class AssistantConfig {

    @Bean
    ChatMemory chatMemory() {
        return MessageWindowChatMemory.builder().maxMessages(20).build(); // en mémoire vive
    }
}