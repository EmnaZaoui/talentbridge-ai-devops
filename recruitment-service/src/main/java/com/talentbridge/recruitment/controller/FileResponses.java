package com.talentbridge.recruitment.controller;

import com.talentbridge.recruitment.service.CvService.CvFile;
import java.nio.charset.StandardCharsets;
import org.springframework.core.io.Resource;
import org.springframework.http.*;

final class FileResponses {
    private FileResponses() {}

    static ResponseEntity<Resource> attachment(CvFile file) {
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(file.contentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(file.name(), StandardCharsets.UTF_8).build().toString())
                .body(file.resource());
    }
}