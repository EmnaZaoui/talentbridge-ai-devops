package com.talentbridge.job.mapper;

import com.talentbridge.job.dto.JobOfferDtos.*;
import com.talentbridge.job.entity.JobOffer;
import java.util.*;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class JobOfferMapperImpl implements JobOfferMapper {

    @Override
    public void apply(OfferRequest r, JobOffer offer) {
        offer.setTitle(r.title().trim());
        offer.setDescription(r.description());
        offer.setResponsibilities(r.responsibilities());
        offer.setLocation(r.location().trim());
        offer.setContractType(r.contractType());
        offer.setEducationLevel(r.educationLevel());
        offer.setMinExperienceYears(r.minExperienceYears());

        Set<String> required = normalize(r.requiredSkills());
        Set<String> preferred = normalize(r.preferredSkills());
        preferred.removeAll(required); // une compétence n'est pas comptée deux fois
        offer.replaceSkills(required, preferred);
    }

    @Override
    public OfferResponse toResponse(JobOffer o) {
        return new OfferResponse(o.getId(), o.getCompany().getId(), o.getCompany().getName(), o.getTitle(),
                o.getDescription(), o.getResponsibilities(), o.getLocation(), o.getContractType(),
                o.getEducationLevel(), o.getMinExperienceYears(),
                o.getRequiredSkills().stream().sorted().toList(),
                o.getPreferredSkills().stream().sorted().toList(),
                o.getWeights(), o.getStatus(), o.getCreatedAt(), o.getPublishedAt());
    }

    private Set<String> normalize(Set<String> skills) {
        if (skills == null) return new HashSet<>();
        return skills.stream()
                .map(s -> s.trim().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT))
                .collect(Collectors.toCollection(HashSet::new));
    }
}