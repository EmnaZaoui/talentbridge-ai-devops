package com.talentbridge.agent.service;

import com.talentbridge.agent.dto.*;
import com.talentbridge.security.AuthenticatedUser;

public interface AssistantService {
    ChatResponse ask(AuthenticatedUser user, ChatRequest request);
    void reset(AuthenticatedUser user, String conversationId);
}