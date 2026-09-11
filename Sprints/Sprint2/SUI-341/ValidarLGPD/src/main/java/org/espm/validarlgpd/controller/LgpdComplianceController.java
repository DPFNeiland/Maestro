package org.espm.validarlgpd.controller;

import org.espm.validarlgpd.domain.LgpdChecklistResult;
import org.espm.validarlgpd.domain.PersonalDataRecord;
import org.espm.validarlgpd.service.LgpdComplianceService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/lgpd")
public class LgpdComplianceController {

    private final LgpdComplianceService service;

    public LgpdComplianceController(LgpdComplianceService service) {
        this.service = service;
    }

    @PostMapping("/validate")
    public ResponseEntity<LgpdChecklistResult> validateCompliance(@RequestBody List<PersonalDataRecord> records) {
        LgpdChecklistResult result = service.evaluate(records);
        return ResponseEntity.ok(result);
    }
}