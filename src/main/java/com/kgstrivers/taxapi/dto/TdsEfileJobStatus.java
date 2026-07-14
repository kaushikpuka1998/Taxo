package com.kgstrivers.taxapi.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Status of an e-filed TDS return job (Sandbox GET /tds/compliance/e-file).
 * status: queued | succeeded | failed.
 * receipt_number + file URLs only present when succeeded; message only when failed.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public record TdsEfileJobStatus(
        @JsonProperty("job_id") String jobId,
        @JsonProperty("tan") String tan,
        @JsonProperty("tax_year") String taxYear,
        @JsonProperty("quarter") String quarter,
        @JsonProperty("form") String form,
        @JsonProperty("filing_type") String filingType,
        @JsonProperty("status") String status,
        @JsonProperty("message") String message,
        @JsonProperty("receipt_number") String receiptNumber,
        @JsonProperty("receipt_file_url") String receiptFileUrl,
        @JsonProperty("fvu_file_url") String fvuFileUrl,
        @JsonProperty("form27a_file_url") String form27aFileUrl,
        @JsonProperty("created_at") Long createdAt,
        @JsonProperty("updated_at") Long updatedAt
) {}
