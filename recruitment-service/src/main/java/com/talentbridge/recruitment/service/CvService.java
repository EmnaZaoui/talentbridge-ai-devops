package com.talentbridge.recruitment.service;

import com.talentbridge.recruitment.dto.RecruitmentDtos.CvResponse;
import com.talentbridge.security.AuthenticatedUser;
import java.util.List;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

public interface CvService {
    record CvFile(String name, String contentType, Resource resource) {}

    CvResponse upload(AuthenticatedUser user, MultipartFile file);
    List<CvResponse> list(AuthenticatedUser user);
    CvFile download(AuthenticatedUser user, Long id);
    void delete(AuthenticatedUser user, Long id);
}