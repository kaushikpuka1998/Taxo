package com.kgstrivers.taxapi.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record PanVerificationRequest(
        @JsonProperty("pan")
        @NotBlank
        @Pattern(regexp = "[A-Z]{5}[0-9]{4}[A-Z]", message = "Invalid PAN format")
        String pan,

        @JsonProperty("name_as_per_pan")
        @NotBlank
        String nameAsPerPan,

        @JsonProperty("date_of_birth")
        @NotBlank
        @Pattern(regexp = "\\d{2}/\\d{2}/\\d{4}", message = "DOB must be DD/MM/YYYY")
        String dateOfBirth,

        @JsonProperty("consent")
        @Pattern(regexp = "[Yy]", message = "Consent is mandatory for PAN verification")
        String consent,

        @JsonProperty("reason")
        @NotBlank
        String reason
) {}
