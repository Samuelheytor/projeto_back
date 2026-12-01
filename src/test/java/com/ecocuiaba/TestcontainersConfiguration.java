package com.ecocuiaba;

import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@Testcontainers
public class TestcontainersConfiguration {

    @Container
    static PostgreSQLContainer<?> postgreSQLContainer = new PostgreSQLContainer<>("postgis/postgis:15-3.4")
            .withDatabaseName("ecocuiaba_test")
            .withUsername("test")
            .withPassword("test")
            .withInitScript("db/migration/V1__init_schema.sql");
}