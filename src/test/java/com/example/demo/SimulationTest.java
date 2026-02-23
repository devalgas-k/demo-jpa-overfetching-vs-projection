package com.example.demo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class SimulationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void benchmark() {
        String baseUrl = "http://localhost:" + port + "/articles";
        int iterations = 10; // Warmup
        
        System.out.println("Warmup...");
        for (int i = 0; i < iterations; i++) {
            restTemplate.getForObject(baseUrl + "/bad", String.class);
            restTemplate.getForObject(baseUrl + "/good", String.class);
            restTemplate.getForObject(baseUrl + "/bad/paged", String.class);
            restTemplate.getForObject(baseUrl + "/good/paged", String.class);
        }

        iterations = 50;
        
        System.out.println("Starting Benchmark (Iterations: " + iterations + ")...");

        long startBad = System.currentTimeMillis();
        for (int i = 0; i < iterations; i++) {
            restTemplate.getForObject(baseUrl + "/bad", String.class);
        }
        long durationBad = System.currentTimeMillis() - startBad;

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
        System.out.println("Results (H2 In-Memory):");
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
