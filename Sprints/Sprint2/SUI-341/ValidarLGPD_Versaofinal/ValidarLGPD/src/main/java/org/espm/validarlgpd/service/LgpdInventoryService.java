package org.espm.validarlgpd.service;

import tools.jackson.databind.ObjectMapper;
import org.espm.validarlgpd.domain.InventoryDefinition;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class LgpdInventoryService {
    private final String version;
    private final String sha256;
    private final Map<String, InventoryDefinition> definitions;

    public LgpdInventoryService(ObjectMapper objectMapper) {
        try (InputStream in = new ClassPathResource("lgpd-inventory-v1.json").getInputStream()) {
            byte[] content = in.readAllBytes();
            this.sha256 = sha256(content);
            InventoryFile file = objectMapper.readValue(content, InventoryFile.class);
            if (file.version() == null || file.version().isBlank() || file.records() == null || file.records().isEmpty()) {
                throw new IllegalStateException("Inventário LGPD vazio ou sem versão");
            }
            this.version = file.version();
            this.definitions = file.records().stream().collect(Collectors.toUnmodifiableMap(
                    r -> key(r.tableName(), r.fieldName()), Function.identity()));
        } catch (IOException e) {
            throw new IllegalStateException("Não foi possível carregar o inventário LGPD versionado", e);
        }
    }

    public String version() { return version; }

    public String sha256() { return sha256; }

    public InventoryDefinition find(String tableName, String fieldName) {
        if (tableName == null || fieldName == null) return null;
        return definitions.get(key(tableName, fieldName));
    }

    public List<InventoryDefinition> all() { return definitions.values().stream()
            .sorted(Comparator.comparing(InventoryDefinition::tableName).thenComparing(InventoryDefinition::fieldName))
            .toList(); }

    static String key(String tableName, String fieldName) {
        return tableName.trim().toLowerCase(java.util.Locale.ROOT) + "." + fieldName.trim().toLowerCase(java.util.Locale.ROOT);
    }

    private record InventoryFile(String version, List<InventoryDefinition> records) {}

    private static String sha256(byte[] content) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(content));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 indisponível", e);
        }
    }
}

