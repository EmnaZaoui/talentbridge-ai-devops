package com.talentbridge.agent.service;

import java.util.Optional;

public interface SkillMatcher {
    String normalize(String skill);
    Optional<String> findEvidence(String skill, String text);
}