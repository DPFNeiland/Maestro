package org.espm.pipelinequalidadetenant;

import org.espm.pipelinequalidadetenant.domain.IngestionInput;
import org.espm.pipelinequalidadetenant.domain.IngestionResult;
import org.espm.pipelinequalidadetenant.service.PipelineService;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PipelineServiceTest {

    private final PipelineService service = new PipelineService();

    @Test
    void shouldRejectCrossTenantAndInvalidFK() {
        List<IngestionInput> batch = List.of(
                new IngestionInput("rec-1", "tenant-A", "tenant-B", true, false, "dept-1", List.of("HR"), 100.0, false), // Cross-tenant
                new IngestionInput("rec-2", "tenant-A", "tenant-A", false, false, "dept-1", List.of("HR"), 100.0, false)  // Invalid FK
        );

        IngestionResult result = service.processBatch(batch);
        assertEquals(0, result.acceptedCount());
        assertEquals(2, result.rejectedCount());
    }

    @Test
    void shouldAcceptNormalizeAndHandleZeroValue() {
        List<IngestionInput> batch = List.of(
                new IngestionInput("rec-3", "tenant-A", "tenant-A", true, false, "  finance  ", List.of("FINANCE"), 0.0, true)
        );

        IngestionResult result = service.processBatch(batch);
        assertEquals(1, result.acceptedCount());
        assertEquals(1, result.correctedCount());
        assertEquals(0, result.rejectedCount());
    }
}