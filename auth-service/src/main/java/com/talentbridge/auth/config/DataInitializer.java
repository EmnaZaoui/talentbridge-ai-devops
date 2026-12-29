package com.talentbridge.auth.config;

import com.talentbridge.auth.entity.*;
import com.talentbridge.auth.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.*;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seed(AppRoleRepository roles, AppUserRepository users, PasswordEncoder encoder) {
        return args -> {
            for (RoleName name : RoleName.values()) {
                if (roles.findByName(name).isEmpty()) roles.save(new AppRole(name));
            }
            if (users.count() > 0) return;
            users.save(new AppUser("admin@talentbridge.com", encoder.encode("Admin123!"), "Admin", null,
                    roles.findByName(RoleName.ADMIN).orElseThrow()));
            AppUser recruiter = new AppUser("recruiter@technova.com", encoder.encode("Recruit123!"), "Sami Recruteur",
                    null, roles.findByName(RoleName.RECRUITER).orElseThrow());
            recruiter.assignCompany(1L);
            users.save(recruiter);
            users.save(new AppUser("candidate@mail.com", encoder.encode("Candidat123!"), "Amal Candidate", null,
                    roles.findByName(RoleName.CANDIDATE).orElseThrow()));
        };
    }
}