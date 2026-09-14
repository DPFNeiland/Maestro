package org.espm.consolidarcusto_finopsia.controller;

import org.espm.consolidarcusto_finopsia.domain.ConsolidationResult;
import org.espm.consolidarcusto_finopsia.domain.CostParcel;
import org.espm.consolidarcusto_finopsia.service.CostConsolidationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/finops/costs")
public class CostConsolidationController {

    private final CostConsolidationService service;

    public CostConsolidationController(CostConsolidationService service) {
        this.service = service;
    }

    @PostMapping("/consolidate")
    public ResponseEntity<ConsolidationResult> consolidateCosts(
            @RequestHeader("X-Tenant-ID") String authenticatedTenant,
            @RequestParam("period") String period,
            @RequestParam(value = "expectedTotal", required = false) BigDecimal expectedTotal,
            @RequestBody List<CostParcel> parcels) {

        ConsolidationResult result = service.consolidate(parcels, authenticatedTenant, period, expectedTotal);
        return ResponseEntity.ok(result);
    }
}