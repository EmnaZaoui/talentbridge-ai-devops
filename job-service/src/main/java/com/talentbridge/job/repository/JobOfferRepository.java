package com.talentbridge.job.repository;

import com.talentbridge.job.entity.JobOffer;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface JobOfferRepository extends JpaRepository<JobOffer, Long>, JpaSpecificationExecutor<JobOffer> {
    Optional<JobOffer> findByIdAndCompany_Id(Long id, Long companyId);
}