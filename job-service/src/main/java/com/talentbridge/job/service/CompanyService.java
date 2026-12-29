package com.talentbridge.job.service;

import com.talentbridge.job.dto.*;
import com.talentbridge.security.AuthenticatedUser;
import java.util.List;

public interface CompanyService {
    CompanyResponse create(AuthenticatedUser user, CompanyRequest request);
    CompanyResponse findById(Long id);
    CompanyResponse update(Long id, CompanyRequest request);
    List<CompanyResponse> findAll();
}