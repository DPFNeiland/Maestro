package org.espm.validarlgpd.controller;

import jakarta.validation.Valid;
import org.espm.validarlgpd.domain.LgpdChecklistResult;
import org.espm.validarlgpd.domain.PersonalDataRecord;
import org.espm.validarlgpd.service.LgpdComplianceService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/lgpd")
public class LgpdComplianceController {
    private final LgpdComplianceService service;

    public LgpdComplianceController(LgpdComplianceService service) { this.service = service; }

    @PostMapping("/validate")
    public ResponseEntity<LgpdChecklistResult> validateCompliance(
            @Valid @RequestBody List<@Valid PersonalDataRecord> records,
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(service.evaluate(records, jwt));
    }
}
