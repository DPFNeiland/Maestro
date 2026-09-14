package espm.qsoftaigovernance.gatewayia.application.spi;

import espm.qsoftaigovernance.gatewayia.domain.MetadadoUsoIa;

/** Porta de persistência restrita ao esquema permitido de metadados. */
@FunctionalInterface
public interface MetadadoUsoIaRepository {

    void salvar(MetadadoUsoIa metadado);
}
