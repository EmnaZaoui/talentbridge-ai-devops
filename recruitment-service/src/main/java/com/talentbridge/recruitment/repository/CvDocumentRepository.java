package com.talentbridge.recruitment.repository;

import com.talentbridge.recruitment.entity.CvDocument;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CvDocumentRepository extends JpaRepository<CvDocument, Long> {
    List<CvDocument> findByUserIdOrderByUploadedAtDesc(Long userId);
    Optional<CvDocument> findByIdAndUserId(Long id, Long userId);
}