package com.talentbridge.recruitment;

import static com.talentbridge.recruitment.entity.ApplicationStatus.*;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class ApplicationWorkflowTest {

    @Test
    void enforcesWorkflowOrder() {
        assertTrue(APPLIED.canMoveTo(CV_SCREENING));
        assertFalse(APPLIED.canMoveTo(ACCEPTED));
        assertFalse(REJECTED.canMoveTo(INTERVIEW));
    }
}