package com.talentbridge.recruitment.service;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

public interface CvStorage {
    String store(MultipartFile file, String extension);
    Resource load(String storedName);
    void delete(String storedName);
}