package org.microservicemanagement.treetriage.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.sqids.Sqids;

@Configuration
public class SqidsConfiguration {
    @Bean(value = "getSqids")
    public Sqids getSqids() {
        return Sqids.builder().minLength(10).build();
    }
}
