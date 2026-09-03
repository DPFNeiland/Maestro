package espm.qsoftaigovernance.governanca.interfaces;

import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.cfg.CoercionAction;
import tools.jackson.databind.cfg.CoercionInputShape;
import tools.jackson.databind.type.LogicalType;

/** Impede conversão silenciosa de números/booleanos em campos textuais do contrato HTTP. */
@Configuration(proxyBeanMethods = false)
public class ConsumoIaJsonConfiguration {

    @Bean
    JsonMapperBuilderCustomizer rejeitarCoercaoParaTexto() {
        return builder -> builder.withCoercionConfig(LogicalType.Textual, config -> config
                .setCoercion(CoercionInputShape.Integer, CoercionAction.Fail)
                .setCoercion(CoercionInputShape.Float, CoercionAction.Fail)
                .setCoercion(CoercionInputShape.Boolean, CoercionAction.Fail));
    }
}
