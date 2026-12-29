package com.talentbridge.recruitment.dto;

public record OfferSummary(Long id, Long companyId, String companyName, String title,
                           String location, String status) {
}