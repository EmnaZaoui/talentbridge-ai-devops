package com.talentbridge.recruitment.repository;

import com.talentbridge.recruitment.entity.JobApplication;
import java.util.Optional;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;

public interface JobApplicationRepository extends JpaRepository<JobApplication, Long>,
        JpaSpecificationExecutor<JobApplication> {
    boolean existsByCandidate_UserIdAndOfferId(Long userId, Long offerId);
    boolean existsByCv_Id(Long cvId);
    Page<JobApplication> findByCandidate_UserId(Long userId, Pageable pageable);
    Optional<JobApplication> findByIdAndCandidate_UserId(Long id, Long userId);
    Optional<JobApplication> findByIdAndCompanyId(Long id, Long companyId);
}