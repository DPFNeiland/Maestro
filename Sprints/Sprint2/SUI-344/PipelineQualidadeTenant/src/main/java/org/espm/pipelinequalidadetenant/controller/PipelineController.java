package org.espm.pipelinequalidadetenant.controller;

import org.espm.pipelinequalidadetenant.domain.IngestionInput;
import org.espm.pipelinequalidadetenant.domain.IngestionResult;
import org.espm.pipelinequalidadetenant.service.PipelineService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pipeline")
public class PipelineController {

    private final PipelineService service;

    public PipelineController(PipelineService service) {
        this.service = service;
    }

    @PostMapping("/ingest")
    public ResponseEntity<IngestionResult> ingest(@RequestBody List<IngestionInput> records) {
        IngestionResult result = service.processBatch(records);
        return ResponseEntity.ok(result);
    }
}