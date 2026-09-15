package org.espm.validarlgpd.controller;

import jakarta.validation.Valid;
import org.espm.validarlgpd.domain.LgpdChecklistResult;
import org.espm.validarlgpd.domain.RiskDecision;
import org.espm.validarlgpd.domain.RiskDecisionRequest;
import org.espm.validarlgpd.service.LgpdComplianceService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/lgpd")
public class LgpdComplianceController {
    private final LgpdComplianceService service;

    public LgpdComplianceController(LgpdComplianceService service) { this.service = service; }

    @GetMapping("/validate")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_DPO','ROLE_COMPLIANCE')")
    public ResponseEntity<LgpdChecklistResult> validateCompliance(@AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(service.evaluate(jwt));
    }

    @PostMapping("/risk-decisions")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_DPO','ROLE_COMPLIANCE')")
    public ResponseEntity<RiskDecision> acceptRisk(
            @Valid @RequestBody RiskDecisionRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(service.acceptRisk(request, jwt));
    }

    @PostMapping("/risk-decisions/{id}/revoke")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_DPO','ROLE_COMPLIANCE')")
    public ResponseEntity<RiskDecision> revokeRisk(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(service.revokeRisk(id, jwt));
    }
}
