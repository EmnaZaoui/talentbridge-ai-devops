package com.talentbridge.recruitment.service.impl;

import com.talentbridge.recruitment.dto.RecruitmentDtos.CvResponse;
import com.talentbridge.recruitment.entity.CvDocument;
import com.talentbridge.recruitment.mapper.RecruitmentMapper;
import com.talentbridge.recruitment.repository.*;
import com.talentbridge.recruitment.service.*;
import com.talentbridge.security.AuthenticatedUser;
import java.io.*;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CvServiceImpl implements CvService {

    private static final String DOCX = "application/vnd.openxmlformats-officedocument.wordprocessingml.document";

    private final CvDocumentRepository cvs;
    private final JobApplicationRepository applications;
    private final CvStorage storage;
    private final RecruitmentMapper mapper;

    public CvServiceImpl(CvDocumentRepository cvs, JobApplicationRepository applications,
                         CvStorage storage, RecruitmentMapper mapper) {
        this.cvs = cvs;
        this.applications = applications;
        this.storage = storage;
        this.mapper = mapper;
    }

    @Override
    public CvResponse upload(AuthenticatedUser user, MultipartFile file) {
        String name = Objects.requireNonNullElse(file.getOriginalFilename(), "cv");
        String lower = name.toLowerCase(Locale.ROOT);
        String extension = lower.endsWith(".pdf") ? "pdf" : lower.endsWith(".docx") ? "docx" : null;
        if (extension == null || file.isEmpty() || !signatureMatches(file, extension))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Seuls les fichiers PDF ou DOCX sont acceptés");
        String type = extension.equals("pdf") ? "application/pdf" : DOCX;
        String stored = storage.store(file, extension);
        return mapper.toCv(cvs.save(new CvDocument(user.userId(), name, stored, type, file.getSize())));
    }

    // Vérifie les premiers octets, pas seulement l'extension
    private boolean signatureMatches(MultipartFile file, String extension) {
        try (InputStream in = file.getInputStream()) {
            byte[] head = in.readNBytes(4);
            byte[] expected = extension.equals("pdf")
                    ? new byte[]{'%', 'P', 'D', 'F'} : new byte[]{'P', 'K', 3, 4};
            return Arrays.equals(head, expected);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override
    public List<CvResponse> list(AuthenticatedUser user) {
        return cvs.findByUserIdOrderByUploadedAtDesc(user.userId()).stream().map(mapper::toCv).toList();
    }

    @Override
    public CvFile download(AuthenticatedUser user, Long id) {
        CvDocument cv = owned(user, id);
        return new CvFile(cv.getOriginalName(), cv.getContentType(), storage.load(cv.getStoredName()));
    }

    @Override
    public void delete(AuthenticatedUser user, Long id) {
        CvDocument cv = owned(user, id);
        if (applications.existsByCv_Id(id))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "CV utilisé par une candidature");
        cvs.delete(cv);
        storage.delete(cv.getStoredName());
    }

    private CvDocument owned(AuthenticatedUser user, Long id) {
        return cvs.findByIdAndUserId(id, user.userId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "CV introuvable"));
    }
}