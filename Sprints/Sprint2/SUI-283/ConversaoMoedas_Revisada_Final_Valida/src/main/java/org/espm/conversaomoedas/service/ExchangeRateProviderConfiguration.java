package org.espm.conversaomoedas.service;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(ExchangeRateProviderProperties.class)
public class ExchangeRateProviderConfiguration {
}
