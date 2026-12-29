package com.talentbridge.recruitment.entity;

public enum ApplicationStatus {
    APPLIED, CV_SCREENING, SHORTLISTED, INTERVIEW, ACCEPTED, REJECTED;

    public boolean canMoveTo(ApplicationStatus next) {
        return switch (this) {
            case APPLIED -> next == CV_SCREENING || next == REJECTED;
            case CV_SCREENING -> next == SHORTLISTED || next == REJECTED;
            case SHORTLISTED -> next == INTERVIEW || next == REJECTED;
            case INTERVIEW -> next == ACCEPTED || next == REJECTED;
            case ACCEPTED, REJECTED -> false;
        };
    }
}