package com.talentbridge.recruitment.config;

import com.talentbridge.recruitment.entity.*;
import com.talentbridge.recruitment.repository.CandidateProfileRepository;
import java.util.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.*;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seed(CandidateProfileRepository profiles) {
        return args -> {
            if (profiles.count() > 0) return;
            CandidateProfile p = new CandidateProfile(3L, "candidate@mail.com");
            p.updateIdentity("Amal Candidate", null, "Tunis", "Développeuse Java junior", null);
            p.replaceDetails(Set.of("java", "spring boot", "docker"), List.of(),
                    List.of(new Education(EducationLevel.ENGINEER, "ESPRIT", "Génie logiciel", 2025)),
                    List.of(), List.of());
            profiles.save(p);
        };
    }
}