package com.bajaj.health;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@SpringBootApplication
public class BajajHealthAppApplication implements CommandLineRunner {

    private final RestTemplate restTemplate;

    public BajajHealthAppApplication(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public static void main(String[] args) {
        SpringApplication.run(BajajHealthAppApplication.class, args);
    }

    @Bean
    public RestTemplate restTemplate(RestTemplateBuilder builder) {
        return builder.build();
    }

    @Override
    public void run(String... args) throws Exception {
        // Step 1: Generate webhook
        String url = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

        Map<String, String> request = new HashMap<>();
        request.put("name", "Rishika Raghuwanshi");
        request.put("regNo", "REG12345");
        request.put("email", "rishikaraghuwanshigccoist@gmail.com");

        ResponseEntity<Map> response = restTemplate.postForEntity(url, request, Map.class);

        String webhookUrl = (String) response.getBody().get("webhook");
        String accessToken = (String) response.getBody().get("accessToken");

        System.out.println("Webhook URL: " + webhookUrl);
        System.out.println("Access Token: " + accessToken);

        // Step 2: SQL Query
        String finalQuery = "SELECT e1.emp_id, " +
                "e1.first_name, " +
                "e1.last_name, " +
                "d.department_name, " +
                "COUNT(e2.emp_id) AS younger_employees_count " +
                "FROM employee e1 " +
                "JOIN department d ON e1.department = d.department_id " +
                "LEFT JOIN employee e2 " +
                "ON e1.department = e2.department " +
                "AND e2.dob > e1.dob " +
                "GROUP BY e1.emp_id, e1.first_name, e1.last_name, d.department_name " +
                "ORDER BY e1.emp_id DESC;";

        // Step 3: Submit SQL
        Map<String, String> answer = new HashMap<>();
        answer.put("finalQuery", finalQuery);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", accessToken);

        HttpEntity<Map<String, String>> entity = new HttpEntity<>(answer, headers);

        ResponseEntity<String> submitResponse =
                restTemplate.postForEntity(webhookUrl, entity, String.class);

        System.out.println("Submission Response: " + submitResponse.getBody());
    }
}

