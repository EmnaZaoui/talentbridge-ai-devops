package com.talentbridge.agent.service.impl;

import com.talentbridge.agent.service.SkillMatcher;
import java.util.*;
import java.util.regex.*;
import org.springframework.stereotype.Component;

@Component
public class AliasSkillMatcher implements SkillMatcher {

    private static final Map<String, List<String>> ALIASES = Map.of(
            "javascript", List.of("js"),
            "typescript", List.of("ts"),
            "postgresql", List.of("postgres"),
            "spring boot", List.of("springboot", "spring-boot"),
            "kubernetes", List.of("k8s"),
            "angular", List.of("angularjs"),
            "node.js", List.of("nodejs"),
            "rest api", List.of("api rest", "restful"));

    @Override
    public String normalize(String skill) {
        String value = skill.trim().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
        return ALIASES.entrySet().stream()
                .filter(e -> e.getValue().contains(value))
                .map(Map.Entry::getKey).findFirst().orElse(value);
    }

    @Override
    public Optional<String> findEvidence(String skill, String text) {
        String canonical = normalize(skill);
        List<String> variants = new ArrayList<>(List.of(canonical));
        variants.addAll(ALIASES.getOrDefault(canonical, List.of()));
        for (String variant : variants) {
            String words = String.join("\\s+",
                    Arrays.stream(variant.split(" ")).map(Pattern::quote).toList());
            // bornes : "java" ne doit pas correspondre à "javascript"
            Matcher m = Pattern.compile("(?<![\\p{L}\\p{N}])" + words + "(?![\\p{L}\\p{N}+#])",
                    Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE).matcher(text);
            if (m.find()) {
                String snippet = text.substring(Math.max(0, m.start() - 50),
                        Math.min(text.length(), m.end() + 50));
                return Optional.of("CV : …" + snippet.replaceAll("\\s+", " ").trim() + "…");
            }
        }
        return Optional.empty();
    }
}