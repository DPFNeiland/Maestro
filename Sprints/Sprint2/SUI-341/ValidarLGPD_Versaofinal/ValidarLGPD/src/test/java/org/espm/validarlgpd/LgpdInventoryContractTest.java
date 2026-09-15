package org.espm.validarlgpd;

import org.espm.validarlgpd.service.LgpdInventoryService;
import org.espm.validarlgpd.service.LgpdSchemaContractService;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

import static org.junit.jupiter.api.Assertions.*;

class LgpdInventoryContractTest {
    @Test
    void inventoryMustMatchVersionedSchemaContract() {
        var inventoryService = new LgpdInventoryService(new ObjectMapper());
        var schemaService = new LgpdSchemaContractService(new ObjectMapper());

        var actual = inventoryService.all().stream()
                .map(item -> (item.tableName() + "." + item.fieldName()).toLowerCase())
                .collect(java.util.stream.Collectors.toSet());

        assertEquals(schemaService.fields(), actual);
        assertEquals("v1", inventoryService.version());
        assertFalse(schemaService.hasAuthoritativeSource());
        assertNotNull(schemaService.source());

        inventoryService.all().forEach(item -> {
            assertNotBlank(item.tableName());
            assertNotBlank(item.fieldName());
            assertNotBlank(item.purpose());
            assertNotBlank(item.retentionPolicy());
            assertNotBlank(item.migrationReference());
        });
    }

    private static void assertNotBlank(String value) {
        assertNotNull(value);
        assertFalse(value.isBlank());
    }
}
