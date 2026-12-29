package com.talentbridge.agent;

import static org.junit.jupiter.api.Assertions.*;

import com.talentbridge.agent.service.impl.AliasSkillMatcher;
import org.junit.jupiter.api.Test;

class SkillMatcherTest {

    private final AliasSkillMatcher matcher = new AliasSkillMatcher();

    @Test
    void matchesAliasesButNotSubstrings() {
        assertTrue(matcher.findEvidence("postgresql", "Base Postgres").isPresent());
        assertFalse(matcher.findEvidence("java", "Expert JavaScript").isPresent());
    }
}