package com.playnow.config;

import com.playnow.migration.MigrationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Registers the migration runner. It is static because it post-processes the DataSource bean.
 */
@Configuration
public class MigrationConfig {

    @Bean
    public static MigrationRunner migrationRunner() {
        return new MigrationRunner();
    }
}
