package org.espm.implementaralertas.controller;

import org.espm.implementaralertas.domain.Alert;
import org.espm.implementaralertas.domain.TenantFinOpsContext;
import org.espm.implementaralertas.service.FinOpsAlertService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/finops/alerts")
public class FinOpsAlertController {

    private final FinOpsAlertService alertService;

    public FinOpsAlertController(FinOpsAlertService alertService) {
        this.alertService = alertService;
    }

    @PostMapping("/evaluate")
    public ResponseEntity<List<Alert>> evaluateAlerts(@RequestBody TenantFinOpsContext context) {
        List<Alert> alerts = alertService.evaluateAll(context);
        return ResponseEntity.ok(alerts);
    }
}