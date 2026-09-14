package org.espm.implementaralertas.controller;

import jakarta.validation.Valid;
import org.espm.implementaralertas.domain.Alert;
import org.espm.implementaralertas.dto.AlertEvaluationRequest;
import org.espm.implementaralertas.security.JwtTenantService;
import org.espm.implementaralertas.service.FinOpsAlertService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/finops/alerts")
public class FinOpsAlertController {

    private final FinOpsAlertService alertService;
    private final JwtTenantService jwtTenantService;

    public FinOpsAlertController(FinOpsAlertService alertService, JwtTenantService jwtTenantService) {
        this.alertService = alertService;
        this.jwtTenantService = jwtTenantService;
    }

    @PostMapping("/evaluate")
    public ResponseEntity<List<Alert>> evaluateAlerts(
            @Valid @RequestBody AlertEvaluationRequest request,
            Authentication authentication
    ) {
        String tenantId = jwtTenantService.currentTenantId(authentication);
        return ResponseEntity.ok(alertService.evaluateAll(request, tenantId));
    }

    @GetMapping
    public ResponseEntity<List<Alert>> history(
            @RequestParam(required = false) String period,
            Authentication authentication
    ) {
        String tenantId = jwtTenantService.currentTenantId(authentication);
        return ResponseEntity.ok(alertService.history(tenantId, period));
    }

    @PatchMapping("/{alertId}/resolve")
    public ResponseEntity<Alert> resolve(
            @PathVariable UUID alertId,
            Authentication authentication
    ) {
        String tenantId = jwtTenantService.currentTenantId(authentication);
        return ResponseEntity.ok(alertService.resolve(tenantId, alertId));
    }
}
