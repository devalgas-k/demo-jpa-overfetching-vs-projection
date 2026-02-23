package com.example.demo;

import org.h2.tools.Server;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.sql.SQLException;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class H2ServerSimulationTest {

    private static Server h2Server;
    private static final int H2_PORT = 9092;

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @BeforeAll
    static void startH2Server() throws SQLException {
        try {
            h2Server = Server.createTcpServer("-tcpPort", String.valueOf(H2_PORT), "-tcpAllowOthers", "-ifNotExists").start();
        } catch (SQLException e) {
            // Server might be already running
            System.out.println("H2 Server might be already running: " + e.getMessage());
        }
    }

    @AfterAll
    static void stopH2Server() {
        if (h2Server != null) {
            h2Server.stop();
        }
    }

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () -> "jdbc:h2:tcp://localhost:" + H2_PORT + "/mem:testdb;DB_CLOSE_DELAY=-1");
        registry.add("spring.datasource.username", () -> "sa");
        registry.add("spring.datasource.password", () -> "");
        registry.add("spring.jpa.database-platform", () -> "org.hibernate.dialect.H2Dialect");
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
    }

    @Test
    void benchmark() {
        String baseUrl = "http://localhost:" + port + "/articles";
        int iterations = 10; // Warmup
        
        System.out.println("Warmup (H2 Server Mode)...");
        try {
            for (int i = 0; i < iterations; i++) {
                restTemplate.getForObject(baseUrl + "/bad", String.class);
                restTemplate.getForObject(baseUrl + "/good", String.class);
                restTemplate.getForObject(baseUrl + "/bad/paged", String.class);
                restTemplate.getForObject(baseUrl + "/good/paged", String.class);
            }
        } catch (Exception e) {
            System.err.println("Warmup failed: " + e.getMessage());
        }

        iterations = 50;
        
        System.out.println("Starting Benchmark (H2 Server Mode - Iterations: " + iterations + ")...");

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
        System.out.println("Results (H2 Server Mode - TCP/IP Latency):");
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
