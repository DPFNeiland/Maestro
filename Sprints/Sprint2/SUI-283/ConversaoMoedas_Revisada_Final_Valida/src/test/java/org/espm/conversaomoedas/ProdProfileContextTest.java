package org.espm.conversaomoedas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import org.espm.conversaomoedas.service.ExchangeRateProvider;
import org.espm.conversaomoedas.service.FrankfurterExchangeRateProvider;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import java.util.Map;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("prod")
class ProdProfileContextTest {

    @Autowired
    private ExchangeRateProvider provider;

    @Autowired
    private ApplicationContext applicationContext;

    @Test
    void shouldUseFrankfurterProviderInProdProfile() {
        assertInstanceOf(FrankfurterExchangeRateProvider.class, provider);
        assertEquals("FRANKFURTER", provider.source());

        Map<String, ExchangeRateProvider> providers =
                applicationContext.getBeansOfType(ExchangeRateProvider.class);
        assertEquals(1, providers.size());
        assertInstanceOf(FrankfurterExchangeRateProvider.class, providers.values().iterator().next());
    }
}
