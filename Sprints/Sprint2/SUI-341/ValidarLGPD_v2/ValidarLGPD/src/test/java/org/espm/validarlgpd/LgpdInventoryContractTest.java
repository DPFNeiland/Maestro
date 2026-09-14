package org.espm.validarlgpd;

import org.espm.validarlgpd.service.LgpdInventoryService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LgpdInventoryContractTest {
    @Test
    void inventoryMustMatchVersionedSchemaContract() {
        var inventory = new LgpdInventoryService(new ObjectMapper()).all();
        Set<String> expected = Set.of("customer.email", "customer.phone", "customer.document");
        assertEquals(expected.size(), inventory.size());
        inventory.forEach(item -> assertTrue(expected.contains(item.tableName() + "." + item.fieldName())));
    }
}
