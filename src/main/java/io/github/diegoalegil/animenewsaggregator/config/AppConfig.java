package io.github.diegoalegil.animenewsaggregator.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

/**
 * Core application beans.
 */
@Configuration
public class AppConfig {

    /**
     * A UTC clock, injected where the current time is needed so it can be fixed
     * in tests.
     */
    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }
}
