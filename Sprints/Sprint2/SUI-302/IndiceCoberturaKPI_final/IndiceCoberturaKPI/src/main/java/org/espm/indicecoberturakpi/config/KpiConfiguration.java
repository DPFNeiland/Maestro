package org.espm.indicecoberturakpi.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(KpiCoverageProperties.class)
public class KpiConfiguration {
}
