package com.talentbridge.job.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

import com.talentbridge.job.mapper.JobOfferMapperImpl;
import com.talentbridge.job.repository.*;
import com.talentbridge.job.service.impl.JobOfferServiceImpl;
import com.talentbridge.security.AuthenticatedUser;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

class JobOfferIsolationTest {

    @Test
    void recruiterCannotPublishAnotherCompanyOffer() {
        JobOfferService service = new JobOfferServiceImpl(mock(JobOfferRepository.class),
                mock(CompanyRepository.class), new JobOfferMapperImpl());
        AuthenticatedUser intruder = new AuthenticatedUser(9L, "x@other.com", 99L);

        assertThrows(ResponseStatusException.class, () -> service.publish(intruder, 1L));
    }
}