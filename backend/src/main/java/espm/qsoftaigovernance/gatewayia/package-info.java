/**
 * Integração controlada com provedores de IA, risco e metadados permitidos.
 */
@org.springframework.modulith.ApplicationModule(
        displayName = "Gateway de IA",
        allowedDependencies = {"identidade::api", "organizacao::api", "governanca::api"}
)
package espm.qsoftaigovernance.gatewayia;
