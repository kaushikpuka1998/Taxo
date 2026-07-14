package com.kgstrivers.taxapi.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * One company record from Sandbox POST /kyc/mca/company/master-data.
 * Sandbox returns "data" as an array of these.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record CompanyMasterData(
        @JsonProperty("cin") String cin,
        @JsonProperty("company_name") String companyName,
        @JsonProperty("company_roc_code") String companyRocCode,
        @JsonProperty("company_category") String companyCategory,
        @JsonProperty("company_sub_category") String companySubCategory,
        @JsonProperty("company_class") String companyClass,
        @JsonProperty("authorized_capital") Double authorizedCapital,
        @JsonProperty("paidup_capital") Double paidupCapital,
        @JsonProperty("company_registration_date") String companyRegistrationDate,
        @JsonProperty("registered_office_address") String registeredOfficeAddress,
        @JsonProperty("listing_status") String listingStatus,
        @JsonProperty("company_status") String companyStatus,
        @JsonProperty("company_state_code") String companyStateCode,
        @JsonProperty("company_origin") String companyOrigin,
        @JsonProperty("nic_code") String nicCode,
        @JsonProperty("company_industrial_classification") String companyIndustrialClassification,
        @JsonProperty("updated_at") String updatedAt
) {}
