package com.talentbridge.recruitment.controller;

import com.talentbridge.recruitment.dto.RecruitmentDtos.*;
import com.talentbridge.recruitment.service.*;
import com.talentbridge.security.AuthenticatedUser;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/recruitment")
@PreAuthorize("hasAuthority('CANDIDATE')")
public class CandidateController {

    private final CandidateProfileService profiles;
    private final CvService cvs;
    private final CandidateApplicationService applications;

    public CandidateController(CandidateProfileService profiles, CvService cvs,
                               CandidateApplicationService applications) {
        this.profiles = profiles;
        this.cvs = cvs;
        this.applications = applications;
    }

    @GetMapping("/profile")
    public ProfileResponse profile(@AuthenticationPrincipal AuthenticatedUser user) {
        return profiles.get(user);
    }

    @PutMapping("/profile")
    public ProfileResponse save(@AuthenticationPrincipal AuthenticatedUser user,
                                @Valid @RequestBody ProfileRequest request) {
        return profiles.save(user, request);
    }

    @PostMapping(value = "/cvs", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<CvResponse> upload(@AuthenticationPrincipal AuthenticatedUser user,
                                             @RequestPart("file") MultipartFile file) {
        return ResponseEntity.status(HttpStatus.CREATED).body(cvs.upload(user, file));
    }

    @GetMapping("/cvs")
    public List<CvResponse> list(@AuthenticationPrincipal AuthenticatedUser user) {
        return cvs.list(user);
    }

    @GetMapping("/cvs/{id}/file")
    public ResponseEntity<Resource> download(@AuthenticationPrincipal AuthenticatedUser user,
                                             @PathVariable Long id) {
        return FileResponses.attachment(cvs.download(user, id));
    }

    @DeleteMapping("/cvs/{id}")
    public ResponseEntity<Void> delete(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable Long id) {
        cvs.delete(user, id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/applications")
    public ResponseEntity<ApplicationResponse> apply(@AuthenticationPrincipal AuthenticatedUser user,
                                                     @Valid @RequestBody ApplyRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(applications.apply(user, request));
    }

    @GetMapping("/applications/me")
    public PageResponse<ApplicationResponse> mine(@AuthenticationPrincipal AuthenticatedUser user,
                                                  @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        return applications.mine(user, page, size);
    }

    @GetMapping("/applications/me/{id}")
    public ApplicationResponse one(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable Long id) {
        return applications.one(user, id);
    }
}