package org.espm.indicecoberturakpi.controller;

import org.espm.indicecoberturakpi.domain.KpiCoverageResult;
import org.espm.indicecoberturakpi.domain.KpiInput;
import org.espm.indicecoberturakpi.service.KpiCoverageService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/kpi/coverage")
public class KpiCoverageController {
    private final KpiCoverageService service;

    public KpiCoverageController(KpiCoverageService service) {
        this.service = service;
    }

    @PostMapping("/evaluate")
    public ResponseEntity<KpiCoverageResult> evaluate(
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody KpiInput input) {
        String tenantId = jwt.getClaimAsString("tenant_id");
        if (tenantId == null || tenantId.isBlank()) {
            throw new IllegalArgumentException("tenant_id ausente no JWT");
        }
        return ResponseEntity.ok(service.evaluateCoverage(tenantId, input));
    }
}
