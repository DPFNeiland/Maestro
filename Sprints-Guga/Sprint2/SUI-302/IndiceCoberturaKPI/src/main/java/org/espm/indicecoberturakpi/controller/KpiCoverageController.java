package org.espm.indicecoberturakpi.controller;

import org.espm.indicecoberturakpi.domain.KpiInput;
import org.espm.indicecoberturakpi.domain.KpiCoverageResult;
import org.espm.indicecoberturakpi.service.KpiCoverageService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/kpi/coverage")
public class KpiCoverageController {

    private final KpiCoverageService service;

    public KpiCoverageController(KpiCoverageService service) {
        this.service = service;
    }

    @PostMapping("/evaluate")
    public ResponseEntity<KpiCoverageResult> evaluate(@RequestBody KpiInput input) {
        KpiCoverageResult result = service.evaluateCoverage(input);
        return ResponseEntity.ok(result);
    }
}