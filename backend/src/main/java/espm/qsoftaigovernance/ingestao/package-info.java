/**
 * Lotes, validação, idempotência, rejeições e rastreabilidade das importações.
 */
@org.springframework.modulith.ApplicationModule(
        displayName = "Ingestão de Dados",
        allowedDependencies = {"organizacao::api", "identidade::api", "governanca::api"}
)
package espm.qsoftaigovernance.ingestao;
