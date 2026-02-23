package com.example.demo;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
@Disabled("Requires Docker to be running")
public class PostgresSimulationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.jpa.database-platform", () -> "org.hibernate.dialect.PostgreSQLDialect");
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
    }

    @Test
    void benchmark() {
        String baseUrl = "http://localhost:" + port + "/articles";
        int iterations = 10; // Warmup
        
        System.out.println("Warmup (Postgres)...");
        for (int i = 0; i < iterations; i++) {
            restTemplate.getForObject(baseUrl + "/bad", String.class);
            restTemplate.getForObject(baseUrl + "/good", String.class);
            restTemplate.getForObject(baseUrl + "/bad/paged", String.class);
            restTemplate.getForObject(baseUrl + "/good/paged", String.class);
        }

        iterations = 50;
        
        System.out.println("Starting Benchmark (Postgres - Iterations: " + iterations + ")...");

        // Test Bad (Select *)
        long startBad = System.currentTimeMillis();
        for (int i = 0; i < iterations; i++) {
            restTemplate.getForObject(baseUrl + "/bad", String.class);
        }
        long durationBad = System.currentTimeMillis() - startBad;

        // Test Good (Projection)
        long startGood = System.currentTimeMillis();
        for (int i = 0; i < iterations; i++) {
            restTemplate.getForObject(baseUrl + "/good", String.class);
        }
        long durationGood = System.currentTimeMillis() - startGood;

        // Test Bad Paged
        long startBadPaged = System.currentTimeMillis();
        for (int i = 0; i < iterations; i++) {
            restTemplate.getForObject(baseUrl + "/bad/paged?page=0&size=20", String.class);
        }
        long durationBadPaged = System.currentTimeMillis() - startBadPaged;

        // Test Good Paged
        long startGoodPaged = System.currentTimeMillis();
        for (int i = 0; i < iterations; i++) {
            restTemplate.getForObject(baseUrl + "/good/paged?page=0&size=20", String.class);
        }
        long durationGoodPaged = System.currentTimeMillis() - startGoodPaged;

        System.out.println("=========================================");
        System.out.println("Results (PostgreSQL):");
        System.out.println("Bad Approach (Select *): " + durationBad + " ms");
        System.out.println("Good Approach (DTO Projection): " + durationGood + " ms");
        System.out.println("Improvement: " + String.format("%.2f", (double)durationBad / durationGood) + "x faster");
        System.out.println("-----------------------------------------");
        System.out.println("Bad Approach (Paged): " + durationBadPaged + " ms");
        System.out.println("Good Approach (Paged): " + durationGoodPaged + " ms");
        System.out.println("Improvement (Paged): " + String.format("%.2f", (double)durationBadPaged / durationGoodPaged) + "x faster");
        System.out.println("=========================================");
    }
}
