package org.espm.indicecoberturakpi.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class TimeConfiguration {
    @Bean
    Clock utcClock() {
        return Clock.systemUTC();
    }
}
