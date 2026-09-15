package org.espm.consolidarcusto_finopsia.controller;

import jakarta.validation.Valid;
import org.espm.consolidarcusto_finopsia.domain.ConsolidationResult;
import org.espm.consolidarcusto_finopsia.domain.CostParcel;
import org.espm.consolidarcusto_finopsia.service.CostConsolidationService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/finops/costs")
public class CostConsolidationController {
    private final CostConsolidationService service;

    public CostConsolidationController(CostConsolidationService service) { this.service = service; }

    @PostMapping("/consolidate")
    public ResponseEntity<ConsolidationResult> consolidateCosts(
            @RequestParam("period") String period,
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody @Valid List<@Valid CostParcel> parcels) {
        String tenant = jwt.getClaimAsString("tenant_id");
        if (tenant == null || tenant.isBlank()) {
            throw new IllegalArgumentException("JWT sem tenant_id");
        }
        return ResponseEntity.ok(service.consolidate(parcels, tenant, period));
    }
}
