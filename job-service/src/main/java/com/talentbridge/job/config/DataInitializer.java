package com.talentbridge.job.config;

import com.talentbridge.job.entity.*;
import com.talentbridge.job.repository.*;
import java.util.Set;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.*;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seed(CompanyRepository companies, JobOfferRepository offers) {
        return args -> {
            if (companies.count() == 0) {
                Company company = new Company(2L);
                company.update("TechNova", "Éditeur de logiciels", "https://technova.example", "Tunis");
                companies.save(company);
            }
            if (offers.count() > 0) return;
            companies.findById(1L).ifPresent(company -> {
                JobOffer offer = new JobOffer(company);
                offer.setTitle("Développeur Java Spring Boot");
                offer.setDescription("Développement de microservices pour notre plateforme.");
                offer.setResponsibilities("Concevoir des API REST et écrire des tests.");
                offer.setLocation("Tunis");
                offer.setContractType(ContractType.CDI);
                offer.setEducationLevel(EducationLevel.ENGINEER);
                offer.setMinExperienceYears(2);
                offer.replaceSkills(Set.of("java", "spring boot", "postgresql"), Set.of("docker", "angular"));
                offer.publish();
                offers.save(offer);
            });
        };
    }
}