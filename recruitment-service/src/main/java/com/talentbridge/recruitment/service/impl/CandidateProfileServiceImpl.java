package com.talentbridge.recruitment.service.impl;

import com.talentbridge.recruitment.dto.RecruitmentDtos.*;
import com.talentbridge.recruitment.entity.CandidateProfile;
import com.talentbridge.recruitment.mapper.RecruitmentMapper;
import com.talentbridge.recruitment.repository.CandidateProfileRepository;
import com.talentbridge.recruitment.service.CandidateProfileService;
import com.talentbridge.security.AuthenticatedUser;
import java.util.*;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class CandidateProfileServiceImpl implements CandidateProfileService {

    private final CandidateProfileRepository profiles;
    private final RecruitmentMapper mapper;

    public CandidateProfileServiceImpl(CandidateProfileRepository profiles, RecruitmentMapper mapper) {
        this.profiles = profiles;
        this.mapper = mapper;
    }

    @Override
    public ProfileResponse get(AuthenticatedUser user) {
        return profiles.findByUserId(user.userId()).map(mapper::toProfile)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Profil non créé"));
    }

    @Override
    public ProfileResponse save(AuthenticatedUser user, ProfileRequest r) {
        if (r.experiences() != null && r.experiences().stream()
                .anyMatch(e -> e.endDate() != null && e.endDate().isBefore(e.startDate())))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Dates d'expérience incohérentes");

        CandidateProfile profile = profiles.findByUserId(user.userId())
                .orElseGet(() -> new CandidateProfile(user.userId(), user.email()));
        profile.updateIdentity(r.fullName(), r.phone(), r.location(), r.headline(), r.summary());
        Set<String> skills = r.skills() == null ? Set.of() : r.skills().stream()
                                                             .map(s -> s.trim().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT))
                                                             .collect(Collectors.toSet());
        profile.replaceDetails(skills, r.experiences(), r.educations(), r.certifications(), r.projects());
        return mapper.toProfile(profiles.save(profile));
    }
}