package com.kgstrivers.taxapi.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record PanVerificationResponse(
        @JsonProperty("pan") String pan,
        @JsonProperty("status") String status,
        @JsonProperty("name_as_per_pan_match") Boolean nameMatch,
        @JsonProperty("date_of_birth_match") Boolean dobMatch,
        @JsonProperty("category") String category,
        @JsonProperty("aadhaar_seeding_status") String aadhaarSeedingStatus
) {}
