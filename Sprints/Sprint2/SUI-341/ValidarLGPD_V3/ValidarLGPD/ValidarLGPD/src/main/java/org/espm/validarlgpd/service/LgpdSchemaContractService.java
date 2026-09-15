package org.espm.validarlgpd.service;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashSet;
import java.util.Set;

@Service
public class LgpdSchemaContractService {
    private final Set<String> schemaFields;

    public LgpdSchemaContractService(ObjectMapper objectMapper) {
        try (InputStream in = new ClassPathResource("lgpd-schema-contract-v1.json").getInputStream()) {
            JsonNode root = objectMapper.readTree(in);
            Set<String> fields = new HashSet<>();
            JsonNode tables = root.path("tables");
            tables.fieldNames().forEachRemaining(table -> {
                tables.path(table).forEach(field -> fields.add(table.toLowerCase() + "." + field.asText().toLowerCase()));
            });
            if (fields.isEmpty()) {
                throw new IllegalStateException("Contrato de schema LGPD vazio");
            }
            this.schemaFields = Set.copyOf(fields);
        } catch (IOException e) {
            throw new IllegalStateException("Não foi possível carregar o contrato de schema LGPD", e);
        }
    }

    public Set<String> fields() {
        return schemaFields;
    }
}
