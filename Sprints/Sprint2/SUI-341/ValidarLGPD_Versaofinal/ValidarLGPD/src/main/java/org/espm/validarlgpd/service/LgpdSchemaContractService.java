package org.espm.validarlgpd.service;

import org.espm.validarlgpd.domain.InventoryDefinition;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

@Service
public class LgpdSchemaContractService {
    private final String version;
    private final String source;
    private final String sha256;
    private final Set<String> schemaFields;

    public LgpdSchemaContractService(ObjectMapper objectMapper) {
        try (InputStream in = new ClassPathResource("lgpd-schema-contract-v1.json").getInputStream()) {
            byte[] content = in.readAllBytes();
            this.sha256 = sha256(content);
            JsonNode root = objectMapper.readTree(content);
            this.version = root.path("version").asText(null);
            this.source = root.path("source").asText(null);
            Set<String> fields = new HashSet<>();
            JsonNode tables = root.path("tables");
            tables.fieldNames().forEachRemaining(table ->
                tables.path(table).forEach(field ->
                    fields.add(normalize(table) + "." + normalize(field.asText()))));
            if (version == null || version.isBlank() || fields.isEmpty()) {
                throw new IllegalStateException("Contrato de schema LGPD vazio ou sem versão");
            }
            this.schemaFields = Set.copyOf(fields);
        } catch (IOException e) {
            throw new IllegalStateException("Não foi possível carregar o contrato de schema LGPD", e);
        }
    }

    public String version() { return version; }
    public Set<String> fields() { return schemaFields; }
    public boolean hasAuthoritativeSource() {
        return source != null && !source.isBlank() && !source.startsWith("SCHEMA_NOT_INCLUDED_IN_SOURCE_ZIP");
    }
    public String source() { return source; }
    public String sha256() { return sha256; }

    public boolean matches(Set<String> inventoryFields) {
        return schemaFields.equals(inventoryFields);
    }

    private static String sha256(byte[] content) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(content));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 indisponível", e);
        }
    }

    public static String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }
}
