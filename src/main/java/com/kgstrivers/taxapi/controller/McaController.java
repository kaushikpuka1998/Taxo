package com.kgstrivers.taxapi.controller;

import com.kgstrivers.taxapi.dto.CompanyMasterData;
import com.kgstrivers.taxapi.service.McaService;
import jakarta.validation.constraints.Pattern;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@Validated
@RequestMapping("/api/v1/mca")
public class McaController {

    private final McaService mcaService;

    public McaController(McaService mcaService) {
        this.mcaService = mcaService;
    }

    /** Lookup company master data by CIN (21 chars) or LLPIN. */
    @GetMapping("/company/{cin}")
    public ResponseEntity<List<CompanyMasterData>> getCompanyMasterData(
            @PathVariable
            @Pattern(regexp = "[LU]\\d{5}[A-Z]{2}\\d{4}[A-Z]{3}\\d{6}|[A-Z]{3}-\\d{4}",
                    message = "Invalid CIN/LLPIN format")
            String cin) {
        return ResponseEntity.ok(mcaService.getCompanyMasterData(cin));
    }
}
