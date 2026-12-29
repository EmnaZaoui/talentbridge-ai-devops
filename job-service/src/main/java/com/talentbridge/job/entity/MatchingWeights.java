package com.talentbridge.job.entity;

import jakarta.persistence.Embeddable;

@Embeddable
public record MatchingWeights(int requiredSkills, int preferredSkills, int experience,
                              int education, int semantic) {

    public static MatchingWeights defaults() {
        return new MatchingWeights(40, 15, 20, 10, 15);
    }

    public int total() {
        return requiredSkills + preferredSkills + experience + education + semantic;
    }
}