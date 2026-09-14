package org.espm.validarlgpd.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.espm.validarlgpd.domain.InventoryDefinition;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class LgpdInventoryService {
    private final String version;
    private final Map<String, InventoryDefinition> definitions;

    public LgpdInventoryService(ObjectMapper objectMapper) {
        try (InputStream in = new ClassPathResource("lgpd-inventory-v1.json").getInputStream()) {
            InventoryFile file = objectMapper.readValue(in, InventoryFile.class);
            this.version = file.version();
            this.definitions = file.records().stream().collect(Collectors.toUnmodifiableMap(
                    r -> key(r.tableName(), r.fieldName()), Function.identity()));
        } catch (IOException e) {
            throw new IllegalStateException("Não foi possível carregar o inventário LGPD versionado", e);
        }
    }

    public String version() { return version; }

    public InventoryDefinition find(String tableName, String fieldName) {
        return definitions.get(key(tableName, fieldName));
    }

    public List<InventoryDefinition> all() { return List.copyOf(definitions.values()); }

    static String key(String tableName, String fieldName) {
        return tableName.trim().toLowerCase() + "." + fieldName.trim().toLowerCase();
    }

    private record InventoryFile(String version, List<InventoryDefinition> records) {}
}
