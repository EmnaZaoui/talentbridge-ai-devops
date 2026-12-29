package com.talentbridge.agent.tools;

import com.talentbridge.security.AuthenticatedUser;
import org.springframework.ai.chat.model.ToolContext;

final class ToolUsers {
    private ToolUsers() {}

    // L'identité vient du token, jamais du LLM
    static AuthenticatedUser from(ToolContext context) {
        return (AuthenticatedUser) context.getContext().get("user");
    }
}