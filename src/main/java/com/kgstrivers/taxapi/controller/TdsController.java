package com.kgstrivers.taxapi.controller;

import com.kgstrivers.taxapi.dto.TdsEfileJobStatus;
import com.kgstrivers.taxapi.service.TdsService;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Validated
@RequestMapping("/api/v1/tds")
public class TdsController {

    private final TdsService tdsService;

    public TdsController(TdsService tdsService) {
        this.tdsService = tdsService;
    }

    /** Check the status of an e-filed TDS return job. */
    @GetMapping("/e-file/jobs/{jobId}")
    public ResponseEntity<TdsEfileJobStatus> getEfileJobStatus(
            @PathVariable @NotBlank String jobId) {
        return ResponseEntity.ok(tdsService.getEfileJobStatus(jobId));
    }
}
