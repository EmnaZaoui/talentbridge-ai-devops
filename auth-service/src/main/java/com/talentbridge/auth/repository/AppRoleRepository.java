package com.talentbridge.auth.repository;

import com.talentbridge.auth.entity.AppRole;
import com.talentbridge.auth.entity.RoleName;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AppRoleRepository extends JpaRepository<AppRole, Long> {
    Optional<AppRole> findByName(RoleName name);
}